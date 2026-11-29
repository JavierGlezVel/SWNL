package com.app.swnl.training

import com.app.swnl.data.training.decodeGymExercises
import com.app.swnl.data.training.encodeGymExercises
import com.app.swnl.domain.model.GymExercise
import com.app.swnl.domain.model.SportType
import com.app.swnl.feature.training.ExerciseForm
import com.app.swnl.feature.training.TrainingForm
import com.app.swnl.feature.training.paceText
import kotlin.test.*

class TrainingFormTest {
    @Test fun gymVolumeUsesSetsRepsAndWeight() {
        val form = TrainingForm(title = "Empuje", duration = "55", exercises = listOf(
            ExerciseForm("Press banca", "3", "10", "40,5"), ExerciseForm("Press militar", "2", "8", "20")
        ))
        val draft = form.toDraft(SportType.GYM, 1000L)
        assertEquals(1535.0, draft.volumeKg)
        assertEquals(2, draft.gymExercises.size)
    }

    @Test fun gymRequiresCompletedExercises() {
        val form = TrainingForm(title = "Fuerza", duration = "60", exercises = emptyList())
        assertFailsWith<IllegalArgumentException> { form.toDraft(SportType.GYM, 1000L) }
        assertFailsWith<IllegalArgumentException> {
            form.copy(exercises = listOf(ExerciseForm("Press", "3", "10", "NaN"))).toDraft(SportType.GYM, 1000L)
        }
    }

    @Test fun runningAcceptsDecimalCommaAndCalculatesPace() {
        val draft = TrainingForm(title = "Carrera", duration = "25", distance = "5,0").toDraft(SportType.RUNNING, 1000L)
        assertEquals(5000, draft.distanceMeters)
        assertEquals("5:00 min/km", paceText(draft.averagePaceSeconds()!!))
        assertTrue(draft.gymExercises.isEmpty())
    }

    @Test fun footballStoresEffortAndNotesWithoutDistance() {
        val draft = TrainingForm(title = "Técnica", duration = "90", effort = "7", notes = "Buenas sensaciones").toDraft(SportType.FOOTBALL, 1000L)
        assertEquals(7, draft.effort)
        assertEquals("Buenas sensaciones", draft.notes)
        assertNull(draft.distanceMeters)
    }

    @Test fun invalidSportFieldsAreRejected() {
        val form = TrainingForm(title = "Carrera", duration = "25", distance = "0")
        assertFailsWith<IllegalArgumentException> { form.toDraft(SportType.RUNNING, 1000L) }
        assertFailsWith<IllegalArgumentException> { form.copy(effort = "11").toDraft(SportType.FOOTBALL, 1000L) }
    }

    @Test fun exercisesRoundTripAndOldSessionsRemainReadable() {
        val exercises = listOf(GymExercise("Press \"banca\"", 3, 10, 40.5), GymExercise("Flexiones", 2, 12, 0.0))
        assertEquals(exercises, decodeGymExercises(encodeGymExercises(exercises)))
        assertTrue(decodeGymExercises(null).isEmpty())
        assertNull(encodeGymExercises(emptyList()))
    }
}
