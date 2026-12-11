package com.app.swnl.feature.training

import com.app.swnl.domain.model.TrainingSession
import com.app.swnl.domain.model.TrainingStatus

data class SessionEditForm(
    val title: String,
    val notes: String,
    val startedAt: Long,
    val minutes: String,
    val seconds: String,
) {
    fun applyTo(session: TrainingSession, now: Long): TrainingSession {
        require(title.trim().length in 1..120) { "Introduce un nombre de entre 1 y 120 caracteres." }
        require(notes.length <= 2000) { "Las notas admiten hasta 2000 caracteres." }
        if (session.status == TrainingStatus.ACTIVE) return session.copy(title = title.trim(), notes = notes)
        val mins = requireNotNull(minutes.trim().toLongOrNull()) { "Introduce minutos enteros." }
        val secs = requireNotNull(seconds.trim().toLongOrNull()) { "Introduce segundos enteros." }
        require(mins in 0..Long.MAX_VALUE / 60 - 1 && secs in 0..59) { "Usa minutos positivos y segundos entre 0 y 59." }
        val duration = mins * 60 + secs
        require(duration > 0 && (duration <= 86_400 || duration == session.durationSeconds)) { "La duración debe estar entre 1 segundo y 24 horas." }
        require(startedAt >= 0) { "Elige una fecha válida." }
        if (session.status == TrainingStatus.SCHEDULED) {
            require(startedAt > now) { "Elige una fecha y hora futuras para reprogramar." }
        } else {
            require(startedAt <= now && duration <= (now - startedAt) / 1000) { "La sesión finalizada no puede terminar en el futuro." }
        }
        return session.copy(title = title.trim(), notes = notes, startedAtEpochMillis = startedAt, durationSeconds = duration)
    }
}

internal fun TrainingSession.editForm() = SessionEditForm(title, notes, startedAtEpochMillis,
    (durationSeconds / 60).toString(), (durationSeconds % 60).toString())
