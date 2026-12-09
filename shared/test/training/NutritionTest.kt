package com.app.swnl.training

import com.app.swnl.core.auth.SecureAuthStorage
import com.app.swnl.data.profile.LocalProfileRepository
import com.app.swnl.feature.profile.ProfileAccessState
import com.app.swnl.feature.profile.ProfileSession
import com.app.swnl.data.training.RoomNutritionRepository
import com.app.swnl.data.training.RoomTrainingRepository
import com.app.swnl.data.training.RoomGymRoutineRepository
import com.app.swnl.domain.model.*
import com.app.swnl.feature.nutrition.MealForm
import com.app.swnl.feature.nutrition.TargetsForm
import com.app.swnl.feature.profile.editForm
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class NutritionTest {
    private val a = "11111111-1111-1111-1111-111111111111"
    private val b = "22222222-2222-2222-2222-222222222222"
    private val id = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
    private val id2 = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"
    private val day = "2026-12-03"
    private val meal = NutritionEntry(id, day, NutritionKind.BREAKFAST, "Avena", 400, 20.0, 50.0, 12.0)

    @Test fun mealsAndWaterAreSummedByDate() {
        val entries = listOf(meal, meal.copy(id = id2, day = "2026-12-02"),
            NutritionEntry(id2, day, NutritionKind.WATER, waterMl = 250))
        assertEquals(NutritionTotals(400, 20.0, 50.0, 12.0, 250), nutritionTotals(entries, day))
        assertEquals(NutritionTotals(0, 0.0, 0.0, 0.0, 0), nutritionTotals(entries, "2026-12-01"))
    }

    @Test fun decimalCommaAndInvalidMeals() {
        val form = MealForm(id, day, NutritionKind.LUNCH, " Arroz ", "400", "10,5", "50", "2")
        val parsed = form.toEntry()
        assertEquals("Arroz", parsed.name)
        assertEquals(10.5, parsed.protein)
        assertFailsWith<IllegalArgumentException> { form.copy(calories = "-1").toEntry() }
        assertFailsWith<IllegalArgumentException> { form.copy(protein = "NaN").toEntry() }
        assertFailsWith<IllegalArgumentException> { form.copy(name = " ").toEntry() }
    }

    @Test fun manualGoalsAreOptionalAndValidated() {
        assertEquals(NutritionTargets(), TargetsForm("", "", "0", "", "").toTargets())
        assertEquals(NutritionTargets(2200, 130, 250, 70, 2000), TargetsForm("2200", "130", "250", "70", "2000").toTargets())
        assertFailsWith<IllegalArgumentException> { TargetsForm("-1", "", "", "", "").toTargets() }
    }

    @Test fun entriesCanBeEditedAndDeletedWithoutMixingAccounts() = runTest {
        val db = testTrainingDatabase()
        try {
            val first = RoomNutritionRepository(db.nutrition(), a)
            val second = RoomNutritionRepository(db.nutrition(), b)
            first.save(meal)
            second.save(meal.copy(name = "Otra cuenta"))
            first.save(meal.copy(calories = 450))
            assertEquals(listOf(meal.copy(calories = 450)), first.observe().first().entries)
            assertEquals("Otra cuenta", second.observe().first().entries.single().name)
            first.delete(id)
            assertTrue(first.observe().first().entries.isEmpty())
            assertEquals(1, second.observe().first().entries.size)
        } finally { db.close() }
    }

    @Test fun goalsAndWaterRemainIndependentByAccount() = runTest {
        val db = testTrainingDatabase()
        try {
            val first = RoomNutritionRepository(db.nutrition(), a)
            val second = RoomNutritionRepository(db.nutrition(), b)
            val goals = NutritionTargets(2200, 130, 250, 70, 2000)
            first.saveTargets(goals)
            first.save(NutritionEntry(id, day, NutritionKind.WATER, waterMl = 250))
            first.save(NutritionEntry(id2, day, NutritionKind.WATER, waterMl = 500))
            assertEquals(goals, first.observe().first().targets)
            assertEquals(750L, nutritionTotals(first.observe().first().entries, day).waterMl)
            assertEquals(NutritionTargets(), second.observe().first().targets)
            assertTrue(second.observe().first().entries.isEmpty())
        } finally { db.close() }
    }

    @Test fun nutritionDoesNotAlterTrainingOrRoutines() = runTest {
        val db = testTrainingDatabase()
        try {
            val training = RoomTrainingRepository(db.sessions(), a)
            val routines = RoomGymRoutineRepository(db.routines(), a)
            val session = TrainingSession(id, SportType.GYM, "Fuerza", 1000, 3600)
            val routine = GymRoutine(id, "Fuerza", listOf(GymExercise("Press", 3, 10, 40.0)))
            training.save(session)
            routines.save(routine)
            val nutrition = RoomNutritionRepository(db.nutrition(), a)
            nutrition.save(meal)
            nutrition.delete(meal.id)
            assertEquals(session, training.find(id))
            assertEquals(listOf(routine), routines.observe().first())
        } finally { db.close() }
    }

    @Test fun profileEditValidatesAndPreservesCanonicalUnits() {
        val initial = UserProfile("Alex", 22, 175.0, 70.0, Goal.STAY_FIT, SportType.GYM)
        assertEquals(initial, initial.editForm().toProfile())
        val updated = initial.editForm().copy(name = " Alex nuevo ", weight = "72,5", sport = SportType.RUNNING).toProfile()
        assertEquals(initial.copy(name = "Alex nuevo", weightKg = 72.5, sport = SportType.RUNNING), updated)
        assertFailsWith<IllegalArgumentException> { initial.editForm().copy(age = "0").toProfile() }
        assertFailsWith<IllegalArgumentException> { initial.editForm().copy(height = "-1").toProfile() }
        assertEquals(SportType.GYM, initial.sport)
    }

    @Test fun editedProfilePersistsWithoutChangingAnotherAccount() {
        val storage = mutableMapOf<String, String>()
        val repository = LocalProfileRepository { name ->
            object : SecureAuthStorage {
                override fun read(): String? = storage[name]
                override fun write(value: String) { storage[name] = value }
                override fun clear() { storage.remove(name) }
            }
        }
        val original = UserProfile("Alex", 22, 175.0, 70.0, Goal.STAY_FIT, SportType.GYM)
        val other = original.copy(name = "Otra cuenta")
        val updated = original.editForm().copy(weight = "72,5", sport = SportType.RUNNING).toProfile()
        repository.save(a, original)
        repository.save(b, other)
        assertEquals(ProfileAccessState.Ready(updated), ProfileSession(repository, a).save(updated))
        assertEquals(updated, repository.load(a))
        assertEquals(other, repository.load(b))
    }

}
