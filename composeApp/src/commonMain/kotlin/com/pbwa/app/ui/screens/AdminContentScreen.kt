package com.pbwa.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.DynamicForm
import com.pbwa.app.domain.model.EventCategory
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.model.EventVisualKey
import com.pbwa.app.domain.model.FestivalDaySchedule
import com.pbwa.app.domain.model.FormFieldDef
import com.pbwa.app.domain.model.FormFieldType
import com.pbwa.app.domain.model.HomeBannerSlide
import com.pbwa.app.domain.model.HomeConfig
import com.pbwa.app.domain.model.NoticeItem
import com.pbwa.app.domain.model.NoticeType
import com.pbwa.app.domain.model.SouvenirEdition
import com.pbwa.app.domain.usecase.FormValidation
import com.pbwa.app.domain.usecase.PbwaFormLimits
import com.pbwa.app.domain.usecase.formatInr
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaState
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.NoticeTypeChip
import com.pbwa.app.ui.components.PbwaBannerSlideImage
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaDatePickerField
import com.pbwa.app.ui.components.PbwaDateUtils
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton
import com.pbwa.app.ui.components.SectionHeader
import com.pbwa.app.ui.components.pbwaSwitchColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminContentScreen(
    state: PbwaState,
    onIntent: (PbwaIntent) -> Unit
) {
    val ap = pbwaStrings.adminPublish
    val snapshot = state.snapshot
    var section by remember { mutableStateOf(0) } // 0 = Notice, 1 = Event, 2 = Form, 3 = Souvenir, 4 = Home & Social
    var previewForm by remember { mutableStateOf<DynamicForm?>(null) }
    var draftPreviewForm by remember { mutableStateOf<DynamicForm?>(null) }
    var draftPreviewFormPublish by remember { mutableStateOf<(() -> Unit)?>(null) }
    var draftPreviewNotice by remember { mutableStateOf<NoticeItem?>(null) }
    var draftPreviewNoticePublish by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showPickEventForSchedule by remember { mutableStateOf(false) }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(PbwaColors.IvoryCanvas),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = statusBarTop + 14.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        item {
            Column {
                EyebrowLabel(ap.eyebrow)
                Text(ap.title, style = MaterialTheme.typography.displayMedium)
                Text(
                    ap.subtitle,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {
            val labels = listOf(ap.tabNotice, ap.tabEvent, ap.tabForm, "Souvenir", ap.tabHome)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(PbwaColors.WarmSurface)
                    .border(1.dp, PbwaColors.HairlineBorder, RoundedCornerShape(30.dp)),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(labels.size) { idx ->
                    val label = labels[idx]
                    val selected = section == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(26.dp))
                            .background(if (selected) PbwaColors.RoyalMaroon else PbwaColors.WarmSurface)
                            .clickable { section = idx }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 0.5.sp,
                                color = if (selected) PbwaColors.PureWhite else PbwaColors.MutedPlum
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        item {
            when (section) {
                0 -> NoticePublisherCard(
                    onIntent = onIntent,
                    onPreviewNotice = { notice, publishAction ->
                        draftPreviewNotice = notice
                        draftPreviewNoticePublish = publishAction
                    }
                )
                1 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EventPublisherCard(
                        draftSchedules = state.draftEventSchedules,
                        onIntent = onIntent
                    )
                    val scheduledEvents = remember(snapshot.events) {
                        snapshot.events.filter { it.daySchedules.isNotEmpty() }
                    }
                    val unscheduledEvents = remember(snapshot.events) {
                        snapshot.events.filter { it.daySchedules.isEmpty() }
                    }
                    SectionHeader(
                        eyebrow = "Per-Day Timings",
                        title = "Multi-Day Schedules (${scheduledEvents.size})"
                    )
                    if (scheduledEvents.isEmpty()) {
                        PbwaCard(cornerRadius = 18.dp, contentPadding = PaddingValues(14.dp)) {
                            Text(
                                text = "No multi-day schedules yet. Toggle \"Multi-day schedule\" while creating an event above, or attach days to an existing event below.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        scheduledEvents.forEach { ev ->
                            PbwaCard(cornerRadius = 18.dp, contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(
                                            text = ev.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${ev.daySchedules.size} days · ${ev.daySchedules.sumOf { it.slots.size }} time slots",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = PbwaColors.StatusActive,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                    PbwaOutlinedPillButton(
                                        text = "Edit Days",
                                        borderColor = PbwaColors.TempleGold,
                                        contentColor = PbwaColors.RoyalMaroon,
                                        onClick = { onIntent(PbwaIntent.OpenScheduleEditor(ev.id)) }
                                    )
                                }
                            }
                        }
                    }
                    if (unscheduledEvents.isNotEmpty()) {
                        PbwaOutlinedPillButton(
                            text = "Add Schedule to Existing Event",
                            icon = Icons.Outlined.Add,
                            borderColor = PbwaColors.TempleGold,
                            contentColor = PbwaColors.RoyalMaroon,
                            onClick = { showPickEventForSchedule = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                2 -> FormPublisherSection(
                    forms = snapshot.forms,
                    onIntent = onIntent,
                    onPreviewForm = { previewForm = it },
                    onViewResponses = { onIntent(PbwaIntent.OpenFormResponses(it.id)) },
                    onPreviewDraftForm = { form, publishAction ->
                        draftPreviewForm = form
                        draftPreviewFormPublish = publishAction
                    }
                )
                3 -> SouvenirPublisherCard(
                    editions = snapshot.souvenirs,
                    onIntent = onIntent,
                    onScrollToForm = {
                        coroutineScope.launch { listState.animateScrollToItem(0) }
                    }
                )
                else -> HomeSocialEditorCard(snapshot.homeConfig, onIntent)
            }
        }
        }

        // Solid ivory status-bar scrim prevents scrolled headings from bleeding behind the clock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(PbwaColors.IvoryCanvas)
                .align(Alignment.TopCenter)
        )
    }

    draftPreviewNotice?.let { notice ->
        NoticePreviewBottomSheet(
            notice = notice,
            onDismiss = {
                draftPreviewNotice = null
                draftPreviewNoticePublish = null
            },
            onPublish = {
                draftPreviewNoticePublish?.invoke()
                draftPreviewNotice = null
                draftPreviewNoticePublish = null
            }
        )
    }

    draftPreviewForm?.let { form ->
        DynamicFormBottomSheet(
            form = form,
            onDismiss = {
                draftPreviewForm = null
                draftPreviewFormPublish = null
            },
            onSubmit = {},
            isPreview = true,
            onPublishFromPreview = {
                draftPreviewFormPublish?.invoke()
                draftPreviewForm = null
                draftPreviewFormPublish = null
            }
        )
    }

    previewForm?.let { form ->
        DynamicFormBottomSheet(
            form = form,
            onDismiss = { previewForm = null },
            onSubmit = { answers ->
                onIntent(PbwaIntent.SubmitForm(form.id, answers))
                previewForm = null
            }
        )
    }

    if (showPickEventForSchedule) {
        val pickable = remember(snapshot.events) { snapshot.events.filter { it.daySchedules.isEmpty() } }
        ModalBottomSheet(
            onDismissRequest = { showPickEventForSchedule = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PbwaColors.IvoryCanvas,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EyebrowLabel("ATTACH DAY-WISE SCHEDULE", color = PbwaColors.TempleGold)
                Text("Select an Event", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(2.dp))
                pickable.forEach { ev ->
                    PbwaCard(
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(14.dp),
                        onClick = {
                            showPickEventForSchedule = false
                            onIntent(PbwaIntent.OpenScheduleEditor(ev.id))
                        }
                    ) {
                        Text(ev.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${ev.dateDisplay} · ${ev.venue}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticePublisherCard(
    onIntent: (PbwaIntent) -> Unit,
    onPreviewNotice: (NoticeItem, () -> Unit) -> Unit
) {
    val ap = pbwaStrings.adminPublish
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(NoticeType.MEMBERSHIP_FEE) }
    var audience by remember { mutableStateOf("All Members & Admins") }
    var pinned by remember { mutableStateOf(true) }
    var showCountdown by remember { mutableStateOf(false) }
    var expiresAtIso by remember { mutableStateOf("2027-01-31") }
    var submitAttempted by remember { mutableStateOf(false) }
    val cleanTitle = FormValidation.collapseSpaces(title)
    val cleanBody = FormValidation.collapseSpaces(body)
    val titleError = when {
        cleanTitle.isEmpty() && submitAttempted -> "Enter a notice title."
        cleanTitle.isNotEmpty() && cleanTitle.length < PbwaFormLimits.MIN_TITLE_LENGTH -> "Minimum ${PbwaFormLimits.MIN_TITLE_LENGTH} characters."
        else -> null
    }
    val bodyError = when {
        cleanBody.isEmpty() && submitAttempted -> "Enter the notice message."
        cleanBody.isNotEmpty() && cleanBody.length < PbwaFormLimits.MIN_NOTICE_BODY_LENGTH -> "Minimum ${PbwaFormLimits.MIN_NOTICE_BODY_LENGTH} characters."
        else -> null
    }
    val expiryError = if (showCountdown && !FormValidation.isTodayOrFuture(expiresAtIso)) {
        "Countdown target date must be today or in the future."
    } else null
    val canPublish = cleanTitle.length >= PbwaFormLimits.MIN_TITLE_LENGTH &&
        cleanBody.length >= PbwaFormLimits.MIN_NOTICE_BODY_LENGTH &&
        expiryError == null
    val publishAction: () -> Unit = {
        submitAttempted = true
        if (canPublish) {
            onIntent(
                PbwaIntent.PublishNotice(
                    title = cleanTitle,
                    body = cleanBody,
                    type = type,
                    audience = audience,
                    pinned = pinned,
                    showCountdown = showCountdown,
                    expiresAtIso = if (showCountdown) expiresAtIso else null
                )
            )
            title = ""
            body = ""
            showCountdown = false
            submitAttempted = false
        }
    }

    PbwaCard(cornerRadius = 22.dp) {
        EyebrowLabel(pbwaStrings.adminPublish.noticeEyebrow)
        Spacer(Modifier.height(8.dp))
        StyledField(title, { title = it }, "Notice Title", maxLength = PbwaFormLimits.NOTICE_TITLE_MAX, showCounter = true, errorText = titleError)
        Spacer(Modifier.height(6.dp))
        StyledField(body, { body = it }, "Message Body", singleLine = false, maxLength = PbwaFormLimits.NOTICE_BODY_MAX, showCounter = true, errorText = bodyError)
        Spacer(Modifier.height(10.dp))
        Text("Category", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(NoticeType.entries) { t ->
                ChipChoice(t.label, type == t) { type = t }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("Target Audience", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("All Members & Admins", "All Members", "Expiring Members", "Admins Only")) { a ->
                ChipChoice(a, audience == a) { audience = a }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pin to Home Page banner", style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.InkPlum))
            Switch(
                checked = pinned,
                onCheckedChange = { pinned = it },
                colors = pbwaSwitchColors()
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(ap.showCountdownToggle, style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.InkPlum))
            Switch(
                checked = showCountdown,
                onCheckedChange = { showCountdown = it },
                colors = pbwaSwitchColors()
            )
        }
        if (showCountdown) {
            Spacer(Modifier.height(6.dp))
            PbwaDatePickerField(
                label = ap.countdownExpiryLabel,
                isoValue = expiresAtIso,
                onIsoDateSelected = { expiresAtIso = it }
            )
            if (expiryError != null) {
                Text(
                    text = expiryError,
                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.StatusInactive),
                    modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        PbwaOutlinedPillButton(
            text = ap.previewNoticeCta,
            icon = Icons.Outlined.Visibility,
            borderColor = if (canPublish) PbwaColors.TempleGold else PbwaColors.HairlineBorder,
            contentColor = if (canPublish) PbwaColors.RoyalMaroon else PbwaColors.SubtlePlum,
            enabled = canPublish,
            onClick = {
                onPreviewNotice(
                    NoticeItem(
                        id = "draft_notice_preview",
                        title = title.trim(),
                        body = body.trim(),
                        type = type,
                        postedDate = ap.previewJustNow,
                        audience = audience,
                        pinned = pinned,
                        isRead = false,
                        showCountdown = showCountdown,
                        expiresAtIso = if (showCountdown) expiresAtIso else null
                    ),
                    publishAction
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        PbwaPillButton(
            text = "Publish Notice & Notify",
            enabled = canPublish,
            onClick = publishAction,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EventPublisherCard(
    draftSchedules: List<FestivalDaySchedule>,
    onIntent: (PbwaIntent) -> Unit
) {
    val ap = pbwaStrings.adminPublish
    var title by remember { mutableStateOf("") }
    var bengaliSub by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("MCGM Ground, Hiranandani Gardens") }
    var desc by remember { mutableStateOf("") }
    var isPast by remember { mutableStateOf(false) }
    var isMultiDay by remember { mutableStateOf(draftSchedules.isNotEmpty()) }
    var selectedCategory by remember { mutableStateOf(EventCategory.CULTURAL) }
    var isCustomType by remember { mutableStateOf(false) }
    var customTypeText by remember { mutableStateOf("") }
    var submitAttempted by remember { mutableStateOf(false) }

    val cleanTitle = FormValidation.collapseSpaces(title)
    val cleanVenue = FormValidation.collapseSpaces(venue)
    val cleanDesc = FormValidation.collapseSpaces(desc)
    val titleError = when {
        cleanTitle.isEmpty() && submitAttempted -> "Enter an event title."
        cleanTitle.isNotEmpty() && cleanTitle.length < PbwaFormLimits.MIN_TITLE_LENGTH -> "Minimum ${PbwaFormLimits.MIN_TITLE_LENGTH} characters."
        else -> null
    }
    val venueError = when {
        cleanVenue.isEmpty() && submitAttempted -> "Enter the venue."
        cleanVenue.isNotEmpty() && cleanVenue.length < PbwaFormLimits.MIN_EVENT_VENUE_LENGTH -> "Minimum ${PbwaFormLimits.MIN_EVENT_VENUE_LENGTH} characters."
        else -> null
    }
    val descError = if (cleanDesc.isNotEmpty() && cleanDesc.length < PbwaFormLimits.MIN_NOTICE_BODY_LENGTH) {
        "Enter at least ${PbwaFormLimits.MIN_NOTICE_BODY_LENGTH} characters (or leave blank)."
    } else null
    val customTypeError = when {
        isCustomType && customTypeText.isBlank() && submitAttempted -> "Enter a custom event type."
        isCustomType && customTypeText.isNotBlank() && !FormValidation.isValidCustomEventType(customTypeText) ->
            "Use letters, numbers, spaces, '-', '&' or '/' (min 2 chars)."
        else -> null
    }
    val dateError = when {
        dateIso.isBlank() && submitAttempted -> "Pick an event date."
        dateIso.isNotBlank() && !isPast && !FormValidation.isTodayOrFuture(dateIso) ->
            "Upcoming event date must be today or in the future."
        dateIso.isNotBlank() && isPast && !FormValidation.isTodayOrPast(dateIso) ->
            "Past event recap date cannot be in the future."
        else -> null
    }
    val canPublishEvent = cleanTitle.length >= PbwaFormLimits.MIN_TITLE_LENGTH &&
        cleanVenue.length >= PbwaFormLimits.MIN_EVENT_VENUE_LENGTH &&
        descError == null &&
        customTypeError == null &&
        (!isCustomType || FormValidation.isValidCustomEventType(customTypeText)) &&
        dateIso.isNotBlank() &&
        dateError == null

    PbwaCard(cornerRadius = 22.dp) {
        EyebrowLabel(ap.eventEyebrow)
        Spacer(Modifier.height(8.dp))
        StyledField(title, { title = it }, "Event Title (e.g., Poila Boishakh 2027)", maxLength = PbwaFormLimits.EVENT_TITLE_MAX, showCounter = true, errorText = titleError)
        Spacer(Modifier.height(6.dp))
        StyledField(bengaliSub, { bengaliSub = it }, "Bengali Subtitle (optional)", maxLength = PbwaFormLimits.EVENT_SUBTITLE_MAX, showCounter = true)
        Spacer(Modifier.height(6.dp))
        PbwaDatePickerField(
            label = "Event Date",
            isoValue = dateIso,
            onIsoDateSelected = { dateIso = it },
            placeholder = "Tap to pick event date"
        )
        if (dateError != null) {
            Text(
                text = dateError,
                style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.StatusInactive),
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        StyledField(venue, { venue = it }, "Venue", maxLength = PbwaFormLimits.EVENT_VENUE_MAX, showCounter = true, errorText = venueError)
        Spacer(Modifier.height(6.dp))
        StyledField(desc, { desc = it }, "Description", singleLine = false, maxLength = PbwaFormLimits.EVENT_DESC_MAX, showCounter = true, errorText = descError)
        Spacer(Modifier.height(6.dp))
        Text(ap.eventTypeLabel, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf(EventCategory.CULTURAL, EventCategory.SOCIAL)) { cat ->
                ChipChoice(cat.label, !isCustomType && selectedCategory == cat) {
                    isCustomType = false
                    selectedCategory = cat
                }
            }
            item {
                ChipChoice(ap.customEventTypeChip, isCustomType) {
                    isCustomType = true
                }
            }
        }
        if (isCustomType) {
            Spacer(Modifier.height(8.dp))
            StyledField(customTypeText, { customTypeText = it }, ap.customEventTypeLabel, maxLength = PbwaFormLimits.CUSTOM_EVENT_TYPE_MAX, showCounter = true, errorText = customTypeError)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipChoice("Upcoming Event", !isPast) { isPast = false }
            ChipChoice("Past Event Recap", isPast) { isPast = true }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Multi-day schedule",
                    style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.InkPlum, fontWeight = FontWeight.Medium)
                )
                Text(
                    if (isMultiDay && draftSchedules.isNotEmpty()) {
                        "${draftSchedules.size} days · ${draftSchedules.sumOf { it.slots.size }} time slots added"
                    } else {
                        "Add per-day timings (e.g., Shasthi → Dashami)"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isMultiDay && draftSchedules.isNotEmpty()) PbwaColors.StatusActive else PbwaColors.SubtlePlum
                    )
                )
            }
            Switch(
                checked = isMultiDay,
                onCheckedChange = {
                    isMultiDay = it
                    if (!it) onIntent(PbwaIntent.ClearDraftEventSchedules)
                },
                colors = pbwaSwitchColors()
            )
        }
        if (isMultiDay) {
            Spacer(Modifier.height(8.dp))
            PbwaOutlinedPillButton(
                text = if (draftSchedules.isNotEmpty()) {
                    "Edit Schedule (${draftSchedules.size} ${if (draftSchedules.size == 1) "Day" else "Days"})"
                } else {
                    "Configure Days & Time Slots"
                },
                icon = Icons.Outlined.Add,
                borderColor = PbwaColors.TempleGold,
                contentColor = PbwaColors.RoyalMaroon,
                onClick = {
                    val tempEvent = EventItem(
                        id = "draft_event_schedule",
                        title = cleanTitle.ifBlank { "New Multi-Day Event" },
                        bengaliSubtitle = FormValidation.collapseSpaces(bengaliSub),
                        category = if (isCustomType) {
                            if (isPast) EventCategory.PAST else EventCategory.UPCOMING
                        } else selectedCategory,
                        isPast = isPast,
                        dateDisplay = if (dateIso.isNotBlank()) PbwaDateUtils.formatIsoToDisplay(dateIso) else "TBA",
                        timeDisplay = "",
                        venue = cleanVenue,
                        description = cleanDesc,
                        visualKey = EventVisualKey.PUJO,
                        daySchedules = draftSchedules
                    )
                    onIntent(PbwaIntent.OpenDraftScheduleEditor(tempEvent))
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(14.dp))
        PbwaPillButton(
            text = "Publish Event",
            enabled = canPublishEvent,
            onClick = {
                submitAttempted = true
                if (!canPublishEvent) return@PbwaPillButton
                val resolvedCategory = if (isCustomType) {
                    if (isPast) EventCategory.PAST else EventCategory.UPCOMING
                } else {
                    selectedCategory
                }
                onIntent(
                    PbwaIntent.PublishEvent(
                        title = cleanTitle,
                        bengaliSubtitle = FormValidation.collapseSpaces(bengaliSub),
                        dateDisplay = PbwaDateUtils.formatIsoToDisplay(dateIso),
                        timeDisplay = if (isPast) "Completed" else "06:00 PM Onwards",
                        venue = cleanVenue,
                        description = cleanDesc.ifBlank { "Community celebration organized by PBWA." },
                        isPast = isPast,
                        category = resolvedCategory,
                        customTypeLabel = if (isCustomType) FormValidation.collapseSpaces(customTypeText) else null,
                        visualKey = if (isPast) EventVisualKey.GALLERY_UTSAV else EventVisualKey.CULTURAL,
                        daySchedules = if (isMultiDay) draftSchedules else emptyList()
                    )
                )
                title = ""
                bengaliSub = ""
                dateIso = ""
                desc = ""
                customTypeText = ""
                isCustomType = false
                isMultiDay = false
                submitAttempted = false
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Editable draft model used inside the Google Forms / Microsoft Forms style builder.
 */
private data class EditableQuestion(
    val uid: Int,
    val label: String,
    val type: FormFieldType,
    val required: Boolean,
    val options: List<String> = emptyList()
)

@Composable
private fun FormPublisherSection(
    forms: List<DynamicForm>,
    onIntent: (PbwaIntent) -> Unit,
    onPreviewForm: (DynamicForm) -> Unit,
    onViewResponses: (DynamicForm) -> Unit,
    onPreviewDraftForm: (DynamicForm, () -> Unit) -> Unit
) {
    val ap = pbwaStrings.adminPublish
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var deadlineIso by remember { mutableStateOf("2027-02-28") }
    var feeText by remember { mutableStateOf("") }
    var formType by remember { mutableStateOf(NoticeType.EVENT) }
    var audience by remember { mutableStateOf("All Members & Admins") }
    var showCountdown by remember { mutableStateOf(true) }
    var nextId by remember { mutableIntStateOf(4) }

    val questions = remember {
        mutableStateListOf(
            EditableQuestion(1, "Full Name", FormFieldType.TEXT, required = true),
            EditableQuestion(2, "Mobile Number", FormFieldType.PHONE, required = true),
            EditableQuestion(
                3,
                "Preferred Participation",
                FormFieldType.RADIO,
                required = true,
                options = listOf("Attending Only", "Volunteer", "Cultural Performer")
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Form Header Card (like Google Forms title block)
        PbwaCard(
            cornerRadius = 22.dp,
            borderColor = PbwaColors.SindoorCrimson.copy(alpha = 0.3f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(PbwaColors.SindoorCrimson)
            )
            Spacer(Modifier.height(10.dp))
            EyebrowLabel(pbwaStrings.adminPublish.formEyebrow)
            Spacer(Modifier.height(2.dp))
            Text(
                pbwaStrings.adminPublish.formCardTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
            )
            Text(
                pbwaStrings.adminPublish.formCardSubtitle,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(12.dp))

            StyledField(title, { title = it }, "Form Title (e.g., Durgotsav Volunteer Registration)", maxLength = PbwaFormLimits.FORM_TITLE_MAX)
            Spacer(Modifier.height(10.dp))
            StyledField(desc, { desc = it }, "Description / Instructions", singleLine = false, maxLength = PbwaFormLimits.FORM_DESC_MAX)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    PbwaDatePickerField(
                        label = "Deadline",
                        isoValue = deadlineIso,
                        onIsoDateSelected = { deadlineIso = it }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    StyledField(feeText, { feeText = it.filter(Char::isDigit).take(PbwaFormLimits.FEE_DIGITS_MAX) }, "Fee ₹ (opt.)", maxLength = PbwaFormLimits.FEE_DIGITS_MAX)
                }
            }
            Spacer(Modifier.height(10.dp))

            Text("Form Category", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(NoticeType.entries) { t ->
                    ChipChoice(t.label, formType == t) { formType = t }
                }
            }
            Spacer(Modifier.height(10.dp))

            Text("Publish To", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("All Members & Admins", "All Members", "Expiring Members", "Admins Only")) { a ->
                    ChipChoice(a, audience == a) { audience = a }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(ap.showCountdownToggle, style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.InkPlum))
                Switch(
                    checked = showCountdown,
                    onCheckedChange = { showCountdown = it },
                    colors = pbwaSwitchColors()
                )
            }
        }

        // 2. Dynamic Question Cards
        questions.forEachIndexed { index, q ->
            QuestionBuilderCard(
                index = index,
                total = questions.size,
                question = q,
                onChange = { updated -> questions[index] = updated },
                onMoveUp = {
                    if (index > 0) {
                        val tmp = questions[index - 1]
                        questions[index - 1] = questions[index]
                        questions[index] = tmp
                    }
                },
                onMoveDown = {
                    if (index < questions.lastIndex) {
                        val tmp = questions[index + 1]
                        questions[index + 1] = questions[index]
                        questions[index] = tmp
                    }
                },
                onDuplicate = {
                    val copyId = nextId++
                    questions.add(index + 1, q.copy(uid = copyId))
                },
                onDelete = {
                    if (questions.size > 1) {
                        questions.removeAt(index)
                    } else {
                        onIntent(PbwaIntent.ShowInfo("A form needs at least one question"))
                    }
                }
            )
        }

        // 3. + Add Question Action Button (Google / Microsoft Forms style)
        PbwaOutlinedPillButton(
            text = pbwaStrings.adminPublish.addQuestion,
            icon = Icons.Outlined.Add,
            borderColor = PbwaColors.TempleGold,
            contentColor = PbwaColors.RoyalMaroon,
            onClick = {
                val id = nextId++
                questions.add(
                    EditableQuestion(
                        uid = id,
                        label = "",
                        type = FormFieldType.TEXT,
                        required = false,
                        options = listOf("Option 1", "Option 2")
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        // 4. Preview & Publish Buttons
        val nonBlankLabels = questions.map { FormValidation.collapseSpaces(it.label).lowercase() }.filter { it.isNotEmpty() }
        val hasDuplicateQuestion = nonBlankLabels.size != nonBlankLabels.distinct().size
        val hasDuplicateOption = questions.any { q ->
            if (!q.type.hasOptions) false
            else {
                val opts = q.options.map { FormValidation.collapseSpaces(it).lowercase() }.filter { it.isNotEmpty() }
                opts.size != opts.distinct().size
            }
        }
        val deadlineError = if (deadlineIso.isNotBlank() && !FormValidation.isTodayOrFuture(deadlineIso)) {
            "Form deadline must be today or in the future."
        } else null
        val feeError = feeText.takeIf { it.isNotBlank() }?.let { raw ->
            val v = raw.toIntOrNull()
            if (v == null || v <= 0 || v > PbwaFormLimits.MAX_FEE_INR) {
                "Fee must be between ₹1 and ₹${formatInr(PbwaFormLimits.MAX_FEE_INR)}."
            } else null
        }
        val formBuilderError = when {
            deadlineError != null -> deadlineError
            feeError != null -> feeError
            hasDuplicateQuestion -> "Each question must have a unique prompt (duplicate question found)."
            hasDuplicateOption -> "Remove duplicate options inside multiple-choice / dropdown / checkbox questions."
            else -> null
        }
        val canPublishForm = FormValidation.collapseSpaces(title).length >= PbwaFormLimits.MIN_TITLE_LENGTH &&
            questions.any { it.label.isNotBlank() } &&
            formBuilderError == null
        val buildFieldDefs: () -> List<FormFieldDef> = {
            questions
                .filter { it.label.isNotBlank() }
                .mapIndexed { idx, item ->
                    FormFieldDef(
                        id = "q${idx + 1}",
                        label = FormValidation.collapseSpaces(item.label),
                        type = item.type,
                        required = item.required,
                        options = if (item.type.hasOptions) {
                            item.options.map { FormValidation.collapseSpaces(it) }.filter { it.isNotEmpty() }.distinct()
                        } else emptyList()
                    )
                }
        }
        if (formBuilderError != null) {
            Text(
                text = formBuilderError,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = PbwaColors.StatusInactive,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        val publishFormAction: () -> Unit = {
            onIntent(
                PbwaIntent.CreateForm(
                    title = title.trim(),
                    description = desc.trim(),
                    type = formType,
                    deadline = PbwaDateUtils.formatIsoToDisplay(deadlineIso),
                    deadlineIso = deadlineIso.takeIf { it.isNotBlank() },
                    showCountdown = showCountdown,
                    audience = audience,
                    feeInr = feeText.toIntOrNull(),
                    fields = buildFieldDefs()
                )
            )
            title = ""
            desc = ""
            feeText = ""
            questions.clear()
            questions.add(EditableQuestion(nextId++, "Full Name", FormFieldType.TEXT, required = true))
        }

        PbwaOutlinedPillButton(
            text = ap.previewFormCta,
            icon = Icons.Outlined.Visibility,
            borderColor = if (canPublishForm) PbwaColors.TempleGold else PbwaColors.HairlineBorder,
            contentColor = if (canPublishForm) PbwaColors.RoyalMaroon else PbwaColors.SubtlePlum,
            enabled = canPublishForm,
            onClick = {
                onPreviewDraftForm(
                    DynamicForm(
                        id = "draft_form_preview",
                        title = title.trim(),
                        bengaliSubtitle = "",
                        description = desc.trim(),
                        type = formType,
                        deadline = PbwaDateUtils.formatIsoToDisplay(deadlineIso),
                        deadlineIso = deadlineIso.takeIf { it.isNotBlank() },
                        showCountdown = showCountdown,
                        audience = audience,
                        feeAmountInr = feeText.toIntOrNull(),
                        isOpen = true,
                        fields = buildFieldDefs(),
                        submissions = emptyList()
                    ),
                    publishFormAction
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        PbwaPillButton(
            text = "${ap.publishFormPrefix} $audience",
            enabled = canPublishForm,
            onClick = publishFormAction,
            modifier = Modifier.fillMaxWidth()
        )

        // 5. Published Forms & Responses (Admins can fill, preview, and inspect submissions!)
        Spacer(Modifier.height(6.dp))
        SectionHeader(
            eyebrow = pbwaStrings.adminPublish.liveResponsesEyebrow,
            title = "${pbwaStrings.adminPublish.publishedFormsTitle} (${forms.size})"
        )
        forms.forEach { form ->
            PbwaCard(cornerRadius = 18.dp, contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NoticeTypeChip(form.type)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(PbwaColors.StatusActiveBg)
                            .clickable { onViewResponses(form) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${form.submissions.size} ${ap.responsesSuffix}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PbwaColors.StatusActive,
                                letterSpacing = 0.6.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(form.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "To: ${form.audience} · ${form.fields.size} questions · Closes ${form.deadline}" +
                        if (form.feeAmountInr != null) " · ₹${formatInr(form.feeAmountInr)}" else "",
                    style = MaterialTheme.typography.bodySmall
                )
                if (form.submissions.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Latest: ${form.submissions.first().memberName} (${form.submissions.first().submittedDate})",
                        style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.TempleGold, fontWeight = FontWeight.Medium)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PbwaPillButton(
                        text = "${ap.viewResponsesCta} (${form.submissions.size})",
                        icon = Icons.Outlined.Assessment,
                        onClick = { onViewResponses(form) },
                        modifier = Modifier.weight(1f)
                    )
                    PbwaOutlinedPillButton(
                        text = ap.fillFormShort,
                        icon = Icons.Outlined.Visibility,
                        onClick = { onPreviewForm(form) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestionBuilderCard(
    index: Int,
    total: Int,
    question: EditableQuestion,
    onChange: (EditableQuestion) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    PbwaCard(
        cornerRadius = 20.dp,
        borderColor = PbwaColors.TempleGold.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EyebrowLabel("Question ${index + 1}", color = PbwaColors.SindoorCrimson)
            Text(
                question.type.label,
                style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.TempleGold, fontWeight = FontWeight.SemiBold)
            )
        }
        Spacer(Modifier.height(8.dp))

        StyledField(
            value = question.label,
            onValueChange = { onChange(question.copy(label = it)) },
            label = "Question prompt",
            maxLength = PbwaFormLimits.QUESTION_LABEL_MAX
        )
        Spacer(Modifier.height(10.dp))

        // Question type selector (Google / Microsoft Forms types)
        Text("Answer Type", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = PbwaColors.InkPlum))
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(FormFieldType.entries) { fieldType ->
                ChipChoice(fieldType.label, question.type == fieldType) {
                    val seededOptions = if (fieldType.hasOptions && question.options.isEmpty()) {
                        listOf("Option 1", "Option 2")
                    } else {
                        question.options
                    }
                    onChange(question.copy(type = fieldType, options = seededOptions))
                }
            }
        }

        // Editable choices for Multiple Choice / Dropdown / Checkboxes
        if (question.type.hasOptions) {
            Spacer(Modifier.height(10.dp))
            Text("Options", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = PbwaColors.InkPlum))
            Spacer(Modifier.height(6.dp))
            question.options.forEachIndexed { optIdx, optVal ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .border(
                                1.5.dp,
                                PbwaColors.SindoorCrimson,
                                if (question.type == FormFieldType.CHECKBOX) RoundedCornerShape(4.dp) else RoundedCornerShape(50)
                            )
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = optVal,
                        onValueChange = { newText ->
                            val updated = question.options.toMutableList()
                            updated[optIdx] = newText.take(PbwaFormLimits.OPTION_MAX)
                            onChange(question.copy(options = updated))
                        },
                        singleLine = true,
                        placeholder = { Text("Option ${optIdx + 1}") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PbwaColors.SindoorCrimson,
                            unfocusedBorderColor = PbwaColors.HairlineBorder
                        )
                    )
                    IconButton(
                        onClick = {
                            if (question.options.size > 1) {
                                val updated = question.options.toMutableList().apply { removeAt(optIdx) }
                                onChange(question.copy(options = updated))
                            }
                        },
                        enabled = question.options.size > 1
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Remove Option",
                            tint = if (question.options.size > 1) PbwaColors.SubtlePlum else PbwaColors.HairlineBorder,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        onChange(question.copy(options = question.options + "Option ${question.options.size + 1}"))
                    }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = PbwaColors.SindoorCrimson, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    "Add option",
                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.SindoorCrimson, fontWeight = FontWeight.SemiBold)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = PbwaColors.HairlineBorder)
        Spacer(Modifier.height(4.dp))

        // Card footer actions: Required toggle, reorder, duplicate, delete
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Required", style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.InkPlum, fontWeight = FontWeight.Medium))
                Spacer(Modifier.width(6.dp))
                Switch(
                    checked = question.required,
                    onCheckedChange = { onChange(question.copy(required = it)) },
                    colors = pbwaSwitchColors()
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMoveUp, enabled = index > 0, modifier = Modifier.size(34.dp)) {
                    Icon(
                        Icons.Outlined.ArrowUpward,
                        contentDescription = "Move Up",
                        tint = if (index > 0) PbwaColors.MutedPlum else PbwaColors.HairlineBorder,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onMoveDown, enabled = index < total - 1, modifier = Modifier.size(34.dp)) {
                    Icon(
                        Icons.Outlined.ArrowDownward,
                        contentDescription = "Move Down",
                        tint = if (index < total - 1) PbwaColors.MutedPlum else PbwaColors.HairlineBorder,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDuplicate, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Duplicate", tint = PbwaColors.MutedPlum, modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = PbwaColors.StatusInactive, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeSocialEditorCard(config: HomeConfig, onIntent: (PbwaIntent) -> Unit) {
    val ap = pbwaStrings.adminPublish
    var heroTitle by remember { mutableStateOf(config.heroTitle) }
    var heroSub by remember { mutableStateOf(config.heroSubtitle) }
    var nextEvent by remember { mutableStateOf(config.nextMajorEventName) }
    val bannerSlides = remember(config.bannerSlides) {
        mutableStateListOf<HomeBannerSlide>().apply { addAll(config.bannerSlides) }
    }
    var newBannerUrl by remember { mutableStateOf("") }
    var newBannerLabel by remember { mutableStateOf("") }
    var ig by remember { mutableStateOf(config.socialLinks.instagram) }
    var fb by remember { mutableStateOf(config.socialLinks.facebook) }
    var yt by remember { mutableStateOf(config.socialLinks.youtube) }
    var x by remember { mutableStateOf(config.socialLinks.twitter) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PbwaCard(cornerRadius = 22.dp) {
            EyebrowLabel(ap.homeBannersEyebrow)
            Spacer(Modifier.height(2.dp))
            Text(ap.homeBannersHint, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(10.dp))

            // Active banner slides with live thumbnails, reorder & remove
            bannerSlides.forEachIndexed { idx, slide ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PbwaColors.WarmSurface)
                        .border(1.dp, PbwaColors.HairlineBorder, RoundedCornerShape(14.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PbwaBannerSlideImage(
                        slide = slide,
                        contentDescription = slide.label,
                        modifier = Modifier
                            .size(width = 76.dp, height = 48.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = slide.label.ifBlank { "Banner ${idx + 1}" },
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = slide.imageUrl?.takeIf { it.isNotBlank() } ?: "PBWA preset · ${slide.visualKey.name}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            if (idx > 0) {
                                val tmp = bannerSlides[idx - 1]
                                bannerSlides[idx - 1] = bannerSlides[idx]
                                bannerSlides[idx] = tmp
                            }
                        },
                        enabled = idx > 0,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ArrowUpward,
                            contentDescription = "Move Up",
                            tint = if (idx > 0) PbwaColors.MutedPlum else PbwaColors.HairlineBorder,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (bannerSlides.size > 1) {
                                bannerSlides.removeAt(idx)
                            } else {
                                onIntent(PbwaIntent.ShowInfo("Keep at least one Home banner image"))
                            }
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove",
                            tint = PbwaColors.StatusInactive,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Text("Quick Add PBWA Preset", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val presets = listOf(
                    EventVisualKey.PUJO to "Durgotsav",
                    EventVisualKey.CULTURAL to "Cultural Night",
                    EventVisualKey.SOCIAL to "Social Drive",
                    EventVisualKey.GALLERY_PUJO to "Pujo Gallery",
                    EventVisualKey.GALLERY_UTSAV to "Utsav Gallery"
                )
                items(presets) { (key, label) ->
                    ChipChoice("+ $label", false) {
                        bannerSlides.add(
                            HomeBannerSlide(
                                id = "preset_${key.name}_${bannerSlides.size + 1}_${(100..999).random()}",
                                visualKey = key,
                                label = label
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            val bannerUrlError = if (newBannerUrl.isNotBlank() && !FormValidation.isValidHttpsUrl(newBannerUrl)) {
                "Enter a valid HTTPS image URL (e.g., https://pbwa.in/banner.jpg)."
            } else null
            StyledField(newBannerUrl, { newBannerUrl = it }, ap.bannerUrlLabel, maxLength = PbwaFormLimits.BANNER_URL_MAX, errorText = bannerUrlError, keyboardType = KeyboardType.Uri)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    StyledField(newBannerLabel, { newBannerLabel = it }, ap.bannerCaptionLabel, maxLength = PbwaFormLimits.BANNER_CAPTION_MAX)
                }
                PbwaOutlinedPillButton(
                    text = ap.addBannerUrlCta,
                    icon = Icons.Outlined.Add,
                    modifier = Modifier.padding(top = 6.dp),
                    enabled = FormValidation.isValidHttpsUrl(newBannerUrl),
                    onClick = {
                        bannerSlides.add(
                            HomeBannerSlide(
                                id = "url_${bannerSlides.size + 1}_${(100..999).random()}",
                                visualKey = EventVisualKey.PUJO,
                                imageUrl = newBannerUrl.trim(),
                                label = FormValidation.collapseSpaces(newBannerLabel).ifBlank { "Custom Banner" }
                            )
                        )
                        newBannerUrl = ""
                        newBannerLabel = ""
                    }
                )
            }
            Spacer(Modifier.height(12.dp))
            PbwaPillButton(
                text = "${ap.saveBannersCta} (${bannerSlides.size})",
                enabled = bannerSlides.isNotEmpty(),
                onClick = { onIntent(PbwaIntent.UpdateHomeBanners(bannerSlides.toList())) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        PbwaCard(cornerRadius = 22.dp) {
            EyebrowLabel(ap.heroEyebrow)
            Spacer(Modifier.height(8.dp))
            StyledField(heroTitle, { heroTitle = it }, "Hero Headline", maxLength = PbwaFormLimits.HERO_TITLE_MAX, showCounter = true)
            Spacer(Modifier.height(6.dp))
            StyledField(heroSub, { heroSub = it }, "Hero Subtitle", maxLength = PbwaFormLimits.HERO_SUBTITLE_MAX, showCounter = true)
            Spacer(Modifier.height(6.dp))
            StyledField(nextEvent, { nextEvent = it }, "Countdown Featured Event", maxLength = PbwaFormLimits.EVENT_TITLE_MAX, showCounter = true)
            Spacer(Modifier.height(12.dp))
            PbwaPillButton(
                text = "Save Home Banner",
                enabled = heroTitle.isNotBlank() && heroSub.isNotBlank(),
                onClick = { onIntent(PbwaIntent.UpdateHeroBanner(FormValidation.collapseSpaces(heroTitle), FormValidation.collapseSpaces(heroSub), FormValidation.collapseSpaces(nextEvent))) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        PbwaCard(cornerRadius = 22.dp) {
            EyebrowLabel(pbwaStrings.adminPublish.socialEyebrow)
            Spacer(Modifier.height(8.dp))
            val igErr = if (ig.isNotBlank() && !FormValidation.isValidHttpsUrl(ig)) "Must be a valid https:// URL." else null
            val fbErr = if (fb.isNotBlank() && !FormValidation.isValidHttpsUrl(fb)) "Must be a valid https:// URL." else null
            val ytErr = if (yt.isNotBlank() && !FormValidation.isValidHttpsUrl(yt)) "Must be a valid https:// URL." else null
            val xErr = if (x.isNotBlank() && !FormValidation.isValidHttpsUrl(x)) "Must be a valid https:// URL." else null
            StyledField(ig, { ig = it }, "Instagram URL", maxLength = PbwaFormLimits.BANNER_URL_MAX, errorText = igErr, keyboardType = KeyboardType.Uri)
            Spacer(Modifier.height(6.dp))
            StyledField(fb, { fb = it }, "Facebook URL", maxLength = PbwaFormLimits.BANNER_URL_MAX, errorText = fbErr, keyboardType = KeyboardType.Uri)
            Spacer(Modifier.height(6.dp))
            StyledField(yt, { yt = it }, "YouTube URL", maxLength = PbwaFormLimits.BANNER_URL_MAX, errorText = ytErr, keyboardType = KeyboardType.Uri)
            Spacer(Modifier.height(6.dp))
            StyledField(x, { x = it }, "X / Twitter URL", maxLength = PbwaFormLimits.BANNER_URL_MAX, errorText = xErr, keyboardType = KeyboardType.Uri)
            Spacer(Modifier.height(12.dp))
            PbwaPillButton(
                text = "Update Social Links",
                containerColor = PbwaColors.RoyalMaroon,
                enabled = igErr == null && fbErr == null && ytErr == null && xErr == null,
                onClick = {
                    onIntent(
                        PbwaIntent.UpdateSocialLinks(
                            config.socialLinks.copy(
                                instagram = ig.trim(),
                                facebook = fb.trim(),
                                youtube = yt.trim(),
                                twitter = x.trim()
                            )
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StyledField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true,
    maxLength: Int = 200,
    showCounter: Boolean = false,
    errorText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.take(maxLength)) },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        isError = errorText != null,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        supportingText = if (showCounter || errorText != null) {
            {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = errorText ?: "",
                        color = PbwaColors.StatusInactive,
                        modifier = Modifier.weight(1f)
                    )
                    if (showCounter) {
                        Text(
                            text = "${value.length}/$maxLength",
                            color = if (value.length >= maxLength) PbwaColors.StatusExpiring else PbwaColors.SubtlePlum
                        )
                    }
                }
            }
        } else null,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PbwaColors.SindoorCrimson,
            unfocusedBorderColor = PbwaColors.HairlineBorder,
            focusedLabelColor = PbwaColors.SindoorCrimson,
            errorBorderColor = PbwaColors.StatusInactive,
            errorLabelColor = PbwaColors.StatusInactive
        )
    )
}

@Composable
private fun SouvenirPublisherCard(
    editions: List<SouvenirEdition>,
    onIntent: (PbwaIntent) -> Unit,
    onScrollToForm: () -> Unit = {}
) {
    val defaultYear = remember(editions) {
        ((editions.maxOfOrNull { it.year } ?: 2026) + 1).coerceAtMost(2099)
    }
    var yearText by remember { mutableStateOf(defaultYear.toString()) }
    var title by remember { mutableStateOf("Parichay $defaultYear") }
    var subtitle by remember { mutableStateOf("") }
    var pdfUrl by remember { mutableStateOf("https://pbwa.in/flipbooks/$defaultYear/flipbook.pdf") }
    var flipbookUrl by remember { mutableStateOf("https://pbwa.in/flipbooks/$defaultYear/") }
    var coverUrl by remember { mutableStateOf("") }
    var isLatest by remember { mutableStateOf(true) }
    var pendingDelete by remember { mutableStateOf<SouvenirEdition?>(null) }

    var yearErr by remember { mutableStateOf<String?>(null) }
    var titleErr by remember { mutableStateOf<String?>(null) }
    var pdfErr by remember { mutableStateOf<String?>(null) }
    var flipErr by remember { mutableStateOf<String?>(null) }
    var coverErr by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PbwaCard(cornerRadius = 22.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EyebrowLabel("Annual Publication", color = PbwaColors.TempleGold)
                Text("Publish Parichay Souvenir", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Paste the hosted pbwa.in PDF & Flipbook links once a year — no app update needed.",
                    style = MaterialTheme.typography.bodySmall
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.weight(0.75f)) {
                        StyledField(
                            label = "Year *",
                            value = yearText,
                            onValueChange = {
                                val next = it.filter(Char::isDigit).take(4)
                                yearText = next
                                yearErr = null
                            },
                            maxLength = 4,
                            errorText = yearErr,
                            showCounter = false,
                            keyboardType = KeyboardType.Number
                        )
                    }
                    Box(modifier = Modifier.weight(1.65f)) {
                        StyledField(
                            label = "Title *",
                            value = title,
                            onValueChange = {
                                title = it
                                titleErr = null
                            },
                            maxLength = 60,
                            errorText = titleErr
                        )
                    }
                }

                StyledField(
                    label = "Theme / Subtitle (e.g., Give Peace a Chance)",
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    maxLength = 120
                )

                StyledField(
                    label = "PDF URL * (https://pbwa.in/.../flipbook.pdf)",
                    value = pdfUrl,
                    onValueChange = {
                        pdfUrl = it
                        pdfErr = null
                    },
                    maxLength = PbwaFormLimits.BANNER_URL_MAX,
                    errorText = pdfErr,
                    showCounter = false,
                    keyboardType = KeyboardType.Uri
                )

                StyledField(
                    label = "Flipbook URL (optional, https://pbwa.in/flipbooks/...)",
                    value = flipbookUrl,
                    onValueChange = {
                        flipbookUrl = it
                        flipErr = null
                    },
                    maxLength = PbwaFormLimits.BANNER_URL_MAX,
                    errorText = flipErr,
                    showCounter = false,
                    keyboardType = KeyboardType.Uri
                )

                StyledField(
                    label = "Cover Image URL (optional, https://...)",
                    value = coverUrl,
                    onValueChange = {
                        coverUrl = it
                        coverErr = null
                    },
                    maxLength = PbwaFormLimits.BANNER_URL_MAX,
                    errorText = coverErr,
                    showCounter = false,
                    keyboardType = KeyboardType.Uri
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Feature as Latest Edition", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Shows as the hero card on the Souvenir tab",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = isLatest,
                        onCheckedChange = { isLatest = it },
                        colors = pbwaSwitchColors()
                    )
                }

                PbwaPillButton(
                    text = "Publish Souvenir Edition",
                    onClick = {
                        val yr = yearText.toIntOrNull()
                        val yErr = if (yr == null || yr !in 2015..2099) "Enter 2015–2099" else null
                        val tErr = if (title.trim().length < 3) "Title is too short" else null
                        val pErr = if (!FormValidation.isValidHttpsUrl(pdfUrl)) "Enter a valid https:// PDF URL" else null
                        val fErr = if (flipbookUrl.isNotBlank() && !FormValidation.isValidHttpsUrl(flipbookUrl)) {
                            "Enter a valid https:// URL"
                        } else null
                        val cErr = if (coverUrl.isNotBlank() && !FormValidation.isValidHttpsUrl(coverUrl)) {
                            "Enter a valid https:// image URL"
                        } else null

                        yearErr = yErr
                        titleErr = tErr
                        pdfErr = pErr
                        flipErr = fErr
                        coverErr = cErr

                        if (yErr == null && tErr == null && pErr == null && fErr == null && cErr == null && yr != null) {
                            onIntent(
                                PbwaIntent.PublishSouvenir(
                                    year = yr,
                                    title = title.trim(),
                                    subtitle = subtitle.trim(),
                                    pdfUrl = pdfUrl.trim(),
                                    flipbookUrl = flipbookUrl.trim().takeIf { it.isNotBlank() },
                                    coverUrl = coverUrl.trim().takeIf { it.isNotBlank() },
                                    isLatest = isLatest
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SectionHeader(
            eyebrow = "Published Archive",
            title = "Editions (${editions.size})"
        )
        editions.forEach { ed ->
            PbwaCard(cornerRadius = 18.dp, contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = if (ed.isLatest) "${ed.title} · LATEST" else ed.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (ed.isLatest) PbwaColors.SindoorCrimson else PbwaColors.InkPlum
                            )
                        )
                        Text(
                            text = ed.subtitle.ifBlank { "Annual Durgotsav Edition" },
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PbwaOutlinedPillButton(
                            text = "Edit",
                            onClick = {
                                yearText = ed.year.toString()
                                title = ed.title
                                subtitle = ed.subtitle
                                pdfUrl = ed.pdfUrl
                                flipbookUrl = ed.flipbookUrl.orEmpty()
                                coverUrl = ed.coverUrl.orEmpty()
                                isLatest = ed.isLatest
                                yearErr = null
                                titleErr = null
                                pdfErr = null
                                flipErr = null
                                coverErr = null
                                onScrollToForm()
                                onIntent(PbwaIntent.ShowInfo("Loaded ${ed.title} above for editing"))
                            }
                        )
                        IconButton(onClick = { pendingDelete = ed }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete ${ed.title}",
                                tint = PbwaColors.StatusInactive
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = PbwaColors.IvoryCanvas,
            title = {
                Text("Delete ${target.title}?", style = MaterialTheme.typography.headlineMedium)
            },
            text = {
                Text(
                    text = if (target.isLatest && editions.size > 1) {
                        "This removes ${target.title} from the Souvenir tab for all members. The next newest edition will automatically become Latest."
                    } else {
                        "This removes ${target.title} from the Souvenir tab for all members."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onIntent(PbwaIntent.DeleteSouvenir(target.id))
                    pendingDelete = null
                }) {
                    Text(
                        "Delete",
                        color = PbwaColors.StatusInactive,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(pbwaStrings.common.cancel, color = PbwaColors.MutedPlum)
                }
            }
        )
    }
}

@Composable
private fun ChipChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.WarmSurface)
            .border(1.dp, if (selected) PbwaColors.SindoorCrimson else PbwaColors.HairlineBorder, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            )
        )
    }
}
