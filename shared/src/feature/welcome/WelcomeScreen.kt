package com.app.swnl.feature.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.swnl.core.components.SwnlPrimaryButton
import com.app.swnl.core.design.SwnlBackground
import com.app.swnl.core.design.SwnlBorder
import com.app.swnl.core.design.SwnlGreen
import com.app.swnl.core.design.SwnlSurface

@Composable
fun WelcomeScreen(
    onContinueClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                SwnlBackground
            )
            .padding(
                horizontal = 28.dp,
                vertical = 32.dp
            )
    ) {

        Column(
            modifier =
                Modifier.fillMaxSize(),

            verticalArrangement =
                Arrangement.SpaceBetween
        ) {

            Column {

                Text(
                    text =
                        "SPORT WITH NO LIMITS",

                    color =
                        SwnlGreen,

                    style =
                        MaterialTheme
                            .typography
                            .labelLarge
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            SwnlBorder
                        )
                )
            }

            Column(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .size(
                            88.dp
                        )
                        .clip(
                            CircleShape
                        )
                        .background(
                            SwnlGreen
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            "SW",

                        color =
                            SwnlBackground,

                        fontSize =
                            28.sp,

                        fontWeight =
                            FontWeight.Black
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            26.dp
                        )
                )

                Text(
                    text =
                        "SWNL",

                    style =
                        MaterialTheme
                            .typography
                            .displayLarge,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onBackground
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            10.dp
                        )
                )

                Text(
                    text =
                        "Entrena. Registra. Progresa.",

                    style =
                        MaterialTheme
                            .typography
                            .headlineMedium,

                    textAlign =
                        TextAlign.Center,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onBackground
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            16.dp
                        )
                )

                Text(
                    text =
                        "Tu entrenamiento, tus objetivos y tu evolución deportiva en un único lugar.",

                    modifier =
                        Modifier.fillMaxWidth(),

                    textAlign =
                        TextAlign.Center,

                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            30.dp
                        )
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            10.dp
                        )
                ) {

                    SportTag(
                        text =
                            "🏋  GYM",

                        modifier =
                            Modifier.weight(
                                1f
                            )
                    )

                    SportTag(
                        text =
                            "🏃  RUN",

                        modifier =
                            Modifier.weight(
                                1f
                            )
                    )

                    SportTag(
                        text =
                            "⚽  FÚTBOL",

                        modifier =
                            Modifier.weight(
                                1f
                            )
                    )
                }
            }

            Column(
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                SwnlPrimaryButton(
                    text =
                        "EMPEZAR",

                    onClick =
                        onContinueClick,

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            14.dp
                        )
                )

                Text(
                    text =
                        "El acceso es provisional hasta implementar el sistema de cuentas.",

                    modifier =
                        Modifier.fillMaxWidth(),

                    textAlign =
                        TextAlign.Center,

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SportTag(
    text: String,
    modifier: Modifier = Modifier
) {

    Box(
        modifier =
            modifier
                .clip(
                    RoundedCornerShape(
                        16.dp
                    )
                )
                .background(
                    SwnlSurface
                )
                .border(
                    width =
                        1.dp,

                    color =
                        SwnlBorder,

                    shape =
                        RoundedCornerShape(
                            16.dp
                        )
                )
                .padding(
                    horizontal =
                        8.dp,

                    vertical =
                        12.dp
                ),

        contentAlignment =
            Alignment.Center
    ) {

        Text(
            text =
                text,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurface,

            fontSize =
                11.sp,

            fontWeight =
                FontWeight.Bold
        )
    }
}