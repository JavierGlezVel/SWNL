package com.app.swnl.feature.onboarding

import androidx.lifecycle.ViewModel
import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile
import com.app.swnl.domain.validation.ProfileValidation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class OnboardingViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(OnboardingUiState())

    val uiState = _uiState.asStateFlow()

    fun updateName(value: String) {
        _uiState.update {
            it.copy(
                name = value,
                completedProfile = null
            )
        }
    }

    fun updateAge(value: String) {
        _uiState.update {
            it.copy(
                age = value,
                completedProfile = null
            )
        }
    }

    fun updateHeight(value: String) {
        _uiState.update {
            it.copy(
                height = value,
                completedProfile = null
            )
        }
    }

    fun updateWeight(value: String) {
        _uiState.update {
            it.copy(
                weight = value,
                completedProfile = null
            )
        }
    }

    fun selectGoal(goal: Goal) {
        _uiState.update {
            it.copy(
                selectedGoal = goal,
                completedProfile = null
            )
        }
    }

    fun selectSport(sport: SportType) {
        _uiState.update {
            it.copy(
                selectedSport = sport,
                completedProfile = null
            )
        }
    }

    fun next() {
        val current = _uiState.value

        if (!current.canContinue) {
            _uiState.update {
                it.copy(showErrors = true)
            }
            return
        }

        when (current.step) {

            OnboardingStep.PERSONAL_DATA -> {
                _uiState.update {
                    it.copy(
                        step = OnboardingStep.GOAL,
                        showErrors = false
                    )
                }
            }

            OnboardingStep.GOAL -> {
                _uiState.update {
                    it.copy(
                        step = OnboardingStep.SPORT,
                        showErrors = false
                    )
                }
            }

            OnboardingStep.SPORT -> {
                completeOnboarding()
            }
        }
    }

    fun back() {
        val current = _uiState.value

        val previousStep = when (current.step) {
            OnboardingStep.PERSONAL_DATA ->
                OnboardingStep.PERSONAL_DATA

            OnboardingStep.GOAL ->
                OnboardingStep.PERSONAL_DATA

            OnboardingStep.SPORT ->
                OnboardingStep.GOAL
        }

        _uiState.update {
            it.copy(
                step = previousStep,
                showErrors = false,
                completedProfile = null
            )
        }
    }

    private fun completeOnboarding() {
        val current = _uiState.value

        if (!current.personalDataValid) {
            _uiState.update {
                it.copy(
                    step = OnboardingStep.PERSONAL_DATA,
                    showErrors = true
                )
            }
            return
        }

        val age = current.age.trim().toIntOrNull()
            ?: return

        val height = ProfileValidation.parseDecimal(
            current.height
        ) ?: return

        val weight = ProfileValidation.parseDecimal(
            current.weight
        ) ?: return

        val goal = current.selectedGoal
            ?: return

        val sport = current.selectedSport
            ?: return

        val profile = UserProfile(
            name = current.name.trim(),
            age = age,
            heightCm = height,
            weightKg = weight,
            goal = goal,
            sport = sport
        )

        _uiState.update {
            it.copy(
                completedProfile = profile,
                showErrors = false
            )
        }
    }

    fun reset() {
        _uiState.value = OnboardingUiState()
    }
}