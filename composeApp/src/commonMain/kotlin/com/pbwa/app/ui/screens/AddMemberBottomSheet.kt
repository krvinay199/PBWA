package com.pbwa.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.FormFieldDef
import com.pbwa.app.domain.model.FormFieldType
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.usecase.FormValidation
import com.pbwa.app.domain.usecase.PbwaFormLimits
import com.pbwa.app.domain.usecase.formatInr
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.presentation.mvi.MemberDraft
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.PbwaPillButton
import com.pbwa.app.ui.components.pbwaSwitchColors

/**
 * Reusable validated bottom sheet for onboarding a new PBWA member.
 * Used both by "+ Add Member" in Admin Directory and pre-filled by
 * "Approve as Member" inside Form Responses.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMemberBottomSheet(
    draft: MemberDraft,
    annualFeeInr: Int,
    joiningFeeInr: Int,
    existingMembers: List<MemberRecord>,
    onDismiss: () -> Unit,
    onCreate: (
        fullName: String,
        phone: String,
        email: String,
        wardOrBlock: String,
        householdSize: Int,
        isNewJoining: Boolean,
        markAsPaid: Boolean,
        paymentMethod: String,
        paymentRef: String
    ) -> Unit
) {
    val ns = pbwaStrings.notices
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var fullName by remember(draft) { mutableStateOf(draft.fullName.take(PbwaFormLimits.MAX_NAME_LENGTH)) }
    var phone by remember(draft) { mutableStateOf(FormValidation.sanitizePhoneInput(draft.phone)) }
    var email by remember(draft) { mutableStateOf(draft.email.take(PbwaFormLimits.EMAIL_MAX)) }
    var ward by remember(draft) { mutableStateOf(draft.wardOrBlock.take(80)) }
    var householdText by remember(draft) { mutableStateOf(draft.householdSize.coerceIn(1, 50).toString()) }
    var isNewJoining by remember(draft) { mutableStateOf(draft.isNewJoining) }
    var markAsPaid by remember(draft) { mutableStateOf(false) }
    var paymentMethod by remember(draft) { mutableStateOf("UPI") }
    var paymentRef by remember(draft) { mutableStateOf("") }

    var nameErr by remember { mutableStateOf<String?>(null) }
    var phoneErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var householdErr by remember { mutableStateOf<String?>(null) }
    var refErr by remember { mutableStateOf<String?>(null) }

    val nameDef = remember { FormFieldDef("mem_name", "Full Name", FormFieldType.TEXT, required = true) }
    val phoneDef = remember { FormFieldDef("mem_phone", "Mobile Number", FormFieldType.PHONE, required = true) }
    val emailDef = remember { FormFieldDef("mem_email", "Email", FormFieldType.TEXT, required = false) }

    val duplicateMatch = remember(phone, existingMembers) {
        if (phone.length == 10) {
            existingMembers.firstOrNull { it.phone.filter(Char::isDigit).takeLast(10) == phone }
        } else null
    }

    val applicableFee = annualFeeInr + if (isNewJoining) joiningFeeInr else 0
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PbwaColors.SindoorCrimson,
        unfocusedBorderColor = PbwaColors.HairlineBorder,
        focusedContainerColor = PbwaColors.PureWhite,
        unfocusedContainerColor = PbwaColors.PureWhite
    )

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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                EyebrowLabel(
                    if (draft.sourceLabel.isNotBlank()) "APPROVE APPLICATION · ${draft.sourceLabel}"
                    else "COMMITTEE ONBOARDING",
                    color = PbwaColors.TempleGold
                )
                Text(
                    text = if (draft.sourceLabel.isNotBlank()) "Approve & Add Member" else "Add New Member",
                    style = MaterialTheme.typography.headlineLarge
                )
            }

            if (duplicateMatch != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PbwaColors.StatusExpiringBg)
                        .border(1.dp, PbwaColors.StatusExpiring.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = PbwaColors.StatusExpiring,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Phone already linked to ${duplicateMatch.fullName} (${duplicateMatch.id}).",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = PbwaColors.InkPlum,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    fullName = FormValidation.sanitizeInput(nameDef, it)
                    nameErr = null
                },
                label = { Text("Full Name *") },
                singleLine = true,
                isError = nameErr != null,
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(nameErr ?: "", color = PbwaColors.StatusInactive, modifier = Modifier.weight(1f))
                        Text("${fullName.length}/${PbwaFormLimits.MAX_NAME_LENGTH}", color = PbwaColors.SubtlePlum)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = FormValidation.sanitizePhoneInput(it)
                    phoneErr = null
                },
                label = { Text("Mobile Number *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = phoneErr != null,
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(phoneErr ?: "", color = PbwaColors.StatusInactive, modifier = Modifier.weight(1f))
                        Text("${phone.length}/${PbwaFormLimits.PHONE_DIGITS}", color = PbwaColors.SubtlePlum)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it.take(PbwaFormLimits.EMAIL_MAX)
                    emailErr = null
                },
                label = { Text("Email (optional, for Google Sign-In match)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = emailErr != null,
                supportingText = emailErr?.let { msg -> { Text(msg, color = PbwaColors.StatusInactive) } },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = ward,
                    onValueChange = { ward = it.take(80) },
                    label = { Text("Building / Ward") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1.6f)
                )
                OutlinedTextField(
                    value = householdText,
                    onValueChange = {
                        householdText = it.filter(Char::isDigit).take(2)
                        householdErr = null
                    },
                    label = { Text("Family") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = householdErr != null,
                    supportingText = householdErr?.let { msg -> { Text(msg, color = PbwaColors.StatusInactive) } },
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(0.8f)
                )
            }

            // Membership Type Selector
            Text(
                text = "Membership Type",
                style = MaterialTheme.typography.titleSmall.copy(color = PbwaColors.RoyalMaroon)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    true to "New Member (+₹${formatInr(joiningFeeInr)})",
                    false to "Existing / Renewal"
                ).forEach { (isNew, label) ->
                    val selected = isNewJoining == isNew
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (selected) PbwaColors.RoyalMaroon else PbwaColors.PureWhite)
                            .border(
                                1.dp,
                                if (selected) PbwaColors.RoyalMaroon else PbwaColors.HairlineBorder,
                                RoundedCornerShape(24.dp)
                            )
                            .clickable { isNewJoining = isNew }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            // Fee Summary & Already Paid Toggle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PbwaColors.WarmSurface)
                    .border(1.dp, PbwaColors.HairlineBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Applicable Fee", style = MaterialTheme.typography.labelSmall.copy(color = PbwaColors.SubtlePlum))
                        Text(
                            text = if (isNewJoining) {
                                "₹${formatInr(annualFeeInr)} annual + ₹${formatInr(joiningFeeInr)} joining"
                            } else {
                                "₹${formatInr(annualFeeInr)} annual"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.MutedPlum)
                        )
                    }
                    Text(
                        text = "₹${formatInr(applicableFee)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = PbwaColors.RoyalMaroon,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Fee already paid?",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (markAsPaid) "Starts as Active · Next due 31 Dec 2027"
                            else "Starts as Inactive (Pending ₹${formatInr(applicableFee)})",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (markAsPaid) PbwaColors.StatusActive else PbwaColors.MutedPlum
                            )
                        )
                    }
                    Switch(
                        checked = markAsPaid,
                        onCheckedChange = { markAsPaid = it },
                        colors = pbwaSwitchColors()
                    )
                }

                if (markAsPaid) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("UPI", "Bank", "Cash").forEach { m ->
                            val selected = paymentMethod == m
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.PureWhite)
                                    .border(1.dp, PbwaColors.HairlineBorder, RoundedCornerShape(20.dp))
                                    .clickable { paymentMethod = m }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = m,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = paymentRef,
                        onValueChange = {
                            paymentRef = it.take(PbwaFormLimits.MAX_PAYMENT_REF_LENGTH)
                            refErr = null
                        },
                        label = { Text("UTR / Reference No. (optional)") },
                        singleLine = true,
                        isError = refErr != null,
                        supportingText = refErr?.let { msg -> { Text(msg, color = PbwaColors.StatusInactive) } },
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            PbwaPillButton(
                text = if (draft.sourceLabel.isNotBlank()) "Approve & Create Member" else "Create Member",
                icon = Icons.Outlined.PersonAdd,
                onClick = {
                    val nErr = FormValidation.validateField(nameDef, fullName, ns)
                    val pErr = FormValidation.validateField(phoneDef, phone, ns)
                    val eErr = if (email.isNotBlank()) FormValidation.validateField(emailDef, email, ns) else null
                    val hh = householdText.toIntOrNull()
                    val hErr = if (hh == null || hh !in 1..50) "Enter 1–50" else null
                    val rErr = if (markAsPaid) FormValidation.validatePaymentRef(paymentRef) else null

                    nameErr = nErr
                    phoneErr = if (duplicateMatch != null) "Duplicate mobile number" else pErr
                    emailErr = eErr
                    householdErr = hErr
                    refErr = rErr

                    if (nErr == null && phoneErr == null && eErr == null && hErr == null && rErr == null && hh != null) {
                        onCreate(
                            fullName,
                            phone,
                            email,
                            ward,
                            hh,
                            isNewJoining,
                            markAsPaid,
                            paymentMethod,
                            paymentRef
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
