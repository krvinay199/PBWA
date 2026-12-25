package com.pbwa.app.data.repository

import com.pbwa.app.data.seed.SeedData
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
import com.pbwa.app.domain.repository.PbwaRepository
import com.pbwa.app.platform.defaultMockServerBaseUrl
import com.pbwa.app.platform.httpRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.concurrent.Volatile
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class MockConnectionMode {
    CONNECTING,
    LIVE,
    SYNCING,
    OFFLINE_FALLBACK
}

data class MockSyncInfo(
    val mode: MockConnectionMode = MockConnectionMode.CONNECTING,
    val baseUrl: String = defaultMockServerBaseUrl,
    val detail: String = "Connecting to mock server…",
    val lastSyncedAt: String = ""
)

@Serializable
private data class PaymentRequestBody(
    val amountInr: Int,
    val method: String,
    val referenceNo: String
)

@Serializable
private data class TemplateRequestBody(
    val messageTemplate: String
)

@Serializable
private data class HeroBannerRequestBody(
    val title: String,
    val subtitle: String,
    val nextEvent: String
)

/**
 * Debug implementation of [PbwaRepository] backed by the local Python mock server
 * (`mock-server/server.py`) with optimistic local updates and automatic offline fallback.
 *
 * Swap back to [InMemoryPbwaRepository] or a real Firebase/Supabase repository for production.
 */
class RemoteMockPbwaRepository(
    private val baseUrl: String = defaultMockServerBaseUrl,
    private val local: InMemoryPbwaRepository = InMemoryPbwaRepository()
) : PbwaRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val writeMutex = Mutex()

    private val _syncInfo = MutableStateFlow(MockSyncInfo(baseUrl = baseUrl))
    val syncInfo: StateFlow<MockSyncInfo> = _syncInfo.asStateFlow()

    override val snapshot: StateFlow<PbwaSnapshot> = local.snapshot

    @Volatile
    private var pendingWrites: Int = 0

    init {
        refreshFromServer()
    }

    fun refreshFromServer() {
        scope.launch {
            _syncInfo.value = _syncInfo.value.copy(
                mode = MockConnectionMode.SYNCING,
                detail = "Syncing with $baseUrl…"
            )
            writeMutex.withLock {
                val res = httpRequest("GET", "$baseUrl/api/snapshot")
                when {
                    res.statusCode == 200 && res.body.isNotBlank() -> {
                        applySnapshotJson(res.body, "Synced live from mock server")
                    }
                    res.statusCode == 204 -> {
                        seedServer(SeedData.initialSnapshot())
                    }
                    else -> {
                        _syncInfo.value = _syncInfo.value.copy(
                            mode = MockConnectionMode.OFFLINE_FALLBACK,
                            detail = res.error ?: "Server unavailable (HTTP ${res.statusCode}) — using local data"
                        )
                    }
                }
            }
        }
    }

    fun resetServer(onComplete: ((Boolean) -> Unit)? = null) {
        scope.launch {
            _syncInfo.value = _syncInfo.value.copy(
                mode = MockConnectionMode.SYNCING,
                detail = "Resetting mock database…"
            )
            val ok = writeMutex.withLock {
                val res = httpRequest("POST", "$baseUrl/api/reset", "{}")
                when {
                    res.statusCode == 200 && res.body.isNotBlank() -> {
                        applySnapshotJson(res.body, "Mock DB reset to seed")
                        true
                    }
                    res.statusCode == 204 -> {
                        seedServer(SeedData.initialSnapshot())
                    }
                    else -> {
                        local.replaceSnapshot(SeedData.initialSnapshot())
                        _syncInfo.value = _syncInfo.value.copy(
                            mode = MockConnectionMode.OFFLINE_FALLBACK,
                            detail = "Reset locally (mock server offline)"
                        )
                        false
                    }
                }
            }
            onComplete?.invoke(ok)
        }
    }

    override fun toggleEventRsvp(eventId: String) {
        local.toggleEventRsvp(eventId)
        enqueueWrite("POST", "/api/events/$eventId/rsvp", "{}")
    }

    override fun publishEvent(event: EventItem) {
        local.publishEvent(event)
        enqueueWrite("POST", "/api/events", json.encodeToString(event))
    }

    override fun markNoticeRead(noticeId: String) {
        local.markNoticeRead(noticeId)
        enqueueWrite("POST", "/api/notices/$noticeId/read", "{}")
    }

    override fun publishNotice(notice: NoticeItem) {
        local.publishNotice(notice)
        enqueueWrite("POST", "/api/notices", json.encodeToString(notice))
    }

    override fun createForm(form: DynamicForm) {
        local.createForm(form)
        enqueueWrite("POST", "/api/forms", json.encodeToString(form))
    }

    override fun submitForm(formId: String, submission: FormSubmission) {
        local.submitForm(formId, submission)
        enqueueWrite("POST", "/api/forms/$formId/submissions", json.encodeToString(submission))
    }

    override fun recordPayment(memberId: String, amountInr: Int, method: String, referenceNo: String) {
        local.recordPayment(memberId, amountInr, method, referenceNo)
        val payload = PaymentRequestBody(amountInr = amountInr, method = method, referenceNo = referenceNo)
        enqueueWrite("POST", "/api/members/$memberId/payments", json.encodeToString(payload))
    }

    override fun toggleReminderRule(ruleId: String) {
        local.toggleReminderRule(ruleId)
        enqueueWrite("POST", "/api/reminders/$ruleId/toggle", "{}")
    }

    override fun updateReminderTemplate(ruleId: String, template: String) {
        local.updateReminderTemplate(ruleId, template)
        val payload = TemplateRequestBody(messageTemplate = template)
        enqueueWrite("PUT", "/api/reminders/$ruleId/template", json.encodeToString(payload))
    }

    override fun addReminderLogs(logs: List<ReminderLog>) {
        local.addReminderLogs(logs)
        enqueueWrite("POST", "/api/reminders/logs", json.encodeToString(logs))
    }

    override fun updateSocialLinks(links: SocialLinks) {
        local.updateSocialLinks(links)
        enqueueWrite("PUT", "/api/home/social", json.encodeToString(links))
    }

    override fun updateHeroBanner(title: String, subtitle: String, nextEvent: String) {
        local.updateHeroBanner(title, subtitle, nextEvent)
        val payload = HeroBannerRequestBody(title = title, subtitle = subtitle, nextEvent = nextEvent)
        enqueueWrite("PUT", "/api/home/banner", json.encodeToString(payload))
    }

    override fun updateHomeBanners(slides: List<HomeBannerSlide>) {
        local.updateHomeBanners(slides)
        enqueueWrite("PUT", "/api/home/banners", json.encodeToString(slides))
    }

    override fun updateEventSchedules(eventId: String, schedules: List<FestivalDaySchedule>) {
        local.updateEventSchedules(eventId, schedules)
        enqueueWrite("PUT", "/api/events/$eventId/schedules", json.encodeToString(schedules))
    }

    override fun submitInquiry(inquiry: ContactInquiry) {
        local.submitInquiry(inquiry)
        enqueueWrite("POST", "/api/inquiries", json.encodeToString(inquiry))
    }

    override fun addMember(member: MemberRecord) {
        local.addMember(member)
        enqueueWrite("POST", "/api/members", json.encodeToString(member))
    }

    override fun publishSouvenir(edition: SouvenirEdition) {
        local.publishSouvenir(edition)
        enqueueWrite("POST", "/api/souvenirs", json.encodeToString(edition))
    }

    override fun deleteSouvenir(souvenirId: String) {
        local.deleteSouvenir(souvenirId)
        enqueueWrite("DELETE", "/api/souvenirs/$souvenirId", "{}")
    }

    private fun enqueueWrite(method: String, path: String, body: String) {
        pendingWrites++
        scope.launch {
            try {
                writeMutex.withLock {
                    _syncInfo.value = _syncInfo.value.copy(
                        mode = MockConnectionMode.SYNCING,
                        detail = "$method $path…"
                    )
                    var res = httpRequest(method, "$baseUrl$path", body)
                    if (res.statusCode == 409) {
                        // Server was restarted/cleared before seeding — seed with our current state and retry once.
                        if (seedServer(local.snapshot.value)) {
                            res = httpRequest(method, "$baseUrl$path", body)
                        }
                    }
                    if (res.isSuccess && res.body.isNotBlank()) {
                        // Only replace local snapshot if no newer optimistic write is queued.
                        if (pendingWrites == 1) {
                            applySnapshotJson(res.body, "Synced $method $path")
                        } else {
                            markLive("Synced $method $path")
                        }
                    } else if (!res.isSuccess) {
                        _syncInfo.value = _syncInfo.value.copy(
                            mode = MockConnectionMode.OFFLINE_FALLBACK,
                            detail = res.error ?: "HTTP ${res.statusCode} on $path — saved locally"
                        )
                    }
                }
            } finally {
                pendingWrites = (pendingWrites - 1).coerceAtLeast(0)
            }
        }
    }

    private suspend fun seedServer(seed: PbwaSnapshot): Boolean {
        val body = json.encodeToString(seed)
        val seedRes = httpRequest("POST", "$baseUrl/api/seed", body)
        return if (seedRes.isSuccess) {
            local.replaceSnapshot(seed)
            markLive("Seeded mock server with PBWA data")
            true
        } else {
            _syncInfo.value = _syncInfo.value.copy(
                mode = MockConnectionMode.OFFLINE_FALLBACK,
                detail = seedRes.error ?: "Could not seed server (HTTP ${seedRes.statusCode})"
            )
            false
        }
    }

    private fun applySnapshotJson(raw: String, detail: String) {
        runCatching {
            val remote = json.decodeFromString<PbwaSnapshot>(raw)
            local.replaceSnapshot(remote)
            markLive(detail)
        }.onFailure { err ->
            _syncInfo.value = _syncInfo.value.copy(
                mode = MockConnectionMode.OFFLINE_FALLBACK,
                detail = "Parse error: ${err.message ?: "invalid JSON"}"
            )
        }
    }

    private fun markLive(detail: String) {
        _syncInfo.value = _syncInfo.value.copy(
            mode = MockConnectionMode.LIVE,
            detail = detail,
            lastSyncedAt = currentClockTime()
        )
    }

    private fun currentClockTime(): String {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val hh = now.hour.toString().padStart(2, '0')
        val mm = now.minute.toString().padStart(2, '0')
        val ss = now.second.toString().padStart(2, '0')
        return "$hh:$mm:$ss"
    }
}
