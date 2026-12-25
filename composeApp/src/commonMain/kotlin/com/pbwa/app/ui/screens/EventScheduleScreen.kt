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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.model.ScheduleSlot
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.platform.PlatformBridge
import com.pbwa.app.theme.AlpanaMandalaWatermark
import com.pbwa.app.theme.KoraParTrim
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.BengaliText
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.PbwaCard

/**
 * Full-screen day-wise festival schedule (e.g., Shasthi → Dashami for Powai Sarvajanin Durgotsav).
 * Mounted as a root Surface overlay so returning preserves Events tab & scroll position.
 */
@Composable
fun EventScheduleScreen(
    event: EventItem,
    onBack: () -> Unit
) {
    val days = event.daySchedules
    var selectedDayIndex by remember(event.id) { mutableIntStateOf(0) }
    val activeDay = days.getOrNull(selectedDayIndex.coerceIn(0, (days.size - 1).coerceAtLeast(0)))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
            .navigationBarsPadding()
    ) {
        // Editorial Royal Maroon Header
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

                    if (activeDay != null) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PbwaColors.PureWhite.copy(alpha = 0.14f))
                                .border(1.dp, PbwaColors.SoftGold.copy(alpha = 0.5f), CircleShape)
                                .clickable {
                                    val shareBody = buildString {
                                        appendLine("${event.title} — ${activeDay.dayLabel} (${activeDay.bengaliDay})")
                                        appendLine("Venue: ${event.venue}")
                                        appendLine()
                                        activeDay.slots.forEach { slot ->
                                            appendLine("• ${slot.time} — ${slot.title}")
                                        }
                                        appendLine()
                                        appendLine("Timings indicative · https://pbwa.in/")
                                    }.trim()
                                    PlatformBridge.shareText("${event.title} (${activeDay.dayLabel})", shareBody)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = pbwaStrings.common.share,
                                tint = PbwaColors.SoftGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                EyebrowLabel("DAY-WISE SCHEDULE · ${days.size} DAYS", color = PbwaColors.SoftGold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = PbwaColors.PureWhite,
                        fontSize = 26.sp,
                        lineHeight = 30.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                BengaliText(event.bengaliSubtitle, color = PbwaColors.BlushRose, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = PbwaColors.SoftGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${event.dateDisplay} · ${event.venue}",
                        style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.PureWhite.copy(alpha = 0.85f)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        KoraParTrim()

        // Horizontal Day Selector Pills (Shasthi → Saptami → Ashtami → Navami → Dashami)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(PbwaColors.IvoryCanvas)
                .padding(vertical = 14.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(days) { idx, day ->
                val selected = idx == selectedDayIndex
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.PureWhite)
                        .border(
                            1.dp,
                            if (selected) PbwaColors.SindoorCrimson else PbwaColors.HairlineBorder,
                            RoundedCornerShape(18.dp)
                        )
                        .clickable { selectedDayIndex = idx }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day.dayLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    BengaliText(
                        text = day.bengaliDay,
                        color = if (selected) PbwaColors.SoftGold else PbwaColors.TempleGold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Day Slots Timeline
        if (activeDay != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${activeDay.dayLabel} · ${activeDay.dateDisplay}",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${activeDay.slots.size} events",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = PbwaColors.TempleGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                items(activeDay.slots) { slot ->
                    ScheduleSlotCard(slot)
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Timings are indicative until confirmed with the final PBWA panjika schedule.",
                        style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.SubtlePlum)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleSlotCard(slot: ScheduleSlot) {
    val (tagFg, tagBg) = when (slot.tag.lowercase()) {
        "highlight" -> PbwaColors.SindoorCrimson to PbwaColors.BlushTint
        "bhog" -> PbwaColors.StatusActive to PbwaColors.StatusActiveBg
        "cultural" -> PbwaColors.RoyalMaroon to PbwaColors.GoldTint
        "arati" -> PbwaColors.StatusExpiring to PbwaColors.StatusExpiringBg
        else -> PbwaColors.MutedPlum to PbwaColors.WarmSurface
    }

    PbwaCard(cornerRadius = 18.dp, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(82.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PbwaColors.RoyalMaroon)
                    .padding(horizontal = 6.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = slot.time,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PbwaColors.SoftGold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                if (slot.tag.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(tagBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = slot.tag.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = tagFg,
                                fontSize = 9.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    text = slot.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = PbwaColors.InkPlum,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                if (slot.bengaliTitle.isNotBlank()) {
                    BengaliText(slot.bengaliTitle, color = PbwaColors.TempleGold, fontSize = 12.sp)
                }
            }
        }
    }
}
