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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.swnl.core.auth.AuthSession
import com.app.swnl.core.auth.SupabaseAuthRepository
import com.app.swnl.core.auth.rememberSecureAuthStorage
import com.app.swnl.core.design.SwnlBackground
import com.app.swnl.core.design.SwnlGreen
import com.app.swnl.core.design.SwnlSurface
import com.app.swnl.core.design.SwnlTextSecondary
import com.app.swnl.feature.auth.AuthFormState
import com.app.swnl.feature.auth.AuthPage
import com.app.swnl.feature.auth.AuthScreen
import com.app.swnl.feature.auth.AuthViewModel
import com.app.swnl.feature.main.MainSection
import com.app.swnl.feature.main.MainSectionScreen
import com.app.swnl.feature.profile.ProfileScreen
import com.app.swnl.feature.welcome.WelcomeScreen

private object Routes {

    const val WELCOME =
        "welcome"

    const val AUTH =
        "auth"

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

    val storage =
        rememberSecureAuthStorage()

    val repository =
        remember(
            storage
        ) {
            SupabaseAuthRepository(
                storage
            )
        }

    val authViewModel =
        viewModel {
            AuthViewModel(
                repository
            )
        }

    val session by
    authViewModel
        .session
        .collectAsStateWithLifecycle()

    val form by
    authViewModel
        .form
        .collectAsStateWithLifecycle()

    when (
        val currentSession =
            session
    ) {

        AuthSession.Checking -> {

            AuthScreen(
                state = form,
                session = currentSession,
                model = authViewModel
            )
        }

        AuthSession.CheckFailed -> {

            AuthScreen(
                state = form,
                session = currentSession,
                model = authViewModel
            )
        }

        AuthSession.Recovery -> {

            AuthScreen(
                state = form,
                session = currentSession,
                model = authViewModel
            )
        }

        AuthSession.SignedOut -> {

            SignedOutNavigation(
                form = form,
                model = authViewModel
            )
        }

        is AuthSession.SignedIn -> {

            AuthenticatedNavigation(
                session = currentSession,
                form = form,
                model = authViewModel
            )
        }
    }
}

@Composable
private fun SignedOutNavigation(
    form: AuthFormState,
    model: AuthViewModel
) {

    val navController =
        rememberNavController()

    Scaffold(
        containerColor =
            SwnlBackground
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

                    onLoginClick = {

                        model.page(
                            AuthPage.LOGIN
                        )

                        navController.navigate(
                            Routes.AUTH
                        ) {
                            launchSingleTop =
                                true
                        }
                    },

                    onRegisterClick = {

                        model.page(
                            AuthPage.REGISTER
                        )

                        navController.navigate(
                            Routes.AUTH
                        ) {
                            launchSingleTop =
                                true
                        }
                    }
                )
            }

            composable(
                route =
                    Routes.AUTH
            ) {

                AuthScreen(
                    state = form,
                    session = AuthSession.SignedOut,
                    model = model
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedNavigation(
    session: AuthSession.SignedIn,
    form: AuthFormState,
    model: AuthViewModel
) {

    val navController =
        rememberNavController()

    val backStackEntry by
    navController
        .currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry
            ?.destination
            ?.route

    Scaffold(

        containerColor =
            SwnlBackground,

        bottomBar = {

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

                                        popUpTo(
                                            Routes.HOME
                                        ) {
                                            saveState =
                                                true
                                        }

                                        launchSingleTop =
                                            true

                                        restoreState =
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
    ) { innerPadding ->

        NavHost(
            navController =
                navController,

            startDestination =
                Routes.HOME,

            modifier =
                Modifier.padding(
                    innerPadding
                )
        ) {

            mainDestinations
                .forEach { destination ->

                    composable(
                        route =
                            destination.route
                    ) {

                        if (
                            destination.section ==
                            MainSection.PROFILE
                        ) {

                            ProfileScreen(
                                email =
                                    session.email,

                                isBusy =
                                    form.busy,

                                message =
                                    form.message,

                                onSignOut =
                                    model::signOut
                            )

                        } else {

                            MainSectionScreen(
                                section =
                                    destination.section
                            )
                        }
                    }
                }
        }
    }
}