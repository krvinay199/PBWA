package com.pbwa.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.pbwa.app.data.repository.MockConnectionMode
import com.pbwa.app.data.repository.MockSyncInfo
import com.pbwa.app.domain.model.AppTab
import com.pbwa.app.domain.model.EventVisualKey
import com.pbwa.app.domain.model.HomeBannerSlide
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.model.MembershipStatus
import com.pbwa.app.domain.model.NoticeType
import com.pbwa.app.platform.PlatformBridge
import com.pbwa.app.platform.fetchRemoteImageBitmap
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import com.pbwa.app.resources.Res
import com.pbwa.app.resources.donate_qr
import com.pbwa.app.resources.gallery_pujo
import com.pbwa.app.resources.gallery_utsav
import com.pbwa.app.resources.hero_cultural
import com.pbwa.app.resources.hero_pujo
import com.pbwa.app.resources.hero_social
import com.pbwa.app.resources.pbwa_logo
import com.pbwa.app.domain.usecase.formatInr
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.theme.AlpanaMandalaWatermark
import com.pbwa.app.theme.KoraParTrim
import com.pbwa.app.theme.LocalBengaliFontFamily
import com.pbwa.app.theme.LotusGlyph
import com.pbwa.app.theme.PbwaColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

fun visualDrawableFor(key: EventVisualKey): DrawableResource = when (key) {
    EventVisualKey.PUJO -> Res.drawable.hero_pujo
    EventVisualKey.CULTURAL -> Res.drawable.hero_cultural
    EventVisualKey.SOCIAL -> Res.drawable.hero_social
    EventVisualKey.GALLERY_PUJO -> Res.drawable.gallery_pujo
    EventVisualKey.GALLERY_UTSAV -> Res.drawable.gallery_utsav
}

@Composable
fun EyebrowLabel(
    text: String,
    color: Color = PbwaColors.TempleGold,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(
            letterSpacing = 2.2.sp,
            fontWeight = FontWeight.SemiBold,
            color = color
        ),
        modifier = modifier
    )
}

@Composable
fun BengaliText(
    text: String,
    color: Color = PbwaColors.SindoorCrimson,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Medium,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        fontFamily = LocalBengaliFontFamily.current,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        textAlign = textAlign,
        modifier = modifier
    )
}

@Composable
fun PbwaCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = PbwaColors.HairlineBorder,
    backgroundColor: Color = PbwaColors.PureWhite,
    elevation: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val safeBg = if (backgroundColor.alpha < 1f) backgroundColor.compositeOver(PbwaColors.PureWhite) else backgroundColor
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = shape,
        color = safeBg,
        shadowElevation = elevation,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun PbwaPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = PbwaColors.SindoorCrimson,
    contentColor: Color = PbwaColors.PureWhite,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = PbwaColors.HairlineBorder,
            disabledContentColor = PbwaColors.SubtlePlum
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PbwaOutlinedPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    borderColor: Color = PbwaColors.SindoorCrimson,
    contentColor: Color = PbwaColors.SindoorCrimson,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(40.dp),
        border = BorderStroke(1.dp, if (enabled) borderColor else PbwaColors.HairlineBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor,
            disabledContentColor = PbwaColors.SubtlePlum
        ),
        contentPadding = PaddingValues(horizontal = 18.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StatusBadge(
    status: MembershipStatus,
    modifier: Modifier = Modifier
) {
    val (fg, bg) = when (status) {
        MembershipStatus.ACTIVE -> PbwaColors.StatusActive to PbwaColors.StatusActiveBg
        MembershipStatus.EXPIRING_SOON -> PbwaColors.StatusExpiring to PbwaColors.StatusExpiringBg
        MembershipStatus.INACTIVE -> PbwaColors.StatusInactive to PbwaColors.StatusInactiveBg
    }
    val s = pbwaStrings
    val statusText = when (status) {
        MembershipStatus.ACTIVE -> s.common.active
        MembershipStatus.EXPIRING_SOON -> s.common.expiringSoon
        MembershipStatus.INACTIVE -> s.common.inactive
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(fg))
            Spacer(Modifier.width(5.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.6.sp,
                    color = fg,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun NoticeTypeChip(type: NoticeType, modifier: Modifier = Modifier) {
    val (fg, bg) = when (type) {
        NoticeType.EVENT -> PbwaColors.SindoorCrimson to PbwaColors.BlushTint
        NoticeType.MEMBERSHIP_FEE -> PbwaColors.TempleGold to PbwaColors.GoldTint
        NoticeType.EXPIRY_ALERT -> PbwaColors.StatusInactive to PbwaColors.StatusInactiveBg
        NoticeType.GENERAL -> PbwaColors.MutedPlum to PbwaColors.WarmSurface
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = type.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.sp,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            EyebrowLabel(eyebrow)
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = PbwaColors.InkPlum
            )
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = PbwaColors.SindoorCrimson,
                    letterSpacing = 0.8.sp
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onAction() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

/**
 * Regal laal-paar & antique-gold PBWA Digital Membership Card.
 */
@Composable
fun DigitalMembershipCard(
    member: MemberRecord,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, shape, ambientColor = PbwaColors.RoyalMaroon.copy(alpha = 0.25f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(PbwaColors.RoyalMaroon, PbwaColors.SindoorCrimson, Color(0xFF5D1927))
                )
            )
            .border(1.2.dp, PbwaColors.TempleGold.copy(alpha = 0.65f), shape)
    ) {
        // Subtle Bengali alpana mandala watermark
        AlpanaMandalaWatermark(
            modifier = Modifier
                .size(190.dp)
                .align(Alignment.TopEnd)
                .offset(x = 58.dp, y = (-52).dp),
            color = PbwaColors.SoftGold,
            alpha = 0.20f
        )

        Column {
            // Top woven gold border stripe
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(PbwaColors.TempleGold, PbwaColors.SoftGold, PbwaColors.TempleGold)
                        )
                    )
            )

            Column(modifier = Modifier.padding(20.dp)) {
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
                                contentDescription = "PBWA Logo",
                                modifier = Modifier.height(22.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = pbwaStrings.membership.memberCardLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PbwaColors.SoftGold,
                                    letterSpacing = 2.sp
                                )
                            )
                            BengaliText(
                                text = pbwaStrings.common.bengaliMotto,
                                color = PbwaColors.PureWhite.copy(alpha = 0.9f),
                                fontSize = 11.sp
                            )
                        }
                    }
                    StatusBadge(status = member.status)
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = member.fullName,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = PbwaColors.PureWhite,
                        fontSize = 26.sp
                    )
                )
                Text(
                    text = member.membershipType,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = PbwaColors.BlushRose
                    )
                )

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = pbwaStrings.membership.memberIdLabel,
                            style = MaterialTheme.typography.labelSmall.copy(color = PbwaColors.SoftGold.copy(alpha = 0.85f))
                        )
                        Text(
                            text = member.id,
                            style = MaterialTheme.typography.titleSmall.copy(color = PbwaColors.PureWhite)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = pbwaStrings.membership.nextDueLabel,
                            style = MaterialTheme.typography.labelSmall.copy(color = PbwaColors.SoftGold.copy(alpha = 0.85f))
                        )
                        Text(
                            text = member.nextDueDate,
                            style = MaterialTheme.typography.titleSmall.copy(color = PbwaColors.PureWhite)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PbwaColors.PureWhite.copy(alpha = 0.12f))
                        .clickable { onShare() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (member.amountDueInr > 0) "${pbwaStrings.membership.pendingDuePrefix}${formatInr(member.amountDueInr)}"
                            else "${pbwaStrings.membership.allDuesClearedPrefix} ${member.joinedYear}",
                            style = MaterialTheme.typography.titleSmall.copy(color = PbwaColors.PureWhite, fontSize = 12.sp)
                        )
                        Text(
                            text = pbwaStrings.membership.tapToShareCard,
                            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.SoftGold)
                        )
                    }
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = "Share Status",
                        tint = PbwaColors.SoftGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            KoraParTrim(
                primaryColor = PbwaColors.VelvetMaroon,
                accentColor = PbwaColors.TempleGold,
                height = 7.dp
            )
        }
    }
}

@Composable
fun KpiRingCard(
    label: String,
    value: String,
    subtitle: String,
    progress: Float,
    accent: Color,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cardBg = if (isSelected) accent.copy(alpha = 0.08f).compositeOver(PbwaColors.PureWhite) else PbwaColors.PureWhite
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = shape,
        color = cardBg,
        shadowElevation = if (isSelected) 3.dp else 1.dp,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) accent else PbwaColors.HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Full-width top label prevents truncation ("TOTAL MEMBE…", "EXPIRING SOO…")
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isSelected) accent else PbwaColors.SubtlePlum,
                    letterSpacing = 1.sp,
                    fontSize = 10.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Use lining Montserrat digits so numerals sit evenly on baseline
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 26.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = PbwaColors.InkPlum
                        )
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = accent,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(42.dp)) {
                        val stroke = 4.5.dp.toPx()
                        drawArc(
                            color = accent.copy(alpha = 0.16f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round),
                            topLeft = Offset(stroke / 2, stroke / 2),
                            size = Size(size.width - stroke, size.height - stroke)
                        )
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = (progress.coerceIn(0.05f, 1f)) * 360f,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round),
                            topLeft = Offset(stroke / 2, stroke / 2),
                            size = Size(size.width - stroke, size.height - stroke)
                        )
                    }
                    Text(
                        text = "${(progress * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.sp,
                            fontSize = 9.5.sp,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

data class NavItem(
    val tab: AppTab,
    val label: String,
    val icon: ImageVector
)

@Composable
fun FloatingPbwaBottomBar(
    isAdminMode: Boolean,
    activeTab: AppTab,
    unreadNoticeCount: Int,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val nav = pbwaStrings.nav
    val items = if (isAdminMode) {
        listOf(
            NavItem(AppTab.ADMIN_DASHBOARD, nav.studio, Icons.Outlined.Dashboard),
            NavItem(AppTab.ADMIN_MEMBERS, nav.members, Icons.Outlined.Group),
            NavItem(AppTab.ADMIN_REMINDERS, nav.reminders, Icons.Outlined.NotificationsActive),
            NavItem(AppTab.ADMIN_CONTENT, nav.publish, Icons.Outlined.EditNote)
        )
    } else {
        listOf(
            NavItem(AppTab.HOME, nav.home, Icons.Outlined.Home),
            NavItem(AppTab.EVENTS, nav.events, Icons.Outlined.Event),
            NavItem(AppTab.SOUVENIR, nav.souvenir, Icons.Outlined.AutoStories),
            NavItem(AppTab.NOTICES, nav.notices, Icons.Outlined.Campaign),
            NavItem(AppTab.MEMBERSHIP, nav.card, Icons.Outlined.CardMembership)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(32.dp), ambientColor = PbwaColors.RoyalMaroon.copy(alpha = 0.16f)),
            shape = RoundedCornerShape(32.dp),
            color = if (isAdminMode) PbwaColors.RoyalMaroon else PbwaColors.PureWhite,
            border = BorderStroke(
                1.dp,
                if (isAdminMode) PbwaColors.TempleGold.copy(alpha = 0.4f) else PbwaColors.HairlineBorder
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = activeTab == item.tab
                    val activeBg = if (isAdminMode) PbwaColors.TempleGold.copy(alpha = 0.24f) else PbwaColors.BlushTint
                    val fg = when {
                        isAdminMode && selected -> PbwaColors.SoftGold
                        isAdminMode -> PbwaColors.PureWhite.copy(alpha = 0.72f)
                        selected -> PbwaColors.SindoorCrimson
                        else -> PbwaColors.SubtlePlum
                    }

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (selected) activeBg else Color.Transparent)
                            .clickable { onSelect(item.tab) }
                            .padding(horizontal = if (isAdminMode) 14.dp else 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box {
                            Icon(
                                item.icon,
                                contentDescription = item.label,
                                tint = fg,
                                modifier = Modifier.size(22.dp)
                            )
                            if (item.tab == AppTab.NOTICES && unreadNoticeCount > 0 && !isAdminMode) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                        .clip(CircleShape)
                                        .background(PbwaColors.SindoorCrimson)
                                        .border(1.dp, PbwaColors.PureWhite, CircleShape)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.5.sp,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = fg
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonateBottomSheet(
    phone: String,
    email: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current
    var copiedKey by remember { mutableStateOf<String?>(null) }

    val accountName = "Powai Bengali Welfare Association"
    val accountNumber = "246010100025407"
    val bankBranch = "Axis Bank Ltd, Hiranandani, Powai Branch"
    val ifscCode = "UTIB0000246"

    LaunchedEffect(copiedKey) {
        if (copiedKey != null) {
            delay(1800)
            copiedKey = null
        }
    }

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
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LotusGlyph(modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(6.dp))
            val d = pbwaStrings.donate
            EyebrowLabel(d.eyebrow)
            Text(
                text = d.title,
                style = MaterialTheme.typography.headlineLarge
            )
            BengaliText(d.bengaliSubtitle, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))

            PbwaCard(
                cornerRadius = 24.dp,
                borderColor = PbwaColors.TempleGold.copy(alpha = 0.45f),
                contentPadding = PaddingValues(12.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.donate_qr),
                    contentDescription = "PBWA Donation QR Code",
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = d.description,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            // Official Bank / NEFT / RTGS / IMPS Details from https://pbwa.in/donate/
            Spacer(Modifier.height(16.dp))
            PbwaCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                backgroundColor = PbwaColors.WarmSurface,
                borderColor = PbwaColors.TempleGold.copy(alpha = 0.4f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalance,
                        contentDescription = null,
                        tint = PbwaColors.SindoorCrimson,
                        modifier = Modifier.size(17.dp)
                    )
                    EyebrowLabel(d.bankEyebrow, color = PbwaColors.SindoorCrimson)
                }
                Spacer(Modifier.height(10.dp))

                BankDetailRow(label = d.accountNameLabel, value = accountName)
                Spacer(Modifier.height(8.dp))
                BankDetailRow(
                    label = d.accountNumberLabel,
                    value = accountNumber,
                    copied = copiedKey == "acct",
                    copiedLabel = d.copiedLabel,
                    onCopy = {
                        clipboard.setText(AnnotatedString(accountNumber))
                        copiedKey = "acct"
                    }
                )
                Spacer(Modifier.height(8.dp))
                BankDetailRow(label = d.bankBranchLabel, value = bankBranch)
                Spacer(Modifier.height(8.dp))
                BankDetailRow(
                    label = d.ifscLabel,
                    value = ifscCode,
                    copied = copiedKey == "ifsc",
                    copiedLabel = d.copiedLabel,
                    onCopy = {
                        clipboard.setText(AnnotatedString(ifscCode))
                        copiedKey = "ifsc"
                    }
                )
                Spacer(Modifier.height(12.dp))
                PbwaOutlinedPillButton(
                    text = d.shareBankDetails,
                    icon = Icons.Outlined.Share,
                    borderColor = PbwaColors.TempleGold,
                    contentColor = PbwaColors.RoyalMaroon,
                    onClick = {
                        PlatformBridge.shareText(
                            "PBWA Official Bank Details",
                            "Powai Bengali Welfare Association (PBWA)\n\nAccount Name: $accountName\nAccount No.: $accountNumber\nBank: $bankBranch\nIFSC Code: $ifscCode\n\nEligible for Section 80G tax exemption.\nhttps://pbwa.in/donate/"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Section 80G Tax Exemption Note
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PbwaColors.StatusActiveBg)
                    .border(1.dp, PbwaColors.StatusActive.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = PbwaColors.StatusActive,
                    modifier = Modifier.size(16.dp).padding(top = 1.dp)
                )
                Text(
                    text = d.taxExemptionNote,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = PbwaColors.StatusActive,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PbwaPillButton(
                    text = d.callDesk,
                    icon = Icons.Outlined.Phone,
                    onClick = { PlatformBridge.dialPhone(phone) },
                    modifier = Modifier.weight(1f)
                )
                PbwaOutlinedPillButton(
                    text = d.emailReceipt,
                    onClick = { PlatformBridge.sendEmail(email, "PBWA Donation Receipt", "Namaskar, I made a donation via the PBWA app.") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BankDetailRow(
    label: String,
    value: String,
    copied: Boolean = false,
    copiedLabel: String = "Copied",
    onCopy: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = PbwaColors.SubtlePlum,
                    letterSpacing = 0.6.sp,
                    fontSize = 9.5.sp
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = PbwaColors.InkPlum,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
        if (onCopy != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (copied) PbwaColors.StatusActiveBg else PbwaColors.PureWhite)
                    .border(
                        1.dp,
                        if (copied) PbwaColors.StatusActive.copy(alpha = 0.4f) else PbwaColors.HairlineBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onCopy() }
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                    contentDescription = if (copied) copiedLabel else "Copy",
                    tint = if (copied) PbwaColors.StatusActive else PbwaColors.SindoorCrimson,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (copied) copiedLabel else "Copy",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (copied) PbwaColors.StatusActive else PbwaColors.SindoorCrimson,
                        letterSpacing = 0.4.sp,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
fun AdminPreviewBanner(onExitPreview: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PbwaColors.VelvetMaroon)
            .clickable { onExitPreview() }
            .padding(horizontal = 16.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.AdminPanelSettings,
                contentDescription = null,
                tint = PbwaColors.SoftGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = pbwaStrings.common.previewingMemberApp,
                style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.PureWhite, fontWeight = FontWeight.SemiBold)
            )
        }
        Text(
            text = pbwaStrings.common.returnToAdmin,
            style = MaterialTheme.typography.labelSmall.copy(color = PbwaColors.SoftGold, letterSpacing = 1.sp)
        )
    }
}

/**
 * Smart countdown pill for opt-in Notice & Form deadlines:
 * - >= 24h left: calm `Xd Yh left` badge (refreshes every 60s, battery-friendly)
 * - < 24h left: live ticking `HH:MM:SS left` in urgent crimson (refreshes every 1s)
 * - Expired: `Closed`
 */
@Composable
fun CountdownTimerBadge(
    isoDate: String,
    modifier: Modifier = Modifier
) {
    val ap = pbwaStrings.adminPublish
    val targetMillis = remember(isoDate) {
        runCatching {
            val d = LocalDate.parse(isoDate.trim())
            LocalDateTime(d.year, d.monthNumber, d.dayOfMonth, 23, 59, 59)
                .toInstant(TimeZone.of("Asia/Kolkata"))
                .toEpochMilliseconds()
        }.getOrNull()
    } ?: return

    var remainingMillis by remember(targetMillis) {
        mutableLongStateOf((targetMillis - Clock.System.now().toEpochMilliseconds()).coerceAtLeast(0L))
    }

    LaunchedEffect(targetMillis) {
        while (true) {
            val left = (targetMillis - Clock.System.now().toEpochMilliseconds()).coerceAtLeast(0L)
            remainingMillis = left
            if (left <= 0L) break
            delay(if (left >= 86_400_000L) 60_000L else 1_000L)
        }
    }

    val isClosed = remainingMillis <= 0L
    val isUrgent = !isClosed && remainingMillis < 86_400_000L

    val text = when {
        isClosed -> ap.timerClosed
        remainingMillis >= 86_400_000L -> {
            val days = remainingMillis / 86_400_000L
            val hours = (remainingMillis % 86_400_000L) / 3_600_000L
            "${days}d ${hours}h ${ap.timerLeftSuffix}"
        }
        else -> {
            val hrs = (remainingMillis / 3_600_000L).toString().padStart(2, '0')
            val mins = ((remainingMillis % 3_600_000L) / 60_000L).toString().padStart(2, '0')
            val secs = ((remainingMillis % 60_000L) / 1_000L).toString().padStart(2, '0')
            "$hrs:$mins:$secs ${ap.timerLeftSuffix}"
        }
    }

    val fg = when {
        isClosed -> PbwaColors.StatusInactive
        isUrgent -> PbwaColors.SindoorCrimson
        else -> PbwaColors.StatusExpiring
    }
    val bg = when {
        isClosed -> PbwaColors.StatusInactiveBg
        isUrgent -> PbwaColors.BlushTint
        else -> PbwaColors.StatusExpiringBg
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Timer,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                color = fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

/**
 * Renders a [HomeBannerSlide]: tries the remote HTTPS URL when provided, and falls back
 * immediately to the bundled PBWA drawable so hero banners never flash blank.
 */
/**
 * High-contrast PBWA switch colors ensuring the circular thumb and track border
 * remain clearly visible in both ON and OFF states across light ivory/white surfaces.
 */
@Composable
fun pbwaSwitchColors(): SwitchColors = SwitchDefaults.colors(
    checkedThumbColor = PbwaColors.PureWhite,
    checkedTrackColor = PbwaColors.SindoorCrimson,
    checkedBorderColor = PbwaColors.SindoorCrimson,
    uncheckedThumbColor = PbwaColors.MutedPlum,
    uncheckedTrackColor = PbwaColors.WarmSurface,
    uncheckedBorderColor = PbwaColors.SubtlePlum.copy(alpha = 0.7f),
    disabledCheckedThumbColor = PbwaColors.PureWhite.copy(alpha = 0.7f),
    disabledCheckedTrackColor = PbwaColors.SindoorCrimson.copy(alpha = 0.35f),
    disabledUncheckedThumbColor = PbwaColors.SubtlePlum.copy(alpha = 0.5f),
    disabledUncheckedTrackColor = PbwaColors.WarmSurface,
    disabledUncheckedBorderColor = PbwaColors.HairlineBorder
)

@Composable
fun PbwaBannerSlideImage(
    slide: HomeBannerSlide,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val remoteUrl = slide.imageUrl?.trim().orEmpty()
    var remoteBitmap by remember(remoteUrl) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(remoteUrl) {
        if (remoteUrl.isNotBlank()) {
            remoteBitmap = fetchRemoteImageBitmap(remoteUrl)
        } else {
            remoteBitmap = null
        }
    }

    val bmp = remoteBitmap
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Image(
            painter = painterResource(visualDrawableFor(slide.visualKey)),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun MockServerDebugCard(
    syncInfo: MockSyncInfo,
    onSync: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (dotColor, statusLabel) = when (syncInfo.mode) {
        MockConnectionMode.LIVE -> PbwaColors.StatusActive to "LIVE"
        MockConnectionMode.SYNCING, MockConnectionMode.CONNECTING -> PbwaColors.TempleGold to "SYNCING"
        MockConnectionMode.OFFLINE_FALLBACK -> PbwaColors.StatusExpiring to "OFFLINE (LOCAL)"
    }
    PbwaCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        borderColor = dotColor.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            EyebrowLabel("Debug Mock Server", color = PbwaColors.TempleGold)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(dotColor.copy(alpha = 0.14f))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (syncInfo.lastSyncedAt.isNotBlank() && syncInfo.mode == MockConnectionMode.LIVE) {
                        "$statusLabel · ${syncInfo.lastSyncedAt}"
                    } else statusLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = dotColor,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = syncInfo.baseUrl,
            style = MaterialTheme.typography.titleSmall.copy(color = PbwaColors.RoyalMaroon)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = syncInfo.detail,
            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.MutedPlum),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PbwaPillButton(
                text = "Sync Now",
                icon = Icons.Outlined.Refresh,
                onClick = onSync,
                modifier = Modifier.weight(1f),
                containerColor = PbwaColors.RoyalMaroon
            )
            PbwaOutlinedPillButton(
                text = "Reset DB",
                icon = Icons.Outlined.RestartAlt,
                onClick = onReset,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
