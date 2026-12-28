package com.mmmut.wifiautologin.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mmmut.wifiautologin.ui.state.AuthenticationUiState
import com.mmmut.wifiautologin.ui.theme.MmmutTheme

private data class StatusPresentation(
    val title: String,
    val supporting: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun ConnectionStatusSection(
    authState: AuthenticationUiState,
    maskedUser: String,
    loginCount: Int,
    connectedMmmutSsid: String?,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onUpdateCredentials: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MmmutTheme.extendedColors
    val colors = MaterialTheme.colorScheme

    val presentation = when (authState) {
        AuthenticationUiState.Idle -> StatusPresentation(
            title = "Not signed in",
            supporting = "Sign in to access campus internet.",
            icon = Icons.Outlined.Wifi,
            tint = colors.onSurfaceVariant
        )
        AuthenticationUiState.Connecting -> StatusPresentation(
            title = "Signing in…",
            supporting = "Authenticating with the campus network.",
            icon = Icons.Outlined.Wifi,
            tint = colors.primary
        )
        is AuthenticationUiState.Authenticated -> StatusPresentation(
            title = "Signed in",
            supporting = authState.message.ifBlank { "Internet access is available." },
            icon = Icons.Outlined.CheckCircle,
            tint = extended.success
        )
        AuthenticationUiState.SigningOut -> StatusPresentation(
            title = "Signing out…",
            supporting = "Ending your current session.",
            icon = Icons.Outlined.Wifi,
            tint = colors.primary
        )
        AuthenticationUiState.NoWifi -> StatusPresentation(
            title = "Wi-Fi unavailable",
            supporting = "Connect to campus Wi-Fi first.",
            icon = Icons.Outlined.WifiOff,
            tint = extended.warning
        )
        is AuthenticationUiState.PortalUnavailable -> StatusPresentation(
            title = "Portal unavailable",
            supporting = authState.message.ifBlank { "Try again when the campus network is available." },
            icon = Icons.Outlined.Wifi,
            tint = extended.warning
        )
        is AuthenticationUiState.InvalidCredentials -> StatusPresentation(
            title = "Sign-in failed",
            supporting = authState.message.ifBlank { "Check your username and password." },
            icon = Icons.Outlined.ErrorOutline,
            tint = colors.error
        )
        AuthenticationUiState.RetryLocked -> StatusPresentation(
            title = "Automatic sign-in paused",
            supporting = "Update your credentials before retrying.",
            icon = Icons.Outlined.Lock,
            tint = extended.warning
        )
        is AuthenticationUiState.Error -> StatusPresentation(
            title = "Portal unavailable",
            supporting = authState.message.ifBlank { "Try again when the campus network is available." },
            icon = Icons.Outlined.ErrorOutline,
            tint = colors.error
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Text(
            text = if (connectedMmmutSsid != null) "Wi-Fi sign-in • $connectedMmmutSsid" else "Wi-Fi sign-in",
            style = MaterialTheme.typography.titleSmall,
            color = colors.primary
        )
        Spacer(modifier = Modifier.height(12.dp))

        AnimatedContent(
            targetState = authState to presentation,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "status_transition"
        ) { (state, ui) ->
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(24.dp),
                        strokeWidth = 2.5.dp,
                        color = colors.primary
                    )
                } else {
                    Icon(
                        imageVector = ui.icon,
                        contentDescription = null,
                        tint = ui.tint,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ui.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ui.supporting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ID: $maskedUser  •  Successful sign-ins: $loginCount",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Clear single-primary button hierarchy
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (authState is AuthenticationUiState.Authenticated) {
                Button(
                    onClick = onSignOut,
                    enabled = !authState.isBusy
                ) {
                    Text("Sign out from device")
                }
                FilledTonalButton(
                    onClick = onSignIn,
                    enabled = !authState.isBusy
                ) {
                    Text("Re-auth")
                }
            } else {
                Button(
                    onClick = onSignIn,
                    enabled = !authState.isBusy
                ) {
                    Text(if (authState is AuthenticationUiState.Connecting) "Signing in…" else "Sign in")
                }
                FilledTonalButton(
                    onClick = onSignOut,
                    enabled = !authState.isBusy && maskedUser != "Not saved"
                ) {
                    Text("Sign out")
                }
            }
        }

        if (authState is AuthenticationUiState.InvalidCredentials || authState is AuthenticationUiState.RetryLocked) {
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(onClick = onUpdateCredentials) {
                Text("Update credentials")
            }
        }
    }
}
