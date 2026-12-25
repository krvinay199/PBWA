package com.pbwa.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.AppTab
import com.pbwa.app.domain.model.MembershipStatus
import com.pbwa.app.domain.usecase.FilterMembersUseCase
import com.pbwa.app.domain.usecase.formatInr
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaState
import com.pbwa.app.resources.Res
import com.pbwa.app.resources.pbwa_logo
import com.pbwa.app.theme.AlpanaMandalaWatermark
import com.pbwa.app.theme.KoraParTrim
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.BengaliText
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.KpiRingCard
import com.pbwa.app.ui.components.MockServerDebugCard
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton
import com.pbwa.app.ui.components.SectionHeader
import com.pbwa.app.ui.components.StatusBadge
import org.jetbrains.compose.resources.painterResource

@Composable
fun AdminDashboardScreen(
    state: PbwaState,
    onIntent: (PbwaIntent) -> Unit
) {
    val s = pbwaStrings
    val ad = s.adminStudio
    val members = state.snapshot.members
    val metrics = state.metrics
    val activeFilter = state.memberFilter
    val filterMembers = remember { FilterMembersUseCase() }
    val displayedMembers = remember(members, activeFilter) {
        filterMembers(members, "", activeFilter).sortedBy { it.daysUntilDue }
    }
    val total = metrics.totalMembers.coerceAtLeast(1).toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        // Royal Maroon Admin Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .background(
                        Brush.verticalGradient(listOf(PbwaColors.VelvetMaroon, PbwaColors.RoyalMaroon))
                    )
            ) {
                AlpanaMandalaWatermark(
                    modifier = Modifier.size(190.dp).align(Alignment.TopEnd).offset(x = 56.dp, y = (-30).dp),
                    color = PbwaColors.SoftGold,
                    alpha = 0.16f
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PbwaColors.PureWhite)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Image(
                                    painter = painterResource(Res.drawable.pbwa_logo),
                                    contentDescription = "PBWA",
                                    modifier = Modifier.height(20.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                EyebrowLabel(ad.eyebrow, color = PbwaColors.SoftGold)
                                BengaliText(ad.bengaliSubtitle, color = PbwaColors.BlushRose, fontSize = 11.5.sp)
                            }
                        }
                        Row {
                            IconButton(onClick = { onIntent(PbwaIntent.TogglePreviewAsMember) }) {
                                Icon(Icons.Outlined.Visibility, contentDescription = "Preview Member App", tint = PbwaColors.SoftGold)
                            }
                            IconButton(onClick = { onIntent(PbwaIntent.SignOut) }) {
                                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Sign Out", tint = PbwaColors.PureWhite.copy(alpha = 0.85f))
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = ad.title,
                        style = MaterialTheme.typography.headlineLarge.copy(color = PbwaColors.PureWhite)
                    )
                    Spacer(Modifier.height(12.dp))

                    // Revenue summary banner inside header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(PbwaColors.PureWhite.copy(alpha = 0.1f))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                ad.feesCollected,
                                style = MaterialTheme.typography.labelSmall.copy(color = PbwaColors.SoftGold)
                            )
                            Text(
                                "₹${formatInr(metrics.collectedInr)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PbwaColors.PureWhite
                                )
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                ad.pendingDues,
                                style = MaterialTheme.typography.labelSmall.copy(color = PbwaColors.BlushRose)
                            )
                            Text(
                                "₹${formatInr(metrics.pendingInr)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PbwaColors.SoftGold
                                )
                            )
                        }
                    }
                }
            }
            KoraParTrim()
        }

        // 2x2 KPI Ring Cards
        item {
            Spacer(Modifier.height(18.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiRingCard(
                        label = ad.totalMembers,
                        value = "${metrics.totalMembers}",
                        subtitle = ad.allRegistered,
                        progress = 1f,
                        accent = PbwaColors.RoyalMaroon,
                        isSelected = activeFilter == "All",
                        onClick = { onIntent(PbwaIntent.SelectMemberFilter("All")) },
                        modifier = Modifier.weight(1f)
                    )
                    KpiRingCard(
                        label = s.common.active,
                        value = "${metrics.activeCount}",
                        subtitle = ad.duesCleared,
                        progress = metrics.activeCount / total,
                        accent = PbwaColors.StatusActive,
                        isSelected = activeFilter == "Active",
                        onClick = { onIntent(PbwaIntent.SelectMemberFilter("Active")) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiRingCard(
                        label = s.common.expiringSoon,
                        value = "${metrics.expiringSoonCount}",
                        subtitle = ad.within30Days,
                        progress = metrics.expiringSoonCount / total,
                        accent = PbwaColors.StatusExpiring,
                        isSelected = activeFilter == "Expiring",
                        onClick = { onIntent(PbwaIntent.SelectMemberFilter("Expiring")) },
                        modifier = Modifier.weight(1f)
                    )
                    KpiRingCard(
                        label = s.common.inactive,
                        value = "${metrics.inactiveCount}",
                        subtitle = ad.overdueNew,
                        progress = metrics.inactiveCount / total,
                        accent = PbwaColors.StatusInactive,
                        isSelected = activeFilter == "Inactive",
                        onClick = { onIntent(PbwaIntent.SelectMemberFilter("Inactive")) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Visual Membership Breakdown Bar (scales cleanly from 8 to 800+ members)
        item {
            Spacer(Modifier.height(12.dp))
            PbwaCard(
                modifier = Modifier.padding(horizontal = 20.dp),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ad.collectionHealth,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PbwaColors.SubtlePlum,
                            letterSpacing = 1.sp
                        )
                    )
                    val totalDues = (metrics.collectedInr + metrics.pendingInr).coerceAtLeast(1)
                    val collectedPct = (metrics.collectedInr * 100) / totalDues
                    Text(
                        text = "$collectedPct${ad.collectedSuffix}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PbwaColors.StatusActive,
                            letterSpacing = 0.4.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PbwaColors.WarmSurface),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (metrics.activeCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(metrics.activeCount.toFloat())
                                .height(10.dp)
                                .background(PbwaColors.StatusActive)
                                .clickable { onIntent(PbwaIntent.SelectMemberFilter("Active")) }
                        )
                    }
                    if (metrics.expiringSoonCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(metrics.expiringSoonCount.toFloat())
                                .height(10.dp)
                                .background(PbwaColors.StatusExpiring)
                                .clickable { onIntent(PbwaIntent.SelectMemberFilter("Expiring")) }
                        )
                    }
                    if (metrics.inactiveCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(metrics.inactiveCount.toFloat())
                                .height(10.dp)
                                .background(PbwaColors.StatusInactive)
                                .clickable { onIntent(PbwaIntent.SelectMemberFilter("Inactive")) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendDot("Active (${metrics.activeCount})", PbwaColors.StatusActive)
                    LegendDot("Expiring (${metrics.expiringSoonCount})", PbwaColors.StatusExpiring)
                    LegendDot("Inactive (${metrics.inactiveCount})", PbwaColors.StatusInactive)
                }
            }
        }

        // Quick Actions
        item {
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PbwaPillButton(
                    text = ad.remindExpiring,
                    icon = Icons.Outlined.NotificationsActive,
                    onClick = { onIntent(PbwaIntent.TriggerReminderBlast) },
                    modifier = Modifier.weight(1f)
                )
                PbwaOutlinedPillButton(
                    text = ad.shareReport,
                    icon = Icons.Outlined.Share,
                    onClick = { onIntent(PbwaIntent.ShareSummaryReport) }
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAdminTile(
                    icon = Icons.Outlined.Campaign,
                    label = ad.postNotice,
                    onClick = { onIntent(PbwaIntent.Navigate(AppTab.ADMIN_CONTENT)) },
                    modifier = Modifier.weight(1f)
                )
                QuickAdminTile(
                    icon = Icons.Outlined.Event,
                    label = ad.addEvent,
                    onClick = { onIntent(PbwaIntent.Navigate(AppTab.ADMIN_CONTENT)) },
                    modifier = Modifier.weight(1f)
                )
                QuickAdminTile(
                    icon = Icons.Outlined.Visibility,
                    label = ad.memberView,
                    onClick = { onIntent(PbwaIntent.TogglePreviewAsMember) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Filtered member list driven by tapping KPI cards above
        item {
            Spacer(Modifier.height(22.dp))
            val sectionEyebrow = when (activeFilter) {
                "Active" -> ad.filteredCleared
                "Expiring" -> ad.filteredAction
                "Inactive" -> ad.filteredOverdue
                else -> ad.memberOverview
            }
            val sectionTitle = when (activeFilter) {
                "Active" -> "${ad.activeMembers} (${displayedMembers.size})"
                "Expiring" -> "${ad.expiringSoonMembers} (${displayedMembers.size})"
                "Inactive" -> "${ad.inactiveMembers} (${displayedMembers.size})"
                else -> "${ad.allMembers} (${displayedMembers.size})"
            }
            SectionHeader(
                eyebrow = sectionEyebrow,
                title = sectionTitle,
                actionLabel = ad.openDirectory,
                onAction = { onIntent(PbwaIntent.SelectMemberFilter(activeFilter, openDirectory = true)) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
        }

        items(displayedMembers.take(6), key = { it.id }) { member ->
            PbwaCard(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                contentPadding = PaddingValues(14.dp),
                onClick = { onIntent(PbwaIntent.SelectMemberFilter(activeFilter, openDirectory = true)) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadge(member.status)
                        Spacer(Modifier.height(4.dp))
                        Text(member.fullName, style = MaterialTheme.typography.titleMedium)
                        val detailText = when {
                            member.amountDueInr == 0 -> "Dues cleared · Renews ${member.nextDueDate}"
                            member.daysUntilDue < 0 -> "Overdue by ${-member.daysUntilDue}d · Due ₹${formatInr(member.amountDueInr)}"
                            else -> "Due in ${member.daysUntilDue}d (${member.nextDueDate}) · ₹${formatInr(member.amountDueInr)}"
                        }
                        val detailColor = when {
                            member.amountDueInr == 0 -> PbwaColors.StatusActive
                            member.daysUntilDue < 0 -> PbwaColors.StatusInactive
                            else -> PbwaColors.StatusExpiring
                        }
                        Text(
                            text = detailText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = detailColor,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(PbwaColors.StatusActiveBg)
                                .clickable { onIntent(PbwaIntent.ShareMemberWhatsApp(member)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.Chat,
                                contentDescription = "WhatsApp",
                                tint = PbwaColors.StatusActive,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(PbwaColors.BlushTint)
                                .clickable { onIntent(PbwaIntent.ShareMemberStatus(member)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Share,
                                contentDescription = "Share Status",
                                tint = PbwaColors.SindoorCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        if (displayedMembers.size > 6) {
            item {
                Spacer(Modifier.height(8.dp))
                PbwaOutlinedPillButton(
                    text = "${ad.viewAllPrefix} ${displayedMembers.size} ${ad.viewAllSuffix}",
                    onClick = { onIntent(PbwaIntent.SelectMemberFilter(activeFilter, openDirectory = true)) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                )
            }
        }

        item {
            Spacer(Modifier.height(14.dp))
            MockServerDebugCard(
                syncInfo = state.mockSync,
                onSync = { onIntent(PbwaIntent.SyncMockServer) },
                onReset = { onIntent(PbwaIntent.ResetMockServer) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }

    // Crisp status-bar backdrop prevents scrolled member cards from colliding with iOS/Android clock & icons
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(PbwaColors.VelvetMaroon.copy(alpha = 0.94f))
            .align(Alignment.TopCenter)
    )
    }
}

@Composable
private fun LegendDot(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = PbwaColors.MutedPlum,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun QuickAdminTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PbwaCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = PbwaColors.SindoorCrimson, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = PbwaColors.InkPlum,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}
