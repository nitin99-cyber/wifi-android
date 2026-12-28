package com.mmmut.wifiautologin.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(val route: String) {
    HOME("home"),
    ACTIVITY("activity"),
    SETTINGS("settings"),
    CREDENTIALS("credentials"),
    ABOUT("about"),
    FAQ("faq"),
    LICENSES("licenses"),
    ONBOARDING("onboarding"),
    ONBOARDING_REPLAY("onboarding_replay")
}

data class TopLevelTab(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val topLevelTabs = listOf(
    TopLevelTab(
        destination = AppDestination.HOME,
        label = "Home",
        selectedIcon = Icons.Filled.Wifi,
        unselectedIcon = Icons.Outlined.Wifi
    ),
    TopLevelTab(
        destination = AppDestination.ACTIVITY,
        label = "Activity",
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    ),
    TopLevelTab(
        destination = AppDestination.SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)
