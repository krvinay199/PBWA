package com.pbwa.app.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.usecase.FilterEventsUseCase
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.platform.PlatformBridge
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaState
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.BengaliText
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton
import com.pbwa.app.ui.components.visualDrawableFor
import org.jetbrains.compose.resources.painterResource

@Composable
fun EventsScreen(
    state: PbwaState,
    onIntent: (PbwaIntent) -> Unit
) {
    val s = pbwaStrings
    val e = s.events
    val events = state.snapshot.events
    val filterEvents = remember { FilterEventsUseCase() }
    var filter by remember { mutableStateOf("All") }
    val customTypes = remember(events) {
        events.mapNotNull { it.customTypeLabel?.trim()?.takeIf(String::isNotBlank) }
            .distinctBy { it.lowercase() }
    }
    val filterPairs = remember(e, customTypes) {
        listOf(
            "All" to e.filterAll,
            "Upcoming" to e.filterUpcoming,
            "Past" to e.filterPast,
            "Cultural" to e.filterCultural,
            "Social" to e.filterSocial
        ) + customTypes.map { it to it }
    }

    val filtered = remember(events, filter) {
        filterEvents(events, filter)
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
                EyebrowLabel(e.eyebrow)
                Text(
                    text = e.title,
                    style = MaterialTheme.typography.displayMedium
                )
                BengaliText(e.bengaliSubtitle, fontSize = 13.5.sp)
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterPairs) { (key, label) ->
                    val selected = filter == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.PureWhite)
                            .border(
                                1.dp,
                                if (selected) PbwaColors.SindoorCrimson else PbwaColors.HairlineBorder,
                                RoundedCornerShape(30.dp)
                            )
                            .clickable { filter = key }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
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

        items(filtered, key = { it.id }) { event ->
            EventFeedCard(
                event = event,
                onRsvp = { onIntent(PbwaIntent.ToggleEventRsvp(event.id)) },
                onViewSchedule = { onIntent(PbwaIntent.OpenEventSchedule(event.id)) },
                onShare = {
                    PlatformBridge.shareText(
                        event.title,
                        "নমস্কার! Join PBWA for ${event.title} (${event.bengaliSubtitle})\n📅 ${event.dateDisplay} · ${event.timeDisplay}\n📍 ${event.venue}\n\nMore at https://pbwa.in/"
                    )
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun EventFeedCard(
    event: EventItem,
    onRsvp: () -> Unit,
    onViewSchedule: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    PbwaCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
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
                            listOf(Color.Transparent, PbwaColors.VelvetMaroon.copy(alpha = 0.78f))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (event.isPast) PbwaColors.VelvetMaroon else PbwaColors.SindoorCrimson)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = event.customTypeLabel?.takeIf { it.isNotBlank() }?.uppercase()
                        ?: if (event.isPast) pbwaStrings.events.pastEventBadge else event.category.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(color = PbwaColors.PureWhite, letterSpacing = 1.sp)
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                BengaliText(event.bengaliSubtitle, color = PbwaColors.SoftGold, fontSize = 12.5.sp)
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.headlineMedium.copy(color = PbwaColors.PureWhite)
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MetaItem(Icons.Outlined.CalendarMonth, event.dateDisplay)
                MetaItem(Icons.Outlined.Schedule, event.timeDisplay)
            }
            Spacer(Modifier.height(4.dp))
            MetaItem(Icons.Outlined.LocationOn, event.venue)
            Spacer(Modifier.height(10.dp))
            Text(event.description, style = MaterialTheme.typography.bodyMedium)

            if (event.highlights.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(event.highlights) { h ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(PbwaColors.GoldTint)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = h,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = PbwaColors.InkPlum,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }

            if (event.daySchedules.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                PbwaOutlinedPillButton(
                    text = "Day-wise Schedule (${event.daySchedules.size} Days)",
                    icon = Icons.Outlined.CalendarMonth,
                    borderColor = PbwaColors.TempleGold,
                    contentColor = PbwaColors.RoyalMaroon,
                    onClick = onViewSchedule,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(if (event.daySchedules.isNotEmpty()) 10.dp else 14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!event.isPast) {
                    PbwaPillButton(
                        text = if (event.isRsvpedByUser) "${pbwaStrings.events.goingPrefix} (${event.rsvpCount})" else "${pbwaStrings.events.rsvpPrefix} (${event.rsvpCount})",
                        icon = if (event.isRsvpedByUser) Icons.Outlined.CheckCircle else null,
                        containerColor = if (event.isRsvpedByUser) PbwaColors.StatusActive else PbwaColors.SindoorCrimson,
                        onClick = onRsvp,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(30.dp))
                            .background(PbwaColors.WarmSurface)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${event.rsvpCount}${pbwaStrings.events.attendedSuffix}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 0.6.sp,
                                color = PbwaColors.MutedPlum
                            )
                        )
                    }
                }
                PbwaOutlinedPillButton(
                    text = pbwaStrings.common.share,
                    icon = Icons.Outlined.Share,
                    onClick = onShare
                )
            }
        }
    }
}

@Composable
private fun MetaItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = PbwaColors.TempleGold, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.MutedPlum, fontWeight = FontWeight.Medium))
    }
}
