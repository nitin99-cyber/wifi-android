package com.mmmut.wifiautologin.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(val route: String) {
    HOME("home"),
    SETTINGS("settings"),
    CREDENTIALS("accounts"),
    ABOUT("about"),
    ABOUT_DEVELOPER("about_developer"),
    FAQ("faq"),
    ACTIVITY("activity"),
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
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    TopLevelTab(
        destination = AppDestination.SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    ),
    TopLevelTab(
        destination = AppDestination.CREDENTIALS,
        label = "Accounts",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    ),
    TopLevelTab(
        destination = AppDestination.ABOUT,
        label = "About",
        selectedIcon = Icons.Filled.Info,
        unselectedIcon = Icons.Outlined.Info
    )
)
