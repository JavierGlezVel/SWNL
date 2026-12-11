package com.app.swnl.feature.onboarding

import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile
import com.app.swnl.domain.validation.ProfileValidation

enum class OnboardingStep {
    PERSONAL_DATA,
    GOAL,
    SPORT
}

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.PERSONAL_DATA,

    val name: String = "",
    val age: String = "",
    val height: String = "",
    val weight: String = "",

    val selectedGoal: Goal? = null,
    val selectedSport: SportType? = null,

    val showErrors: Boolean = false,
    val completedProfile: UserProfile? = null
) {
    val nameError: String?
        get() = ProfileValidation.name(name)

    val ageError: String?
        get() = ProfileValidation.age(age)

    val heightError: String?
        get() = ProfileValidation.height(height)

    val weightError: String?
        get() = ProfileValidation.weight(weight)

    val personalDataValid: Boolean
        get() = nameError == null &&
                ageError == null &&
                heightError == null &&
                weightError == null

    val canContinue: Boolean
        get() = when (step) {
            OnboardingStep.PERSONAL_DATA ->
                personalDataValid

            OnboardingStep.GOAL ->
                selectedGoal != null

            OnboardingStep.SPORT ->
                selectedSport != null
        }

    val stepNumber: Int
        get() = when (step) {
            OnboardingStep.PERSONAL_DATA -> 1
            OnboardingStep.GOAL -> 2
            OnboardingStep.SPORT -> 3
        }
}