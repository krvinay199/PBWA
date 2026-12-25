package com.pbwa.app.data.repository

import com.pbwa.app.data.seed.SeedData
import com.pbwa.app.domain.model.ContactInquiry
import com.pbwa.app.domain.model.DynamicForm
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.model.FestivalDaySchedule
import com.pbwa.app.domain.model.FormSubmission
import com.pbwa.app.domain.model.HomeBannerSlide
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.model.MembershipStatus
import com.pbwa.app.domain.model.NoticeItem
import com.pbwa.app.domain.model.PaymentRecord
import com.pbwa.app.domain.model.PbwaSnapshot
import com.pbwa.app.domain.model.ReminderLog
import com.pbwa.app.domain.model.SocialLinks
import com.pbwa.app.domain.model.SouvenirEdition
import com.pbwa.app.domain.repository.PbwaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * In-memory implementation of [PbwaRepository] pre-seeded with real PBWA Powai data
 * for immediate Android & iOS preview without requiring live Firebase keys yet.
 */
class InMemoryPbwaRepository(
    initial: PbwaSnapshot = SeedData.initialSnapshot()
) : PbwaRepository {

    private val _snapshot = MutableStateFlow(initial)
    override val snapshot: StateFlow<PbwaSnapshot> = _snapshot

    override fun toggleEventRsvp(eventId: String) {
        update { state ->
            state.copy(
                events = state.events.map { ev ->
                    if (ev.id != eventId) ev
                    else {
                        val next = !ev.isRsvpedByUser
                        ev.copy(
                            isRsvpedByUser = next,
                            rsvpCount = (ev.rsvpCount + if (next) 1 else -1).coerceAtLeast(0)
                        )
                    }
                }
            )
        }
    }

    override fun publishEvent(event: EventItem) {
        update { state -> state.copy(events = listOf(event) + state.events) }
    }

    override fun markNoticeRead(noticeId: String) {
        update { state ->
            state.copy(
                notices = state.notices.map { if (it.id == noticeId) it.copy(isRead = true) else it }
            )
        }
    }

    override fun publishNotice(notice: NoticeItem) {
        update { state -> state.copy(notices = listOf(notice) + state.notices) }
    }

    override fun createForm(form: DynamicForm) {
        update { state -> state.copy(forms = listOf(form) + state.forms) }
    }

    override fun submitForm(formId: String, submission: FormSubmission) {
        update { state ->
            state.copy(
                forms = state.forms.map { form ->
                    if (form.id == formId) {
                        form.copy(submissions = listOf(submission) + form.submissions)
                    } else form
                }
            )
        }
    }

    override fun recordPayment(memberId: String, amountInr: Int, method: String, referenceNo: String) {
        update { state ->
            state.copy(
                members = state.members.map { m ->
                    if (m.id != memberId) m
                    else {
                        val remaining = (m.amountDueInr - amountInr).coerceAtLeast(0)
                        val newPayment = PaymentRecord(
                            id = "PAY-${(1000..9999).random()}",
                            memberId = m.id,
                            cycleYear = "2026–27",
                            amountInr = amountInr,
                            method = method,
                            referenceNo = referenceNo.ifBlank { "PBWA-${(100000..999999).random()}" },
                            paidDate = "20 Dec 2026"
                        )
                        val updatedStatus = when {
                            remaining == 0 -> MembershipStatus.ACTIVE
                            m.daysUntilDue <= 30 -> MembershipStatus.EXPIRING_SOON
                            else -> m.status
                        }
                        m.copy(
                            amountDueInr = remaining,
                            status = updatedStatus,
                            lastPaidDate = "20 Dec 2026",
                            nextDueDate = if (remaining == 0) "31 Dec 2027" else m.nextDueDate,
                            daysUntilDue = if (remaining == 0) 376 else m.daysUntilDue,
                            payments = listOf(newPayment) + m.payments
                        )
                    }
                }
            )
        }
    }

    override fun toggleReminderRule(ruleId: String) {
        update { state ->
            state.copy(
                reminderRules = state.reminderRules.map { rule ->
                    if (rule.id == ruleId) rule.copy(enabled = !rule.enabled) else rule
                }
            )
        }
    }

    override fun updateReminderTemplate(ruleId: String, template: String) {
        update { state ->
            state.copy(
                reminderRules = state.reminderRules.map { rule ->
                    if (rule.id == ruleId) rule.copy(messageTemplate = template) else rule
                }
            )
        }
    }

    override fun addReminderLogs(logs: List<ReminderLog>) {
        update { state -> state.copy(reminderLogs = logs + state.reminderLogs) }
    }

    override fun updateSocialLinks(links: SocialLinks) {
        update { state -> state.copy(homeConfig = state.homeConfig.copy(socialLinks = links)) }
    }

    override fun updateHeroBanner(title: String, subtitle: String, nextEvent: String) {
        update { state ->
            state.copy(
                homeConfig = state.homeConfig.copy(
                    heroTitle = title,
                    heroSubtitle = subtitle,
                    nextMajorEventName = nextEvent
                )
            )
        }
    }

    override fun updateHomeBanners(slides: List<HomeBannerSlide>) {
        update { state ->
            state.copy(homeConfig = state.homeConfig.copy(bannerSlides = slides))
        }
    }

    override fun updateEventSchedules(eventId: String, schedules: List<FestivalDaySchedule>) {
        update { state ->
            state.copy(
                events = state.events.map { ev ->
                    if (ev.id == eventId) ev.copy(daySchedules = schedules) else ev
                }
            )
        }
    }

    override fun submitInquiry(inquiry: ContactInquiry) {
        update { state ->
            state.copy(inquiries = listOf(inquiry) + state.inquiries)
        }
    }

    override fun addMember(member: MemberRecord) {
        update { state -> state.copy(members = listOf(member) + state.members) }
    }

    override fun publishSouvenir(edition: SouvenirEdition) {
        update { state ->
            val updated = state.souvenirs
                .filterNot { it.year == edition.year }
                .map { if (edition.isLatest) it.copy(isLatest = false) else it }
            val next = (listOf(edition) + updated).sortedByDescending { it.year }
            state.copy(souvenirs = next)
        }
    }

    override fun deleteSouvenir(souvenirId: String) {
        update { state ->
            val target = state.souvenirs.firstOrNull { it.id == souvenirId } ?: return@update state
            val remaining = state.souvenirs
                .filterNot { it.id == souvenirId }
                .sortedByDescending { it.year }
            val promoted = if (target.isLatest && remaining.isNotEmpty()) {
                remaining.mapIndexed { idx, s -> s.copy(isLatest = idx == 0) }
            } else remaining
            state.copy(souvenirs = promoted)
        }
    }

    fun replaceSnapshot(snapshot: PbwaSnapshot) {
        _snapshot.value = snapshot
    }

    private inline fun update(transform: (PbwaSnapshot) -> PbwaSnapshot) {
        _snapshot.value = transform(_snapshot.value)
    }
}
