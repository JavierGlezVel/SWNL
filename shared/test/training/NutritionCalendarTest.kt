package com.app.swnl.training

import com.app.swnl.feature.nutrition.*
import kotlinx.datetime.LocalDate
import kotlin.test.*

class NutritionCalendarTest {
    @Test fun calendarDatesRoundTripWithoutTimezoneOffsets() {
        listOf(LocalDate(2024, 2, 29), LocalDate(2026, 3, 29), LocalDate(2026, 10, 25), LocalDate(2026, 12, 31)).forEach { day ->
            assertEquals(day, nutritionPickerDay(nutritionPickerMillis(day)))
        }
    }
    @Test fun todayAndHistoryAreAllowedButFutureDatesAreNot() {
        val today = LocalDate(2026, 12, 10)
        assertTrue(nutritionDateAllowed(today, today))
        assertTrue(nutritionDateAllowed(LocalDate(2025, 1, 1), today))
        assertFalse(nutritionDateAllowed(LocalDate(2026, 12, 11), today))
    }
}
