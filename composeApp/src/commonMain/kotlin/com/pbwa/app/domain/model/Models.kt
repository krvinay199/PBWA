package com.pbwa.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    GUEST,
    MEMBER,
    ADMIN
}

@Serializable
enum class MembershipStatus(val label: String) {
    ACTIVE("Active"),
    EXPIRING_SOON("Expiring Soon"),
    INACTIVE("Inactive")
}

@Serializable
enum class EventCategory(val label: String) {
    UPCOMING("Upcoming"),
    PAST("Past"),
    CULTURAL("Cultural"),
    SOCIAL("Social")
}

@Serializable
enum class EventVisualKey {
    PUJO,
    CULTURAL,
    SOCIAL,
    GALLERY_PUJO,
    GALLERY_UTSAV
}

@Serializable
enum class NoticeType(val label: String) {
    EVENT("Event"),
    MEMBERSHIP_FEE("Membership Fee"),
    EXPIRY_ALERT("Expiry Alert"),
    GENERAL("General")
}

@Serializable
enum class FormFieldType(val label: String) {
    TEXT("Short Answer"),
    PARAGRAPH("Paragraph"),
    PHONE("Phone Number"),
    RADIO("Multiple Choice"),
    DROPDOWN("Dropdown"),
    CHECKBOX("Checkboxes"),
    YES_NO("Yes / No"),
    DATE("Date");

    val hasOptions: Boolean
        get() = this == RADIO || this == DROPDOWN || this == CHECKBOX
}

@Serializable
data class SocialLinks(
    val instagram: String = "https://www.instagram.com/powaibengaliwelfareassociation",
    val facebook: String = "https://www.facebook.com/pbwaofficial",
    val youtube: String = "https://www.youtube.com/c/powaibengaliwelfareassociation",
    val twitter: String = "https://twitter.com/pbwadurgapujo",
    val linkedin: String = "https://www.linkedin.com/company/pbwamumbai/",
    val website: String = "https://pbwa.in/"
)

@Serializable
data class InitiativeItem(
    val id: String,
    val title: String,
    val bengaliTag: String,
    val summary: String,
    val visualKey: EventVisualKey
)

@Serializable
data class HomeBannerSlide(
    val id: String,
    val visualKey: EventVisualKey = EventVisualKey.PUJO,
    val imageUrl: String? = null,
    val label: String = ""
)

@Serializable
data class HomeConfig(
    val orgName: String = "Powai Bengali Welfare Association",
    val motto: String = "Culture Binds Us",
    val bengaliMotto: String = "সংস্কৃতি আমাদের বন্ধন",
    val heroTitle: String = "Celebrating Heritage,\nEmpowering Powai",
    val heroSubtitle: String = "Durgotsav · Cultural Harmony · Social Initiatives",
    val nextMajorEventName: String = "Powai Sarvajanin Durgotsav 2027",
    val nextMajorEventSubtitle: String = "Hiranandani Gardens, Powai",
    val daysToMajorEvent: Int = 294,
    val officeAddress: String = "1033 Heera Panna Mall, Hiranandani Gardens, MHADA Colony 19, Powai, Mumbai 400076",
    val phone: String = "+91-9820193920",
    val email: String = "powaibengali@gmail.com",
    val annualFeeInr: Int = 8000,
    val joiningFeeInr: Int = 4000,
    val bankAccountName: String = "Powai Bengali Welfare Association",
    val bankUpiNote: String = "Scan the official PBWA donation QR or contact the desk for 80G receipt.",
    val socialLinks: SocialLinks = SocialLinks(),
    val initiatives: List<InitiativeItem> = emptyList(),
    val bannerSlides: List<HomeBannerSlide> = listOf(
        HomeBannerSlide(id = "banner_pujo", visualKey = EventVisualKey.PUJO, label = "Durgotsav")
    )
)

@Serializable
data class PaymentRecord(
    val id: String,
    val memberId: String,
    val cycleYear: String,
    val amountInr: Int,
    val method: String,
    val referenceNo: String,
    val paidDate: String
)

@Serializable
data class MemberRecord(
    val id: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val membershipType: String,
    val status: MembershipStatus,
    val annualFeeInr: Int,
    val amountDueInr: Int,
    val joinedYear: Int,
    val lastPaidDate: String,
    val nextDueDate: String,
    val daysUntilDue: Int,
    val householdSize: Int = 4,
    val wardOrBlock: String = "Hiranandani Gardens",
    val payments: List<PaymentRecord> = emptyList()
)

@Serializable
data class ScheduleSlot(
    val time: String,
    val title: String,
    val bengaliTitle: String = "",
    val tag: String = ""
)

@Serializable
data class FestivalDaySchedule(
    val dayLabel: String,
    val bengaliDay: String,
    val dateDisplay: String,
    val slots: List<ScheduleSlot> = emptyList()
)

@Serializable
data class EventItem(
    val id: String,
    val title: String,
    val bengaliSubtitle: String,
    val category: EventCategory,
    val customTypeLabel: String? = null,
    val isPast: Boolean,
    val dateDisplay: String,
    val timeDisplay: String,
    val venue: String,
    val description: String,
    val visualKey: EventVisualKey,
    val rsvpCount: Int = 0,
    val isRsvpedByUser: Boolean = false,
    val highlights: List<String> = emptyList(),
    val daySchedules: List<FestivalDaySchedule> = emptyList()
)

@Serializable
data class NoticeItem(
    val id: String,
    val title: String,
    val body: String,
    val type: NoticeType,
    val postedDate: String,
    val audience: String,
    val pinned: Boolean = false,
    val isRead: Boolean = false,
    val showCountdown: Boolean = false,
    val expiresAtIso: String? = null
)

@Serializable
data class FormFieldDef(
    val id: String,
    val label: String,
    val type: FormFieldType,
    val required: Boolean = true,
    val options: List<String> = emptyList()
)

@Serializable
data class FormSubmission(
    val id: String,
    val formId: String,
    val memberName: String,
    val memberPhone: String,
    val submittedDate: String,
    val answers: Map<String, String>
)

@Serializable
data class DynamicForm(
    val id: String,
    val title: String,
    val bengaliSubtitle: String,
    val description: String,
    val type: NoticeType,
    val deadline: String,
    val deadlineIso: String? = null,
    val showCountdown: Boolean = false,
    val audience: String = "All Members & Admins",
    val feeAmountInr: Int? = null,
    val isOpen: Boolean = true,
    val fields: List<FormFieldDef> = emptyList(),
    val submissions: List<FormSubmission> = emptyList()
)

@Serializable
data class ReminderRule(
    val id: String,
    val title: String,
    val daysBeforeDue: Int,
    val enabled: Boolean,
    val pushEnabled: Boolean,
    val whatsAppTemplateEnabled: Boolean,
    val messageTemplate: String
)

@Serializable
data class ReminderLog(
    val id: String,
    val memberName: String,
    val channel: String,
    val ruleTitle: String,
    val sentAt: String,
    val status: String
)

@Serializable
data class NotificationPrefs(
    val eventUpdates: Boolean = true,
    val feeReminders: Boolean = true,
    val generalNotices: Boolean = true
)

@Serializable
data class AuthSession(
    val role: UserRole = UserRole.GUEST,
    val displayName: String = "Guest Visitor",
    val emailOrPhone: String = "",
    val linkedMemberId: String? = null,
    val authMethod: String = ""
)

@Serializable
data class AdminMetrics(
    val totalMembers: Int = 0,
    val activeCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val inactiveCount: Int = 0,
    val collectedInr: Int = 0,
    val pendingInr: Int = 0
)

enum class AppTab {
    HOME,
    EVENTS,
    SOUVENIR,
    NOTICES,
    MEMBERSHIP,
    ADMIN_DASHBOARD,
    ADMIN_MEMBERS,
    ADMIN_REMINDERS,
    ADMIN_CONTENT
}

@Serializable
data class SouvenirEdition(
    val id: String,
    val year: Int,
    val title: String,
    val subtitle: String = "",
    val flipbookUrl: String? = null,
    val pdfUrl: String,
    val coverUrl: String? = null,
    val isLatest: Boolean = false
)

@Serializable
data class NewsletterItem(
    val id: String,
    val title: String,
    val issueDate: String,
    val pdfUrl: String
)

@Serializable
data class ContactInquiry(
    val id: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val topic: String,
    val message: String,
    val submittedDate: String
)

@Serializable
data class PbwaSnapshot(
    val homeConfig: HomeConfig,
    val members: List<MemberRecord>,
    val events: List<EventItem>,
    val notices: List<NoticeItem>,
    val forms: List<DynamicForm>,
    val reminderRules: List<ReminderRule>,
    val reminderLogs: List<ReminderLog>,
    val souvenirs: List<SouvenirEdition> = emptyList(),
    val newsletters: List<NewsletterItem> = emptyList(),
    val inquiries: List<ContactInquiry> = emptyList()
)
