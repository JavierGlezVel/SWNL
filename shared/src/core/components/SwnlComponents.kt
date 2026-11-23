package com.app.swnl.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.swnl.core.design.SwnlBackground
import com.app.swnl.core.design.SwnlBorder
import com.app.swnl.core.design.SwnlGreen
import com.app.swnl.core.design.SwnlSurfaceElevated

@Composable
fun SwnlPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Button(
        onClick =
            onClick,

        modifier =
            modifier.height(
                56.dp
            ),

        shape =
            MaterialTheme.shapes.medium,

        colors =
            ButtonDefaults.buttonColors(
                containerColor =
                    SwnlGreen,

                contentColor =
                    SwnlBackground
            )
    ) {

        Text(
            text =
                text,

            fontWeight =
                FontWeight.ExtraBold
        )
    }
}

@Composable
fun SwnlInfoCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    accentColor: Color = SwnlGreen
) {

    Card(
        modifier =
            modifier.fillMaxWidth(),

        shape =
            MaterialTheme.shapes.large,

        colors =
            CardDefaults.cardColors(
                containerColor =
                    SwnlSurfaceElevated
            ),

        border =
            BorderStroke(
                width = 1.dp,
                color = SwnlBorder
            )
    ) {

        Column(
            modifier =
                Modifier.padding(
                    20.dp
                )
        ) {

            Text(
                text =
                    title.uppercase(),

                style =
                    MaterialTheme
                        .typography
                        .labelLarge,

                color =
                    accentColor
            )

            Spacer(
                modifier =
                    Modifier.height(
                        10.dp
                    )
            )

            Text(
                text =
                    value,

                style =
                    MaterialTheme
                        .typography
                        .headlineMedium,

                color =
                    MaterialTheme
                        .colorScheme
                        .onSurface
            )

            Spacer(
                modifier =
                    Modifier.height(
                        6.dp
                    )
            )

            Text(
                text =
                    subtitle,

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