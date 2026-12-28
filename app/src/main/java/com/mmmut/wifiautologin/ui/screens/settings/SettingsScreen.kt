package com.mmmut.wifiautologin.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.SwitchAccount
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mmmut.wifiautologin.data.AppearanceMode
import com.mmmut.wifiautologin.ui.components.SettingsListItem
import com.mmmut.wifiautologin.ui.components.SettingsSectionHeader
import com.mmmut.wifiautologin.ui.components.SettingsSwitchItem
import com.mmmut.wifiautologin.ui.state.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("UNUSED_PARAMETER")
@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onOpenCredentials: () -> Unit,
    onSignOutDevice: () -> Unit,
    onClearAllCredentials: () -> Unit,
    onToggleAutoLogin: (Boolean) -> Unit,
    onToggleAutoSwitchBackup: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onSetAppearance: (AppearanceMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSaveUpdateFeedUrl: (String) -> Unit,
    onCheckForUpdates: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenLicenses: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }
    var showUpdateUrlDialog by remember { mutableStateOf(false) }
    var showWidgetGuide by remember { mutableStateOf(false) }
    var showTileGuide by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Settings") })
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) {
                item {
                    SettingsSectionHeader("Account")
                    val savedCount = uiState.configuredAccounts.size
                    SettingsListItem(
                        headline = "Saved accounts",
                        supporting = when (savedCount) {
                            0 -> "No accounts saved yet (up to 2)"
                            1 -> "1 of 2 accounts saved • Active: ${uiState.activeAccount?.label}"
                            else -> "2 of 2 accounts saved • Active: ${uiState.activeAccount?.label}"
                        },
                        leadingIcon = Icons.Outlined.Key,
                        onClick = onOpenCredentials
                    )
                    SettingsSwitchItem(
                        headline = "Try backup account automatically",
                        supporting = "If your main account cannot sign in, quietly try your backup account",
                        leadingIcon = Icons.Outlined.SwitchAccount,
                        checked = uiState.autoSwitchBackup,
                        onCheckedChange = onToggleAutoSwitchBackup
                    )
                    SettingsListItem(
                        headline = "Sign out from this phone",
                        supporting = "Sign out of MMMUT campus Wi-Fi",
                        leadingIcon = Icons.AutoMirrored.Outlined.Logout,
                        onClick = onSignOutDevice
                    )
                    SettingsListItem(
                        headline = "Remove saved accounts",
                        supporting = "Removes both saved accounts from your phone",
                        leadingIcon = Icons.Outlined.DeleteOutline,
                        onClick = { showClearDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    SettingsSectionHeader("Automatic sign-in")
                    SettingsSwitchItem(
                        headline = "Automatic sign-in",
                        supporting = "Saves battery by waking up only when you join MMMUT Wi-Fi",
                        leadingIcon = Icons.Outlined.Wifi,
                        checked = uiState.autoLoginEnabled,
                        onCheckedChange = onToggleAutoLogin
                    )
                    SettingsSwitchItem(
                        headline = "Status alerts",
                        supporting = "Show a quick message when MMMUT Wi-Fi signs in or out",
                        leadingIcon = Icons.Outlined.Notifications,
                        checked = uiState.notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                    if (!uiState.hasLocationPermission) {
                        SettingsListItem(
                            headline = "Allow Wi-Fi name check",
                            supporting = "Optional: helps the pull-down shortcut ignore home Wi-Fi",
                            leadingIcon = Icons.Outlined.LocationOn,
                            onClick = onRequestLocationPermission
                        )
                    }
                    SettingsListItem(
                        headline = "Keep auto sign-in active",
                        supporting = "Open battery settings if your phone pauses automatic sign-in",
                        leadingIcon = Icons.Outlined.BatterySaver,
                        onClick = onOpenBatterySettings
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    SettingsSectionHeader("One-tap shortcuts")
                    SettingsListItem(
                        headline = "Home-screen button",
                        supporting = "How to add the one-tap Sign in / Sign out widget",
                        leadingIcon = Icons.Outlined.Widgets,
                        onClick = { showWidgetGuide = true }
                    )
                    SettingsListItem(
                        headline = "Pull-down shortcut button",
                        supporting = "How to add the one-tap button to your top pull-down menu",
                        leadingIcon = Icons.Outlined.Tune,
                        onClick = { showTileGuide = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    SettingsSectionHeader("Updates")
                    SettingsListItem(
                        headline = "Check for updates",
                        supporting = if (uiState.updateFeedUrl.isBlank()) {
                            "Set an HTTPS update feed URL below"
                        } else {
                            "Checks your configured release feed for newer APKs"
                        },
                        leadingIcon = Icons.Outlined.SystemUpdate,
                        onClick = onCheckForUpdates
                    )
                    SettingsListItem(
                        headline = "Update source URL",
                        supporting = uiState.updateFeedUrl.ifBlank { "Not configured" },
                        leadingIcon = Icons.Outlined.SystemUpdate,
                        onClick = { showUpdateUrlDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    SettingsSectionHeader("App & help")
                    SettingsListItem(
                        headline = "Help & FAQ",
                        supporting = "Common Wi-Fi login issues and easy fixes",
                        leadingIcon = Icons.Outlined.HelpOutline,
                        onClick = onOpenFaq
                    )
                    SettingsListItem(
                        headline = "Replay guide",
                        supporting = "See the step-by-step tour again",
                        leadingIcon = Icons.Outlined.Replay,
                        onClick = onReplayOnboarding
                    )
                    SettingsListItem(
                        headline = "About",
                        supporting = "How it works, privacy, and app version",
                        leadingIcon = Icons.Outlined.Info,
                        onClick = onOpenAbout
                    )
                    SettingsListItem(
                        headline = "Open-source licenses",
                        supporting = "Fonts and tools used in this app",
                        leadingIcon = Icons.Outlined.Description,
                        onClick = onOpenLicenses
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Remove both saved accounts?") },
            text = { Text("This deletes Account 1 and Account 2 from your phone.") },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    onClearAllCredentials()
                }) {
                    Text("Clear")
                }
            }
        )
    }

    if (showUpdateUrlDialog) {
        var urlDraft by remember(showUpdateUrlDialog) { mutableStateOf(uiState.updateFeedUrl) }
        AlertDialog(
            onDismissRequest = { showUpdateUrlDialog = false },
            title = { Text("Update source URL") },
            text = {
                Column {
                    Text(
                        "Enter an HTTPS URL pointing to a JSON manifest with versionCode, versionName, releaseNotes, apkUrl, and optional sha256."
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = urlDraft,
                        onValueChange = { urlDraft = it },
                        label = { Text("HTTPS JSON URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateUrlDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveUpdateFeedUrl(urlDraft)
                    showUpdateUrlDialog = false
                }) {
                    Text("Save")
                }
            }
        )
    }

    if (showWidgetGuide) {
        AlertDialog(
            onDismissRequest = { showWidgetGuide = false },
            title = { Text("Add home-screen button") },
            text = {
                Text("1. Touch and hold an empty spot on your home screen.\n2. Tap Widgets.\n3. Find MMMUT Wi-Fi and drag it onto your screen.\n4. Tap Sign in or Sign out with one tap.")
            },
            confirmButton = {
                TextButton(onClick = { showWidgetGuide = false }) { Text("Done") }
            }
        )
    }

    if (showTileGuide) {
        AlertDialog(
            onDismissRequest = { showTileGuide = false },
            title = { Text("Add pull-down shortcut") },
            text = {
                Text("1. Swipe down twice from the top of your screen.\n2. Tap the Edit (pencil) button.\n3. Drag MMMUT Wi-Fi into your active buttons.\n4. Tap it once anytime on campus Wi-Fi.")
            },
            confirmButton = {
                TextButton(onClick = { showTileGuide = false }) { Text("Done") }
            }
        )
    }
}
