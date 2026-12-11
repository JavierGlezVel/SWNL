package com.app.swnl.training

import com.app.swnl.feature.training.scheduledInstant
import com.app.swnl.feature.training.sessionDateTime
import kotlinx.datetime.TimeZone
import kotlin.time.Instant
import kotlin.test.*

class TrainingDatesTest {
    @Test fun calendarDateAndLocalTimeBecomeTheCorrectInstant() {
        val day = Instant.parse("2026-07-10T00:00:00Z").toEpochMilliseconds()
        val result = scheduledInstant(day, 18, 30, TimeZone.of("Atlantic/Canary"))
        assertEquals(Instant.parse("2026-07-10T17:30:00Z").toEpochMilliseconds(), result)
        assertEquals("10/07/2026 · 18:30", sessionDateTime(result, TimeZone.of("Atlantic/Canary")))
    }

    @Test fun nonexistentDaylightSavingTimeIsRejected() {
        val day = Instant.parse("2026-03-29T00:00:00Z").toEpochMilliseconds()
        assertFailsWith<IllegalArgumentException> { scheduledInstant(day, 1, 30, TimeZone.of("Atlantic/Canary")) }
    }
}
