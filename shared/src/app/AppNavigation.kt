package com.app.swnl.app

import com.app.swnl.data.training.rememberTrainingRepository
import com.app.swnl.feature.training.TrainingViewModel
import com.app.swnl.feature.training.TrainingScreen
import com.app.swnl.feature.routines.rememberGymRoutineModel
import com.app.swnl.feature.dashboard.DashboardViewModel
import com.app.swnl.feature.dashboard.DashboardScreen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.app.swnl.core.auth.rememberProfileStorageFactory
import com.app.swnl.core.design.SwnlBackground
import com.app.swnl.core.design.SwnlGreen
import com.app.swnl.core.design.SwnlSurface
import com.app.swnl.core.design.SwnlTextPrimary
import com.app.swnl.core.design.SwnlTextSecondary
import com.app.swnl.core.designsystem.SwnlIcons
import com.app.swnl.core.designsystem.SwnlPrimaryButton
import com.app.swnl.core.designsystem.SwnlSecondaryButton
import com.app.swnl.data.preferences.rememberUnitsRepository
import com.app.swnl.feature.profile.UnitsViewModel
import com.app.swnl.data.profile.LocalProfileRepository
import com.app.swnl.data.profile.ProfileRepository
import com.app.swnl.domain.model.UserProfile
import com.app.swnl.feature.auth.AuthFormState
import com.app.swnl.feature.auth.AuthPage
import com.app.swnl.feature.auth.AuthScreen
import com.app.swnl.feature.auth.AuthViewModel
import com.app.swnl.feature.main.MainSection
import com.app.swnl.feature.main.MainSectionScreen
import com.app.swnl.feature.onboarding.OnboardingScreen
import com.app.swnl.feature.onboarding.OnboardingViewModel
import com.app.swnl.feature.profile.ProfileAccessState
import com.app.swnl.feature.profile.ProfileSession
import com.app.swnl.feature.profile.ProfileScreen
import com.app.swnl.feature.welcome.WelcomeScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import com.app.swnl.feature.nutrition.NutritionScreen

private object Routes {

    const val WELCOME = "welcome"
    const val AUTH = "auth"
    const val ONBOARDING = "onboarding"

    const val HOME = "home"
    const val TRAINING = "training"
    const val PROGRESS = "progress"
    const val NUTRITION = "nutrition"
    const val PROFILE = "profile"
}

private data class MainDestination(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val section: MainSection
)

private val mainDestinations = listOf(

    MainDestination(
        route = Routes.HOME,
        title = "Inicio",
        icon = SwnlIcons.Home,
        section = MainSection.HOME
    ),

    MainDestination(
        route = Routes.TRAINING,
        title = "Entrenar",
        icon = SwnlIcons.Training,
        section = MainSection.TRAINING
    ),

    MainDestination(
        route = Routes.PROGRESS,
        title = "Progreso",
        icon = SwnlIcons.Progress,
        section = MainSection.PROGRESS
    ),

    MainDestination(
        route = Routes.NUTRITION,
        title = "Nutrición",
        icon = SwnlIcons.Nutrition,
        section = MainSection.NUTRITION
    ),

    MainDestination(
        route = Routes.PROFILE,
        title = "Perfil",
        icon = SwnlIcons.Profile,
        section = MainSection.PROFILE
    )
)

@Composable
fun AppNavigation() {

    val storage = rememberSecureAuthStorage()

    val repository = remember(storage) {

        SupabaseAuthRepository(storage)
    }

    val profileStorageFactory =
        rememberProfileStorageFactory()

    val profileRepository =
        remember(profileStorageFactory) {

            LocalProfileRepository(
                profileStorageFactory
            )
        }

    val authViewModel = viewModel {

        AuthViewModel(repository)
    }

    val session by authViewModel
        .session
        .collectAsStateWithLifecycle()

    val form by authViewModel
        .form
        .collectAsStateWithLifecycle()

    when (val currentSession = session) {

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

            key(currentSession.userId) {

                AuthenticatedFlow(
                    session = currentSession,
                    form = form,
                    model = authViewModel,
                    profileRepository = profileRepository
                )
            }
        }
    }
}

@Composable
private fun SignedOutNavigation(
    form: AuthFormState,
    model: AuthViewModel
) {

    val navController = rememberNavController()

    Scaffold(
        containerColor = SwnlBackground
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.WELCOME,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(Routes.WELCOME) {

                WelcomeScreen(

                    onLoginClick = {

                        model.page(AuthPage.LOGIN)

                        navController.navigate(
                            Routes.AUTH
                        ) {
                            launchSingleTop = true
                        }
                    },

                    onRegisterClick = {

                        model.page(AuthPage.REGISTER)

                        navController.navigate(
                            Routes.AUTH
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.AUTH) {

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
private fun AuthenticatedFlow(
    session: AuthSession.SignedIn,
    form: AuthFormState,
    model: AuthViewModel,
    profileRepository: ProfileRepository
) {

    val profileSession = remember(
        session.userId,
        profileRepository
    ) {

        ProfileSession(
            repository = profileRepository,
            userId = session.userId
        )
    }

    var profileState by remember(profileSession) {

        mutableStateOf<ProfileAccessState>(
            ProfileAccessState.Loading
        )
    }

    val profileScope = rememberCoroutineScope()
    var profileEditBusy by remember(profileSession) { mutableStateOf(false) }
    var profileEditError by remember(profileSession) { mutableStateOf<String?>(null) }

    val currentState = profileState

    LaunchedEffect(profileSession, currentState) {

        when (currentState) {

            ProfileAccessState.Loading -> {

                profileState =
                    withContext(Dispatchers.Default) {

                        profileSession.load()
                    }
            }

            is ProfileAccessState.Saving -> {

                profileState =
                    withContext(Dispatchers.Default) {

                        profileSession.save(
                            currentState.profile
                        )
                    }
            }

            else -> Unit
        }
    }

    when (currentState) {

        ProfileAccessState.Loading -> {

            ProfileStatusScreen(
                title = "Cargando tu perfil",
                description = "Estamos preparando tu espacio deportivo.",
                loading = true
            )
        }

        ProfileAccessState.NeedsOnboarding -> {

            OnboardingNavigation(
                form = form,
                authModel = model,
                onCompleted = { profile ->

                    profileState =
                        ProfileAccessState.Saving(
                            profile
                        )
                }
            )
        }

        is ProfileAccessState.Saving -> {

            ProfileStatusScreen(
                title = "Guardando tu perfil",
                description = "Estamos guardando tus datos deportivos.",
                loading = true
            )
        }

        is ProfileAccessState.Ready -> {

            AuthenticatedNavigation(
                session = session,
                profile = currentState.profile,
                form = form,
                model = model,
                profileEditBusy = profileEditBusy,
                profileEditError = profileEditError,
                onClearProfileEditError = { profileEditError = null },
                onEditProfile = { updated ->
                    if (!profileEditBusy && !form.busy) {
                        profileEditBusy = true
                        profileEditError = null
                        profileScope.launch {
                            try {
                                val result = withContext(Dispatchers.Default) { profileSession.save(updated) }
                                if (result is ProfileAccessState.Ready) profileState = result
                                else profileEditError = "No se ha podido guardar el perfil. Tus datos anteriores se mantienen."
                            } finally {
                                profileEditBusy = false
                            }
                        }
                    }
                }
            )
        }

        ProfileAccessState.LoadFailed -> {

            ProfileStatusScreen(
                title = "No se ha podido cargar tu perfil",
                description = "Tus datos no se han eliminado. Vuelve a intentar cargar el perfil.",
                onRetry = {

                    profileState =
                        ProfileAccessState.Loading
                },
                onSignOut = model::signOut,
                isBusy = form.busy,
                message = form.message
            )
        }

        is ProfileAccessState.SaveFailed -> {

            ProfileStatusScreen(
                title = "No se ha podido guardar tu perfil",
                description = "Conservamos los datos introducidos mientras permanezcas en esta pantalla. Intenta guardarlos de nuevo.",
                onRetry = {

                    profileState =
                        ProfileAccessState.Saving(
                            currentState.profile
                        )
                },
                onSignOut = model::signOut,
                isBusy = form.busy,
                message = form.message
            )
        }
    }
}

@Composable
private fun ProfileStatusScreen(
    title: String,
    description: String,
    loading: Boolean = false,
    onRetry: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    isBusy: Boolean = false,
    message: String? = null
) {

    Scaffold(
        containerColor = SwnlBackground
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(26.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.Center
        ) {

            Text(
                text = "SWNL",
                color = SwnlGreen,
                style = MaterialTheme.typography
                    .headlineLarge,
                fontWeight = FontWeight.Black
            )

            Spacer(Modifier.height(30.dp))

            if (loading) {

                CircularProgressIndicator(
                    color = SwnlGreen
                )

                Spacer(Modifier.height(24.dp))
            }

            Text(
                text = title,
                color = SwnlTextPrimary,
                style = MaterialTheme.typography
                    .headlineSmall,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = description,
                color = SwnlTextSecondary,
                style = MaterialTheme.typography
                    .bodyLarge,
                textAlign = TextAlign.Center
            )

            if (onRetry != null) {

                Spacer(Modifier.height(28.dp))

                SwnlPrimaryButton(
                    text = "REINTENTAR",
                    onClick = onRetry,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (onSignOut != null) {

                Spacer(Modifier.height(12.dp))

                SwnlSecondaryButton(
                    text = if (isBusy) {
                        "CERRANDO SESIÓN..."
                    } else {
                        "CERRAR SESIÓN"
                    },
                    onClick = onSignOut,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            message?.let {

                Spacer(Modifier.height(16.dp))

                Text(
                    text = it,
                    color = SwnlTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun OnboardingNavigation(
    form: AuthFormState,
    authModel: AuthViewModel,
    onCompleted: (UserProfile) -> Unit
) {

    val navController = rememberNavController()

    Scaffold(
        containerColor = SwnlBackground
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.ONBOARDING,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(Routes.ONBOARDING) {

                val onboardingModel: OnboardingViewModel =
                    viewModel {

                        OnboardingViewModel()
                    }

                val state by onboardingModel
                    .uiState
                    .collectAsStateWithLifecycle()

                LaunchedEffect(state.completedProfile) {

                    state.completedProfile?.let {

                        onCompleted(it)
                    }
                }

                OnboardingScreen(
                    state = state,
                    model = onboardingModel,
                    onSignOut = authModel::signOut,
                    isBusy = form.busy,
                    message = form.message
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedNavigation(
    session: AuthSession.SignedIn,
    profile: UserProfile,
    form: AuthFormState,
    model: AuthViewModel,
    profileEditBusy: Boolean,
    profileEditError: String?,
    onClearProfileEditError: () -> Unit,
    onEditProfile: (UserProfile) -> Unit,
) {

    val navController = rememberNavController()

    val backStackEntry by navController
        .currentBackStackEntryAsState()

    val currentRoute = backStackEntry
        ?.destination
        ?.route

    val sectionAccent = if (currentRoute == Routes.NUTRITION) SwnlGreen
        else com.app.swnl.feature.progress.sportAccent(profile.sport)
    com.app.swnl.core.design.SwnlSectionTheme(sectionAccent) {

    Scaffold(
        containerColor = SwnlBackground,

        bottomBar = {
            MainNavigationBar(currentRoute) { destination ->
                navController.navigate(destination.route) {
                    popUpTo(Routes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {

            mainDestinations.forEach { destination ->

                composable(destination.route) {

                    if (
                        destination.section ==
                        MainSection.PROFILE
                    ) {

                        val unitsRepository = rememberUnitsRepository()
                        val unitsModel = viewModel<UnitsViewModel>(key = "units-${session.userId}") {
                            UnitsViewModel(unitsRepository, session.userId)
                        }
                        val unitsState by unitsModel.state.collectAsStateWithLifecycle()

                        ProfileScreen(
                            email = session.email,
                            profile = profile,
                            isBusy = form.busy,
                            message = form.message,
                            onSignOut = model::signOut,
                            unitsState = unitsState,
                            onSelectUnits = unitsModel::select,
                            onRetryUnits = unitsModel::load,
                            editBusy = profileEditBusy,
                            editError = profileEditError,
                            onClearEditError = onClearProfileEditError,
                            onEditProfile = onEditProfile,
                        )

                    } else if (destination.section == MainSection.NUTRITION) {
                        NutritionScreen(session.userId)
                    } else if (destination.section == MainSection.TRAINING) {
                        val repository = rememberTrainingRepository(session.userId)
                        val trainingModel = viewModel<TrainingViewModel>(key = "training-${session.userId}-${profile.sport}") {
                            TrainingViewModel(repository, profile.sport)
                        }
                        val trainingState by trainingModel.state.collectAsStateWithLifecycle()
                        val routineModel = if (profile.sport == com.app.swnl.domain.model.SportType.GYM) {
                            rememberGymRoutineModel(session.userId)
                        } else null
                        TrainingScreen(profile.sport, trainingModel, trainingState, routineModel)
                    } else if (destination.section == MainSection.PROGRESS) {
                        com.app.swnl.feature.progress.ProgressScreen(profile, session.userId)
                    } else if (destination.section == MainSection.HOME) {
                        val repository = rememberTrainingRepository(session.userId)
                        val dashboardModel = viewModel<DashboardViewModel>(key = "dashboard-${session.userId}-${profile.sport}") {
                            DashboardViewModel(repository, profile.sport)
                        }
                        val activity by dashboardModel.state.collectAsStateWithLifecycle()
                        DashboardScreen(
                            profile = profile,
                            activity = activity,
                            onRetryActivity = dashboardModel::load,
                            onOpenProgress = {
                                navController.navigate(Routes.PROGRESS) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenTraining = {
                                navController.navigate(Routes.TRAINING) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenNutrition = {
                                navController.navigate(Routes.NUTRITION) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenProfile = {
                                navController.navigate(Routes.PROFILE) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    } else {

                        MainSectionScreen(
                            section = destination.section,
                            profile = profile
                        )
                    }
                }
            }
        }
    }
}
}

@Composable
private fun MainNavigationBar(currentRoute: String?, onNavigate: (MainDestination) -> Unit) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val labelStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
    val labelWidth = mainDestinations.maxOf { measurer.measure(it.title, labelStyle).size.width }
    val minimumWidth = with(density) { labelWidth.toDp() } + 24.dp
    Surface(color = SwnlSurface) {
        BoxWithConstraints(Modifier.fillMaxWidth().windowInsetsPadding(NavigationBarDefaults.windowInsets)) {
            // Balance the rows when enlarged labels no longer fit in a single row.
            val capacity = (maxWidth / minimumWidth).toInt().coerceIn(1, mainDestinations.size)
            val rowCount = (mainDestinations.size + capacity - 1) / capacity
            val rowSize = (mainDestinations.size + rowCount - 1) / rowCount
            Column {
                mainDestinations.chunked(rowSize).forEach { destinations ->
                    NavigationBar(containerColor = SwnlSurface, tonalElevation = 0.dp, windowInsets = WindowInsets(0, 0, 0, 0)) {
                        destinations.forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { if (!selected) onNavigate(destination) },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(destination.title, style = labelStyle, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SwnlBackground,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = SwnlTextSecondary,
                                    unselectedTextColor = SwnlTextSecondary,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
