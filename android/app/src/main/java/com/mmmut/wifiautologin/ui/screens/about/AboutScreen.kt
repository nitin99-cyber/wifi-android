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
                            text = "1. Save up to two campus accounts.\n" +
                                "2. Android detects a captive portal Wi-Fi network.\n" +
                                "3. The app probes 172.16.1.3:8090/ to verify the Cyberoam/Sophos portal signature.\n" +
                                "4. It submits a single login request bound directly to Wi-Fi.\n" +
                                "5. Home, Activity, widget, and Quick Settings Tile reflect the result.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    SettingsListItem(
                        headline = "Privacy and security",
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
                            text = "• Storage: Credentials are encrypted locally using Android Keystore (AES-256) and excluded from cloud backups and device transfers.\n" +
                                "• Transport: The campus portal uses HTTP (not HTTPS) on local Wi-Fi because its TLS certificate is untrusted. Local encryption does not encrypt traffic in transit.\n" +
                                "• Data sent: Only mode, username, password, timestamp, and producttype are sent to http://172.16.1.3:8090/login.xml.\n" +
                                "• Analytics: None. No ads, trackers, or telemetry.\n" +
                                "• Permissions: No location permission required. In-app updates use HTTPS and Android's Install Unknown Apps permission.\n" +
                                "• Lockout: Failed authentication pauses automatic retries for 5 minutes until credentials are updated or retried manually.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    SettingsListItem(
                        headline = "Battery optimization",
                        supporting = "Open system battery settings",
                        leadingIcon = Icons.Outlined.BatterySaver,
                        onClick = onOpenBatterySettings
                    )
                    SettingsListItem(
                        headline = "Check for updates",
                        supporting = "In-app APK updater (non-Play distribution)",
                        leadingIcon = Icons.Outlined.SystemUpdate,
                        onClick = onCheckForUpdates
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
