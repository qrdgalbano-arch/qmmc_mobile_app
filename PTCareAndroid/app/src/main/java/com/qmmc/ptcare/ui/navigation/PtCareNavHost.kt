package com.qmmc.ptcare.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.qmmc.ptcare.model.SessionSummary
import com.qmmc.ptcare.ui.screens.AboutAppScreen
import com.qmmc.ptcare.ui.screens.ActiveSessionScreen
import com.qmmc.ptcare.ui.screens.AlignmentScreen
import com.qmmc.ptcare.ui.screens.ExerciseCompletedScreen
import com.qmmc.ptcare.ui.screens.ExercisePlanScreen
import com.qmmc.ptcare.ui.screens.ExercisesTodayScreen
import com.qmmc.ptcare.ui.screens.HomeScreen
import com.qmmc.ptcare.ui.screens.InjuryReportScreen
import com.qmmc.ptcare.ui.screens.InstructionsScreen
import com.qmmc.ptcare.ui.screens.LoginScreen
import com.qmmc.ptcare.ui.screens.MyInfoScreen
import com.qmmc.ptcare.ui.screens.SettingsScreen
import com.qmmc.ptcare.ui.screens.SyncStatusScreen
import com.qmmc.ptcare.ui.theme.PtCareTheme
import com.qmmc.ptcare.viewmodel.PtCareViewModel

object PtCareRoutes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val EXERCISE_PLAN = "exercise_plan"
    const val EXERCISES_TODAY = "exercises_today"
    const val INSTRUCTIONS = "instructions"
    const val ALIGNMENT = "alignment"
    const val ACTIVE_SESSION = "active_session"
    const val EXERCISE_COMPLETED = "exercise_completed"
    const val INJURY_REPORT = "injury_report?painScore={painScore}"
    const val MY_INFO = "my_info"
    const val SETTINGS = "settings"
    const val SYNC_STATUS = "sync_status"
    const val ABOUT_APP = "about_app"

    fun injuryReport(painScore: Int? = null): String =
        if (painScore != null) "injury_report?painScore=$painScore" else "injury_report?painScore=-1"
}

@Composable
fun PtCareApp(
    viewModel: PtCareViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    fun navigateHome() {
        navController.navigate(PtCareRoutes.HOME) {
            popUpTo(PtCareRoutes.HOME) { inclusive = true }
            launchSingleTop = true
        }
    }

    PtCareTheme(
        highContrast = uiState.settings.highContrast,
        textSizeScale = uiState.settings.textSizeScale
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                NavHost(
                    navController = navController,
                    startDestination = PtCareRoutes.LOGIN
                ) {
                    composable(PtCareRoutes.LOGIN) {
                        LoginScreen(
                            onLoginSuccess = {
                                viewModel.login()
                                navController.navigate(PtCareRoutes.HOME) {
                                    popUpTo(PtCareRoutes.LOGIN) { inclusive = true }
                                }
                            },
                            onAboutClick = { navController.navigate(PtCareRoutes.ABOUT_APP) }
                        )
                    }

                    composable(PtCareRoutes.HOME) {
                        HomeScreen(
                            patientGreetingName = uiState.patient.displayGreetingName,
                            isOnline = uiState.isOnline,
                            onToggleOnline = viewModel::toggleOnlineSimulation,
                            onLogout = {
                                viewModel.logout()
                                navController.navigate(PtCareRoutes.LOGIN) {
                                    popUpTo(PtCareRoutes.HOME) { inclusive = true }
                                }
                            },
                            onExercisePlanClick = { navController.navigate(PtCareRoutes.EXERCISE_PLAN) },
                            onMyInfoClick = { navController.navigate(PtCareRoutes.MY_INFO) },
                            onSettingsClick = { navController.navigate(PtCareRoutes.SETTINGS) },
                            onSyncClick = { navController.navigate(PtCareRoutes.SYNC_STATUS) },
                            onInjuryReportClick = { navController.navigate(PtCareRoutes.injuryReport()) },
                            onAboutAppClick = { navController.navigate(PtCareRoutes.ABOUT_APP) }
                        )
                    }

                    composable(PtCareRoutes.EXERCISE_PLAN) {
                        ExercisePlanScreen(
                            dayPlans = uiState.dayPlans,
                            onHomeClick = ::navigateHome,
                            onBackClick = { navController.popBackStack() },
                            onSelectDay = { dayId ->
                                viewModel.selectDay(dayId)
                                navController.navigate(PtCareRoutes.EXERCISES_TODAY)
                            }
                        )
                    }

                    composable(PtCareRoutes.EXERCISES_TODAY) {
                        ExercisesTodayScreen(
                            dayPlan = uiState.selectedDay,
                            onHomeClick = ::navigateHome,
                            onBackClick = { navController.popBackStack() },
                            onStartExercise = { exerciseId ->
                                viewModel.selectExercise(exerciseId)
                                navController.navigate(PtCareRoutes.INSTRUCTIONS)
                            }
                        )
                    }

                    composable(PtCareRoutes.INSTRUCTIONS) {
                        InstructionsScreen(
                            exercise = uiState.selectedExercise,
                            onHomeClick = ::navigateHome,
                            onBackClick = { navController.popBackStack() },
                            onStartSession = { navController.navigate(PtCareRoutes.ALIGNMENT) }
                        )
                    }

                    composable(PtCareRoutes.ALIGNMENT) {
                        AlignmentScreen(
                            exerciseName = uiState.selectedExercise.name,
                            onAlignedStart = {
                                navController.navigate(PtCareRoutes.ACTIVE_SESSION) {
                                    popUpTo(PtCareRoutes.ALIGNMENT) { inclusive = true }
                                }
                            },
                            onCancel = { navController.popBackStack() }
                        )
                    }

                    composable(PtCareRoutes.ACTIVE_SESSION) {
                        ActiveSessionScreen(
                            exercise = uiState.selectedExercise,
                            activeSetNumber = uiState.activeSetNumber,
                            onCompleteSet = { reps, durationSec ->
                                viewModel.completeActiveSet(reps, durationSec)
                                navController.navigate(PtCareRoutes.EXERCISE_COMPLETED) {
                                    popUpTo(PtCareRoutes.ACTIVE_SESSION) { inclusive = true }
                                }
                            },
                            onReportPainAndExit = { painScore ->
                                navController.navigate(PtCareRoutes.injuryReport(painScore)) {
                                    popUpTo(PtCareRoutes.ACTIVE_SESSION) { inclusive = true }
                                }
                            },
                            onEndSessionEarly = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(PtCareRoutes.EXERCISE_COMPLETED) {
                        val summary = uiState.lastSessionSummary ?: SessionSummary(
                            exerciseId = uiState.selectedExercise.id,
                            exerciseName = uiState.selectedExercise.name,
                            setsCompleted = 1,
                            totalSets = uiState.selectedExercise.sets,
                            repsCompleted = uiState.selectedExercise.repsPerSet,
                            totalReps = uiState.selectedExercise.sets * uiState.selectedExercise.repsPerSet,
                            durationSeconds = 180
                        )
                        ExerciseCompletedScreen(
                            summary = summary,
                            onProceedNextSet = {
                                viewModel.prepareNextSet()
                                navController.navigate(PtCareRoutes.ALIGNMENT) {
                                    popUpTo(PtCareRoutes.EXERCISE_COMPLETED) { inclusive = true }
                                }
                            },
                            onReturnToPlan = {
                                navController.navigate(PtCareRoutes.EXERCISE_PLAN) {
                                    popUpTo(PtCareRoutes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            onFeelPain = {
                                navController.navigate(PtCareRoutes.injuryReport())
                            }
                        )
                    }

                    composable(
                        route = PtCareRoutes.INJURY_REPORT,
                        arguments = listOf(
                            navArgument("painScore") {
                                type = NavType.IntType
                                defaultValue = -1
                            }
                        )
                    ) { entry ->
                        val rawScore = entry.arguments?.getInt("painScore") ?: -1
                        InjuryReportScreen(
                            isOnline = uiState.isOnline,
                            initialPainScore = if (rawScore in 0..10) rawScore else null,
                            onHomeClick = ::navigateHome,
                            onBackClick = { navController.popBackStack() },
                            onSubmitReport = viewModel::submitInjuryReport
                        )
                    }

                    composable(PtCareRoutes.MY_INFO) {
                        MyInfoScreen(
                            patient = uiState.patient,
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(PtCareRoutes.SETTINGS) {
                        SettingsScreen(
                            settings = uiState.settings,
                            onSelectTextSize = viewModel::setTextSizeScale,
                            onToggleHighContrast = viewModel::setHighContrast,
                            onToggleReminders = viewModel::setRemindersEnabled,
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(PtCareRoutes.SYNC_STATUS) {
                        SyncStatusScreen(
                            lastSyncedLabel = uiState.lastSyncedLabel,
                            syncRecords = uiState.syncRecords,
                            onSyncRecord = viewModel::syncSingleRecord,
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(PtCareRoutes.ABOUT_APP) {
                        AboutAppScreen(
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

