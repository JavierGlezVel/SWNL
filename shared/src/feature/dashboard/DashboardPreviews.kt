package com.app.swnl.feature.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.Surface
import com.app.swnl.core.design.SwnlTheme
import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile
import com.app.swnl.domain.model.summarizeTraining
import com.app.swnl.feature.progress.ProgressUiState

@Preview
@Composable
fun GymDashboardPreview() {
    DashboardPreview(SportType.GYM)
}

@Preview
@Composable
fun RunningDashboardPreview() {
    DashboardPreview(SportType.RUNNING)
}

@Preview
@Composable
fun FootballDashboardPreview() {
    DashboardPreview(SportType.FOOTBALL)
}

@Composable
private fun DashboardPreview(
    sport: SportType
) {
    val profile = UserProfile(
        "Alex",
        28,
        175.0,
        70.0,
        Goal.STAY_FIT,
        sport
    )

    val summary = summarizeTraining(
        sessions = emptyList(),
        sport = sport,
        nowMillis = 1700000000000L
    )

    val state = ProgressUiState(
        loading = false,
        summary = summary
    )

    SwnlTheme {
        Surface {
            DashboardContentView(
                profile = profile,
                state = state,
                onOpenTraining = {},
                onOpenProfile = {},
                onOpenProgress = {},
                onRefresh = {}
            )
        }
    }
}