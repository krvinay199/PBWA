package com.pbwa.app.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.theme.PbwaColors
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

/**
 * Shared date utilities guaranteeing strict ISO-8601 (YYYY-MM-DD) values
 * suitable for PostgreSQL / Supabase DATE columns while displaying human-friendly dates in UI.
 */
object PbwaDateUtils {
    private val monthNames = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun epochMillisToIso(millis: Long): String {
        val localDate = Instant.fromEpochMilliseconds(millis)
            .toLocalDateTime(TimeZone.UTC)
            .date
        return localDate.toString() // Strict ISO-8601 YYYY-MM-DD
    }

    fun isoToEpochMillis(isoDate: String): Long? = runCatching {
        LocalDate.parse(isoDate.trim())
            .atStartOfDayIn(TimeZone.UTC)
            .toEpochMilliseconds()
    }.getOrNull()

    fun formatIsoToDisplay(isoDate: String): String {
        val parsed = runCatching { LocalDate.parse(isoDate.trim()) }.getOrNull()
            ?: return isoDate
        val day = parsed.dayOfMonth.toString().padStart(2, '0')
        val month = monthNames.getOrElse(parsed.monthNumber - 1) { parsed.monthNumber.toString() }
        return "$day $month ${parsed.year}"
    }
}

/**
 * Shared Compose Multiplatform Date Picker Field (identical UX on Android & iOS).
 * Stores and emits canonical ISO-8601 strings (`YYYY-MM-DD`) so database writes to Supabase/Postgres
 * remain strictly typed and safe.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PbwaDatePickerField(
    label: String,
    isoValue: String,
    onIsoDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select date"
) {
    var showDialog by remember { mutableStateOf(false) }
    val strings = pbwaStrings
    val displayText = if (isoValue.isNotBlank()) PbwaDateUtils.formatIsoToDisplay(isoValue) else ""
    val effectivePlaceholder = placeholder.ifBlank { strings.datePicker.defaultPlaceholder }
    val activeBorder = if (isoValue.isNotBlank()) PbwaColors.SindoorCrimson.copy(alpha = 0.72f) else PbwaColors.HairlineBorder

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            enabled = false,
            readOnly = true,
            singleLine = true,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            placeholder = { Text(effectivePlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = "Pick date",
                    tint = PbwaColors.TempleGold,
                    modifier = Modifier.size(20.dp)
                )
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = PbwaColors.InkPlum,
                disabledContainerColor = PbwaColors.PureWhite,
                disabledBorderColor = activeBorder,
                disabledLabelColor = if (isoValue.isNotBlank()) PbwaColors.SindoorCrimson else PbwaColors.MutedPlum,
                disabledPlaceholderColor = PbwaColors.SubtlePlum,
                disabledTrailingIconColor = PbwaColors.TempleGold
            )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { showDialog = true }
        )
    }

    if (showDialog) {
        val initialMillis = remember(isoValue) {
            PbwaDateUtils.isoToEpochMillis(isoValue) ?: PbwaDateUtils.isoToEpochMillis("2027-01-15")
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        val baseType = MaterialTheme.typography
        val liningFamily = baseType.titleMedium.fontFamily
        // Fresh TextStyle instances with NO hardcoded color so Material 3 DatePicker's
        // LocalContentColor (PureWhite on SindoorCrimson selected day/year circles) always wins.
        val pickerTypography = baseType.copy(
            headlineLarge = TextStyle(
                fontFamily = liningFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 36.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = liningFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp
            ),
            titleLarge = TextStyle(
                fontFamily = liningFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            titleMedium = TextStyle(
                fontFamily = liningFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            titleSmall = TextStyle(
                fontFamily = liningFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = liningFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = liningFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
            labelLarge = TextStyle(
                fontFamily = liningFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        )

        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme.copy(
                primary = PbwaColors.SindoorCrimson,
                onPrimary = PbwaColors.PureWhite,
                onSurface = PbwaColors.InkPlum,
                onSurfaceVariant = PbwaColors.MutedPlum,
                surface = PbwaColors.IvoryCanvas,
                surfaceContainerHigh = PbwaColors.IvoryCanvas
            ),
            typography = pickerTypography
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides TextStyle(fontFamily = liningFamily)
            ) {
                DatePickerDialog(
                    onDismissRequest = { showDialog = false },
                    colors = DatePickerDefaults.colors(containerColor = PbwaColors.IvoryCanvas),
                    confirmButton = {
                        TextButton(
                            onClick = {
                                datePickerState.selectedDateMillis?.let { millis ->
                                    onIsoDateSelected(PbwaDateUtils.epochMillisToIso(millis))
                                }
                                showDialog = false
                            }
                        ) {
                            Text(
                                text = strings.common.select,
                                color = PbwaColors.SindoorCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text(strings.common.cancel, color = PbwaColors.MutedPlum)
                        }
                    }
                ) {
                    val formattedSelected = datePickerState.selectedDateMillis?.let {
                        PbwaDateUtils.formatIsoToDisplay(PbwaDateUtils.epochMillisToIso(it))
                    } ?: strings.datePicker.defaultPlaceholder

                    DatePicker(
                        state = datePickerState,
                        showModeToggle = true,
                        title = {
                            Box(modifier = Modifier.padding(start = 24.dp, top = 20.dp, end = 12.dp)) {
                                Text(
                                    text = label,
                                    style = TextStyle(
                                        fontFamily = liningFamily,
                                        color = PbwaColors.TempleGold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                )
                            }
                        },
                        headline = {
                            Box(modifier = Modifier.padding(start = 24.dp, top = 6.dp, bottom = 12.dp, end = 12.dp)) {
                                Text(
                                    text = formattedSelected,
                                    style = TextStyle(
                                        fontFamily = liningFamily,
                                        color = PbwaColors.RoyalMaroon,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 30.sp
                                    )
                                )
                            }
                        },
                        colors = DatePickerDefaults.colors(
                            containerColor = PbwaColors.IvoryCanvas,
                            titleContentColor = PbwaColors.TempleGold,
                            headlineContentColor = PbwaColors.RoyalMaroon,
                            weekdayContentColor = PbwaColors.TempleGold,
                            subheadContentColor = PbwaColors.RoyalMaroon,
                            navigationContentColor = PbwaColors.SindoorCrimson,
                            yearContentColor = PbwaColors.InkPlum,
                            currentYearContentColor = PbwaColors.SindoorCrimson,
                            selectedYearContentColor = PbwaColors.PureWhite,
                            selectedYearContainerColor = PbwaColors.SindoorCrimson,
                            dayContentColor = PbwaColors.InkPlum,
                            disabledDayContentColor = PbwaColors.SubtlePlum.copy(alpha = 0.5f),
                            selectedDayContentColor = PbwaColors.PureWhite,
                            selectedDayContainerColor = PbwaColors.SindoorCrimson,
                            todayContentColor = PbwaColors.SindoorCrimson,
                            todayDateBorderColor = PbwaColors.TempleGold,
                            dividerColor = PbwaColors.HairlineBorder,
                            dateTextFieldColors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PbwaColors.InkPlum,
                                unfocusedTextColor = PbwaColors.InkPlum,
                                focusedBorderColor = PbwaColors.SindoorCrimson,
                                unfocusedBorderColor = PbwaColors.HairlineBorder,
                                focusedLabelColor = PbwaColors.SindoorCrimson,
                                unfocusedLabelColor = PbwaColors.MutedPlum,
                                cursorColor = PbwaColors.SindoorCrimson
                            )
                        )
                    )
                }
            }
        }
    }
}
