package com.app.swnl.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.swnl.feature.main.MainSection
import com.app.swnl.feature.main.MainSectionScreen
import com.app.swnl.feature.welcome.WelcomeScreen

private object Routes {

    const val WELCOME = "welcome"

    const val HOME = "home"

    const val TRAINING = "training"

    const val PROGRESS = "progress"

    const val NUTRITION = "nutrition"

    const val PROFILE = "profile"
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
            route = Routes.HOME,
            title = "Inicio",
            symbol = "⌂",
            section = MainSection.HOME
        ),

        MainDestination(
            route = Routes.TRAINING,
            title = "Entrenar",
            symbol = "▶",
            section = MainSection.TRAINING
        ),

        MainDestination(
            route = Routes.PROGRESS,
            title = "Progreso",
            symbol = "↗",
            section = MainSection.PROGRESS
        ),

        MainDestination(
            route = Routes.NUTRITION,
            title = "Nutrición",
            symbol = "●",
            section = MainSection.NUTRITION
        ),

        MainDestination(
            route = Routes.PROFILE,
            title = "Perfil",
            symbol = "☺",
            section = MainSection.PROFILE
        )
    )

@Composable
fun AppNavigation() {

    val navController =
        rememberNavController()

    var currentRoute by
    remember {
        mutableStateOf(
            Routes.WELCOME
        )
    }

    val showBottomBar =
        currentRoute !=
                Routes.WELCOME

    Scaffold(

        bottomBar = {

            if (showBottomBar) {

                NavigationBar {

                    mainDestinations
                        .forEach { destination ->

                            NavigationBarItem(

                                selected =
                                    currentRoute ==
                                            destination.route,

                                onClick = {

                                    currentRoute =
                                        destination.route

                                    navController.navigate(
                                        destination.route
                                    )
                                },

                                icon = {

                                    Text(
                                        text =
                                            destination.symbol
                                    )
                                },

                                label = {

                                    Text(
                                        text =
                                            destination.title
                                    )
                                }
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

                        currentRoute =
                            Routes.HOME

                        navController.navigate(
                            Routes.HOME
                        )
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