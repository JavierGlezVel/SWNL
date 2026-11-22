package com.app.swnl.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.swnl.feature.main.MainSection
import com.app.swnl.feature.main.MainSectionScreen
import com.app.swnl.feature.welcome.WelcomeScreen

private const val WELCOME = "welcome"
private const val HOME = "home"

private data class MainDestination(val route: String, val section: MainSection)

private val mainDestinations = listOf(
    MainDestination(HOME, MainSection.HOME),
    MainDestination("training", MainSection.TRAINING),
    MainDestination("progress", MainSection.PROGRESS),
    MainDestination("nutrition", MainSection.NUTRITION),
    MainDestination("profile", MainSection.PROFILE),
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = mainDestinations.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    mainDestinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                if (currentRoute != destination.route) {
                                    navController.navigate(destination.route) {
                                        popUpTo(HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.section.icon,
                                    // The label already gives the accessible name of the tab.
                                    contentDescription = null,
                                )
                            },
                            label = { Text(destination.section.title) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = WELCOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(WELCOME) {
                WelcomeScreen(onContinueClick = {
                    navController.navigate(HOME) { launchSingleTop = true }
                })
            }
            mainDestinations.forEach { destination ->
                composable(destination.route) {
                    MainSectionScreen(section = destination.section)
                }
            }
        }
    }
}
