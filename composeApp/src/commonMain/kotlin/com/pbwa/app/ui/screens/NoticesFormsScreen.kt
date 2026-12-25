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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.DynamicForm
import com.pbwa.app.domain.model.FormFieldType
import com.pbwa.app.domain.model.NoticeItem
import com.pbwa.app.domain.model.UserRole
import com.pbwa.app.domain.usecase.FormValidation
import com.pbwa.app.domain.usecase.formatInr
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaState
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.BengaliText
import com.pbwa.app.ui.components.CountdownTimerBadge
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.NoticeTypeChip
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaDatePickerField
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton

@Composable
fun NoticesFormsScreen(
    state: PbwaState,
    onIntent: (PbwaIntent) -> Unit
) {
    val n = pbwaStrings.notices
    val snapshot = state.snapshot
    val visibleForms = remember(snapshot.forms, state.session.role) {
        if (state.session.role == UserRole.ADMIN) snapshot.forms
        else snapshot.forms.filter { it.audience != "Admins Only" }
    }
    var activeSegment by remember { mutableStateOf(0) } // 0 = Notices, 1 = Forms
    var activeForm by remember { mutableStateOf<DynamicForm?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                EyebrowLabel(n.eyebrow)
                Text(
                    text = n.title,
                    style = MaterialTheme.typography.displayMedium
                )
                BengaliText(n.bengaliSubtitle, fontSize = 13.5.sp)
            }
        }

        item {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(PbwaColors.WarmSurface)
                    .border(1.dp, PbwaColors.HairlineBorder, RoundedCornerShape(30.dp))
                    .padding(4.dp)
            ) {
                listOf("${n.noticesTab} (${snapshot.notices.size})", "${n.formsTab} (${visibleForms.size})").forEachIndexed { idx, label ->
                    val selected = activeSegment == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.WarmSurface)
                            .clickable { activeSegment = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 0.6.sp,
                                color = if (selected) PbwaColors.PureWhite else PbwaColors.MutedPlum
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        if (activeSegment == 0) {
            items(snapshot.notices, key = { it.id }) { notice ->
                NoticeCard(
                    notice = notice,
                    onRead = { onIntent(PbwaIntent.MarkNoticeRead(notice.id)) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        } else {
            items(visibleForms, key = { it.id }) { form ->
                FormSummaryCard(
                    form = form,
                    onOpen = { activeForm = form },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }
    }

    activeForm?.let { form ->
        DynamicFormBottomSheet(
            form = form,
            onDismiss = { activeForm = null },
            onSubmit = { answers ->
                onIntent(PbwaIntent.SubmitForm(form.id, answers))
                activeForm = null
            }
        )
    }
}

@Composable
fun NoticeCard(
    notice: NoticeItem,
    onRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    PbwaCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = if (!notice.isRead) PbwaColors.BlushRose else PbwaColors.HairlineBorder,
        onClick = onRead
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NoticeTypeChip(notice.type)
                if (!notice.isRead) {
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(7.dp).clip(CircleShape).background(PbwaColors.SindoorCrimson))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (notice.pinned) {
                    Icon(Icons.Outlined.PushPin, contentDescription = null, tint = PbwaColors.TempleGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(notice.postedDate, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(notice.title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp))
        Spacer(Modifier.height(5.dp))
        Text(notice.body, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${pbwaStrings.notices.audiencePrefix} ${notice.audience}",
                style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.TempleGold, fontWeight = FontWeight.Medium)
            )
            val expiryIso = notice.expiresAtIso
            if (notice.showCountdown && !expiryIso.isNullOrBlank()) {
                CountdownTimerBadge(isoDate = expiryIso)
            }
        }
    }
}

@Composable
fun FormSummaryCard(
    form: DynamicForm,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    showOpenButton: Boolean = true
) {
    PbwaCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = PbwaColors.TempleGold.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NoticeTypeChip(form.type)
            Text("${pbwaStrings.notices.closesPrefix} ${form.deadline}", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(8.dp))
        if (form.bengaliSubtitle.isNotBlank()) {
            BengaliText(form.bengaliSubtitle, fontSize = 12.sp, color = PbwaColors.TempleGold)
        }
        Text(form.title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp))
        if (form.description.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(form.description, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${pbwaStrings.notices.publishedToPrefix} ${form.audience}",
                style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.SindoorCrimson, fontWeight = FontWeight.Medium)
            )
            val dIso = form.deadlineIso
            if (form.showCountdown && !dIso.isNullOrBlank()) {
                CountdownTimerBadge(isoDate = dIso)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (form.feeAmountInr != null) "Fee: ₹${formatInr(form.feeAmountInr)} · ${form.fields.size} Qs"
                else "${form.fields.size} questions · ${form.submissions.size} submitted",
                style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.InkPlum, fontWeight = FontWeight.Medium)
            )
            if (showOpenButton) {
                PbwaPillButton(
                    text = pbwaStrings.notices.openForm,
                    icon = Icons.Outlined.Description,
                    onClick = onOpen
                )
            }
        }
    }
}

@Composable
private fun DraftPreviewBanner(
    hint: String,
    modifier: Modifier = Modifier
) {
    val ap = pbwaStrings.adminPublish
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PbwaColors.RoyalMaroon)
            .border(1.dp, PbwaColors.TempleGold.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(PbwaColors.TempleGold.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Visibility,
                contentDescription = null,
                tint = PbwaColors.SoftGold,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ap.previewBadge,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = PbwaColors.SoftGold,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = PbwaColors.PureWhite.copy(alpha = 0.88f)
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticePreviewBottomSheet(
    notice: NoticeItem,
    onDismiss: () -> Unit,
    onPublish: () -> Unit
) {
    val ap = pbwaStrings.adminPublish
    val h = pbwaStrings.home
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PbwaColors.IvoryCanvas,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            DraftPreviewBanner(hint = ap.previewHintNotice)

            if (notice.pinned) {
                Spacer(Modifier.height(16.dp))
                EyebrowLabel(ap.previewHomeBannerLabel, color = PbwaColors.TempleGold)
                Spacer(Modifier.height(8.dp))
                PbwaCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = PbwaColors.BlushTint,
                    borderColor = PbwaColors.BlushRose.copy(alpha = 0.6f),
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PbwaColors.SindoorCrimson),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Campaign,
                                contentDescription = null,
                                tint = PbwaColors.PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            NoticeTypeChip(notice.type)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = notice.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = h.noticeHint,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            EyebrowLabel(ap.previewNoticeCardLabel, color = PbwaColors.TempleGold)
            Spacer(Modifier.height(8.dp))
            NoticeCard(
                notice = notice,
                onRead = {}
            )

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PbwaOutlinedPillButton(
                    text = ap.backToEdit,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                PbwaPillButton(
                    text = ap.publishNow,
                    icon = Icons.AutoMirrored.Outlined.Send,
                    onClick = onPublish,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicFormBottomSheet(
    form: DynamicForm,
    onDismiss: () -> Unit,
    onSubmit: (Map<String, String>) -> Unit,
    isPreview: Boolean = false,
    onPublishFromPreview: (() -> Unit)? = null
) {
    val ap = pbwaStrings.adminPublish
    val noticeStrings = pbwaStrings.notices
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val answers = remember(form.id) { mutableStateMapOf<String, String>() }
    val multiSelections = remember(form.id) { mutableStateMapOf<String, Set<String>>() }
    val fieldErrors = remember(form.id) { mutableStateMapOf<String, String>() }
    var validationError by remember(form.id) { mutableStateOf<String?>(null) }
    var validationPassed by remember(form.id) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PbwaColors.IvoryCanvas,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            if (isPreview) {
                DraftPreviewBanner(hint = ap.previewHintForm)
                Spacer(Modifier.height(14.dp))
                EyebrowLabel(ap.previewFormCardLabel, color = PbwaColors.TempleGold)
                Spacer(Modifier.height(8.dp))
                FormSummaryCard(
                    form = form,
                    onOpen = {},
                    showOpenButton = false
                )
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = PbwaColors.HairlineBorder)
                Spacer(Modifier.height(14.dp))
                EyebrowLabel(ap.previewFullFormLabel, color = PbwaColors.SindoorCrimson)
                Spacer(Modifier.height(8.dp))
            }

            EyebrowLabel("${pbwaStrings.notices.committeeFormEyebrow} ${form.audience}")
            Text(form.title, style = MaterialTheme.typography.headlineMedium)
            if (form.description.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(form.description, style = MaterialTheme.typography.bodySmall)
            }
            if (form.feeAmountInr != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "${pbwaStrings.notices.applicableFeePrefix}${formatInr(form.feeAmountInr)}",
                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.SindoorCrimson, fontWeight = FontWeight.SemiBold)
                )
            }
            val formDeadlineIso = form.deadlineIso
            if (form.showCountdown && !formDeadlineIso.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                CountdownTimerBadge(isoDate = formDeadlineIso)
            }
            Spacer(Modifier.height(14.dp))

            form.fields.forEachIndexed { index, field ->
                val requiredStar = if (field.required) " *" else ""
                val fieldKey = field.id
                val errText = fieldErrors[fieldKey]
                val hasError = errText != null
                when (field.type) {
                    FormFieldType.TEXT, FormFieldType.PHONE -> {
                        val maxLen = FormValidation.maxLengthFor(field)
                        val currentVal = answers[fieldKey] ?: ""
                        val keyboardType = when {
                            field.type == FormFieldType.PHONE -> KeyboardType.Phone
                            FormValidation.numericRangeFor(field) != null -> KeyboardType.Number
                            FormValidation.isEmailField(field) -> KeyboardType.Email
                            else -> KeyboardType.Text
                        }
                        val hint = "${field.label}$requiredStar"
                        OutlinedTextField(
                            value = currentVal,
                            onValueChange = { raw ->
                                answers[fieldKey] = FormValidation.sanitizeInput(field, raw)
                                fieldErrors.remove(fieldKey)
                                validationError = null
                                validationPassed = false
                            },
                            label = { Text(hint) },
                            singleLine = true,
                            isError = hasError,
                            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                            supportingText = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = errText ?: "",
                                        color = PbwaColors.StatusInactive,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${currentVal.length}/$maxLen",
                                        color = if (currentVal.length >= maxLen) PbwaColors.StatusExpiring else PbwaColors.SubtlePlum
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PbwaColors.SindoorCrimson,
                                unfocusedBorderColor = PbwaColors.HairlineBorder,
                                focusedLabelColor = PbwaColors.SindoorCrimson,
                                errorBorderColor = PbwaColors.StatusInactive,
                                errorLabelColor = PbwaColors.StatusInactive
                            )
                        )
                    }

                    FormFieldType.DATE -> {
                        Column(modifier = Modifier.padding(bottom = 12.dp)) {
                            PbwaDatePickerField(
                                label = "${field.label}$requiredStar",
                                isoValue = answers[fieldKey] ?: "",
                                onIsoDateSelected = { iso ->
                                    // Stored as strict ISO-8601 (YYYY-MM-DD) for safe Supabase/Postgres persistence
                                    answers[fieldKey] = iso
                                    fieldErrors.remove(fieldKey)
                                    validationError = null
                                    validationPassed = false
                                },
                                placeholder = noticeStrings.tapToPickDate
                            )
                            if (errText != null) {
                                Text(
                                    text = errText,
                                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.StatusInactive),
                                    modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                                )
                            }
                        }
                    }

                    FormFieldType.PARAGRAPH -> {
                        val maxLen = FormValidation.maxLengthFor(field)
                        val currentVal = answers[fieldKey] ?: ""
                        OutlinedTextField(
                            value = currentVal,
                            onValueChange = { raw ->
                                answers[fieldKey] = FormValidation.sanitizeInput(field, raw)
                                fieldErrors.remove(fieldKey)
                                validationError = null
                                validationPassed = false
                            },
                            label = { Text("${field.label}$requiredStar") },
                            minLines = 3,
                            isError = hasError,
                            supportingText = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = errText ?: "",
                                        color = PbwaColors.StatusInactive,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${currentVal.length}/$maxLen",
                                        color = if (currentVal.length >= maxLen) PbwaColors.StatusExpiring else PbwaColors.SubtlePlum
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PbwaColors.SindoorCrimson,
                                unfocusedBorderColor = PbwaColors.HairlineBorder,
                                focusedLabelColor = PbwaColors.SindoorCrimson,
                                errorBorderColor = PbwaColors.StatusInactive,
                                errorLabelColor = PbwaColors.StatusInactive
                            )
                        )
                    }

                    FormFieldType.RADIO -> {
                        Text(
                            "${index + 1}. ${field.label}$requiredStar",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (hasError) PbwaColors.StatusInactive else PbwaColors.InkPlum
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Column(modifier = Modifier.padding(bottom = 10.dp)) {
                            field.options.forEach { opt ->
                                val selected = answers[fieldKey] == opt
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            answers[fieldKey] = opt
                                            fieldErrors.remove(fieldKey)
                                            validationError = null
                                            validationPassed = false
                                        }
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = {
                                            answers[fieldKey] = opt
                                            fieldErrors.remove(fieldKey)
                                            validationError = null
                                            validationPassed = false
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = PbwaColors.SindoorCrimson)
                                    )
                                    Text(opt, style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.InkPlum))
                                }
                            }
                            if (errText != null) {
                                Text(
                                    text = errText,
                                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.StatusInactive),
                                    modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                                )
                            }
                        }
                    }

                    FormFieldType.CHECKBOX -> {
                        val picked = multiSelections[fieldKey] ?: emptySet()
                        Text(
                            "${index + 1}. ${field.label}$requiredStar ${noticeStrings.selectAllHint}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (hasError) PbwaColors.StatusInactive else PbwaColors.InkPlum
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Column(modifier = Modifier.padding(bottom = 10.dp)) {
                            field.options.forEach { opt ->
                                val checked = opt in picked
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            val next = if (checked) picked - opt else picked + opt
                                            multiSelections[fieldKey] = next
                                            answers[fieldKey] = next.joinToString(", ")
                                            fieldErrors.remove(fieldKey)
                                            validationError = null
                                            validationPassed = false
                                        }
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = {
                                            val next = if (checked) picked - opt else picked + opt
                                            multiSelections[fieldKey] = next
                                            answers[fieldKey] = next.joinToString(", ")
                                            fieldErrors.remove(fieldKey)
                                            validationError = null
                                            validationPassed = false
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = PbwaColors.SindoorCrimson)
                                    )
                                    Text(opt, style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.InkPlum))
                                }
                            }
                            if (errText != null) {
                                Text(
                                    text = errText,
                                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.StatusInactive),
                                    modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                                )
                            }
                        }
                    }

                    FormFieldType.DROPDOWN, FormFieldType.YES_NO -> {
                        val options = if (field.type == FormFieldType.YES_NO) listOf("Yes", "No") else field.options
                        val stackVertically = options.any { it.length > 14 }
                        Text(
                            "${index + 1}. ${field.label}$requiredStar",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (hasError) PbwaColors.StatusInactive else PbwaColors.InkPlum
                            )
                        )
                        Spacer(Modifier.height(6.dp))
                        if (stackVertically) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(bottom = if (errText != null) 4.dp else 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                options.forEach { opt ->
                                    val selected = answers[fieldKey] == opt
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.PureWhite)
                                            .border(
                                                1.dp,
                                                when {
                                                    selected -> PbwaColors.SindoorCrimson
                                                    hasError -> PbwaColors.StatusInactive
                                                    else -> PbwaColors.HairlineBorder
                                                },
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                answers[fieldKey] = opt
                                                fieldErrors.remove(fieldKey)
                                                validationError = null
                                                validationPassed = false
                                            }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    width = if (selected) 5.dp else 1.5.dp,
                                                    color = if (selected) PbwaColors.PureWhite else PbwaColors.TempleGold,
                                                    shape = CircleShape
                                                )
                                        )
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = if (errText != null) 4.dp else 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                options.forEach { opt ->
                                    val selected = answers[fieldKey] == opt
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.PureWhite)
                                            .border(
                                                1.dp,
                                                when {
                                                    selected -> PbwaColors.SindoorCrimson
                                                    hasError -> PbwaColors.StatusInactive
                                                    else -> PbwaColors.HairlineBorder
                                                },
                                                RoundedCornerShape(22.dp)
                                            )
                                            .clickable {
                                                answers[fieldKey] = opt
                                                fieldErrors.remove(fieldKey)
                                                validationError = null
                                                validationPassed = false
                                            }
                                            .padding(horizontal = 14.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        if (errText != null) {
                            Text(
                                text = errText,
                                style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.StatusInactive),
                                modifier = Modifier.padding(start = 12.dp, bottom = 10.dp)
                            )
                        }
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.StatusInactive),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            } else if (isPreview && validationPassed) {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = PbwaColors.StatusActive,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = ap.previewValidationPassed,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = PbwaColors.StatusActive,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            if (isPreview) {
                PbwaOutlinedPillButton(
                    text = ap.previewTestValidation,
                    borderColor = PbwaColors.TempleGold,
                    contentColor = PbwaColors.RoyalMaroon,
                    onClick = {
                        val errors = FormValidation.validateForm(form, answers, noticeStrings)
                        fieldErrors.clear()
                        fieldErrors.putAll(errors)
                        if (errors.isNotEmpty()) {
                            validationPassed = false
                            validationError = "${noticeStrings.errFixFieldsPrefix} (${errors.size})."
                        } else {
                            validationError = null
                            validationPassed = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PbwaOutlinedPillButton(
                        text = ap.backToEdit,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    PbwaPillButton(
                        text = ap.publishNow,
                        icon = Icons.AutoMirrored.Outlined.Send,
                        onClick = { onPublishFromPreview?.invoke() },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                var submittedOnce by remember(form.id) { mutableStateOf(false) }
                PbwaPillButton(
                    text = noticeStrings.submitResponse,
                    enabled = !submittedOnce,
                    onClick = {
                        if (submittedOnce) return@PbwaPillButton
                        val errors = FormValidation.validateForm(form, answers, noticeStrings)
                        fieldErrors.clear()
                        fieldErrors.putAll(errors)
                        if (errors.isNotEmpty()) {
                            validationError = "${noticeStrings.errFixFieldsPrefix} (${errors.size})."
                        } else {
                            submittedOnce = true
                            onSubmit(FormValidation.normalizeAnswers(form, answers))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
