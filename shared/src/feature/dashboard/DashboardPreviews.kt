package com.app.swnl.feature.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.app.swnl.core.design.SwnlTheme
import androidx.compose.material3.Surface
import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile

@Preview
@Composable
fun GymDashboardPreview() = DashboardPreview(SportType.GYM)

@Preview
@Composable
fun RunningDashboardPreview() = DashboardPreview(SportType.RUNNING)

@Preview
@Composable
fun FootballDashboardPreview() = DashboardPreview(SportType.FOOTBALL)

@Composable
private fun DashboardPreview(sport: SportType) {
    SwnlTheme {
        Surface {
            DashboardScreen(
                profile = UserProfile("Alex", 28, 175.0, 70.0, Goal.STAY_FIT, sport),
                onOpenTraining = {},
                onOpenProfile = {},
            )
        }
    }
}
