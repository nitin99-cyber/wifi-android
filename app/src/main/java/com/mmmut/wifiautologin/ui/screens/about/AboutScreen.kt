package com.mmmut.wifiautologin.ui.screens.about

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmmut.wifiautologin.BuildConfig
import com.mmmut.wifiautologin.ui.components.SettingsListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenLicenses: () -> Unit
) {
    var showHowItWorks by remember { mutableStateOf(true) }
    var showPrivacy by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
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
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Wifi,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "MMMUT WiFi Auto Login",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Version ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Automatically signs in to the MMMUT campus Wi-Fi captive portal.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    SettingsListItem(
                        headline = "How it works",
                        trailing = {
                            Icon(
                                imageVector = if (showHowItWorks) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null
                            )
                        },
                        onClick = { showHowItWorks = !showHowItWorks }
                    )
                    AnimatedVisibility(visible = showHowItWorks) {
                        Text(
                            text = "1. Save up to two campus Wi-Fi accounts.\n" +
                                "2. When you join campus Wi-Fi, your phone wakes this app briefly.\n" +
                                "3. The app checks that you are really on MMMUT Wi-Fi first.\n" +
                                "4. It signs you in automatically using your active account.\n" +
                                "5. Check Home, Activity, the home-screen button, or your pull-down shortcut anytime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    SettingsListItem(
                        headline = "Privacy and safety",
                        leadingIcon = Icons.Outlined.Security,
                        trailing = {
                            Icon(
                                imageVector = if (showPrivacy) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null
                            )
                        },
                        onClick = { showPrivacy = !showPrivacy }
                    )
                    AnimatedVisibility(visible = showPrivacy) {
                        Text(
                            text = "• Kept on your phone: Your saved logins stay locked inside your phone and are never backed up to the cloud.\n" +
                                "• Campus Wi-Fi note: The campus login page itself uses a plain local connection (HTTP), so this app sends only what the login page asks for.\n" +
                                "• No tracking: Zero ads, trackers, or analytics.\n" +
                                "• Pause on wrong password: If a login fails, auto sign-in pauses for 5 minutes so your account does not keep retrying.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    SettingsListItem(
                        headline = "Keep auto sign-in active",
                        supporting = "Open battery settings if your phone pauses automatic sign-in",
                        leadingIcon = Icons.Outlined.BatterySaver,
                        onClick = onOpenBatterySettings
                    )
                    SettingsListItem(
                        headline = "Check for updates",
                        supporting = "Look for a newer version of this app",
                        leadingIcon = Icons.Outlined.SystemUpdate,
                        onClick = onCheckForUpdates
                    )
                    SettingsListItem(
                        headline = "Help & FAQ",
                        supporting = "Common Wi-Fi login issues and easy fixes",
                        leadingIcon = Icons.Outlined.HelpOutline,
                        onClick = onOpenFaq
                    )
                    SettingsListItem(
                        headline = "Open-source licenses",
                        supporting = "Libraries bundled with this app",
                        leadingIcon = Icons.Outlined.Description,
                        onClick = onOpenLicenses
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
