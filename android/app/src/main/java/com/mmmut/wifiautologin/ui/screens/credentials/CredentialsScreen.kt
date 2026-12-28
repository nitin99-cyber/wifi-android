package com.mmmut.wifiautologin.ui.screens.credentials

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.mmmut.wifiautologin.data.CredentialStore
import com.mmmut.wifiautologin.data.SavedAccount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CredentialsScreen(
    accounts: List<SavedAccount>,
    activeSlot: Int,
    encryptionAvailable: Boolean,
    onBack: () -> Unit,
    onSaveAccount: (slot: Int, label: String, username: String, password: String, setActive: Boolean) -> Unit,
    onClearAccount: (slot: Int) -> Unit,
    onSetActiveSlot: (slot: Int) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var selectedTab by remember { mutableIntStateOf(if (activeSlot == CredentialStore.SLOT_BACKUP) 1 else 0) }
    val slot = if (selectedTab == 0) CredentialStore.SLOT_PRIMARY else CredentialStore.SLOT_BACKUP
    val saved = accounts.firstOrNull { it.slot == slot }
        ?: SavedAccount(slot, CredentialStore.defaultLabelFor(slot), "", "")

    var label by remember(slot, saved.label) { mutableStateOf(saved.label) }
    var username by remember(slot, saved.username) { mutableStateOf(saved.username) }
    var password by remember(slot, saved.password) { mutableStateOf(saved.password) }
    var showPassword by remember(slot) { mutableStateOf(false) }
    var errorText by remember(slot) { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    LaunchedEffect(slot) {
        errorText = null
    }

    val isDirty = label != saved.label || username != saved.username || password != saved.password

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account & credentials") },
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
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(if (activeSlot == 1) "Account 1 (Active)" else "Account 1")
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(if (activeSlot == 2) "Account 2 (Active)" else "Account 2")
                        }
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!encryptionAvailable) {
                        Text(
                            text = "Android Keystore is currently unavailable. Credentials entered will be kept in memory only and not saved to disk.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("Account label") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            errorText = null
                        },
                        label = { Text("Campus username / roll number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorText = null
                        },
                        label = { Text("Wi-Fi password") },
                        singleLine = true,
                        visualTransformation = if (showPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) {
                                        Icons.Outlined.VisibilityOff
                                    } else {
                                        Icons.Outlined.Visibility
                                    },
                                    contentDescription = if (showPassword) "Hide password" else "Show password"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorText?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                if (username.isBlank() || password.isBlank()) {
                                    errorText = "Enter both username and password."
                                    return@Button
                                }
                                focusManager.clearFocus()
                                onSaveAccount(
                                    slot,
                                    label.ifBlank { CredentialStore.defaultLabelFor(slot) },
                                    username.trim(),
                                    password,
                                    !accounts.any { it.isConfigured } || activeSlot == slot
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isDirty) "Save credentials" else "Save")
                        }

                        if (saved.isConfigured && activeSlot != slot) {
                            FilledTonalButton(onClick = { onSetActiveSlot(slot) }) {
                                Text("Use active")
                            }
                        }
                    }

                    if (saved.isConfigured) {
                        OutlinedButton(
                            onClick = { confirmClear = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Clear Account $slot")
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Storage vs. network security",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Credentials are encrypted locally using Android Keystore (AES-256) and excluded from cloud backups. However, the MMMUT captive portal at 172.16.1.3:8090 uses HTTP (not HTTPS) because its TLS certificate is untrusted. Local encryption does not encrypt traffic in transit over campus Wi-Fi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear Account $slot?") },
            text = { Text("This removes the saved username and password for Account $slot.") },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    onClearAccount(slot)
                }) {
                    Text("Clear")
                }
            }
        )
    }
}
