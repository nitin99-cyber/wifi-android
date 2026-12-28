package com.mmmut.wifiautologin.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmmut.wifiautologin.ui.components.ConnectionStatusSection
import com.mmmut.wifiautologin.ui.components.PrimaryToggleBanner
import com.mmmut.wifiautologin.ui.components.SettingsSwitchItem
import com.mmmut.wifiautologin.ui.state.MainUiState
import com.mmmut.wifiautologin.ui.theme.OranienbaumFontFamily
import com.mmmut.wifiautologin.ui.theme.TourCanvasWhite
import com.mmmut.wifiautologin.ui.theme.TourInkPrimary
import com.mmmut.wifiautologin.ui.theme.TourInkSecondary
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlue
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueBorder
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueTint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: MainUiState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onToggleAutoLogin: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onOpenAccounts: () -> Unit,
    onReplayGuide: () -> Unit,
    onDismissFeatureTour: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = TourCanvasWhite,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TourCanvasWhite,
                    titleContentColor = TourInkPrimary
                ),
                title = {
                    Text(
                        text = "MMMUT Wi-Fi",
                        fontFamily = OranienbaumFontFamily,
                        fontSize = 28.sp
                    )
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
                    Spacer(modifier = Modifier.height(6.dp))
                    PrimaryToggleBanner(
                        title = "Automatic sign-in",
                        checked = uiState.autoLoginEnabled,
                        onCheckedChange = onToggleAutoLogin
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item(key = "status") {
                    ConnectionStatusSection(
                        authState = uiState.authState,
                        accountLabel = uiState.activeAccount?.label ?: "",
                        maskedUser = uiState.activeAccount?.maskedUsername ?: "Not saved",
                        connectedMmmutSsid = uiState.connectedMmmutSsid,
                        pingMs = uiState.pingMs,
                        latencyMs = uiState.latencyMs,
                        connectedDurationLabel = uiState.connectedDurationLabel,
                        onSignIn = onSignIn,
                        onSignOut = onSignOut,
                        onUpdateCredentials = onOpenAccounts
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item(key = "get_started_compact") {
                    AnimatedVisibility(visible = !uiState.featureTourDone) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = TourRoyalBlueTint,
                            border = BorderStroke(1.dp, TourRoyalBlueBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.RocketLaunch,
                                        contentDescription = null,
                                        tint = TourRoyalBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Get started",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TourRoyalBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Add your login in Accounts, then turn on Automatic sign-in above.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TourInkSecondary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    TextButton(onClick = onOpenAccounts) {
                                        Text("Open Accounts", fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = onReplayGuide) {
                                        Text("View guide")
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    TextButton(onClick = onDismissFeatureTour) {
                                        Text("Hide", color = TourInkSecondary)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                item(key = "status_alerts") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = TourCanvasWhite,
                        border = BorderStroke(1.dp, TourRoyalBlueBorder)
                    ) {
                        SettingsSwitchItem(
                            headline = "Status alerts",
                            supporting = "Get a quick message when Wi-Fi signs in or out",
                            leadingIcon = Icons.Outlined.Notifications,
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = onToggleNotifications
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
