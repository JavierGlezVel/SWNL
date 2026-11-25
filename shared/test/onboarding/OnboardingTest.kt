package com.app.swnl.onboarding

import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.validation.ProfileValidation
import com.app.swnl.feature.onboarding.OnboardingStep
import com.app.swnl.feature.onboarding.OnboardingViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OnboardingTest {

    private fun validPersonalData(
        model: OnboardingViewModel
    ) {
        model.updateName("Alex")
        model.updateAge("22")
        model.updateHeight("178")
        model.updateWeight("74,5")
    }

    @Test
    fun validPersonalDataIsAccepted() {
        assertNull(ProfileValidation.name("Alex"))
        assertNull(ProfileValidation.age("22"))
        assertNull(ProfileValidation.height("178"))
        assertNull(ProfileValidation.weight("74,5"))
    }

    @Test
    fun invalidPersonalDataIsRejected() {
        assertNotNull(ProfileValidation.name(""))
        assertNotNull(ProfileValidation.age("-5"))
        assertNotNull(ProfileValidation.height("abc"))
        assertNotNull(ProfileValidation.weight("-80"))
    }

    @Test
    fun decimalFormatsAreSupported() {
        assertEquals(
            74.5,
            ProfileValidation.parseDecimal("74,5")
        )

        assertEquals(
            74.5,
            ProfileValidation.parseDecimal("74.5")
        )

        assertNull(
            ProfileValidation.parseDecimal("NaN")
        )

        assertNull(
            ProfileValidation.parseDecimal("Infinity")
        )
    }

    @Test
    fun emptyFormCannotContinue() {
        val model = OnboardingViewModel()

        model.next()

        assertEquals(
            OnboardingStep.PERSONAL_DATA,
            model.uiState.value.step
        )

        assertTrue(
            model.uiState.value.showErrors
        )

        assertFalse(
            model.uiState.value.canContinue
        )
    }

    @Test
    fun goalMustBeSelected() {
        val model = OnboardingViewModel()

        validPersonalData(model)

        model.next()
        model.next()

        assertEquals(
            OnboardingStep.GOAL,
            model.uiState.value.step
        )

        assertFalse(
            model.uiState.value.canContinue
        )
    }

    @Test
    fun sportMustBeSelected() {
        val model = OnboardingViewModel()

        validPersonalData(model)

        model.next()

        model.selectGoal(
            Goal.GAIN_MUSCLE
        )

        model.next()
        model.next()

        assertEquals(
            OnboardingStep.SPORT,
            model.uiState.value.step
        )

        assertNull(
            model.uiState.value.completedProfile
        )
    }

    @Test
    fun goingBackPreservesPersonalData() {
        val model = OnboardingViewModel()

        validPersonalData(model)

        model.next()
        model.back()

        assertEquals(
            OnboardingStep.PERSONAL_DATA,
            model.uiState.value.step
        )

        assertEquals(
            "Alex",
            model.uiState.value.name
        )

        assertEquals(
            "74,5",
            model.uiState.value.weight
        )
    }

    @Test
    fun completeOnboardingCreatesProfile() {
        val model = OnboardingViewModel()

        validPersonalData(model)

        model.next()

        model.selectGoal(
            Goal.GAIN_MUSCLE
        )

        model.next()

        model.selectSport(
            SportType.GYM
        )

        model.next()

        val profile = assertNotNull(
            model.uiState.value.completedProfile
        )

        assertEquals("Alex", profile.name)
        assertEquals(22, profile.age)
        assertEquals(178.0, profile.heightCm)
        assertEquals(74.5, profile.weightKg)
        assertEquals(Goal.GAIN_MUSCLE, profile.goal)
        assertEquals(SportType.GYM, profile.sport)
    }
}