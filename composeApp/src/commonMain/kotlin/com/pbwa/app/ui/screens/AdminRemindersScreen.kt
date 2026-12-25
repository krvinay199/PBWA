package com.pbwa.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaState
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaPillButton
import com.pbwa.app.ui.components.pbwaSwitchColors
import com.pbwa.app.ui.components.SectionHeader

@Composable
fun AdminRemindersScreen(
    state: PbwaState,
    onIntent: (PbwaIntent) -> Unit
) {
    val r = pbwaStrings.adminReminders
    val snapshot = state.snapshot

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                EyebrowLabel(r.eyebrow)
                Text(r.title, style = MaterialTheme.typography.displayMedium)
                Text(
                    r.subtitle,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {
            PbwaCard(
                cornerRadius = 22.dp,
                backgroundColor = PbwaColors.RoyalMaroon,
                borderColor = PbwaColors.TempleGold.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PbwaColors.TempleGold.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = PbwaColors.SoftGold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            r.jobTitle,
                            style = MaterialTheme.typography.titleMedium.copy(color = PbwaColors.PureWhite)
                        )
                        Text(
                            r.jobSubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.BlushRose)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                PbwaPillButton(
                    text = r.sendNowCta,
                    icon = Icons.Outlined.NotificationsActive,
                    containerColor = PbwaColors.TempleGold,
                    contentColor = PbwaColors.VelvetMaroon,
                    onClick = { onIntent(PbwaIntent.TriggerReminderBlast) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(eyebrow = r.rulesEyebrow, title = r.rulesTitle)
        }

        items(snapshot.reminderRules, key = { it.id }) { rule ->
            PbwaCard(cornerRadius = 20.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rule.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = buildString {
                                if (rule.pushEnabled) append("FCM Push")
                                if (rule.whatsAppTemplateEnabled) append(" · WhatsApp Template")
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.TempleGold)
                        )
                    }
                    Switch(
                        checked = rule.enabled,
                        onCheckedChange = { onIntent(PbwaIntent.ToggleReminderRule(rule.id)) },
                        colors = pbwaSwitchColors()
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PbwaColors.WarmSurface)
                        .padding(10.dp)
                ) {
                    Text(
                        text = rule.messageTemplate,
                        style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.InkPlum)
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(eyebrow = r.logsEyebrow, title = r.logsTitle)
        }

        items(snapshot.reminderLogs, key = { it.id }) { log ->
            PbwaCard(cornerRadius = 18.dp, contentPadding = PaddingValues(13.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.memberName, style = MaterialTheme.typography.titleSmall)
                        Text("${log.ruleTitle} · ${log.channel}", style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            log.status,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PbwaColors.StatusActive,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        )
                        Text(log.sentAt, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
