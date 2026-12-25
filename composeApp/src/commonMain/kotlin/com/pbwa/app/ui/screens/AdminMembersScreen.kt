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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.model.MembershipStatus
import com.pbwa.app.domain.usecase.FilterMembersUseCase
import com.pbwa.app.domain.usecase.FormValidation
import com.pbwa.app.domain.usecase.PbwaFormLimits
import com.pbwa.app.domain.usecase.formatInr
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaState
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton
import com.pbwa.app.ui.components.StatusBadge

@Composable
fun AdminMembersScreen(
    state: PbwaState,
    onIntent: (PbwaIntent) -> Unit
) {
    val s = pbwaStrings
    val am = s.adminMembers
    val members = state.snapshot.members
    val filter = state.memberFilter
    val filterMembers = remember { FilterMembersUseCase() }
    var search by remember { mutableStateOf("") }
    var paymentTarget by remember { mutableStateOf<MemberRecord?>(null) }

    val filtered = remember(members, search, filter) {
        filterMembers(members, search, filter)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        EyebrowLabel(am.eyebrow)
                        Text(am.title, style = MaterialTheme.typography.displayMedium)
                    }
                    Spacer(Modifier.width(10.dp))
                    PbwaPillButton(
                        text = "Add Member",
                        icon = Icons.Outlined.PersonAdd,
                        onClick = { onIntent(PbwaIntent.OpenAddMemberSheet()) }
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(am.searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = PbwaColors.SindoorCrimson) },
                    singleLine = true,
                    shape = RoundedCornerShape(30.dp),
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

        item {
            val counts = mapOf(
                "All" to members.size,
                "Active" to members.count { it.status == MembershipStatus.ACTIVE },
                "Expiring" to members.count { it.status == MembershipStatus.EXPIRING_SOON },
                "Inactive" to members.count { it.status == MembershipStatus.INACTIVE }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(counts.keys.toList()) { key ->
                    val selected = filter == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(if (selected) PbwaColors.RoyalMaroon else PbwaColors.PureWhite)
                            .border(
                                1.dp,
                                if (selected) PbwaColors.RoyalMaroon else PbwaColors.HairlineBorder,
                                RoundedCornerShape(30.dp)
                            )
                            .clickable { onIntent(PbwaIntent.SelectMemberFilter(key)) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "$key (${counts[key]})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 0.4.sp,
                                color = if (selected) PbwaColors.PureWhite else PbwaColors.MutedPlum
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        items(filtered, key = { it.id }) { member ->
            PbwaCard(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                cornerRadius = 22.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(member.fullName, style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp))
                        Text("${member.id} · ${member.wardOrBlock}", style = MaterialTheme.typography.bodySmall)
                        Text("${member.phone} · ${member.membershipType}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusBadge(member.status)
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PbwaColors.WarmSurface)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(am.nextDueLabel, style = MaterialTheme.typography.labelSmall.copy(color = PbwaColors.SubtlePlum))
                        Text(member.nextDueDate, style = MaterialTheme.typography.titleSmall)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(am.pendingFeeLabel, style = MaterialTheme.typography.labelSmall.copy(color = PbwaColors.SubtlePlum))
                        Text(
                            text = if (member.amountDueInr > 0) "₹${formatInr(member.amountDueInr)}" else am.cleared,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (member.amountDueInr > 0) PbwaColors.StatusInactive else PbwaColors.StatusActive
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (member.amountDueInr > 0) {
                        PbwaPillButton(
                            text = am.recordFee,
                            icon = Icons.Outlined.Payments,
                            onClick = { paymentTarget = member },
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PbwaColors.StatusActiveBg)
                                .clickable { onIntent(PbwaIntent.ShareMemberWhatsApp(member)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.Chat,
                                contentDescription = s.common.whatsapp,
                                tint = PbwaColors.StatusActive,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PbwaColors.BlushTint)
                                .clickable { onIntent(PbwaIntent.ShareMemberStatus(member)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Share,
                                contentDescription = s.common.share,
                                tint = PbwaColors.SindoorCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        PbwaOutlinedPillButton(
                            text = s.common.whatsapp,
                            icon = Icons.AutoMirrored.Outlined.Chat,
                            borderColor = PbwaColors.StatusActive,
                            contentColor = PbwaColors.StatusActive,
                            onClick = { onIntent(PbwaIntent.ShareMemberWhatsApp(member)) },
                            modifier = Modifier.weight(1f)
                        )
                        PbwaOutlinedPillButton(
                            text = s.common.share,
                            icon = Icons.Outlined.Share,
                            onClick = { onIntent(PbwaIntent.ShareMemberStatus(member)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    paymentTarget?.let { target ->
        RecordPaymentDialog(
            member = target,
            onDismiss = { paymentTarget = null },
            onSave = { amount, method, ref ->
                onIntent(PbwaIntent.RecordPayment(target.id, amount, method, ref))
                paymentTarget = null
            }
        )
    }
}

@Composable
private fun RecordPaymentDialog(
    member: MemberRecord,
    onDismiss: () -> Unit,
    onSave: (Int, String, String) -> Unit
) {
    var amountText by remember { mutableStateOf(member.amountDueInr.toString()) }
    var method by remember { mutableStateOf("UPI") }
    var ref by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf<String?>(null) }
    var refError by remember { mutableStateOf<String?>(null) }
    var confirmOverpayment by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toIntOrNull()
    val isOverpaying = parsedAmount != null && member.amountDueInr > 0 && parsedAmount > member.amountDueInr

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PbwaColors.IvoryCanvas,
        title = {
            Column {
                EyebrowLabel(pbwaStrings.adminMembers.dialogEyebrow)
                Text(member.fullName, style = MaterialTheme.typography.headlineMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter(Char::isDigit).take(PbwaFormLimits.FEE_DIGITS_MAX)
                        amountError = null
                        confirmOverpayment = false
                    },
                    label = { Text(pbwaStrings.adminMembers.amountLabel) },
                    singleLine = true,
                    isError = amountError != null,
                    supportingText = amountError?.let { msg -> { Text(msg, color = PbwaColors.StatusInactive) } },
                    shape = RoundedCornerShape(14.dp)
                )
                if (isOverpaying && amountError == null) {
                    Text(
                        text = "Amount exceeds pending due (₹${formatInr(member.amountDueInr)}). Tap again to confirm overpayment.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = PbwaColors.StatusExpiring,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("UPI", "Bank", "Cash").forEach { m ->
                        val selected = method == m
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.PureWhite)
                                .border(1.dp, PbwaColors.HairlineBorder, RoundedCornerShape(20.dp))
                                .clickable { method = m }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                m,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = ref,
                    onValueChange = {
                        ref = it.take(PbwaFormLimits.MAX_PAYMENT_REF_LENGTH)
                        refError = null
                    },
                    label = { Text(pbwaStrings.adminMembers.refLabel) },
                    singleLine = true,
                    isError = refError != null,
                    supportingText = {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(refError ?: "", color = PbwaColors.StatusInactive, modifier = Modifier.weight(1f))
                            Text("${ref.length}/${PbwaFormLimits.MAX_PAYMENT_REF_LENGTH}", color = PbwaColors.SubtlePlum)
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amt = amountText.toIntOrNull()
                val rErr = FormValidation.validatePaymentRef(ref)
                refError = rErr
                when {
                    amt == null || amt <= 0 -> amountError = "Enter an amount greater than ₹0."
                    amt > PbwaFormLimits.MAX_FEE_INR -> amountError = "Maximum allowed amount is ₹${formatInr(PbwaFormLimits.MAX_FEE_INR)}."
                    rErr != null -> return@TextButton
                    isOverpaying && !confirmOverpayment -> {
                        confirmOverpayment = true
                    }
                    else -> onSave(amt, method, ref.trim())
                }
            }) {
                Text(
                    if (isOverpaying && confirmOverpayment) "Confirm Overpayment" else pbwaStrings.adminMembers.confirmPayment,
                    color = PbwaColors.SindoorCrimson,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(pbwaStrings.common.cancel, color = PbwaColors.MutedPlum)
            }
        }
    )
}
