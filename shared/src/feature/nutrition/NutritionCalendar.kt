package com.app.swnl.feature.nutrition

import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.app.swnl.core.design.SwnlTextButton as TextButton
import kotlinx.datetime.*
import kotlin.time.Instant

// DatePicker represents calendar dates as UTC midnight, independent of the device zone.
internal fun nutritionPickerMillis(date: LocalDate): Long = date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
internal fun nutritionPickerDay(millis: Long): LocalDate = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date
internal fun nutritionDateAllowed(date: LocalDate, today: LocalDate) = date <= today

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NutritionCalendar(selected: LocalDate, onSelect: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val today = todayNutrition()
    val selectable = remember(today) { object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long) = nutritionDateAllowed(nutritionPickerDay(utcTimeMillis), today)
        override fun isSelectableYear(year: Int) = year <= today.year
    } }
    val picker = rememberDatePickerState(
        initialSelectedDateMillis = nutritionPickerMillis(selected),
        initialDisplayedMonthMillis = nutritionPickerMillis(selected),
        yearRange = minOf(1900, selected.year)..today.year,
        selectableDates = selectable,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                picker.selectedDateMillis?.let { millis ->
                    val day = nutritionPickerDay(millis)
                    if (nutritionDateAllowed(day, today)) onSelect(day)
                }
            }, enabled = picker.selectedDateMillis?.let { nutritionDateAllowed(nutritionPickerDay(it), today) } == true) { Text("Ver este día") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    ) {
        DatePicker(state = picker)
    }
}
