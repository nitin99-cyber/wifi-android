package com.mmmut.wifiautologin.ui.screens.credentials

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwitchAccount
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmmut.wifiautologin.data.CredentialStore
import com.mmmut.wifiautologin.data.SavedAccount
import com.mmmut.wifiautologin.ui.components.SettingsSwitchItem
import com.mmmut.wifiautologin.ui.theme.OranienbaumFontFamily
import com.mmmut.wifiautologin.ui.theme.TourCanvasWhite
import com.mmmut.wifiautologin.ui.theme.TourCardSurface
import com.mmmut.wifiautologin.ui.theme.TourForestGreen
import com.mmmut.wifiautologin.ui.theme.TourForestGreenBorder
import com.mmmut.wifiautologin.ui.theme.TourForestGreenTint
import com.mmmut.wifiautologin.ui.theme.TourInkPrimary
import com.mmmut.wifiautologin.ui.theme.TourInkSecondary
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlue
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueBorder
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueTint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CredentialsScreen(
    accounts: List<SavedAccount>,
    activeSlot: Int,
    autoSwitchBackup: Boolean,
    encryptionAvailable: Boolean,
    onSaveAccount: (slot: Int, label: String, username: String, password: String, setActive: Boolean) -> Unit,
    onClearAllAccounts: () -> Unit,
    onSetActiveSlot: (slot: Int) -> Unit,
    onToggleAutoSwitchBackup: (Boolean) -> Unit
) {
    var confirmClearAll by remember { mutableStateOf(false) }

    val primaryAccount = accounts.firstOrNull { it.slot == CredentialStore.SLOT_PRIMARY }
        ?: SavedAccount(CredentialStore.SLOT_PRIMARY, CredentialStore.defaultLabelFor(CredentialStore.SLOT_PRIMARY), "", "")
    val backupAccount = accounts.firstOrNull { it.slot == CredentialStore.SLOT_BACKUP }
        ?: SavedAccount(CredentialStore.SLOT_BACKUP, CredentialStore.defaultLabelFor(CredentialStore.SLOT_BACKUP), "", "")
    val hasAnySaved = accounts.any { it.isConfigured }

    Scaffold(
        containerColor = TourCanvasWhite,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TourCanvasWhite,
                    titleContentColor = TourInkPrimary
                ),
                title = {
                    Text(
                        text = "Accounts",
                        fontFamily = OranienbaumFontFamily,
                        fontSize = 28.sp
                    )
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!encryptionAvailable) {
                    item(key = "enc_warning") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = "Phone lock storage is unavailable right now. Logins stay in memory only until restarted.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                item(key = "account_1") {
                    StackedAccountCard(
                        slot = CredentialStore.SLOT_PRIMARY,
                        title = "Account 1",
                        subtitle = "Main campus login",
                        saved = primaryAccount,
                        isActive = activeSlot == CredentialStore.SLOT_PRIMARY,
                        accent = TourRoyalBlue,
                        tint = TourRoyalBlueTint,
                        border = TourRoyalBlueBorder,
                        onSave = { username, password ->
                            onSaveAccount(
                                CredentialStore.SLOT_PRIMARY,
                                primaryAccount.label.ifBlank { "Account 1" },
                                username.trim(),
                                password,
                                !hasAnySaved || activeSlot == CredentialStore.SLOT_PRIMARY
                            )
                        },
                        onSetActive = { onSetActiveSlot(CredentialStore.SLOT_PRIMARY) }
                    )
                }

                item(key = "account_2") {
                    StackedAccountCard(
                        slot = CredentialStore.SLOT_BACKUP,
                        title = "Account 2",
                        subtitle = "Backup login",
                        saved = backupAccount,
                        isActive = activeSlot == CredentialStore.SLOT_BACKUP,
                        accent = TourForestGreen,
                        tint = TourForestGreenTint,
                        border = TourForestGreenBorder,
                        onSave = { username, password ->
                            onSaveAccount(
                                CredentialStore.SLOT_BACKUP,
                                backupAccount.label.ifBlank { "Account 2" },
                                username.trim(),
                                password,
                                !hasAnySaved || activeSlot == CredentialStore.SLOT_BACKUP
                            )
                        },
                        onSetActive = { onSetActiveSlot(CredentialStore.SLOT_BACKUP) }
                    )
                }

                item(key = "backup_toggle") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = TourCanvasWhite,
                        border = BorderStroke(1.dp, TourRoyalBlueBorder)
                    ) {
                        SettingsSwitchItem(
                            headline = "Try backup account automatically",
                            supporting = "On by default: switches to Account 2 if Account 1 refuses to connect or hits its limit",
                            leadingIcon = Icons.Outlined.SwitchAccount,
                            checked = autoSwitchBackup,
                            onCheckedChange = onToggleAutoSwitchBackup
                        )
                    }
                }

                item(key = "remove_all") {
                    OutlinedButton(
                        onClick = { confirmClearAll = true },
                        enabled = hasAnySaved,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (hasAnySaved) MaterialTheme.colorScheme.error else TourCardSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("accounts_remove_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Remove saved accounts", fontWeight = FontWeight.Bold)
                    }
                }

                item(key = "safety_note") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = TourCardSurface,
                        border = BorderStroke(1.dp, TourRoyalBlueBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = TourRoyalBlue,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Both logins stay locked inside your phone and are never uploaded to cloud backups. The campus login page itself uses a plain local Wi-Fi connection.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TourInkSecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { confirmClearAll = false },
            title = { Text("Remove saved accounts?") },
            text = { Text("This deletes both Account 1 and Account 2 from your phone.") },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }) { Text("Cancel") }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearAll = false
                        onClearAllAccounts()
                    }
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }
}

@Composable
private fun StackedAccountCard(
    slot: Int,
    title: String,
    subtitle: String,
    saved: SavedAccount,
    isActive: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    tint: androidx.compose.ui.graphics.Color,
    border: androidx.compose.ui.graphics.Color,
    onSave: (username: String, password: String) -> Unit,
    onSetActive: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var username by remember(slot, saved.username) { mutableStateOf(saved.username) }
    var password by remember(slot, saved.password) { mutableStateOf(saved.password) }
    var showPassword by remember(slot) { mutableStateOf(false) }
    var errorText by remember(slot) { mutableStateOf<String?>(null) }

    val isDirty = username != saved.username || password != saved.password
    val canSave = username.isNotBlank() && password.isNotBlank()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = TourCanvasWhite,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) accent else border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tint
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TourInkPrimary
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TourInkSecondary
                        )
                    }
                }

                if (isActive && saved.isConfigured) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = TourForestGreenTint,
                        border = BorderStroke(1.dp, TourForestGreenBorder)
                    ) {
                        Text(
                            text = "Active",
                            style = MaterialTheme.typography.labelSmall,
                            color = TourForestGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else if (saved.isConfigured) {
                    TextButton(
                        onClick = onSetActive,
                        modifier = Modifier.testTag("account_${slot}_use_button")
                    ) {
                        Text("Use", fontWeight = FontWeight.Bold, color = accent)
                    }
                }
            }

            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    errorText = null
                },
                label = { Text("Username / roll number") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_${slot}_username_input")
            )

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorText = null
                },
                label = { Text("Password") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_${slot}_password_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    errorText?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Dynamic compact Save button (primary when unsaved edits, tonal when already saved)
                AnimatedContent(
                    targetState = isDirty || !saved.isConfigured,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "save_btn_$slot"
                ) { needsSave ->
                    if (needsSave) {
                        Button(
                            onClick = {
                                if (!canSave) {
                                    errorText = "Enter username and password."
                                    return@Button
                                }
                                focusManager.clearFocus()
                                onSave(username, password)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = TourCanvasWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("account_${slot}_save_button")
                        ) {
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        FilledTonalButton(
                            onClick = {
                                if (!canSave) return@FilledTonalButton
                                focusManager.clearFocus()
                                onSave(username, password)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = tint,
                                contentColor = accent
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("account_${slot}_saved_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Saved", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
