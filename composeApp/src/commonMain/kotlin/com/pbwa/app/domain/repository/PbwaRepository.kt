package com.pbwa.app.domain.repository

import com.pbwa.app.domain.model.ContactInquiry
import com.pbwa.app.domain.model.DynamicForm
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.model.FestivalDaySchedule
import com.pbwa.app.domain.model.FormSubmission
import com.pbwa.app.domain.model.HomeBannerSlide
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.model.NoticeItem
import com.pbwa.app.domain.model.PbwaSnapshot
import com.pbwa.app.domain.model.ReminderLog
import com.pbwa.app.domain.model.SocialLinks
import com.pbwa.app.domain.model.SouvenirEdition
import kotlinx.coroutines.flow.StateFlow

/**
 * Pure domain repository contract (Clean Architecture boundary).
 * Swap [com.pbwa.app.data.repository.InMemoryPbwaRepository] with a live
 * FirebasePbwaRepository implementation once Firebase credentials are attached.
 */
interface PbwaRepository {
    val snapshot: StateFlow<PbwaSnapshot>

    fun toggleEventRsvp(eventId: String)
    fun publishEvent(event: EventItem)
    fun markNoticeRead(noticeId: String)
    fun publishNotice(notice: NoticeItem)
    fun createForm(form: DynamicForm)
    fun submitForm(formId: String, submission: FormSubmission)
    fun recordPayment(memberId: String, amountInr: Int, method: String, referenceNo: String)
    fun toggleReminderRule(ruleId: String)
    fun updateReminderTemplate(ruleId: String, template: String)
    fun addReminderLogs(logs: List<ReminderLog>)
    fun updateSocialLinks(links: SocialLinks)
    fun updateHeroBanner(title: String, subtitle: String, nextEvent: String)
    fun updateHomeBanners(slides: List<HomeBannerSlide>)
    fun updateEventSchedules(eventId: String, schedules: List<FestivalDaySchedule>)
    fun submitInquiry(inquiry: ContactInquiry)
    fun addMember(member: MemberRecord)
    fun publishSouvenir(edition: SouvenirEdition)
    fun deleteSouvenir(souvenirId: String)
}
