package com.app.swnl.feature.onboarding

import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.swnl.core.design.*
import com.app.swnl.core.designsystem.SwnlTextField
import com.app.swnl.core.designsystem.SwnlPrimaryButton
import com.app.swnl.core.designsystem.SwnlSecondaryButton
import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    model: OnboardingViewModel,
    onSignOut: () -> Unit,
    isBusy: Boolean,
    message: String?
) {
    val focusManager = LocalFocusManager.current

    key(state.step) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SwnlBackground)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = 26.dp
                )
        ) {

            Text(
                text = "SWNL",
                color = SwnlGreen,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp
            )

            Spacer(Modifier.height(24.dp))

            OnboardingProgress(
                currentStep = state.stepNumber
            )

            Spacer(Modifier.height(28.dp))

            when (state.step) {

                OnboardingStep.PERSONAL_DATA -> {

                    PersonalDataStep(
                        state = state,
                        model = model
                    )
                }

                OnboardingStep.GOAL -> {

                    GoalStep(
                        state = state,
                        onGoalSelected = model::selectGoal
                    )
                }

                OnboardingStep.SPORT -> {

                    SportStep(
                        state = state,
                        onSportSelected = model::selectSport
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            SwnlPrimaryButton(
                text = if (
                    state.step == OnboardingStep.SPORT
                ) {
                    "EMPEZAR"
                } else {
                    "CONTINUAR"
                },
                onClick = {
                    focusManager.clearFocus()
                    model.next()
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            if (
                state.step != OnboardingStep.PERSONAL_DATA
            ) {

                SwnlSecondaryButton(
                    text = "ATRÁS",
                    onClick = {
                        focusManager.clearFocus()
                        model.back()
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                )

            } else {

                TextButton(
                    onClick = onSignOut,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isBusy) {
                            "Cerrando sesión..."
                        } else {
                            "Cerrar sesión"
                        },
                        color = SwnlTextSecondary
                    )
                }
            }

            message?.let {

                Spacer(Modifier.height(12.dp))

                Text(
                    text = it,
                    color = SwnlTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun OnboardingProgress(
    currentStep: Int
) {
    Column {

        Text(
            text = "PASO $currentStep DE 3",
            color = SwnlGreen,
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            repeat(3) { index ->

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .background(
                            color = if (
                                index < currentStep
                            ) {
                                SwnlGreen
                            } else {
                                SwnlBorder
                            },
                            shape = RoundedCornerShape(50)
                        )
                )
            }
        }
    }
}

@Composable
private fun StepHeader(
    title: String,
    description: String
) {

    Text(
        text = title,
        color = SwnlTextPrimary,
        style = MaterialTheme.typography.headlineLarge
    )

    Spacer(Modifier.height(10.dp))

    Text(
        text = description,
        color = SwnlTextSecondary,
        style = MaterialTheme.typography.bodyLarge
    )

    Spacer(Modifier.height(24.dp))
}

@Composable
private fun PersonalDataStep(
    state: OnboardingUiState,
    model: OnboardingViewModel
) {

    StepHeader(
        title = "Sobre ti",
        description = "Empecemos con algunos datos para personalizar tu experiencia deportiva."
    )

    SwnlTextField(
        value = state.name,
        onValueChange = model::updateName,
        label = "Nombre",
        placeholder = "Tu nombre",
        errorText = if (state.showErrors) {
            state.nameError
        } else {
            null
        },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(16.dp))

    SwnlTextField(
        value = state.age,
        onValueChange = model::updateAge,
        label = "Edad",
        placeholder = "22",
        helperText = "En años",
        errorText = if (state.showErrors) {
            state.ageError
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(16.dp))

    SwnlTextField(
        value = state.height,
        onValueChange = model::updateHeight,
        label = "Altura",
        placeholder = "178",
        helperText = "En centímetros",
        errorText = if (state.showErrors) {
            state.heightError
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(16.dp))

    SwnlTextField(
        value = state.weight,
        onValueChange = model::updateWeight,
        label = "Peso",
        placeholder = "74,5",
        helperText = "En kilogramos",
        errorText = if (state.showErrors) {
            state.weightError
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun GoalStep(
    state: OnboardingUiState,
    onGoalSelected: (Goal) -> Unit
) {

    StepHeader(
        title = "Tu objetivo",
        description = "Cada progreso empieza con una meta. ¿Cuál es la tuya?"
    )

    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Goal.entries.forEach { goal ->

            SelectionCard(
                symbol = goalSymbol(goal),
                title = goal.title,
                description = goal.description,
                selected = state.selectedGoal == goal,
                onClick = {
                    onGoalSelected(goal)
                }
            )
        }
    }

    if (
        state.showErrors &&
        state.selectedGoal == null
    ) {

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Selecciona un objetivo para continuar.",
            color = SwnlError,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun SportStep(
    state: OnboardingUiState,
    onSportSelected: (SportType) -> Unit
) {

    StepHeader(
        title = "Tu deporte",
        description = "Elige tu disciplina principal. SWNL se adaptará a tu forma de entrenar."
    )

    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        SportType.entries.forEach { sport ->

            SelectionCard(
                symbol = sportSymbol(sport),
                title = sport.title,
                description = sport.description,
                selected = state.selectedSport == sport,
                onClick = {
                    onSportSelected(sport)
                },
                tag = sport.shortName
            )
        }
    }

    if (
        state.showErrors &&
        state.selectedSport == null
    ) {

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Selecciona un deporte para continuar.",
            color = SwnlError,
            style = MaterialTheme.typography.bodyMedium
        )
    }

    Spacer(Modifier.height(18.dp))

    Text(
        text = "Tu deporte determinará las herramientas, métricas y entrenamientos disponibles.",
        color = SwnlTextSecondary,
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun SelectionCard(
    symbol: String,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String? = null
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                SwnlSurfaceElevated
            } else {
                SwnlSurface
            }
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                SwnlGreen
            } else {
                SwnlBorder
            }
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = SwnlBackground,
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = symbol,
                    fontSize = 24.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                tag?.let {

                    Text(
                        text = it,
                        color = SwnlGreen,
                        style = MaterialTheme.typography.labelLarge
                    )

                    Spacer(Modifier.height(4.dp))
                }

                Text(
                    text = title,
                    color = if (selected) {
                        SwnlGreen
                    } else {
                        SwnlTextPrimary
                    },
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = description,
                    color = SwnlTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = SwnlGreen,
                    unselectedColor = SwnlTextSecondary
                )
            )
        }
    }
}

private fun goalSymbol(goal: Goal): String {

    return when (goal) {

        Goal.GAIN_MUSCLE -> "💪"

        Goal.LOSE_FAT -> "🔥"

        Goal.IMPROVE_ENDURANCE -> "⚡"

        Goal.IMPROVE_PERFORMANCE -> "🏆"

        Goal.STAY_FIT -> "🎯"
    }
}

private fun sportSymbol(sport: SportType): String {

    return when (sport) {

        SportType.GYM -> "🏋"

        SportType.RUNNING -> "🏃"

        SportType.FOOTBALL -> "⚽"
    }
}