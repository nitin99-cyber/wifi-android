package com.mmmut.wifiautologin.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NetworkPing
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mmmut.wifiautologin.ui.state.AuthenticationUiState
import com.mmmut.wifiautologin.ui.theme.MmmutTheme
import com.mmmut.wifiautologin.ui.theme.TourCanvasWhite
import com.mmmut.wifiautologin.ui.theme.TourForestGreen
import com.mmmut.wifiautologin.ui.theme.TourForestGreenBorder
import com.mmmut.wifiautologin.ui.theme.TourForestGreenTint
import com.mmmut.wifiautologin.ui.theme.TourInkPrimary
import com.mmmut.wifiautologin.ui.theme.TourInkSecondary

private val DisconnectedGrey = Color(0xFF6B7280)
private val DisconnectedTint = Color(0xFFF3F4F6)
private val DisconnectedBorder = Color(0xFFE5E7EB)

private data class StatusPresentation(
    val title: String,
    val supporting: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun ConnectionStatusSection(
    authState: AuthenticationUiState,
    accountLabel: String,
    maskedUser: String,
    connectedMmmutSsid: String?,
    pingMs: Int?,
    latencyMs: Int?,
    connectedDurationLabel: String?,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onUpdateCredentials: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MmmutTheme.extendedColors
    val colors = MaterialTheme.colorScheme
    val isConnected = authState is AuthenticationUiState.Authenticated

    val statusDotColor by animateColorAsState(
        targetValue = if (isConnected) TourForestGreen else DisconnectedGrey,
        animationSpec = tween(260),
        label = "status_dot"
    )
    val cardBackground by animateColorAsState(
        targetValue = if (isConnected) TourForestGreenTint else DisconnectedTint,
        animationSpec = tween(260),
        label = "status_bg"
    )
    val cardBorder by animateColorAsState(
        targetValue = if (isConnected) TourForestGreenBorder else DisconnectedBorder,
        animationSpec = tween(260),
        label = "status_border"
    )

    val presentation = when (authState) {
        AuthenticationUiState.Idle -> StatusPresentation(
            title = "Disconnected",
            supporting = "Tap Sign in to connect to campus Wi-Fi.",
            icon = Icons.Outlined.Wifi,
            tint = DisconnectedGrey
        )
        AuthenticationUiState.Connecting -> StatusPresentation(
            title = "Signing in…",
            supporting = "Checking MMMUT Wi-Fi and signing you in.",
            icon = Icons.Outlined.Wifi,
            tint = colors.primary
        )
        is AuthenticationUiState.Authenticated -> StatusPresentation(
            title = "Connected",
            supporting = authState.message.ifBlank { "Campus internet is ready." },
            icon = Icons.Outlined.CheckCircle,
            tint = TourForestGreen
        )
        AuthenticationUiState.SigningOut -> StatusPresentation(
            title = "Signing out…",
            supporting = "Ending your current Wi-Fi session.",
            icon = Icons.Outlined.Wifi,
            tint = colors.primary
        )
        AuthenticationUiState.NoWifi -> StatusPresentation(
            title = "Disconnected",
            supporting = "Connect your phone to MMMUT Wi-Fi first.",
            icon = Icons.Outlined.WifiOff,
            tint = DisconnectedGrey
        )
        is AuthenticationUiState.PortalUnavailable -> StatusPresentation(
            title = "Login page unavailable",
            supporting = authState.message.ifBlank { "Try again when you are on campus Wi-Fi." },
            icon = Icons.Outlined.Wifi,
            tint = extended.warning
        )
        is AuthenticationUiState.InvalidCredentials -> StatusPresentation(
            title = "Sign-in failed",
            supporting = authState.message.ifBlank { "Check your username and password in Accounts." },
            icon = Icons.Outlined.ErrorOutline,
            tint = colors.error
        )
        AuthenticationUiState.RetryLocked -> StatusPresentation(
            title = "Auto sign-in paused",
            supporting = "Update your login in Accounts or tap Sign in.",
            icon = Icons.Outlined.Lock,
            tint = extended.warning
        )
        is AuthenticationUiState.Error -> StatusPresentation(
            title = "Unable to connect",
            supporting = authState.message.ifBlank { "Try again in a moment." },
            icon = Icons.Outlined.ErrorOutline,
            tint = colors.error
        )
    }

    val signedInAccountText = if (maskedUser == "Not saved") {
        "Not saved"
    } else if (accountLabel.isNotBlank()) {
        "$accountLabel ($maskedUser)"
    } else {
        maskedUser
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .testTag("home_status_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardBackground,
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AnimatedContent(
                targetState = authState to presentation,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "status_transition"
            ) { (state, ui) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp,
                            color = colors.primary
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(TourCanvasWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ui.icon,
                                contentDescription = null,
                                tint = ui.tint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(statusDotColor)
                            )
                            Text(
                                text = ui.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = TourInkPrimary
                            )
                            if (connectedMmmutSsid != null) {
                                Text(
                                    text = "· $connectedMmmutSsid",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TourInkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = ui.supporting,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TourInkSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2x2 Live connection details grid (Ping / Latency / Account / Duration skeletons)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusMetricTile(
                    icon = Icons.Outlined.NetworkPing,
                    label = "Ping",
                    value = pingMs?.let { "$it ms" } ?: "— ms",
                    accent = statusDotColor,
                    modifier = Modifier.weight(1f)
                )
                StatusMetricTile(
                    icon = Icons.Outlined.Speed,
                    label = "Latency",
                    value = latencyMs?.let { "$it ms" } ?: "— ms",
                    accent = statusDotColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusMetricTile(
                    icon = Icons.Outlined.Person,
                    label = "Account",
                    value = signedInAccountText,
                    accent = statusDotColor,
                    modifier = Modifier.weight(1f)
                )
                StatusMetricTile(
                    icon = Icons.Outlined.AccessTime,
                    label = "Connected time",
                    value = connectedDurationLabel ?: "—",
                    accent = statusDotColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary action: Sign out when already connected, Sign in otherwise
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isConnected) {
                    Button(
                        onClick = onSignOut,
                        enabled = !authState.isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.error,
                            contentColor = TourCanvasWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_sign_out_button")
                    ) {
                        Text("Sign out", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onSignIn,
                        enabled = !authState.isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_sign_in_button")
                    ) {
                        Text(
                            text = if (authState is AuthenticationUiState.Connecting) "Signing in…" else "Sign in",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (authState is AuthenticationUiState.InvalidCredentials || authState is AuthenticationUiState.RetryLocked) {
                    FilledTonalButton(
                        onClick = onUpdateCredentials,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Fix login", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (!isConnected && maskedUser == "Not saved") {
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = onUpdateCredentials,
                    modifier = Modifier.testTag("home_add_account_button")
                ) {
                    Text("Add your account in Accounts")
                }
            }
        }
    }
}

@Composable
private fun StatusMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = TourCanvasWhite,
        border = BorderStroke(1.dp, DisconnectedBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TourInkSecondary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = TourInkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
