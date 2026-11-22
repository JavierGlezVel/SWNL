package com.app.swnl.app

import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.swnl.core.auth.*
import com.app.swnl.feature.auth.*
import com.app.swnl.core.designsystem.SwnlPrimaryButton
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
    val storage = rememberSecureAuthStorage()
    val repository = remember(storage) { SupabaseAuthRepository(storage) }
    val model = viewModel { AuthViewModel(repository) }
    val session by model.session.collectAsStateWithLifecycle()
    val form by model.form.collectAsStateWithLifecycle()
    if (session !is AuthSession.SignedIn) {
        AuthScreen(form, session, model)
    } else {
        AuthenticatedNavigation(session as AuthSession.SignedIn, form, model)
    }
}

// Removing this composition on sign-out also removes its entire navigation stack.
@Composable
private fun AuthenticatedNavigation(session: AuthSession.SignedIn, form: AuthFormState, model: AuthViewModel) {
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
            startDestination = HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            mainDestinations.forEach { destination ->
                composable(destination.route) {
                    if (destination.section == MainSection.PROFILE) {
                        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Perfil", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
                            Text(session.email)
                            Text("Tu perfil deportivo se configurará en el próximo bloque.")
                            SwnlPrimaryButton("Cerrar sesión", model::signOut, isLoading = form.busy)
                            form.message?.let { Text(it) }
                        }
                    } else MainSectionScreen(section = destination.section)
                }
            }
        }
    }
}
