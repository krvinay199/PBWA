package com.pbwa.app.presentation.mvi

import com.pbwa.app.data.repository.InMemoryPbwaRepository
import com.pbwa.app.data.repository.MockSyncInfo
import com.pbwa.app.data.repository.RemoteMockPbwaRepository
import com.pbwa.app.domain.model.AppTab
import com.pbwa.app.domain.model.AuthSession
import com.pbwa.app.domain.model.ContactInquiry
import com.pbwa.app.domain.model.DynamicForm
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.model.FormFieldDef
import com.pbwa.app.domain.model.FormFieldType
import com.pbwa.app.domain.model.FormSubmission
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.model.MembershipStatus
import com.pbwa.app.domain.model.NoticeItem
import com.pbwa.app.domain.model.PaymentRecord
import com.pbwa.app.domain.model.ReminderLog
import com.pbwa.app.domain.model.SouvenirEdition
import com.pbwa.app.domain.model.UserRole
import com.pbwa.app.domain.repository.PbwaRepository
import com.pbwa.app.domain.usecase.BuildMemberStatusMessageUseCase
import com.pbwa.app.domain.usecase.BuildSummaryReportUseCase
import com.pbwa.app.domain.usecase.ComputeAdminMetricsUseCase
import com.pbwa.app.domain.usecase.FormValidation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVI Store / Reducer coordinating Domain Use Cases and [PbwaRepository].
 * Exposes a single immutable [state] stream and a one-shot [effects] stream.
 */
class PbwaStore(
    private val repository: PbwaRepository = RemoteMockPbwaRepository(),
    private val computeAdminMetrics: ComputeAdminMetricsUseCase = ComputeAdminMetricsUseCase(),
    private val buildMemberStatusMessage: BuildMemberStatusMessageUseCase = BuildMemberStatusMessageUseCase(),
    private val buildSummaryReport: BuildSummaryReportUseCase = BuildSummaryReportUseCase()
) {
    private val remoteMockRepository: RemoteMockPbwaRepository?
        get() = repository as? RemoteMockPbwaRepository

    private val _state = MutableStateFlow(
        PbwaState(
            snapshot = repository.snapshot.value,
            metrics = computeAdminMetrics(repository.snapshot.value.members),
            mockSync = remoteMockRepository?.syncInfo?.value ?: MockSyncInfo()
        )
    )
    val state: StateFlow<PbwaState> = _state.asStateFlow()

    private val _effects = Channel<PbwaEffect>(capacity = Channel.BUFFERED)
    val effects: Flow<PbwaEffect> = _effects.receiveAsFlow()

    suspend fun observeRepository() = coroutineScope {
        launch {
            repository.snapshot.collect { snap ->
                reduce { it.copy(snapshot = snap, metrics = computeAdminMetrics(snap.members)) }
            }
        }
        remoteMockRepository?.let { remote ->
            launch {
                remote.syncInfo.collect { info ->
                    reduce { it.copy(mockSync = info) }
                }
            }
        }
    }

    fun dispatch(intent: PbwaIntent) {
        when (intent) {
            is PbwaIntent.OpenAuth -> reduce { it.copy(showAuthScreen = true) }
            is PbwaIntent.CloseAuth -> reduce { it.copy(showAuthScreen = false) }
            is PbwaIntent.Navigate -> reduce { it.copy(activeTab = intent.tab) }

            is PbwaIntent.TogglePreviewAsMember -> {
                if (_state.value.session.role != UserRole.ADMIN) return
                val next = !_state.value.isPreviewingAsMember
                reduce {
                    it.copy(
                        isPreviewingAsMember = next,
                        activeTab = if (next) AppTab.HOME else AppTab.ADMIN_DASHBOARD
                    )
                }
                emit(PbwaEffect.ShowToast(if (next) "Previewing Member App" else "Back to Admin Studio"))
            }

            is PbwaIntent.SignInAsMember -> {
                val defaultMember = _state.value.snapshot.members.firstOrNull()
                reduce {
                    it.copy(
                        session = AuthSession(
                            role = UserRole.MEMBER,
                            displayName = intent.displayName.ifBlank { defaultMember?.fullName ?: "PBWA Member" },
                            emailOrPhone = defaultMember?.email ?: "+91 98201 44102",
                            linkedMemberId = defaultMember?.id,
                            authMethod = intent.method
                        ),
                        isPreviewingAsMember = false,
                        showAuthScreen = false,
                        activeTab = AppTab.HOME
                    )
                }
                emit(PbwaEffect.ShowToast("নমস্কার, welcome back!"))
            }

            is PbwaIntent.SignInAsAdmin -> {
                reduce {
                    it.copy(
                        session = AuthSession(
                            role = UserRole.ADMIN,
                            displayName = "PBWA Committee Admin",
                            emailOrPhone = intent.email.ifBlank { "committee@pbwa.in" },
                            linkedMemberId = it.snapshot.members.firstOrNull()?.id,
                            authMethod = intent.method
                        ),
                        isPreviewingAsMember = false,
                        showAuthScreen = false,
                        activeTab = AppTab.ADMIN_DASHBOARD
                    )
                }
                emit(PbwaEffect.ShowToast("Signed in to Admin Studio"))
            }

            is PbwaIntent.ContinueAsGuest -> reduce {
                it.copy(
                    session = AuthSession(role = UserRole.GUEST),
                    isPreviewingAsMember = false,
                    showAuthScreen = false,
                    activeTab = AppTab.HOME
                )
            }

            is PbwaIntent.SignOut -> {
                reduce {
                    it.copy(
                        session = AuthSession(role = UserRole.GUEST),
                        isPreviewingAsMember = false,
                        activeTab = AppTab.HOME
                    )
                }
                emit(PbwaEffect.ShowToast("Signed out"))
            }

            is PbwaIntent.ToggleEventRsvp -> {
                if (_state.value.session.role == UserRole.GUEST) {
                    reduce { it.copy(showAuthScreen = true) }
                    emit(PbwaEffect.ShowToast("Sign in to RSVP for events"))
                    return
                }
                repository.toggleEventRsvp(intent.eventId)
                syncSnapshot()
                val ev = _state.value.snapshot.events.firstOrNull { it.id == intent.eventId }
                emit(
                    PbwaEffect.ShowToast(
                        if (ev?.isRsvpedByUser == true) "RSVP confirmed for ${ev.title}" else "RSVP removed"
                    )
                )
            }

            is PbwaIntent.MarkNoticeRead -> {
                repository.markNoticeRead(intent.noticeId)
                syncSnapshot()
            }

            is PbwaIntent.SubmitForm -> {
                val s = _state.value
                if (s.session.role == UserRole.GUEST) {
                    reduce { it.copy(showAuthScreen = true) }
                    emit(PbwaEffect.ShowToast("Sign in to submit forms"))
                    return
                }
                val targetForm = s.snapshot.forms.firstOrNull { it.id == intent.formId }
                val memberPhone = s.linkedMember?.phone ?: s.session.emailOrPhone
                if (targetForm != null && s.session.role != UserRole.ADMIN &&
                    FormValidation.hasAlreadySubmitted(targetForm, memberPhone, s.session.displayName)
                ) {
                    emit(PbwaEffect.ShowToast("You have already submitted this form"))
                    return
                }
                repository.submitForm(
                    intent.formId,
                    FormSubmission(
                        id = "SUB-${(100..999).random()}",
                        formId = intent.formId,
                        memberName = s.session.displayName,
                        memberPhone = memberPhone,
                        submittedDate = "20 Dec 2026",
                        answers = intent.answers
                    )
                )
                syncSnapshot()
                emit(PbwaEffect.ShowToast("Form submitted to PBWA committee"))
            }

            is PbwaIntent.UpdateNotificationPrefs -> reduce { it.copy(notificationPrefs = intent.prefs) }
            is PbwaIntent.SetLanguage -> reduce { it.copy(language = intent.language) }

            is PbwaIntent.PublishNotice -> {
                repository.publishNotice(
                    NoticeItem(
                        id = "not-${(1000..9999).random()}",
                        title = intent.title.trim(),
                        body = intent.body.trim(),
                        type = intent.type,
                        postedDate = "Just now",
                        audience = intent.audience,
                        pinned = intent.pinned,
                        showCountdown = intent.showCountdown,
                        expiresAtIso = intent.expiresAtIso?.takeIf { it.isNotBlank() }
                    )
                )
                syncSnapshot()
                emit(PbwaEffect.ShowToast("Notice published & push alert queued"))
            }

            is PbwaIntent.PublishEvent -> {
                repository.publishEvent(
                    EventItem(
                        id = "ev-${(1000..9999).random()}",
                        title = intent.title.trim(),
                        bengaliSubtitle = intent.bengaliSubtitle.trim().ifBlank { "পিবিডব্লিউএ অনুষ্ঠান" },
                        category = intent.category,
                        customTypeLabel = intent.customTypeLabel?.trim()?.takeIf { it.isNotBlank() },
                        isPast = intent.isPast,
                        dateDisplay = intent.dateDisplay.trim(),
                        timeDisplay = intent.timeDisplay.trim().ifBlank { "TBA" },
                        venue = intent.venue.trim().ifBlank { "Powai, Mumbai" },
                        description = intent.description.trim(),
                        visualKey = intent.visualKey,
                        rsvpCount = if (intent.isPast) 0 else 1,
                        highlights = if (intent.isPast) listOf("Completed Event", "Community Gallery")
                        else listOf("Open Registration", "Family Friendly"),
                        daySchedules = intent.daySchedules
                    )
                )
                syncSnapshot()
                reduce { it.copy(draftEventSchedules = emptyList()) }
                emit(PbwaEffect.ShowToast("Published to Home & Events"))
            }

            is PbwaIntent.CreateForm -> {
                val cleanFields = intent.fields
                    .filter { it.label.isNotBlank() }
                    .mapIndexed { idx, field ->
                        field.copy(
                            id = field.id.ifBlank { "q${idx + 1}" },
                            label = field.label.trim(),
                            options = if (field.type.hasOptions) {
                                field.options.map { it.trim() }.filter { it.isNotBlank() }
                                    .ifEmpty { listOf("Option 1") }
                            } else emptyList()
                        )
                    }
                if (cleanFields.isEmpty()) {
                    emit(PbwaEffect.ShowToast("Add at least one question before publishing"))
                    return
                }
                repository.createForm(
                    DynamicForm(
                        id = "form-${(1000..9999).random()}",
                        title = intent.title.trim(),
                        bengaliSubtitle = "নতুন ফর্ম",
                        description = intent.description.trim(),
                        type = intent.type,
                        deadline = intent.deadline.trim().ifBlank { "31 Jan 2027" },
                        deadlineIso = intent.deadlineIso?.takeIf { it.isNotBlank() },
                        showCountdown = intent.showCountdown,
                        audience = intent.audience,
                        feeAmountInr = intent.feeInr,
                        fields = cleanFields
                    )
                )
                syncSnapshot()
                emit(PbwaEffect.ShowToast("Form published to ${intent.audience}"))
            }

            is PbwaIntent.RecordPayment -> {
                repository.recordPayment(intent.memberId, intent.amountInr, intent.method, intent.referenceNo)
                syncSnapshot()
                emit(PbwaEffect.ShowToast("Payment of ₹${intent.amountInr} recorded"))
            }

            is PbwaIntent.ToggleReminderRule -> {
                repository.toggleReminderRule(intent.ruleId)
                syncSnapshot()
            }

            is PbwaIntent.SelectMemberFilter -> {
                reduce {
                    it.copy(
                        memberFilter = intent.filter,
                        activeTab = if (intent.openDirectory) AppTab.ADMIN_MEMBERS else it.activeTab
                    )
                }
            }

            is PbwaIntent.TriggerReminderBlast -> {
                val targets = _state.value.snapshot.members.filter {
                    it.status == MembershipStatus.EXPIRING_SOON || it.status == MembershipStatus.INACTIVE
                }
                val logs = targets.map { member ->
                    ReminderLog(
                        id = "log-${(10000..99999).random()}",
                        memberName = member.fullName,
                        channel = "Automated Push",
                        ruleTitle = if (member.daysUntilDue < 0) "Overdue Follow-up" else "Renewal Reminder",
                        sentAt = "Just now",
                        status = "Queued"
                    )
                }
                if (logs.isNotEmpty()) {
                    repository.addReminderLogs(logs)
                    syncSnapshot()
                    emit(PbwaEffect.ShowToast("Sent ${logs.size} renewal reminders"))
                } else {
                    emit(PbwaEffect.ShowToast("No expiring or overdue members"))
                }
            }

            is PbwaIntent.UpdateSocialLinks -> {
                repository.updateSocialLinks(intent.links)
                syncSnapshot()
                emit(PbwaEffect.ShowToast("Social handles updated on Home page"))
            }

            is PbwaIntent.UpdateHeroBanner -> {
                repository.updateHeroBanner(intent.title, intent.subtitle, intent.nextEvent)
                syncSnapshot()
                emit(PbwaEffect.ShowToast("Home banner updated"))
            }

            is PbwaIntent.UpdateHomeBanners -> {
                repository.updateHomeBanners(intent.slides)
                syncSnapshot()
                emit(PbwaEffect.ShowToast("Home banner images updated (${intent.slides.size})"))
            }

            is PbwaIntent.PublishSouvenir -> {
                repository.publishSouvenir(
                    SouvenirEdition(
                        id = "parichay-${intent.year}",
                        year = intent.year,
                        title = intent.title.trim(),
                        subtitle = intent.subtitle.trim().ifBlank { "Annual Durgotsav Edition" },
                        pdfUrl = intent.pdfUrl.trim(),
                        flipbookUrl = intent.flipbookUrl?.trim()?.takeIf { it.isNotBlank() },
                        coverUrl = intent.coverUrl?.trim()?.takeIf { it.isNotBlank() },
                        isLatest = intent.isLatest
                    )
                )
                syncSnapshot()
                emit(PbwaEffect.ShowToast("${intent.title.trim()} published to Souvenir tab"))
            }

            is PbwaIntent.DeleteSouvenir -> {
                val removed = _state.value.snapshot.souvenirs.firstOrNull { it.id == intent.souvenirId }
                repository.deleteSouvenir(intent.souvenirId)
                syncSnapshot()
                emit(PbwaEffect.ShowToast("Removed ${removed?.title ?: "souvenir edition"}"))
            }

            is PbwaIntent.ShareMemberStatus -> {
                emit(
                    PbwaEffect.ShareText(
                        title = "PBWA Membership Status — ${intent.member.fullName}",
                        text = buildMemberStatusMessage(intent.member)
                    )
                )
            }

            is PbwaIntent.ShareMemberWhatsApp -> {
                val digits = intent.member.phone.filter { it.isDigit() }
                emit(PbwaEffect.OpenWhatsApp(digits, buildMemberStatusMessage(intent.member)))
                repository.addReminderLogs(
                    listOf(
                        ReminderLog(
                            id = "log-${(10000..99999).random()}",
                            memberName = intent.member.fullName,
                            channel = "WhatsApp Share",
                            ruleTitle = "Manual Admin Reminder",
                            sentAt = "Just now",
                            status = "Opened"
                        )
                    )
                )
                syncSnapshot()
            }

            is PbwaIntent.OpenDocument -> reduce { it.copy(activeDocument = intent.doc) }
            is PbwaIntent.CloseDocument -> reduce { it.copy(activeDocument = null) }
            is PbwaIntent.OpenFormResponses -> reduce { it.copy(activeResponsesFormId = intent.formId) }
            is PbwaIntent.CloseFormResponses -> reduce { it.copy(activeResponsesFormId = null) }
            is PbwaIntent.OpenEventSchedule -> reduce { it.copy(activeScheduleEventId = intent.eventId) }
            is PbwaIntent.CloseEventSchedule -> reduce { it.copy(activeScheduleEventId = null) }
            is PbwaIntent.OpenScheduleEditor -> reduce { it.copy(activeScheduleEditorEventId = intent.eventId) }
            is PbwaIntent.CloseScheduleEditor -> reduce { it.copy(activeScheduleEditorEventId = null) }
            is PbwaIntent.OpenDraftScheduleEditor -> reduce { it.copy(draftScheduleEditorEvent = intent.draftEvent) }
            is PbwaIntent.CloseDraftScheduleEditor -> reduce { it.copy(draftScheduleEditorEvent = null) }
            is PbwaIntent.SaveDraftEventSchedules -> {
                reduce {
                    it.copy(
                        draftEventSchedules = intent.schedules,
                        draftScheduleEditorEvent = null
                    )
                }
                emit(PbwaEffect.ShowToast("Draft schedule saved (${intent.schedules.size} ${if (intent.schedules.size == 1) "day" else "days"})"))
            }
            is PbwaIntent.ClearDraftEventSchedules -> reduce { it.copy(draftEventSchedules = emptyList()) }
            is PbwaIntent.UpdateEventSchedules -> {
                repository.updateEventSchedules(intent.eventId, intent.schedules)
                syncSnapshot()
                reduce { it.copy(activeScheduleEditorEventId = null) }
                emit(PbwaEffect.ShowToast("Day-wise schedule saved (${intent.schedules.size} days)"))
            }
            is PbwaIntent.OpenContactSheet -> reduce { it.copy(showContactSheet = true) }
            is PbwaIntent.CloseContactSheet -> reduce { it.copy(showContactSheet = false) }
            is PbwaIntent.OpenAddMemberSheet -> reduce { it.copy(addMemberDraft = intent.draft) }
            is PbwaIntent.CloseAddMemberSheet -> reduce { it.copy(addMemberDraft = null) }
            is PbwaIntent.AddMember -> {
                val existing = _state.value.snapshot.members
                val cleanDigits = intent.phone.filter(Char::isDigit).takeLast(10)
                val duplicate = existing.firstOrNull {
                    it.phone.filter(Char::isDigit).takeLast(10) == cleanDigits
                }
                if (duplicate != null) {
                    emit(PbwaEffect.ShowToast("Member already exists: ${duplicate.fullName} (${duplicate.id})"))
                    return
                }
                val annualFee = _state.value.snapshot.homeConfig.annualFeeInr
                val joiningFee = if (intent.isNewJoining) _state.value.snapshot.homeConfig.joiningFeeInr else 0
                val totalFee = annualFee + joiningFee
                val nextSeq = existing.mapNotNull { m ->
                    m.id.substringAfterLast("-").toIntOrNull()
                }.maxOrNull()?.plus(1) ?: 250
                val memberId = "PBWA-2027-${nextSeq.toString().padStart(4, '0')}"
                val formattedPhone = if (cleanDigits.length == 10) {
                    "+91 ${cleanDigits.substring(0, 5)} ${cleanDigits.substring(5)}"
                } else intent.phone.trim()
                val todayIso = FormValidation.todayIst().toString()
                val payments = if (intent.markAsPaid) {
                    listOf(
                        PaymentRecord(
                            id = "PAY-${(1000..9999).random()}",
                            memberId = memberId,
                            cycleYear = "2026–27",
                            amountInr = totalFee,
                            method = intent.paymentMethod,
                            referenceNo = intent.paymentRef.trim().ifBlank { "PBWA-${(100000..999999).random()}" },
                            paidDate = todayIso
                        )
                    )
                } else emptyList()
                val newMember = MemberRecord(
                    id = memberId,
                    fullName = FormValidation.collapseSpaces(intent.fullName),
                    phone = formattedPhone,
                    email = intent.email.trim(),
                    membershipType = if (intent.isNewJoining) "New Member (+Joining)" else "Annual Family Member",
                    status = if (intent.markAsPaid) MembershipStatus.ACTIVE else MembershipStatus.INACTIVE,
                    annualFeeInr = annualFee,
                    amountDueInr = if (intent.markAsPaid) 0 else totalFee,
                    joinedYear = FormValidation.todayIst().year,
                    lastPaidDate = if (intent.markAsPaid) todayIso else "Pending",
                    nextDueDate = if (intent.markAsPaid) "31 Dec 2027" else "Pending Payment",
                    daysUntilDue = if (intent.markAsPaid) 376 else -1,
                    householdSize = intent.householdSize.coerceIn(1, 50),
                    wardOrBlock = intent.wardOrBlock.trim().ifBlank { "Hiranandani Gardens" },
                    payments = payments
                )
                repository.addMember(newMember)
                syncSnapshot()
                reduce { it.copy(addMemberDraft = null) }
                emit(PbwaEffect.ShowToast("Added ${newMember.fullName} ($memberId)"))
            }
            is PbwaIntent.SubmitContactInquiry -> {
                repository.submitInquiry(
                    ContactInquiry(
                        id = "INQ-${(1000..9999).random()}",
                        name = intent.name,
                        phone = intent.phone,
                        email = intent.email,
                        topic = intent.topic,
                        message = intent.message,
                        submittedDate = "21 Dec 2026"
                    )
                )
                syncSnapshot()
                reduce { it.copy(showContactSheet = false) }
                emit(PbwaEffect.ShowToast("Inquiry sent to PBWA committee"))
            }

            is PbwaIntent.ShareSummaryReport -> {
                emit(
                    PbwaEffect.ShareText(
                        title = "PBWA Membership Report",
                        text = buildSummaryReport(_state.value.metrics)
                    )
                )
            }

            is PbwaIntent.SyncMockServer -> {
                val remote = remoteMockRepository
                if (remote != null) {
                    remote.refreshFromServer()
                    emit(PbwaEffect.ShowToast("Syncing with debug mock server…"))
                }
            }

            is PbwaIntent.ResetMockServer -> {
                val remote = remoteMockRepository
                if (remote != null) {
                    remote.resetServer { ok ->
                        emit(
                            PbwaEffect.ShowToast(
                                if (ok) "Mock server DB reset to seed data"
                                else "Reset locally (mock server offline)"
                            )
                        )
                    }
                }
            }

            is PbwaIntent.ShowInfo -> emit(PbwaEffect.ShowToast(intent.message))
        }
    }

    private fun syncSnapshot() {
        val snap = repository.snapshot.value
        reduce { it.copy(snapshot = snap, metrics = computeAdminMetrics(snap.members)) }
    }

    private inline fun reduce(transform: (PbwaState) -> PbwaState) {
        _state.update(transform)
    }

    private fun emit(effect: PbwaEffect) {
        _effects.trySend(effect)
    }
}
