package com.pbwa.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.AppTab
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.model.EventVisualKey
import com.pbwa.app.domain.model.HomeBannerSlide
import com.pbwa.app.domain.model.InitiativeItem
import com.pbwa.app.domain.model.UserRole
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.platform.PlatformBridge
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaState
import com.pbwa.app.resources.Res
import com.pbwa.app.resources.hero_pujo
import com.pbwa.app.resources.pbwa_logo
import com.pbwa.app.theme.AlpanaDivider
import com.pbwa.app.theme.AlpanaMandalaWatermark
import com.pbwa.app.theme.KoraParTrim
import com.pbwa.app.theme.LotusGlyph
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.BengaliText
import com.pbwa.app.ui.components.DonateBottomSheet
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.NoticeTypeChip
import com.pbwa.app.ui.components.PbwaBannerSlideImage
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton
import com.pbwa.app.ui.components.SectionHeader
import com.pbwa.app.ui.components.visualDrawableFor
import org.jetbrains.compose.resources.painterResource

@Composable
fun HomeScreen(
    state: PbwaState,
    onIntent: (PbwaIntent) -> Unit
) {
    val s = pbwaStrings
    val h = s.home
    val session = state.session
    val snapshot = state.snapshot
    val config = snapshot.homeConfig
    val upcomingEvents = remember(snapshot.events) { snapshot.events.filter { !it.isPast } }
    val pastEvents = remember(snapshot.events) { snapshot.events.filter { it.isPast } }
    val pinnedNotice = remember(snapshot.notices) { snapshot.notices.firstOrNull { it.pinned } ?: snapshot.notices.firstOrNull() }
    var showDonateSheet by remember { mutableStateOf(false) }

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
        // 1. Editorial Hero Banner with Maa Durga photography, velvet maroon scrim & alpana watermark
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .clipToBounds()
            ) {
                val slides = remember(config.bannerSlides) {
                    config.bannerSlides.ifEmpty {
                        listOf(HomeBannerSlide(id = "default_pujo", visualKey = EventVisualKey.PUJO, label = "Durgotsav"))
                    }
                }
                val pagerState = rememberPagerState(pageCount = { slides.size })
                if (slides.size == 1) {
                    PbwaBannerSlideImage(
                        slide = slides.first(),
                        contentDescription = slides.first().label.ifBlank { "Powai Sarvajanin Durgotsav" },
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val slide = slides[page]
                        PbwaBannerSlideImage(
                            slide = slide,
                            contentDescription = slide.label.ifBlank { "PBWA Banner ${page + 1}" },
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    PbwaColors.VelvetMaroon.copy(alpha = 0.62f),
                                    PbwaColors.RoyalMaroon.copy(alpha = 0.68f),
                                    PbwaColors.VelvetMaroon.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                if (slides.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(slides.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .size(width = if (selected) 18.dp else 6.dp, height = 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (selected) PbwaColors.SoftGold
                                        else PbwaColors.PureWhite.copy(alpha = 0.45f)
                                    )
                            )
                        }
                    }
                }
                AlpanaMandalaWatermark(
                    modifier = Modifier
                        .size(230.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 64.dp, y = 40.dp),
                    color = PbwaColors.SoftGold,
                    alpha = 0.16f
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top bar with authentic PBWA wordmark badge & Sign In / Role chip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(PbwaColors.PureWhite)
                                .padding(horizontal = 11.dp, vertical = 5.dp)
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.pbwa_logo),
                                contentDescription = "PBWA Logo",
                                modifier = Modifier.height(26.dp),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = PbwaColors.PureWhite.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, PbwaColors.SoftGold.copy(alpha = 0.55f)),
                            modifier = Modifier.clickable {
                                if (session.role == UserRole.GUEST) onIntent(PbwaIntent.OpenAuth)
                                else onIntent(PbwaIntent.Navigate(AppTab.MEMBERSHIP))
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (session.role == UserRole.ADMIN) Icons.Outlined.AdminPanelSettings
                                    else Icons.AutoMirrored.Outlined.Login,
                                    contentDescription = null,
                                    tint = PbwaColors.SoftGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when (session.role) {
                                        UserRole.GUEST -> h.signInCta
                                        UserRole.MEMBER -> session.displayName.substringBefore(" ").uppercase()
                                        UserRole.ADMIN -> h.adminBadge
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PbwaColors.PureWhite,
                                        letterSpacing = 1.sp
                                    )
                                )
                            }
                        }
                    }

                    // Bottom hero typography
                    Column {
                        BengaliText(
                            text = "${h.greetingPrefix} ${config.bengaliMotto}",
                            color = PbwaColors.SoftGold,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        EyebrowLabel(config.motto, color = PbwaColors.BlushRose)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = config.heroTitle,
                            style = MaterialTheme.typography.displayLarge.copy(
                                color = PbwaColors.PureWhite,
                                fontSize = 35.sp,
                                lineHeight = 38.sp
                            )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = config.heroSubtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = PbwaColors.PureWhite.copy(alpha = 0.86f)
                            )
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PbwaPillButton(
                                text = h.exploreEvents,
                                containerColor = PbwaColors.SindoorCrimson,
                                onClick = { onIntent(PbwaIntent.Navigate(AppTab.EVENTS)) }
                            )
                            PbwaOutlinedPillButton(
                                text = h.donate,
                                icon = Icons.Outlined.VolunteerActivism,
                                borderColor = PbwaColors.SoftGold,
                                contentColor = PbwaColors.SoftGold,
                                onClick = { showDonateSheet = true }
                            )
                        }
                    }
                }
            }
            KoraParTrim()
        }

        // 2. Next Major Event Countdown Card (Durgotsav)
        item {
            Spacer(Modifier.height(18.dp))
            PbwaCard(
                modifier = Modifier.padding(horizontal = 20.dp),
                cornerRadius = 22.dp,
                borderColor = PbwaColors.TempleGold.copy(alpha = 0.4f),
                backgroundColor = PbwaColors.PureWhite,
                onClick = { onIntent(PbwaIntent.Navigate(AppTab.EVENTS)) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        EyebrowLabel(h.nextFlagshipEyebrow)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = config.nextMajorEventName,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                            color = PbwaColors.InkPlum
                        )
                        Text(
                            text = config.nextMajorEventSubtitle,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(PbwaColors.RoyalMaroon)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${config.daysToMajorEvent}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = PbwaColors.SoftGold,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = h.daysLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PbwaColors.PureWhite,
                                    letterSpacing = 1.4.sp,
                                    fontSize = 9.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // 3. Pinned Notice Ribbon
        if (pinnedNotice != null) {
            item {
                Spacer(Modifier.height(14.dp))
                PbwaCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    backgroundColor = PbwaColors.BlushTint,
                    borderColor = PbwaColors.BlushRose.copy(alpha = 0.6f),
                    cornerRadius = 18.dp,
                    onClick = { onIntent(PbwaIntent.Navigate(AppTab.NOTICES)) },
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
                            Icon(Icons.Outlined.Campaign, contentDescription = null, tint = PbwaColors.PureWhite, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            NoticeTypeChip(pinnedNotice.type)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = pinnedNotice.title,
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
        }

        // 4. Upcoming Events Carousel (Published by Admin)
        item {
            Spacer(Modifier.height(24.dp))
            SectionHeader(
                eyebrow = h.upcomingEyebrow,
                title = h.upcomingTitle,
                actionLabel = h.seeAll,
                onAction = { onIntent(PbwaIntent.Navigate(AppTab.EVENTS)) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(upcomingEvents, key = { it.id }) { event ->
                    HomeEventCarouselCard(
                        event = event,
                        onClick = { onIntent(PbwaIntent.Navigate(AppTab.EVENTS)) }
                    )
                }
            }
        }

        // 5. Past Events Highlights
        item {
            Spacer(Modifier.height(26.dp))
            SectionHeader(
                eyebrow = h.pastEyebrow,
                title = h.pastTitle,
                actionLabel = h.archive,
                onAction = { onIntent(PbwaIntent.Navigate(AppTab.EVENTS)) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(pastEvents, key = { it.id }) { event ->
                    HomeEventCarouselCard(
                        event = event,
                        onClick = { onIntent(PbwaIntent.Navigate(AppTab.EVENTS)) }
                    )
                }
            }
        }

        // 6. Social & Cultural Initiatives (from pbwa.in)
        item {
            Spacer(Modifier.height(26.dp))
            AlpanaDivider(modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(18.dp))
            SectionHeader(
                eyebrow = h.pillarsEyebrow,
                title = h.pillarsTitle,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                config.initiatives.forEach { item ->
                    InitiativeCard(item)
                }
            }
        }

        // 7. Social Media Handles Rail (editable by Admin)
        item {
            Spacer(Modifier.height(26.dp))
            SectionHeader(
                eyebrow = h.socialEyebrow,
                title = h.socialTitle,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
            val links = config.socialLinks
            val socials = listOf(
                Triple(h.instagram, "@powaibengali...", links.instagram),
                Triple(h.facebook, "fb/pbwaofficial", links.facebook),
                Triple(h.youtube, "PBWA Channel", links.youtube),
                Triple(h.twitter, "@pbwadurgapujo", links.twitter),
                Triple(h.linkedin, "pbwamumbai", links.linkedin),
                Triple(h.website, "pbwa.in", links.website)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(socials) { (name, handle, url) ->
                    PbwaCard(
                        modifier = Modifier.width(146.dp),
                        cornerRadius = 18.dp,
                        onClick = { PlatformBridge.openUrl(url) },
                        contentPadding = PaddingValues(13.dp)
                    ) {
                        Icon(
                            imageVector = if (name == "YouTube") Icons.Outlined.PlayCircle else Icons.Outlined.Public,
                            contentDescription = null,
                            tint = PbwaColors.SindoorCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            handle,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 7b. About PBWA & NGO Partners + Media & Gallery Links (lightweight links out to pbwa.in)
        item {
            Spacer(Modifier.height(24.dp))
            SectionHeader(
                eyebrow = "Est. 2006 · Registered Trust",
                title = "About PBWA & Partners",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(10.dp))
            PbwaCard(
                modifier = Modifier.padding(horizontal = 20.dp),
                cornerRadius = 22.dp,
                borderColor = PbwaColors.TempleGold.copy(alpha = 0.35f)
            ) {
                Text(
                    text = "Founded in 2006 by Powai residents, PBWA is a Section 80G charitable trust uniting culture, heritage, and year-round social welfare through Powai Sarvajanin Durgotsav, Mission Swayam Siddha & Project WASH.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                EyebrowLabel("NGO Partners", color = PbwaColors.TempleGold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(
                        listOf(
                            "Vatsalya Trust",
                            "MBA Foundation",
                            "Helen Keller Institute",
                            "Bharat Sevashram Sangha"
                        )
                    ) { partner ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(PbwaColors.GoldTint)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = partner,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = PbwaColors.InkPlum,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                PbwaOutlinedPillButton(
                    text = "About Us on pbwa.in",
                    icon = Icons.Outlined.Public,
                    borderColor = PbwaColors.TempleGold,
                    contentColor = PbwaColors.RoyalMaroon,
                    onClick = { PlatformBridge.openUrl("https://pbwa.in/about-us/") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PbwaCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 18.dp,
                    onClick = { PlatformBridge.openUrl("https://pbwa.in/gallery/") },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = null,
                        tint = PbwaColors.SindoorCrimson,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Gallery", style = MaterialTheme.typography.titleSmall)
                    Text("pbwa.in/gallery", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                PbwaCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 18.dp,
                    onClick = { PlatformBridge.openUrl("https://pbwa.in/media/") },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Newspaper,
                        contentDescription = null,
                        tint = PbwaColors.TempleGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Media & Press", style = MaterialTheme.typography.titleSmall)
                    Text("pbwa.in/media", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // 8. Heritage Contact Footer
        item {
            Spacer(Modifier.height(26.dp))
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(PbwaColors.VelvetMaroon)
            ) {
                AlpanaMandalaWatermark(
                    modifier = Modifier.size(160.dp).align(Alignment.TopEnd).offset(x = 50.dp, y = (-40).dp),
                    color = PbwaColors.TempleGold,
                    alpha = 0.14f
                )
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LotusGlyph(modifier = Modifier.size(20.dp), petalColor = PbwaColors.SoftGold, bindiColor = PbwaColors.BlushRose)
                        Spacer(Modifier.width(8.dp))
                        EyebrowLabel(h.officeEyebrow, color = PbwaColors.SoftGold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = config.orgName,
                        style = MaterialTheme.typography.headlineMedium.copy(color = PbwaColors.PureWhite)
                    )
                    BengaliText(s.common.orgBengaliName, color = PbwaColors.BlushRose, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    FooterInfoRow(Icons.Outlined.LocationOn, config.officeAddress) {}
                    Spacer(Modifier.height(8.dp))
                    FooterInfoRow(Icons.Outlined.Phone, config.phone) { PlatformBridge.dialPhone(config.phone) }
                    Spacer(Modifier.height(8.dp))
                    FooterInfoRow(Icons.Outlined.Email, config.email) {
                        PlatformBridge.sendEmail(config.email, "Inquiry from PBWA App", "")
                    }
                    Spacer(Modifier.height(14.dp))
                    PbwaPillButton(
                        text = "Send Inquiry / Contact Us",
                        icon = Icons.Outlined.Email,
                        containerColor = PbwaColors.SindoorCrimson,
                        onClick = { onIntent(PbwaIntent.OpenContactSheet) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    KoraParTrim(primaryColor = PbwaColors.RoyalMaroon, accentColor = PbwaColors.TempleGold, height = 6.dp)
                }
            }
        }
    }

    // Status-bar scrim so scrolled content never collides with iOS/Android clock & icons
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(PbwaColors.VelvetMaroon.copy(alpha = 0.88f))
            .align(Alignment.TopCenter)
    )
    }

    if (showDonateSheet) {
        DonateBottomSheet(
            phone = config.phone,
            email = config.email,
            onDismiss = { showDonateSheet = false }
        )
    }
}

@Composable
private fun HomeEventCarouselCard(
    event: EventItem,
    onClick: () -> Unit
) {
    PbwaCard(
        modifier = Modifier.width(248.dp),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(0.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
        ) {
            Image(
                painter = painterResource(visualDrawableFor(event.visualKey)),
                contentDescription = event.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, PbwaColors.VelvetMaroon.copy(alpha = 0.72f))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .padding(10.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (event.isPast) PbwaColors.VelvetMaroon.copy(alpha = 0.85f)
                        else PbwaColors.SindoorCrimson
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (event.isPast) pbwaStrings.home.pastEventBadge else event.category.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PbwaColors.PureWhite,
                        letterSpacing = 1.sp,
                        fontSize = 9.5.sp
                    )
                )
            }
            BengaliText(
                text = event.bengaliSubtitle,
                color = PbwaColors.SoftGold,
                fontSize = 11.5.sp,
                modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
            )
        }
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = PbwaColors.TempleGold, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text(event.dateDisplay, style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.MutedPlum))
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = PbwaColors.SubtlePlum, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    event.venue,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun InitiativeCard(item: InitiativeItem) {
    PbwaCard(
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(visualDrawableFor(item.visualKey)),
                contentDescription = item.title,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                BengaliText(item.bengaliTag, color = PbwaColors.TempleGold, fontSize = 11.5.sp)
                Text(item.title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp))
                Text(
                    item.summary,
                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.MutedPlum),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FooterInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = PbwaColors.SoftGold, modifier = Modifier.size(16.dp).padding(top = 2.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                color = PbwaColors.PureWhite.copy(alpha = 0.85f),
                fontWeight = FontWeight.Normal
            )
        )
    }
}
