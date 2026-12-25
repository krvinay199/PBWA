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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.FormFieldDef
import com.pbwa.app.domain.model.FormFieldType
import com.pbwa.app.domain.usecase.FormValidation
import com.pbwa.app.domain.usecase.PbwaFormLimits
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.BengaliText
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.PbwaPillButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsBottomSheet(
    defaultName: String = "",
    defaultPhone: String = "",
    onDismiss: () -> Unit,
    onSubmit: (name: String, phone: String, email: String, topic: String, message: String) -> Unit
) {
    val ns = pbwaStrings.notices
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val topics = listOf("Membership", "Durgotsav", "Donation / 80G", "Sponsorship", "General")

    var name by remember { mutableStateOf(defaultName.take(PbwaFormLimits.MAX_NAME_LENGTH)) }
    var phone by remember { mutableStateOf(FormValidation.sanitizePhoneInput(defaultPhone)) }
    var email by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf(topics.first()) }
    var message by remember { mutableStateOf("") }

    var nameErr by remember { mutableStateOf<String?>(null) }
    var phoneErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var msgErr by remember { mutableStateOf<String?>(null) }

    val nameDef = remember { FormFieldDef("inq_name", "Full Name", FormFieldType.TEXT, required = true) }
    val phoneDef = remember { FormFieldDef("inq_phone", "Mobile Number", FormFieldType.PHONE, required = true) }
    val emailDef = remember { FormFieldDef("inq_email", "Email", FormFieldType.TEXT, required = false) }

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
            EyebrowLabel("CONTACT PBWA COMMITTEE", color = PbwaColors.TempleGold)
            Text("Send an Inquiry", style = MaterialTheme.typography.headlineLarge)
            BengaliText("আমাদের সাথে যোগাযোগ করুন", fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = FormValidation.sanitizeInput(nameDef, it)
                    nameErr = null
                },
                label = { Text("Full Name *") },
                singleLine = true,
                isError = nameErr != null,
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(nameErr ?: "", color = PbwaColors.StatusInactive, modifier = Modifier.weight(1f))
                        Text("${name.length}/${PbwaFormLimits.MAX_NAME_LENGTH}", color = PbwaColors.SubtlePlum)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PbwaColors.SindoorCrimson,
                    unfocusedBorderColor = PbwaColors.HairlineBorder,
                    focusedLabelColor = PbwaColors.SindoorCrimson
                )
            )
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = FormValidation.sanitizePhoneInput(it)
                    phoneErr = null
                },
                label = { Text("Mobile Number *") },
                singleLine = true,
                isError = phoneErr != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(phoneErr ?: "", color = PbwaColors.StatusInactive, modifier = Modifier.weight(1f))
                        Text("${phone.length}/10", color = PbwaColors.SubtlePlum)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PbwaColors.SindoorCrimson,
                    unfocusedBorderColor = PbwaColors.HairlineBorder,
                    focusedLabelColor = PbwaColors.SindoorCrimson
                )
            )
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it.replace('\n', ' ').take(PbwaFormLimits.EMAIL_MAX)
                    emailErr = null
                },
                label = { Text("Email (optional)") },
                singleLine = true,
                isError = emailErr != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(emailErr ?: "", color = PbwaColors.StatusInactive, modifier = Modifier.weight(1f))
                        Text("${email.length}/${PbwaFormLimits.EMAIL_MAX}", color = PbwaColors.SubtlePlum)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PbwaColors.SindoorCrimson,
                    unfocusedBorderColor = PbwaColors.HairlineBorder,
                    focusedLabelColor = PbwaColors.SindoorCrimson
                )
            )
            Spacer(Modifier.height(6.dp))

            Text("Topic", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(topics) { item ->
                    val selected = topic == item
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.WarmSurface)
                            .border(
                                1.dp,
                                if (selected) PbwaColors.SindoorCrimson else PbwaColors.HairlineBorder,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { topic = item }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = message,
                onValueChange = {
                    message = it.take(PbwaFormLimits.PARAGRAPH_MAX)
                    msgErr = null
                },
                label = { Text("Your Message *") },
                minLines = 3,
                isError = msgErr != null,
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(msgErr ?: "", color = PbwaColors.StatusInactive, modifier = Modifier.weight(1f))
                        Text("${message.length}/${PbwaFormLimits.PARAGRAPH_MAX}", color = PbwaColors.SubtlePlum)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PbwaColors.SindoorCrimson,
                    unfocusedBorderColor = PbwaColors.HairlineBorder,
                    focusedLabelColor = PbwaColors.SindoorCrimson
                )
            )
            Spacer(Modifier.height(10.dp))

            PbwaPillButton(
                text = "Send Inquiry",
                onClick = {
                    val nE = FormValidation.validateField(nameDef, name, ns)
                    val pE = FormValidation.validateField(phoneDef, phone, ns)
                    val eE = FormValidation.validateField(emailDef, email, ns)
                    val cleanMsg = FormValidation.collapseSpaces(message)
                    val mE = if (cleanMsg.length < 10) "Please enter at least 10 characters." else null
                    nameErr = nE
                    phoneErr = pE
                    emailErr = eE
                    msgErr = mE
                    if (nE == null && pE == null && eE == null && mE == null) {
                        onSubmit(
                            FormValidation.collapseSpaces(name),
                            "+91 ${FormValidation.sanitizePhoneInput(phone)}",
                            email.trim(),
                            topic,
                            cleanMsg
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
