package com.mmmut.wifiautologin.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.mmmut.wifiautologin.ui.components.ConnectionStatusSection
import com.mmmut.wifiautologin.ui.components.PrimaryToggleBanner
import com.mmmut.wifiautologin.ui.components.SettingsListItem
import com.mmmut.wifiautologin.ui.components.SettingsSectionHeader
import com.mmmut.wifiautologin.ui.components.SettingsSwitchItem
import com.mmmut.wifiautologin.ui.state.MainUiState
import com.mmmut.wifiautologin.update.UpdateState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: MainUiState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onToggleAutoLogin: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectAccountSlot: (Int) -> Unit,
    onOpenCredentials: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenUpdateCheck: () -> Unit,
    onDismissFeatureTour: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var menuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("MMMUT Wi-Fi") },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = "More options"
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Account & credentials") },
                                leadingIcon = { Icon(Icons.Outlined.Key, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenCredentials()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Check for updates") },
                                leadingIcon = { Icon(Icons.Outlined.SystemUpdate, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenUpdateCheck()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Help & FAQ") },
                                leadingIcon = { Icon(Icons.Outlined.HelpOutline, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenFaq()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("About") },
                                leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenAbout()
                                }
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior
            )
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
                item(key = "toggle_banner") {
                    Spacer(modifier = Modifier.height(8.dp))
                    PrimaryToggleBanner(
                        title = "Automatic sign-in",
                        checked = uiState.autoLoginEnabled,
                        onCheckedChange = onToggleAutoLogin
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                item(key = "status") {
                    ConnectionStatusSection(
                        authState = uiState.authState,
                        maskedUser = uiState.activeAccount?.maskedUsername ?: "Not saved",
                        loginCount = uiState.loginCount,
                        connectedMmmutSsid = uiState.connectedMmmutSsid,
                        onSignIn = onSignIn,
                        onSignOut = onSignOut,
                        onUpdateCredentials = onOpenCredentials
                    )
                }

                if (uiState.configuredAccounts.size > 1) {
                    item(key = "account_switcher") {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.accounts.filter { it.isConfigured }.forEach { account ->
                                FilterChip(
                                    selected = account.slot == uiState.activeSlot,
                                    onClick = { onSelectAccountSlot(account.slot) },
                                    label = { Text(account.label) },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Person, contentDescription = null)
                                    }
                                )
                            }
                        }
                    }
                }

                item(key = "update_banner") {
                    AnimatedVisibility(visible = uiState.updateState is UpdateState.Available) {
                        val available = uiState.updateState as? UpdateState.Available
                        if (available != null) {
                            Column {
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsListItem(
                                    headline = "Update available (${available.manifest.versionName})",
                                    supporting = "Tap to review release notes and install.",
                                    leadingIcon = Icons.Outlined.SystemUpdate,
                                    onClick = onOpenUpdateCheck
                                )
                            }
                        }
                    }
                }

                item(key = "quick_tour_hint") {
                    AnimatedVisibility(
                        visible = !uiState.featureTourDone && uiState.configuredAccounts.isEmpty()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Get started",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Save up to 2 campus accounts in Settings, then turn on Automatic sign-in.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = onOpenCredentials) {
                                    Text("Add credentials")
                                }
                                TextButton(onClick = onDismissFeatureTour) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                }

                item(key = "prefs") {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsSectionHeader(title = "Preferences")
                    SettingsSwitchItem(
                        headline = "Status alerts",
                        supporting = "Get a quick message when Wi-Fi signs in or out",
                        leadingIcon = Icons.Outlined.Notifications,
                        checked = uiState.notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                    if (uiState.configuredAccounts.isEmpty()) {
                        SettingsListItem(
                            headline = "Account & credentials",
                            supporting = "No saved campus account",
                            leadingIcon = Icons.Outlined.Key,
                            onClick = onOpenCredentials
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
