package com.mmmut.wifiautologin.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmmut.wifiautologin.update.UpdateManifest
import com.mmmut.wifiautologin.update.UpdateState
import java.io.File

@Composable
fun UpdateFlowDialog(
    state: UpdateState,
    onDismiss: () -> Unit,
    onStartDownload: (UpdateManifest) -> Unit,
    onRequestInstallPermission: (UpdateManifest, File) -> Unit,
    onInstallApk: (File) -> Unit
) {
    when (state) {
        UpdateState.Idle -> Unit
        UpdateState.Checking -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Checking for updates") },
                text = {
                    Column {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Contacting your configured update feed…")
                    }
                },
                confirmButton = {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                }
            )
        }
        UpdateState.UpToDate -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("You're up to date") },
                text = { Text("You are running the latest version available from your update feed.") },
                confirmButton = {
                    TextButton(onClick = onDismiss) { Text("OK") }
                }
            )
        }
        is UpdateState.Available -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Update available (${state.manifest.versionName})") },
                text = {
                    Column {
                        Text(
                            text = "A newer APK release is ready to download and install.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = state.manifest.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text("Later") }
                },
                confirmButton = {
                    TextButton(onClick = { onStartDownload(state.manifest) }) {
                        Text("Download")
                    }
                }
            )
        }
        is UpdateState.Downloading -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Downloading ${state.manifest.versionName}") },
                text = {
                    Column {
                        val progress = state.progress
                        if (progress != null) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("${(progress * 100).toInt()}% complete")
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Downloading APK…")
                        }
                    }
                },
                confirmButton = {}
            )
        }
        is UpdateState.PermissionRequired -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Allow app installs") },
                text = {
                    Text(
                        "Because this app is not distributed through Google Play, Android requires permission to install updates from this app. Tap Open settings, enable \"Allow from this source\", then return to install ${state.manifest.versionName}."
                    )
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                },
                confirmButton = {
                    TextButton(onClick = { onRequestInstallPermission(state.manifest, state.apkFile) }) {
                        Text("Open settings")
                    }
                }
            )
        }
        is UpdateState.ReadyToInstall -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Ready to install") },
                text = {
                    Text("Version ${state.manifest.versionName} has been downloaded and verified. Tap Install to launch the Android installer.")
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text("Later") }
                },
                confirmButton = {
                    TextButton(onClick = { onInstallApk(state.apkFile) }) {
                        Text("Install")
                    }
                }
            )
        }
        is UpdateState.Error -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Update error") },
                text = { Text(state.message) },
                confirmButton = {
                    TextButton(onClick = onDismiss) { Text("OK") }
                }
            )
        }
    }
}
