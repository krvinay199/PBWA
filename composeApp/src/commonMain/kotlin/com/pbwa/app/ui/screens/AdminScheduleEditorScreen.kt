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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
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
import com.pbwa.app.domain.model.FestivalDaySchedule
import com.pbwa.app.domain.model.ScheduleSlot
import com.pbwa.app.domain.usecase.FormValidation
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.theme.AlpanaMandalaWatermark
import com.pbwa.app.theme.KoraParTrim
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton

private val scheduleTags = listOf("Ritual", "Bhog", "Arati", "Cultural", "Highlight", "Procession", "Community")

/**
 * Full-screen Admin editor for managing per-day festival schedules (e.g., Shasthi → Dashami).
 * Saving updates `event.daySchedules` immediately in the Events Day-wise Schedule screen.
 */
@Composable
fun AdminScheduleEditorScreen(
    event: EventItem,
    onBack: () -> Unit,
    onSave: (List<FestivalDaySchedule>) -> Unit
) {
    val days = remember(event.id) {
        mutableStateListOf<FestivalDaySchedule>().apply {
            if (event.daySchedules.isNotEmpty()) {
                addAll(event.daySchedules)
            } else {
                add(
                    FestivalDaySchedule(
                        dayLabel = "Day 1",
                        bengaliDay = "দিন ১",
                        dateDisplay = "Day 1",
                        slots = listOf(ScheduleSlot("09:00 AM", "Opening Ceremony", "", "Highlight"))
                    )
                )
            }
        }
    }
    var selectedDayIndex by remember(event.id) { mutableIntStateOf(0) }
    val safeIndex = selectedDayIndex.coerceIn(0, (days.size - 1).coerceAtLeast(0))
    val activeDay = days.getOrNull(safeIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .background(Brush.verticalGradient(listOf(PbwaColors.VelvetMaroon, PbwaColors.RoyalMaroon)))
        ) {
            AlpanaMandalaWatermark(
                modifier = Modifier.size(170.dp).align(Alignment.TopEnd).offset(x = 50.dp, y = (-24).dp),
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
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(PbwaColors.SindoorCrimson)
                            .border(1.dp, PbwaColors.SoftGold.copy(alpha = 0.65f), RoundedCornerShape(30.dp))
                            .clickable {
                                val cleaned = days.mapNotNull { day ->
                                    val cleanLabel = FormValidation.collapseSpaces(day.dayLabel)
                                    val cleanSlots = day.slots.mapNotNull { slot ->
                                        val t = FormValidation.collapseSpaces(slot.time)
                                        val title = FormValidation.collapseSpaces(slot.title)
                                        if (t.isEmpty() || title.isEmpty()) null
                                        else slot.copy(
                                            time = t.take(20),
                                            title = title.take(80),
                                            bengaliTitle = FormValidation.collapseSpaces(slot.bengaliTitle).take(80)
                                        )
                                    }
                                    if (cleanLabel.isEmpty()) null
                                    else day.copy(
                                        dayLabel = cleanLabel.take(30),
                                        bengaliDay = FormValidation.collapseSpaces(day.bengaliDay).take(30),
                                        dateDisplay = FormValidation.collapseSpaces(day.dateDisplay).ifBlank { cleanLabel }.take(30),
                                        slots = cleanSlots
                                    )
                                }
                                onSave(cleaned)
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = PbwaColors.SoftGold, modifier = Modifier.size(16.dp))
                        Text(
                            "Save",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PbwaColors.PureWhite,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                EyebrowLabel("ADMIN SCHEDULE BUILDER", color = PbwaColors.SoftGold)
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = PbwaColors.PureWhite,
                        fontSize = 24.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${days.size} ${if (days.size == 1) "day" else "days"} configured · Changes reflect live in Events",
                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.PureWhite.copy(alpha = 0.8f))
                )
            }
        }
        KoraParTrim()

        // Day selector row + Add Day button
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(PbwaColors.IvoryCanvas)
                .padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            itemsIndexed(days) { idx, day ->
                val selected = idx == safeIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.PureWhite)
                        .border(
                            1.dp,
                            if (selected) PbwaColors.SindoorCrimson else PbwaColors.HairlineBorder,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { selectedDayIndex = idx }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = day.dayLabel.ifBlank { "Day ${idx + 1}" },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(PbwaColors.GoldTint)
                        .border(1.dp, PbwaColors.TempleGold, RoundedCornerShape(20.dp))
                        .clickable {
                            val nextNum = days.size + 1
                            days.add(
                                FestivalDaySchedule(
                                    dayLabel = "Day $nextNum",
                                    bengaliDay = "দিন $nextNum",
                                    dateDisplay = "Day $nextNum",
                                    slots = listOf(ScheduleSlot("10:00 AM", "New Program", "", "Cultural"))
                                )
                            )
                            selectedDayIndex = days.lastIndex
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = PbwaColors.RoyalMaroon, modifier = Modifier.size(14.dp))
                        Text(
                            "Add Day",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = PbwaColors.RoyalMaroon,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        if (activeDay != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Day metadata card
                item {
                    PbwaCard(cornerRadius = 20.dp, contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EyebrowLabel("DAY ${safeIndex + 1} DETAILS", color = PbwaColors.SindoorCrimson)
                            if (days.size > 1) {
                                IconButton(
                                    onClick = {
                                        days.removeAt(safeIndex)
                                        selectedDayIndex = (safeIndex - 1).coerceAtLeast(0)
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove Day", tint = PbwaColors.StatusInactive, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactEditorField(
                                value = activeDay.dayLabel,
                                onValueChange = { days[safeIndex] = activeDay.copy(dayLabel = it.take(30)) },
                                label = "Day Name",
                                modifier = Modifier.weight(1f)
                            )
                            CompactEditorField(
                                value = activeDay.bengaliDay,
                                onValueChange = { days[safeIndex] = activeDay.copy(bengaliDay = it.take(30)) },
                                label = "Bengali",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        CompactEditorField(
                            value = activeDay.dateDisplay,
                            onValueChange = { days[safeIndex] = activeDay.copy(dateDisplay = it.take(30)) },
                            label = "Display Date (e.g., 12 Oct or Day 3)"
                        )
                    }
                }

                // Editable Time Slots
                itemsIndexed(activeDay.slots) { slotIdx, slot ->
                    PbwaCard(
                        cornerRadius = 18.dp,
                        borderColor = PbwaColors.TempleGold.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EyebrowLabel("SLOT ${slotIdx + 1}", color = PbwaColors.TempleGold)
                            Row {
                                IconButton(
                                    onClick = {
                                        if (slotIdx > 0) {
                                            val list = activeDay.slots.toMutableList()
                                            val tmp = list[slotIdx - 1]
                                            list[slotIdx - 1] = list[slotIdx]
                                            list[slotIdx] = tmp
                                            days[safeIndex] = activeDay.copy(slots = list)
                                        }
                                    },
                                    enabled = slotIdx > 0,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move Up", tint = if (slotIdx > 0) PbwaColors.MutedPlum else PbwaColors.HairlineBorder, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = {
                                        if (slotIdx < activeDay.slots.lastIndex) {
                                            val list = activeDay.slots.toMutableList()
                                            val tmp = list[slotIdx + 1]
                                            list[slotIdx + 1] = list[slotIdx]
                                            list[slotIdx] = tmp
                                            days[safeIndex] = activeDay.copy(slots = list)
                                        }
                                    },
                                    enabled = slotIdx < activeDay.slots.lastIndex,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move Down", tint = if (slotIdx < activeDay.slots.lastIndex) PbwaColors.MutedPlum else PbwaColors.HairlineBorder, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = {
                                        val list = activeDay.slots.toMutableList()
                                        list.removeAt(slotIdx)
                                        days[safeIndex] = activeDay.copy(slots = list)
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete Slot", tint = PbwaColors.StatusInactive, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactEditorField(
                                value = slot.time,
                                onValueChange = {
                                    val list = activeDay.slots.toMutableList()
                                    list[slotIdx] = slot.copy(time = it.take(20))
                                    days[safeIndex] = activeDay.copy(slots = list)
                                },
                                label = "Time",
                                modifier = Modifier.weight(0.95f)
                            )
                            CompactEditorField(
                                value = slot.title,
                                onValueChange = {
                                    val list = activeDay.slots.toMutableList()
                                    list[slotIdx] = slot.copy(title = it.take(80))
                                    days[safeIndex] = activeDay.copy(slots = list)
                                },
                                label = "Event Title",
                                modifier = Modifier.weight(1.4f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        CompactEditorField(
                            value = slot.bengaliTitle,
                            onValueChange = {
                                val list = activeDay.slots.toMutableList()
                                list[slotIdx] = slot.copy(bengaliTitle = it.take(80))
                                days[safeIndex] = activeDay.copy(slots = list)
                            },
                            label = "Bengali Subtitle (optional)"
                        )
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = PbwaColors.HairlineBorder)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(scheduleTags) { tag ->
                                val selected = slot.tag.equals(tag, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) PbwaColors.SindoorCrimson else PbwaColors.WarmSurface)
                                        .border(1.dp, if (selected) PbwaColors.SindoorCrimson else PbwaColors.HairlineBorder, RoundedCornerShape(16.dp))
                                        .clickable {
                                            val list = activeDay.slots.toMutableList()
                                            list[slotIdx] = slot.copy(tag = tag)
                                            days[safeIndex] = activeDay.copy(slots = list)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (selected) PbwaColors.PureWhite else PbwaColors.InkPlum,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // + Add Time Slot
                item {
                    PbwaOutlinedPillButton(
                        text = "Add Time Slot",
                        icon = Icons.Outlined.Add,
                        borderColor = PbwaColors.TempleGold,
                        contentColor = PbwaColors.RoyalMaroon,
                        onClick = {
                            val list = activeDay.slots.toMutableList()
                            list.add(ScheduleSlot("07:00 PM", "", "", "Ritual"))
                            days[safeIndex] = activeDay.copy(slots = list)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    PbwaPillButton(
                        text = "Save Day-wise Schedule",
                        icon = Icons.Outlined.Check,
                        onClick = {
                            val cleaned = days.mapNotNull { day ->
                                val cleanLabel = FormValidation.collapseSpaces(day.dayLabel)
                                val cleanSlots = day.slots.mapNotNull { slot ->
                                    val t = FormValidation.collapseSpaces(slot.time)
                                    val title = FormValidation.collapseSpaces(slot.title)
                                    if (t.isEmpty() || title.isEmpty()) null
                                    else slot.copy(
                                        time = t.take(20),
                                        title = title.take(80),
                                        bengaliTitle = FormValidation.collapseSpaces(slot.bengaliTitle).take(80)
                                    )
                                }
                                if (cleanLabel.isEmpty()) null
                                else day.copy(
                                    dayLabel = cleanLabel.take(30),
                                    bengaliDay = FormValidation.collapseSpaces(day.bengaliDay).take(30),
                                    dateDisplay = FormValidation.collapseSpaces(day.dateDisplay).ifBlank { cleanLabel }.take(30),
                                    slots = cleanSlots
                                )
                            }
                            onSave(cleaned)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactEditorField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PbwaColors.SindoorCrimson,
            unfocusedBorderColor = PbwaColors.HairlineBorder,
            focusedLabelColor = PbwaColors.SindoorCrimson
        )
    )
}
