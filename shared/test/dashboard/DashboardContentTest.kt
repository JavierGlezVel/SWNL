package com.app.swnl.feature.dashboard

import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DashboardContentTest {
    private val profile = UserProfile("Ana", 28, 170.0, 65.0, Goal.STAY_FIT, SportType.GYM)

    @Test fun `every supported sport has distinct relevant metrics`() {
        val all = SportType.entries.map { dashboardContent(profile.copy(sport = it)) }
        assertEquals(SportType.entries.size, all.map { it.metrics }.distinct().size)
        all.forEach {
            assertTrue(DashboardMetric.SESSIONS in it.metrics)
            assertTrue(DashboardMetric.DURATION in it.metrics || DashboardMetric.MINUTES in it.metrics)
            assertEquals(it.metrics.size, it.metrics.distinct().size)
        }
        assertTrue(DashboardMetric.VOLUME in all[0].metrics)
        assertTrue(DashboardMetric.PACE in dashboardContent(profile.copy(sport = SportType.RUNNING)).metrics)
        assertTrue(DashboardMetric.PERCEIVED_PERFORMANCE in dashboardContent(profile.copy(sport = SportType.FOOTBALL)).metrics)
    }

    @Test fun `changing account uses the new profile and sport without stale data`() {
        val first = dashboardContent(profile)
        val other = profile.copy(name = "Luis", sport = SportType.RUNNING, goal = Goal.IMPROVE_ENDURANCE)
        val second = dashboardContent(other)
        assertEquals(other, second.profile)
        assertNotEquals(first.metrics, second.metrics)
        assertEquals(profile, first.profile)
        assertFalse(DashboardMetric.VOLUME in second.metrics)
    }

    @Test fun `goal is taken from the profile rather than inferred from sport`() {
        Goal.entries.forEach { goal ->
            SportType.entries.forEach { sport ->
                val current = profile.copy(goal = goal, sport = sport)
                assertEquals(current, dashboardContent(current).profile)
            }
        }
    }
}
