package com.app.swnl.training

import com.app.swnl.data.training.RoomGymRoutineRepository
import com.app.swnl.data.training.RoomTrainingRepository
import com.app.swnl.domain.model.*
import com.app.swnl.feature.routines.GymRoutineForm
import com.app.swnl.feature.routines.exerciseForms
import com.app.swnl.feature.training.ExerciseForm
import com.app.swnl.feature.training.TrainingForm
import com.app.swnl.feature.training.sportResults
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class GymRoutineTest {
    private val userA = "11111111-1111-1111-1111-111111111111"
    private val userB = "22222222-2222-2222-2222-222222222222"
    private val id = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
    private val routine = GymRoutine(id, "Fuerza", listOf(GymExercise("Press banca", 3, 10, 40.0)))

    @Test fun formValidatesAndAcceptsDecimalComma() {
        val form = GymRoutineForm(name = " Fuerza ", exercises = listOf(ExerciseForm("Press banca", "3", "10", "42,5")))
        val result = form.toRoutine { id }
        assertEquals("Fuerza", result.name)
        assertEquals(42.5, result.exercises.single().weightKg)
        assertEquals(id, result.id)
    }

    @Test fun invalidRoutinesAreRejected() {
        assertFailsWith<IllegalArgumentException> { GymRoutineForm(name = "").toRoutine { id } }
        assertFailsWith<IllegalArgumentException> { GymRoutineForm(name = "Fuerza", exercises = emptyList()).toRoutine { id } }
        assertFailsWith<IllegalArgumentException> { GymRoutineForm(name = "Fuerza", exercises = listOf(ExerciseForm("Press", "3", "10", "-1"))).toRoutine { id } }
    }

    @Test fun usingRoutineCreatesIndependentResults() {
        val entries = routine.exerciseForms()
        val results = TrainingForm(exercises = entries.map { it.copy(weight = "50") }).sportResults(SportType.GYM)
        assertEquals(1500.0, results.exercises.single().volumeKg)
        assertEquals(40.0, routine.exercises.single().weightKg)
    }

    @Test fun routinesAreSavedEditedAndIsolatedByAccount() = runTest {
        val db = testTrainingDatabase()
        try {
            val a = RoomGymRoutineRepository(db.routines(), userA)
            val b = RoomGymRoutineRepository(db.routines(), userB)
            a.save(routine)
            assertEquals(listOf(routine), a.observe().first())
            assertTrue(b.observe().first().isEmpty())
            b.save(routine.copy(name = "Otra cuenta"))
            a.save(routine.copy(name = "Editada"))
            assertEquals(listOf(routine.copy(name = "Editada")), a.observe().first())
            assertEquals("Otra cuenta", b.observe().first().single().name)
            assertTrue(a.delete(id))
            assertTrue(a.observe().first().isEmpty())
            assertEquals(1, b.observe().first().size)
        } finally { db.close() }
    }

    @Test fun deletingRoutineDoesNotChangeHistory() = runTest {
        val db = testTrainingDatabase()
        try {
            val routines = RoomGymRoutineRepository(db.routines(), userA)
            val training = RoomTrainingRepository(db.sessions(), userA)
            val session = TrainingSession(id, SportType.GYM, "Fuerza", 1000, 3600, gymExercises = routine.exercises)
            routines.save(routine)
            training.save(session)
            routines.save(routine.copy(exercises = listOf(GymExercise("Press banca", 3, 10, 50.0))))
            routines.delete(id)
            assertEquals(session, training.find(id))
        } finally { db.close() }
    }
}
