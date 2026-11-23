package com.app.swnl.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.swnl.core.design.SwnlBackground
import com.app.swnl.core.design.SwnlGreen
import com.app.swnl.core.design.SwnlSurface
import com.app.swnl.core.design.SwnlTextSecondary
import com.app.swnl.feature.main.MainSection
import com.app.swnl.feature.main.MainSectionScreen
import com.app.swnl.feature.welcome.WelcomeScreen

private object Routes {

    const val WELCOME =
        "welcome"

    const val HOME =
        "home"

    const val TRAINING =
        "training"

    const val PROGRESS =
        "progress"

    const val NUTRITION =
        "nutrition"

    const val PROFILE =
        "profile"
}

private data class MainDestination(
    val route: String,
    val title: String,
    val symbol: String,
    val section: MainSection
)

private val mainDestinations =
    listOf(

        MainDestination(
            route =
                Routes.HOME,
            title =
                "Inicio",
            symbol =
                "⌂",
            section =
                MainSection.HOME
        ),

        MainDestination(
            route =
                Routes.TRAINING,
            title =
                "Entrenar",
            symbol =
                "▶",
            section =
                MainSection.TRAINING
        ),

        MainDestination(
            route =
                Routes.PROGRESS,
            title =
                "Progreso",
            symbol =
                "↗",
            section =
                MainSection.PROGRESS
        ),

        MainDestination(
            route =
                Routes.NUTRITION,
            title =
                "Nutrición",
            symbol =
                "●",
            section =
                MainSection.NUTRITION
        ),

        MainDestination(
            route =
                Routes.PROFILE,
            title =
                "Perfil",
            symbol =
                "☺",
            section =
                MainSection.PROFILE
        )
    )

@Composable
fun AppNavigation() {

    val navController =
        rememberNavController()

    val backStackEntry by
    navController
        .currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry
            ?.destination
            ?.route

    val mainRoutes =
        mainDestinations
            .map {
                it.route
            }

    Scaffold(

        containerColor =
            SwnlBackground,

        bottomBar = {

            if (
                currentRoute in
                mainRoutes
            ) {

                NavigationBar(
                    containerColor =
                        SwnlSurface,

                    tonalElevation =
                        0.dp
                ) {

                    mainDestinations
                        .forEach { destination ->

                            val selected =
                                currentRoute ==
                                        destination.route

                            NavigationBarItem(

                                selected =
                                    selected,

                                onClick = {

                                    if (!selected) {

                                        navController.navigate(
                                            destination.route
                                        ) {

                                            launchSingleTop =
                                                true
                                        }
                                    }
                                },

                                icon = {

                                    Text(
                                        text =
                                            destination.symbol,

                                        fontWeight =
                                            FontWeight.Black
                                    )
                                },

                                label = {

                                    Text(
                                        text =
                                            destination.title,

                                        style =
                                            MaterialTheme
                                                .typography
                                                .labelLarge
                                    )
                                },

                                colors =
                                    NavigationBarItemDefaults
                                        .colors(

                                            selectedIconColor =
                                                SwnlBackground,

                                            selectedTextColor =
                                                SwnlGreen,

                                            indicatorColor =
                                                SwnlGreen,

                                            unselectedIconColor =
                                                SwnlTextSecondary,

                                            unselectedTextColor =
                                                SwnlTextSecondary
                                        )
                            )
                        }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController =
                navController,

            startDestination =
                Routes.WELCOME,

            modifier =
                Modifier.padding(
                    innerPadding
                )
        ) {

            composable(
                route =
                    Routes.WELCOME
            ) {

                WelcomeScreen(

                    onContinueClick = {

                        navController.navigate(
                            Routes.HOME
                        ) {

                            popUpTo(
                                Routes.WELCOME
                            ) {
                                inclusive =
                                    true
                            }
                        }
                    }
                )
            }

            mainDestinations
                .forEach { destination ->

                    composable(
                        route =
                            destination.route
                    ) {

                        MainSectionScreen(
                            section =
                                destination.section
                        )
                    }
                }
        }
    }
}