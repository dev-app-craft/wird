package com.wird.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wird.app.data.AppContainer
import com.wird.app.data.PrefsState
import com.wird.app.reminders.Reminders
import com.wird.app.ui.components.Routes
import com.wird.app.ui.components.WirdBottomBar
import com.wird.app.ui.components.WirdDrawer
import com.wird.app.ui.motion.SpatialEasing
import com.wird.app.ui.screens.AdhkarScreen
import com.wird.app.ui.screens.HomeScreen
import com.wird.app.ui.screens.SettingsScreen
import com.wird.app.ui.util.rememberDailySummary
import com.wird.app.ui.screens.KnowledgeScreen
import com.wird.app.ui.screens.SplashScreen
import com.wird.app.ui.screens.TasbihScreen
import com.wird.app.ui.screens.TasksScreen
import com.wird.app.ui.theme.WirdColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Cross-screen requests: quick-access tiles ask the adhkar screen to open a chapter. */
class AppUiState {
    var requestedChapter by mutableStateOf<String?>(null)
    var focusKnowledgeSearch by mutableStateOf(false)
    var openKnowledgeFavorites by mutableStateOf(false)
}

private const val DUA_CHAPTER = "أدعية مختارة"

private val TabRoutes = setOf(Routes.HOME, Routes.ADHKAR, Routes.TASBIH, Routes.TASKS, Routes.KNOWLEDGE)

@Composable
fun WirdRoot(container: AppContainer) {
    val navController = rememberNavController()
    val prefs by container.prefs.state.collectAsStateWithLifecycle(initialValue = PrefsState())
    val uiState = remember { AppUiState() }
    var drawerOpen by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        scope.launch {
            container.prefs.setNotifications(granted)
            if (granted) {
                val tasks = container.taskDao.getAll()
                tasks.forEach { Reminders.schedule(context, it, true) }
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val onTab = currentRoute in TabRoutes

    Box(Modifier.fillMaxSize().background(WirdColors.BgTop)) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            enterTransition = {
                if (initialState.destination.route == Routes.SPLASH) {
                    fadeIn(tween(420, easing = SpatialEasing)) + slideInVertically(tween(420, easing = SpatialEasing)) { it / 14 }
                } else {
                    fadeIn(tween(200))
                }
            },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(200)) },
            popExitTransition = { fadeOut(tween(180)) },
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinish = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    container = container,
                    prefs = prefs,
                    onOpenDrawer = { drawerOpen = true },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenAdhkarChapter = { chapter ->
                        uiState.requestedChapter = chapter
                        navController.navigate(Routes.ADHKAR) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenTasbih = { navController.navigateTab(Routes.TASBIH) },
                    onOpenTasks = { navController.navigateTab(Routes.TASKS) },
                    onOpenSearch = {
                        uiState.focusKnowledgeSearch = true
                        navController.navigateTab(Routes.KNOWLEDGE)
                    },
                )
            }
            composable(Routes.ADHKAR) {
                AdhkarScreen(container = container, prefs = prefs, uiState = uiState, onGoHome = { navController.navigateTab(Routes.HOME) })
            }
            composable(Routes.TASBIH) {
                TasbihScreen(
                    container = container, prefs = prefs, uiState = uiState,
                    onGoHome = { navController.navigateTab(Routes.HOME) },
                )
            }
            composable(Routes.TASKS) {
                TasksScreen(
                    container = container, prefs = prefs, uiState = uiState,
                    onGoHome = { navController.navigateTab(Routes.HOME) },
                )
            }
            composable(Routes.KNOWLEDGE) {
                KnowledgeScreen(
                    container = container, prefs = prefs, uiState = uiState,
                    onGoHome = { navController.navigateTab(Routes.HOME) },
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    prefs = prefs,
                    onBack = { navController.popBackStack() },
                    onFontStep = { step -> scope.launch { container.prefs.setFontStep(step) } },
                    onHijriOffset = { offset -> scope.launch { container.prefs.setHijriOffset(offset) } },
                    onNotifications = { enabled ->
                        scope.launch {
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Reminders.canNotify(context)) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                container.prefs.setNotifications(enabled)
                                val tasks = container.taskDao.getAll()
                                if (!enabled) Reminders.cancelAll(context, tasks)
                                else tasks.forEach { Reminders.schedule(context, it, true) }
                            }
                        }
                    },
                    onHaptics = { enabled -> scope.launch { container.prefs.setHaptics(enabled) } },
                    onSound = { enabled -> scope.launch { container.prefs.setSound(enabled) } },
                )
            }
        }

        if (onTab) {
            WirdBottomBar(
                currentRoute = currentRoute,
                onSelect = { route -> navController.navigateTab(route) },
                onTasbih = { navController.navigateTab(Routes.TASBIH) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        val dailySummaryState = rememberDailySummary(container, prefs)
        WirdDrawer(
            open = drawerOpen,
            onClose = { drawerOpen = false },
            todayPct = dailySummaryState.pct,
            streak = dailySummaryState.streak,
            onGoHome = { navController.navigateTab(Routes.HOME) },
            onGoAdhkar = {
                uiState.requestedChapter = null
                navController.navigateTab(Routes.ADHKAR)
            },
            onGoTasbih = { navController.navigateTab(Routes.TASBIH) },
            onGoDua = {
                uiState.requestedChapter = DUA_CHAPTER
                navController.navigateTab(Routes.ADHKAR)
            },
            onGoFavorites = {
                uiState.openKnowledgeFavorites = true
                navController.navigateTab(Routes.KNOWLEDGE)
            },
            onGoTasks = { navController.navigateTab(Routes.TASKS) },
            onGoSettings = { navController.navigate(Routes.SETTINGS) },
        )
    }
}

private fun androidx.navigation.NavHostController.navigateTab(route: String) {
    if (currentDestination?.route == route) return
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Suppress("unused")
private suspend fun noopIo(block: () -> Unit) = withContext(Dispatchers.IO) { block() }
