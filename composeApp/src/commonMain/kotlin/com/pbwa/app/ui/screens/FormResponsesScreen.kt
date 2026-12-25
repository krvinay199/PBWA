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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.DynamicForm
import com.pbwa.app.domain.model.FormFieldDef
import com.pbwa.app.domain.model.FormFieldType
import com.pbwa.app.domain.model.FormSubmission
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.model.NoticeType
import com.pbwa.app.domain.usecase.FormValidation
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.platform.PlatformBridge
import com.pbwa.app.presentation.mvi.MemberDraft
import com.pbwa.app.theme.AlpanaMandalaWatermark
import com.pbwa.app.theme.KoraParTrim
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.NoticeTypeChip
import com.pbwa.app.ui.components.PbwaCard
import kotlin.math.roundToInt

/**
 * Full-screen per-form responses dashboard for PBWA committee admins.
 * Provides a Summary breakdown (per-question choice bars), searchable Individual responses
 * (with WhatsApp & Share shortcuts), and one-tap RFC-4180 CSV export.
 */
@Composable
fun FormResponsesScreen(
    form: DynamicForm,
    existingMembers: List<MemberRecord> = emptyList(),
    onApproveMember: ((MemberDraft) -> Unit)? = null,
    onBack: () -> Unit
) {
    val ap = pbwaStrings.adminPublish
    var tab by remember(form.id) { mutableIntStateOf(0) } // 0 = Summary, 1 = Individual
    var query by remember(form.id) { mutableStateOf("") }

    val filteredSubmissions = remember(form.submissions, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) form.submissions
        else form.submissions.filter { sub ->
            sub.memberName.lowercase().contains(q) ||
                sub.memberPhone.lowercase().contains(q) ||
                sub.answers.values.any { it.lowercase().contains(q) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
            .navigationBarsPadding()
    ) {
        // Editorial Royal Maroon Header with back & CSV export buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .background(
                    Brush.verticalGradient(
                        listOf(PbwaColors.VelvetMaroon, PbwaColors.RoyalMaroon)
                    )
                )
        ) {
            AlpanaMandalaWatermark(
                modifier = Modifier
                    .size(180.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 50.dp, y = (-24).dp),
                color = PbwaColors.SoftGold,
                alpha = 0.14f
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PbwaColors.PureWhite.copy(alpha = 0.14f))
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = pbwaStrings.common.close,
                            tint = PbwaColors.PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (form.submissions.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(30.dp))
                                .background(PbwaColors.PureWhite.copy(alpha = 0.14f))
                                .border(1.dp, PbwaColors.SoftGold.copy(alpha = 0.55f), RoundedCornerShape(30.dp))
                                .clickable {
                                    PlatformBridge.shareText(
                                        "${form.title} — Responses CSV",
                                        buildFormResponsesCsv(form)
                                    )
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileDownload,
                                contentDescription = null,
                                tint = PbwaColors.SoftGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "CSV",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PbwaColors.PureWhite,
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                EyebrowLabel("${ap.responsesEyebrow} · ${form.audience}", color = PbwaColors.SoftGold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = form.title,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = PbwaColors.PureWhite,
                        fontSize = 26.sp,
                        lineHeight = 30.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))

                // Inline KPI stats strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderStatPill(
                        label = "${form.submissions.size} ${ap.responsesSuffix}",
                        highlight = true
                    )
                    HeaderStatPill(label = "${form.fields.size} Qs")
                    HeaderStatPill(label = "${pbwaStrings.notices.closesPrefix} ${form.deadline}")
                }
            }
        }
        KoraParTrim()

        if (form.submissions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                PbwaCard(cornerRadius = 22.dp, contentPadding = PaddingValues(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(PbwaColors.GoldTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Assessment,
                                contentDescription = null,
                                tint = PbwaColors.TempleGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = ap.noResponsesYet,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            // Fixed Summary / Individual tabs right below the header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PbwaColors.IvoryCanvas)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(PbwaColors.WarmSurface)
                        .border(1.dp, PbwaColors.HairlineBorder, RoundedCornerShape(30.dp))
                        .padding(4.dp)
                ) {
                    listOf(
                        ap.summaryTab,
                        "${ap.individualTab} (${form.submissions.size})"
                    ).forEachIndexed { idx, label ->
                        val selected = tab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(26.dp))
                                .background(if (selected) PbwaColors.RoyalMaroon else PbwaColors.WarmSurface)
                                .clickable { tab = idx }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 0.6.sp,
                                    color = if (selected) PbwaColors.PureWhite else PbwaColors.MutedPlum
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }

                if (tab == 1) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(ap.searchResponsesHint) },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = null,
                                tint = PbwaColors.TempleGold,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (query.isNotBlank()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = pbwaStrings.common.close,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PbwaColors.SindoorCrimson,
                            unfocusedBorderColor = PbwaColors.HairlineBorder,
                            focusedContainerColor = PbwaColors.PureWhite,
                            unfocusedContainerColor = PbwaColors.PureWhite
                        )
                    )
                }
            }

            // Efficient LazyColumn for hundreds of responses
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (tab == 0) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NoticeTypeChip(form.type)
                            Text(
                                text = ap.exportCsvCta,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = PbwaColors.SindoorCrimson,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.clickable {
                                    PlatformBridge.shareText(
                                        "${form.title} — Responses CSV",
                                        buildFormResponsesCsv(form)
                                    )
                                }
                            )
                        }
                    }
                    itemsIndexed(form.fields, key = { idx, f -> "${f.id}_$idx" }) { index, field ->
                        FieldSummaryCard(
                            index = index,
                            field = field,
                            submissions = form.submissions
                        )
                    }
                } else {
                    if (filteredSubmissions.isEmpty()) {
                        item {
                            Text(
                                text = ap.noMatchingResponses,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    } else {
                        items(filteredSubmissions, key = { it.id }) { submission ->
                            SubmissionDetailCard(
                                form = form,
                                submission = submission,
                                existingMembers = existingMembers,
                                onApproveMember = onApproveMember
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderStatPill(
    label: String,
    highlight: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (highlight) PbwaColors.TempleGold.copy(alpha = 0.24f)
                else PbwaColors.PureWhite.copy(alpha = 0.12f)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (highlight) PbwaColors.SoftGold else PbwaColors.PureWhite.copy(alpha = 0.88f),
                letterSpacing = 0.5.sp,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}

@Composable
private fun FieldSummaryCard(
    index: Int,
    field: FormFieldDef,
    submissions: List<FormSubmission>
) {
    val ap = pbwaStrings.adminPublish
    val values = submissions.mapNotNull { FormValidation.answerFor(it.answers, field).trim().takeIf(String::isNotBlank) }
    val isChoiceType = field.type == FormFieldType.RADIO ||
        field.type == FormFieldType.DROPDOWN ||
        field.type == FormFieldType.CHECKBOX ||
        field.type == FormFieldType.YES_NO

    PbwaCard(cornerRadius = 18.dp, contentPadding = PaddingValues(14.dp)) {
        Text(
            text = "${index + 1}. ${field.label}",
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${values.size} / ${submissions.size} ${ap.responsesSuffix}",
            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.TempleGold)
        )
        Spacer(Modifier.height(10.dp))

        if (isChoiceType) {
            val definedOptions = if (field.type == FormFieldType.YES_NO) {
                listOf("Yes", "No")
            } else {
                field.options
            }
            val counts = linkedMapOf<String, Int>()
            definedOptions.forEach { counts[it] = 0 }
            values.forEach { raw ->
                val parts = if (field.type == FormFieldType.CHECKBOX) {
                    raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
                } else {
                    listOf(raw)
                }
                parts.forEach { p -> counts[p] = (counts[p] ?: 0) + 1 }
            }
            val denom = values.size.coerceAtLeast(1)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                counts.forEach { (option, count) ->
                    val pct = ((count.toFloat() / denom) * 100f).roundToInt()
                    val fraction = (count.toFloat() / denom).coerceIn(0f, 1f)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = PbwaColors.InkPlum,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$count ($pct%)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = PbwaColors.SindoorCrimson,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PbwaColors.WarmSurface)
                        ) {
                            if (fraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PbwaColors.SindoorCrimson)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (values.isEmpty()) {
                Text("—", style = MaterialTheme.typography.bodySmall)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    values.take(6).forEach { ans ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(PbwaColors.WarmSurface)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = ans,
                                style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.InkPlum)
                            )
                        }
                    }
                    if (values.size > 6) {
                        Text(
                            text = "+${values.size - 6} more ${ap.textResponsesSuffix}",
                            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.MutedPlum)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubmissionDetailCard(
    form: DynamicForm,
    submission: FormSubmission,
    existingMembers: List<MemberRecord>,
    onApproveMember: ((MemberDraft) -> Unit)?
) {
    val isMembershipForm = remember(form) {
        form.type == NoticeType.MEMBERSHIP_FEE ||
            form.title.lowercase().contains("member") ||
            form.title.lowercase().contains("renewal")
    }
    val phoneAnswer = remember(form, submission) {
        form.fields.firstOrNull { it.type == FormFieldType.PHONE }
            ?.let { FormValidation.answerFor(submission.answers, it) }
            ?.takeIf { it.isNotBlank() }
            ?: submission.memberPhone
    }
    val applicantDigits = phoneAnswer.filter(Char::isDigit).takeLast(10)
    val matchedMember = remember(applicantDigits, existingMembers) {
        if (applicantDigits.length == 10) {
            existingMembers.firstOrNull {
                it.phone.filter(Char::isDigit).takeLast(10) == applicantDigits
            }
        } else null
    }
    PbwaCard(cornerRadius = 18.dp, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(submission.memberName, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${submission.memberPhone} · ${submission.submittedDate}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val digits = submission.memberPhone.filter(Char::isDigit)
                if (digits.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PbwaColors.StatusActiveBg)
                            .clickable {
                                PlatformBridge.openWhatsApp(
                                    digits,
                                    "নমস্কার ${submission.memberName}, thank you for submitting \"${form.title}\" on the PBWA app."
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Chat,
                            contentDescription = "WhatsApp",
                            tint = PbwaColors.StatusActive,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PbwaColors.BlushTint)
                        .clickable {
                            val summary = buildString {
                                appendLine("${form.title} — Response")
                                appendLine("Member: ${submission.memberName} (${submission.memberPhone})")
                                appendLine("Submitted: ${submission.submittedDate}")
                                appendLine()
                                form.fields.forEach { field ->
                                    val ans = FormValidation.answerFor(submission.answers, field).ifBlank { "—" }
                                    appendLine("• ${field.label}: $ans")
                                }
                            }.trim()
                            PlatformBridge.shareText("${form.title} — ${submission.memberName}", summary)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share Response",
                        tint = PbwaColors.SindoorCrimson,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = PbwaColors.HairlineBorder)
        Spacer(Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            form.fields.forEach { field ->
                val answer = FormValidation.answerFor(submission.answers, field).ifBlank { "—" }
                Column {
                    Text(
                        text = field.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PbwaColors.SubtlePlum,
                            letterSpacing = 0.5.sp
                        )
                    )
                    Text(
                        text = answer,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = PbwaColors.InkPlum,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }

        if (isMembershipForm && onApproveMember != null) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = PbwaColors.HairlineBorder)
            Spacer(Modifier.height(10.dp))
            if (matchedMember != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(PbwaColors.StatusActiveBg)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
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
                        text = "Linked Member · ${matchedMember.id}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PbwaColors.StatusActive,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(PbwaColors.RoyalMaroon)
                        .clickable {
                            val nameAns = form.fields.firstOrNull { FormValidation.isNameField(it) }
                                ?.let { FormValidation.answerFor(submission.answers, it) }
                                ?.takeIf { it.isNotBlank() }
                                ?: submission.memberName
                            val emailAns = form.fields.firstOrNull { FormValidation.isEmailField(it) }
                                ?.let { FormValidation.answerFor(submission.answers, it) }
                                .orEmpty()
                            val isNew = submission.answers.values.any { it.lowercase().contains("new member") }
                            onApproveMember(
                                MemberDraft(
                                    fullName = nameAns,
                                    phone = phoneAnswer,
                                    email = emailAns,
                                    isNewJoining = isNew,
                                    sourceLabel = form.title
                                )
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = null,
                        tint = PbwaColors.SoftGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Approve as Member",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = PbwaColors.PureWhite,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp
                        )
                    )
                }
            }
        }
    }
}

private fun buildFormResponsesCsv(form: DynamicForm): String {
    fun esc(value: String): String = "\"" + value.replace("\"", "\"\"") + "\""
    val headers = listOf("Member Name", "Phone", "Submitted Date") + form.fields.map { it.label }
    val rows = form.submissions.map { sub ->
        val base = listOf(sub.memberName, sub.memberPhone, sub.submittedDate)
        val answers = form.fields.map { field -> FormValidation.answerFor(sub.answers, field) }
        (base + answers).joinToString(",") { esc(it) }
    }
    return (listOf(headers.joinToString(",") { esc(it) }) + rows).joinToString("\n")
}
