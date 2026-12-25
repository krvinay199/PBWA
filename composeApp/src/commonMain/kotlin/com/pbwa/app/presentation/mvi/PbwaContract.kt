package com.pbwa.app.presentation.mvi

import com.pbwa.app.data.repository.MockSyncInfo
import com.pbwa.app.domain.model.AdminMetrics
import com.pbwa.app.domain.model.AppTab
import com.pbwa.app.domain.model.AuthSession
import com.pbwa.app.domain.model.EventCategory
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.model.EventVisualKey
import com.pbwa.app.domain.model.FestivalDaySchedule
import com.pbwa.app.domain.model.FormFieldDef
import com.pbwa.app.domain.model.HomeBannerSlide
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.model.NoticeType
import com.pbwa.app.domain.model.NotificationPrefs
import com.pbwa.app.domain.model.PbwaSnapshot
import com.pbwa.app.domain.model.SocialLinks
import com.pbwa.app.domain.model.UserRole
import com.pbwa.app.localization.AppLanguage

/**
 * MVI Contract — Single Unidirectional Data Flow for the entire PBWA app:
 * View renders [PbwaState] -> dispatches [PbwaIntent] -> [PbwaStore] reduces state & emits [PbwaEffect].
 */
data class ReaderDoc(
    val title: String,
    val subtitle: String,
    val url: String,
    val isPdf: Boolean
)

data class MemberDraft(
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val wardOrBlock: String = "Hiranandani Gardens",
    val householdSize: Int = 4,
    val isNewJoining: Boolean = true,
    val sourceLabel: String = ""
)

data class PbwaState(
    val session: AuthSession = AuthSession(),
    val showAuthScreen: Boolean = false,
    val activeDocument: ReaderDoc? = null,
    val activeResponsesFormId: String? = null,
    val activeScheduleEventId: String? = null,
    val activeScheduleEditorEventId: String? = null,
    val draftScheduleEditorEvent: EventItem? = null,
    val draftEventSchedules: List<FestivalDaySchedule> = emptyList(),
    val showContactSheet: Boolean = false,
    val addMemberDraft: MemberDraft? = null,
    val activeTab: AppTab = AppTab.HOME,
    val isPreviewingAsMember: Boolean = false,
    val memberFilter: String = "All",
    val language: AppLanguage = AppLanguage.EN,
    val notificationPrefs: NotificationPrefs = NotificationPrefs(),
    val snapshot: PbwaSnapshot,
    val metrics: AdminMetrics = AdminMetrics(),
    val mockSync: MockSyncInfo = MockSyncInfo()
) {
    val isAdminMode: Boolean
        get() = session.role == UserRole.ADMIN && !isPreviewingAsMember

    val unreadNoticeCount: Int
        get() = snapshot.notices.count { !it.isRead }

    val linkedMember: MemberRecord?
        get() = session.linkedMemberId?.let { id -> snapshot.members.firstOrNull { it.id == id } }
}

sealed interface PbwaIntent {
    // Navigation & Auth
    data object OpenAuth : PbwaIntent
    data object CloseAuth : PbwaIntent
    data class Navigate(val tab: AppTab) : PbwaIntent
    data object TogglePreviewAsMember : PbwaIntent
    data class SignInAsMember(val displayName: String = "Anirban Chatterjee", val method: String = "Google") : PbwaIntent
    data class SignInAsAdmin(val email: String = "committee@pbwa.in", val method: String = "Admin Email") : PbwaIntent
    data object ContinueAsGuest : PbwaIntent
    data object SignOut : PbwaIntent

    // Member actions
    data class ToggleEventRsvp(val eventId: String) : PbwaIntent
    data class MarkNoticeRead(val noticeId: String) : PbwaIntent
    data class SubmitForm(val formId: String, val answers: Map<String, String>) : PbwaIntent
    data class UpdateNotificationPrefs(val prefs: NotificationPrefs) : PbwaIntent
    data class SetLanguage(val language: AppLanguage) : PbwaIntent

    // Admin actions
    data class PublishNotice(
        val title: String,
        val body: String,
        val type: NoticeType,
        val audience: String,
        val pinned: Boolean,
        val showCountdown: Boolean = false,
        val expiresAtIso: String? = null
    ) : PbwaIntent

    data class PublishEvent(
        val title: String,
        val bengaliSubtitle: String,
        val dateDisplay: String,
        val timeDisplay: String,
        val venue: String,
        val description: String,
        val isPast: Boolean,
        val category: EventCategory,
        val customTypeLabel: String? = null,
        val visualKey: EventVisualKey,
        val daySchedules: List<FestivalDaySchedule> = emptyList()
    ) : PbwaIntent

    data class CreateForm(
        val title: String,
        val description: String,
        val type: NoticeType,
        val deadline: String,
        val deadlineIso: String? = null,
        val showCountdown: Boolean = false,
        val audience: String,
        val feeInr: Int?,
        val fields: List<FormFieldDef>
    ) : PbwaIntent

    data class RecordPayment(
        val memberId: String,
        val amountInr: Int,
        val method: String,
        val referenceNo: String
    ) : PbwaIntent

    data class ToggleReminderRule(val ruleId: String) : PbwaIntent
    data class SelectMemberFilter(val filter: String, val openDirectory: Boolean = false) : PbwaIntent
    data object TriggerReminderBlast : PbwaIntent
    data class UpdateSocialLinks(val links: SocialLinks) : PbwaIntent
    data class UpdateHeroBanner(val title: String, val subtitle: String, val nextEvent: String) : PbwaIntent
    data class UpdateHomeBanners(val slides: List<HomeBannerSlide>) : PbwaIntent
    data class PublishSouvenir(
        val year: Int,
        val title: String,
        val subtitle: String,
        val pdfUrl: String,
        val flipbookUrl: String?,
        val coverUrl: String?,
        val isLatest: Boolean
    ) : PbwaIntent
    data class DeleteSouvenir(val souvenirId: String) : PbwaIntent

    // One-shot platform sharing actions
    data class ShareMemberStatus(val member: MemberRecord) : PbwaIntent
    data class ShareMemberWhatsApp(val member: MemberRecord) : PbwaIntent
    data class OpenDocument(val doc: ReaderDoc) : PbwaIntent
    data object CloseDocument : PbwaIntent
    data class OpenFormResponses(val formId: String) : PbwaIntent
    data object CloseFormResponses : PbwaIntent
    data class OpenEventSchedule(val eventId: String) : PbwaIntent
    data object CloseEventSchedule : PbwaIntent
    data class OpenScheduleEditor(val eventId: String) : PbwaIntent
    data object CloseScheduleEditor : PbwaIntent
    data class OpenDraftScheduleEditor(val draftEvent: EventItem) : PbwaIntent
    data object CloseDraftScheduleEditor : PbwaIntent
    data class SaveDraftEventSchedules(val schedules: List<FestivalDaySchedule>) : PbwaIntent
    data object ClearDraftEventSchedules : PbwaIntent
    data class UpdateEventSchedules(val eventId: String, val schedules: List<FestivalDaySchedule>) : PbwaIntent
    data object OpenContactSheet : PbwaIntent
    data object CloseContactSheet : PbwaIntent
    data class OpenAddMemberSheet(val draft: MemberDraft = MemberDraft()) : PbwaIntent
    data object CloseAddMemberSheet : PbwaIntent
    data class AddMember(
        val fullName: String,
        val phone: String,
        val email: String,
        val wardOrBlock: String,
        val householdSize: Int,
        val isNewJoining: Boolean,
        val markAsPaid: Boolean,
        val paymentMethod: String = "UPI",
        val paymentRef: String = ""
    ) : PbwaIntent
    data class SubmitContactInquiry(
        val name: String,
        val phone: String,
        val email: String,
        val topic: String,
        val message: String
    ) : PbwaIntent
    data object ShareSummaryReport : PbwaIntent
    data object SyncMockServer : PbwaIntent
    data object ResetMockServer : PbwaIntent
    data class ShowInfo(val message: String) : PbwaIntent
}

sealed interface PbwaEffect {
    data class ShowToast(val message: String) : PbwaEffect
    data class ShareText(val title: String, val text: String) : PbwaEffect
    data class OpenWhatsApp(val phoneDigits: String, val message: String) : PbwaEffect
}
