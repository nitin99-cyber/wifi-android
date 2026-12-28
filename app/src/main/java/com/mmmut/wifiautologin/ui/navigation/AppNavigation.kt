package com.mmmut.wifiautologin.ui.navigation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mmmut.wifiautologin.ui.components.UpdateFlowDialog
import com.mmmut.wifiautologin.ui.screens.about.AboutDeveloperScreen
import com.mmmut.wifiautologin.ui.screens.about.AboutScreen
import com.mmmut.wifiautologin.ui.screens.activity.ActivityScreen
import com.mmmut.wifiautologin.ui.screens.credentials.CredentialsScreen
import com.mmmut.wifiautologin.ui.screens.faq.FaqScreen
import com.mmmut.wifiautologin.ui.screens.home.HomeScreen
import com.mmmut.wifiautologin.ui.screens.onboarding.OnboardingScreen
import com.mmmut.wifiautologin.ui.screens.settings.SettingsScreen
import com.mmmut.wifiautologin.ui.state.MainViewModel
import com.mmmut.wifiautologin.update.AppUpdateManager
import com.mmmut.wifiautologin.update.UpdateManifest
import kotlinx.coroutines.launch
import java.io.File

private const val ROUTE_MAIN_TABS = "main_tabs"

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { topLevelTabs.size }
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute == ROUTE_MAIN_TABS

    var pendingInstall by remember { mutableStateOf<Pair<UpdateManifest, File>?>(null) }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setNotificationsEnabled(granted)
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshPermissions()
    }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        pendingInstall?.let { (manifest, apkFile) ->
            viewModel.recheckInstallPermission(manifest, apkFile)
        }
        pendingInstall = null
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val toggleAutoLoginWithNotificationPrompt: (Boolean) -> Unit = remember(viewModel, context) {
        { enable ->
            viewModel.setAutoLoginEnabled(enable)
            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val toggleNotifications: (Boolean) -> Unit = remember(viewModel, context) {
        { enable ->
            if (!enable) {
                viewModel.setNotificationsEnabled(false)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.setNotificationsEnabled(true)
            }
        }
    }

    val openBatterySettings: () -> Unit = remember(viewModel, context) {
        {
            val batteryIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            val detailsIntent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            )
            runCatching { context.startActivity(batteryIntent) }
                .recoverCatching { context.startActivity(detailsIntent) }
                .onFailure { viewModel.emitMessage("Open Battery settings manually") }
            Unit
        }
    }

    val navigateTopLevel: (AppDestination) -> Unit = remember(pagerState, navController, coroutineScope) {
        { dest ->
            val targetIdx = topLevelTabs.indexOfFirst { it.destination == dest }
            if (targetIdx != -1) {
                val popped = if (navController.currentDestination?.route != ROUTE_MAIN_TABS) {
                    navController.popBackStack(ROUTE_MAIN_TABS, inclusive = false)
                } else {
                    false
                }
                coroutineScope.launch {
                    if (popped) {
                        pagerState.scrollToPage(targetIdx)
                    } else if (pagerState.currentPage != targetIdx || pagerState.isScrollInProgress) {
                        pagerState.animateScrollToPage(
                            page = targetIdx,
                            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                        )
                    }
                }
            }
        }
    }

    val startDestination = remember {
        if (uiState.onboardingDone) ROUTE_MAIN_TABS else AppDestination.ONBOARDING.route
    }

    val indicatorPositionProvider: () -> Float = remember(pagerState) {
        { (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, (topLevelTabs.size - 1).toFloat()) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    FloatingLightNavBar(
                        tabs = topLevelTabs,
                        selectedIndex = pagerState.targetPage,
                        indicatorPositionProvider = indicatorPositionProvider,
                        onSelectTab = navigateTopLevel
                    )
                }
            }
        ) { innerPadding ->
            val isOnboardingRoute =
                currentRoute == AppDestination.ONBOARDING.route ||
                    currentRoute == AppDestination.ONBOARDING_REPLAY.route ||
                    (currentRoute == null && !uiState.onboardingDone)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isOnboardingRoute) Modifier else Modifier.padding(innerPadding))
            ) {
                if (showTopLevelNav && useNavRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(modifier = Modifier.weight(0.15f))
                        topLevelTabs.forEachIndexed { index, tab ->
                            val selected = pagerState.targetPage == index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = null
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        enterTransition = { fadeIn(tween(200)) },
                        exitTransition = { fadeOut(tween(150)) },
                        popEnterTransition = {
                            slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                                initialOffset = { it / 6 }
                            ) + fadeIn(tween(200))
                        },
                        popExitTransition = {
                            slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(200, easing = FastOutSlowInEasing),
                                targetOffset = { it / 6 }
                            ) + fadeOut(tween(160))
                        }
                    ) {
                        composable(AppDestination.ONBOARDING.route) {
                            OnboardingScreen(
                                isReplay = false,
                                onFinish = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(ROUTE_MAIN_TABS) {
                                        popUpTo(AppDestination.ONBOARDING.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(AppDestination.ONBOARDING_REPLAY.route) {
                            OnboardingScreen(
                                isReplay = true,
                                onFinish = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_MAIN_TABS) {
                            // Keep all 4 top-level tabs composed so switching Home / Settings / Accounts / About
                            // runs purely on the GPU with zero teardown, measurement, or first-visit jank.
                            BackHandler(enabled = pagerState.currentPage != 0) {
                                navigateTopLevel(AppDestination.HOME)
                            }

                            HorizontalPager(
                                state = pagerState,
                                beyondBoundsPageCount = topLevelTabs.size - 1,
                                userScrollEnabled = false,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                when (topLevelTabs[page].destination) {
                                    AppDestination.HOME -> {
                                        HomeScreen(
                                            uiState = uiState,
                                            onSignIn = { viewModel.signIn() },
                                            onSignOut = { viewModel.signOut() },
                                            onToggleAutoLogin = toggleAutoLoginWithNotificationPrompt,
                                            onToggleNotifications = toggleNotifications,
                                            onOpenAccounts = { navigateTopLevel(AppDestination.CREDENTIALS) },
                                            onReplayGuide = {
                                                navController.navigate(AppDestination.ONBOARDING_REPLAY.route) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            onDismissFeatureTour = viewModel::completeFeatureTour
                                        )
                                    }

                                    AppDestination.SETTINGS -> {
                                        SettingsScreen(
                                            uiState = uiState,
                                            onRequestLocationPermission = {
                                                locationPermLauncher.launch(
                                                    arrayOf(
                                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                                    )
                                                )
                                            },
                                            onOpenBatterySettings = openBatterySettings,
                                            onSaveUpdateFeedUrl = viewModel::setUpdateFeedUrl,
                                            onCheckForUpdates = viewModel::checkForUpdates,
                                            onOpenFaq = {
                                                navController.navigate(AppDestination.FAQ.route) { launchSingleTop = true }
                                            },
                                            onReplayOnboarding = {
                                                navController.navigate(AppDestination.ONBOARDING_REPLAY.route) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            onOpenAboutDeveloper = {
                                                navController.navigate(AppDestination.ABOUT_DEVELOPER.route) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        )
                                    }

                                    AppDestination.CREDENTIALS -> {
                                        CredentialsScreen(
                                            accounts = uiState.accounts,
                                            activeSlot = uiState.activeSlot,
                                            autoSwitchBackup = uiState.autoSwitchBackup,
                                            encryptionAvailable = uiState.encryptionAvailable,
                                            onSaveAccount = viewModel::saveAccount,
                                            onClearAllAccounts = viewModel::clearAllAccounts,
                                            onSetActiveSlot = viewModel::selectActiveSlot,
                                            onToggleAutoSwitchBackup = viewModel::setAutoSwitchBackup
                                        )
                                    }

                                    AppDestination.ABOUT -> {
                                        AboutScreen()
                                    }

                                    else -> Unit
                                }
                            }
                        }

                        composable(AppDestination.ACTIVITY.route) {
                            ActivityScreen(
                                history = uiState.history,
                                onClearHistory = viewModel::clearHistory
                            )
                        }

                        composable(AppDestination.ABOUT_DEVELOPER.route) {
                            AboutDeveloperScreen(
                                onBack = { navController.popBackStack() },
                                onMessage = viewModel::emitMessage
                            )
                        }

                        composable(AppDestination.FAQ.route) {
                            FaqScreen(
                                onBack = { navController.popBackStack() },
                                onOpenCredentials = { navigateTopLevel(AppDestination.CREDENTIALS) },
                                onOpenBatterySettings = openBatterySettings,
                                onReplayGuide = {
                                    navController.navigate(AppDestination.ONBOARDING_REPLAY.route) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    UpdateFlowDialog(
        state = uiState.updateState,
        onDismiss = viewModel::dismissUpdateState,
        onStartDownload = viewModel::downloadUpdate,
        onRequestInstallPermission = { manifest, apkFile ->
            pendingInstall = manifest to apkFile
            runCatching {
                unknownSourcesLauncher.launch(AppUpdateManager.createUnknownSourcesSettingsIntent(context))
            }.onFailure {
                viewModel.emitMessage("Enable 'Install unknown apps' in Settings.")
            }
        },
        onInstallApk = { apkFile ->
            runCatching {
                context.startActivity(AppUpdateManager.createInstallIntent(context, apkFile))
                viewModel.dismissUpdateState()
            }.onFailure {
                viewModel.emitMessage("Could not launch Android installer.")
            }
        }
    )
}
