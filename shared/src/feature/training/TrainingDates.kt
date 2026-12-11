package com.app.swnl.feature.training

import kotlinx.datetime.*
import kotlin.time.Instant

fun sessionDateTime(epochMillis: Long, zone: TimeZone = TimeZone.currentSystemDefault()): String {
    val date = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone)
    return "${date.day.toString().padStart(2, '0')}/${date.month.number.toString().padStart(2, '0')}/${date.year} · ${date.hour.toString().padStart(2, '0')}:${date.minute.toString().padStart(2, '0')}"
}

/** DatePicker uses UTC midnight for the selected calendar date, not a local instant. */
fun scheduledInstant(datePickerMillis: Long, hour: Int, minute: Int, zone: TimeZone = TimeZone.currentSystemDefault()): Long {
    val date = Instant.fromEpochMilliseconds(datePickerMillis).toLocalDateTime(TimeZone.UTC).date
    val local = LocalDateTime(date, LocalTime(hour, minute))
    val instant = local.toInstant(zone)
    require(instant.toLocalDateTime(zone) == local) { "Esta hora no existe por el cambio horario. Elige otra." }
    return instant.toEpochMilliseconds()
}

fun pickerDate(epochMillis: Long): Long {
    val date = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.currentSystemDefault()).date
    return date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
}
