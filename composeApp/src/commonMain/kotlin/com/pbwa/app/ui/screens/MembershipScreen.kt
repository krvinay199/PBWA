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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.UserRole
import com.pbwa.app.domain.usecase.formatInr
import com.pbwa.app.localization.AppLanguage
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.platform.PlatformBridge
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaState
import com.pbwa.app.theme.LotusGlyph
import com.pbwa.app.theme.PbwaColors
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import com.pbwa.app.ui.components.BengaliText
import com.pbwa.app.ui.components.DigitalMembershipCard
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.MockServerDebugCard
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.pbwaSwitchColors
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton

@Composable
fun MembershipScreen(
    state: PbwaState,
    onIntent: (PbwaIntent) -> Unit
) {
    val m = pbwaStrings.membership
    val session = state.session
    val prefs = state.notificationPrefs
    val member = state.linkedMember

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                EyebrowLabel(m.eyebrow)
                Text(m.title, style = MaterialTheme.typography.displayMedium)
                BengaliText(m.bengaliSubtitle, fontSize = 13.5.sp)
            }
        }

        if (session.role == UserRole.GUEST || member == null) {
            item {
                PbwaCard(
                    cornerRadius = 24.dp,
                    borderColor = PbwaColors.TempleGold.copy(alpha = 0.4f),
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LotusGlyph()
                        Spacer(Modifier.height(10.dp))
                        EyebrowLabel(m.guestEyebrow)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = m.guestTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = m.guestBody,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        PbwaPillButton(
                            text = m.signInCta,
                            icon = Icons.AutoMirrored.Outlined.Login,
                            onClick = { onIntent(PbwaIntent.OpenAuth) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        PbwaOutlinedPillButton(
                            text = m.quickAdminPreview,
                            icon = Icons.Outlined.AdminPanelSettings,
                            onClick = { onIntent(PbwaIntent.SignInAsAdmin(email = "admin@pbwa.in", method = "Demo Admin")) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item {
                AppLanguageCard(
                    selectedLanguage = state.language,
                    onSelectLanguage = { onIntent(PbwaIntent.SetLanguage(it)) }
                )
            }
            item {
                ContactDeskCard(
                    phone = state.snapshot.homeConfig.phone,
                    email = state.snapshot.homeConfig.email,
                    onOpenInquiry = { onIntent(PbwaIntent.OpenContactSheet) }
                )
            }
            item {
                MockServerDebugCard(
                    syncInfo = state.mockSync,
                    onSync = { onIntent(PbwaIntent.SyncMockServer) },
                    onReset = { onIntent(PbwaIntent.ResetMockServer) }
                )
            }
        } else {
            item {
                DigitalMembershipCard(
                    member = member,
                    onShare = { onIntent(PbwaIntent.ShareMemberStatus(member)) }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PbwaPillButton(
                        text = m.shareStatus,
                        icon = Icons.Outlined.Share,
                        onClick = { onIntent(PbwaIntent.ShareMemberStatus(member)) },
                        modifier = Modifier.weight(1f)
                    )
                    if (session.role == UserRole.ADMIN) {
                        PbwaOutlinedPillButton(
                            text = m.adminStudio,
                            icon = Icons.Outlined.AdminPanelSettings,
                            onClick = { onIntent(PbwaIntent.TogglePreviewAsMember) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                PbwaCard(cornerRadius = 22.dp) {
                    EyebrowLabel(m.feeHistoryEyebrow)
                    Spacer(Modifier.height(8.dp))
                    if (member.payments.isEmpty()) {
                        Text(m.noPayments, style = MaterialTheme.typography.bodyMedium)
                    } else {
                        member.payments.forEachIndexed { idx, payment ->
                            if (idx > 0) {
                                HorizontalDivider(color = PbwaColors.HairlineBorder, modifier = Modifier.padding(vertical = 10.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(payment.cycleYear, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${payment.method} · ${payment.referenceNo} · ${payment.paidDate}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(
                                    text = "₹${formatInr(payment.amountInr)}",
                                    style = MaterialTheme.typography.titleMedium.copy(color = PbwaColors.StatusActive)
                                )
                            }
                        }
                    }
                }
            }

            item {
                PbwaCard(cornerRadius = 22.dp) {
                    EyebrowLabel(m.notifPrefsEyebrow)
                    Spacer(Modifier.height(6.dp))
                    PrefToggleRow(m.prefEvents, prefs.eventUpdates) {
                        onIntent(PbwaIntent.UpdateNotificationPrefs(prefs.copy(eventUpdates = it)))
                    }
                    HorizontalDivider(color = PbwaColors.HairlineBorder)
                    PrefToggleRow(m.prefReminders, prefs.feeReminders) {
                        onIntent(PbwaIntent.UpdateNotificationPrefs(prefs.copy(feeReminders = it)))
                    }
                    HorizontalDivider(color = PbwaColors.HairlineBorder)
                    PrefToggleRow(m.prefGeneral, prefs.generalNotices) {
                        onIntent(PbwaIntent.UpdateNotificationPrefs(prefs.copy(generalNotices = it)))
                    }
                }
            }

            item {
                AppLanguageCard(
                    selectedLanguage = state.language,
                    onSelectLanguage = { onIntent(PbwaIntent.SetLanguage(it)) }
                )
            }

            item {
                ContactDeskCard(
                    phone = state.snapshot.homeConfig.phone,
                    email = state.snapshot.homeConfig.email,
                    onOpenInquiry = { onIntent(PbwaIntent.OpenContactSheet) }
                )
            }

            item {
                MockServerDebugCard(
                    syncInfo = state.mockSync,
                    onSync = { onIntent(PbwaIntent.SyncMockServer) },
                    onReset = { onIntent(PbwaIntent.ResetMockServer) }
                )
            }

            item {
                PbwaOutlinedPillButton(
                    text = "${m.signOutPrefix} (${session.authMethod})",
                    icon = Icons.AutoMirrored.Outlined.Logout,
                    onClick = { onIntent(PbwaIntent.SignOut) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ContactDeskCard(
    phone: String,
    email: String,
    onOpenInquiry: () -> Unit
) {
    PbwaCard(cornerRadius = 22.dp) {
        EyebrowLabel("Contact & Help Desk", color = PbwaColors.TempleGold)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Questions about membership, Durgotsav, sponsorships or 80G receipts?",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        PbwaPillButton(
            text = "Send Inquiry Form",
            icon = Icons.Outlined.Email,
            onClick = onOpenInquiry,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PbwaOutlinedPillButton(
                text = "Call Desk",
                icon = Icons.Outlined.Phone,
                borderColor = PbwaColors.TempleGold,
                contentColor = PbwaColors.RoyalMaroon,
                onClick = { PlatformBridge.dialPhone(phone) },
                modifier = Modifier.weight(1f)
            )
            PbwaOutlinedPillButton(
                text = "Email",
                icon = Icons.Outlined.Email,
                onClick = { PlatformBridge.sendEmail(email, "Inquiry from PBWA App", "") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AppLanguageCard(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val m = pbwaStrings.membership
    PbwaCard(cornerRadius = 22.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = null,
                tint = PbwaColors.TempleGold,
                modifier = Modifier.size(18.dp)
            )
            EyebrowLabel(m.languageEyebrow)
        }
        Spacer(Modifier.height(4.dp))
        Text(m.languageHint, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(PbwaColors.WarmSurface)
                .border(1.dp, PbwaColors.HairlineBorder, RoundedCornerShape(30.dp))
                .padding(4.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = selectedLanguage == lang
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.WarmSurface)
                        .clickable { onSelectLanguage(lang) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lang.nativeLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (selected) PbwaColors.PureWhite else PbwaColors.MutedPlum,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PrefToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.InkPlum, fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = pbwaSwitchColors()
        )
    }
}
