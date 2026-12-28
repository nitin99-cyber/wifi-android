package com.mmmut.wifiautologin.ui.screens.credentials

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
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

private val ScreenBackdropColor = Color(0xFFF6F8FC)
private val CardDividerColor = Color(0xFFE5EAF2)
private val SavedCheckCircleColor = Color(0xFFB7E4C7)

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
        containerColor = ScreenBackdropColor,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScreenBackdropColor,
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
                .background(ScreenBackdropColor)
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                    ReferenceAccountCard(
                        slot = CredentialStore.SLOT_PRIMARY,
                        title = "Account 1",
                        subtitle = "Main campus login",
                        saved = primaryAccount,
                        isActive = activeSlot == CredentialStore.SLOT_PRIMARY,
                        accent = TourRoyalBlue,
                        tint = TourRoyalBlueTint,
                        border = TourRoyalBlueBorder,
                        waveColor = Color(0xFFEDF2FC),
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
                    ReferenceAccountCard(
                        slot = CredentialStore.SLOT_BACKUP,
                        title = "Account 2",
                        subtitle = "Backup login",
                        saved = backupAccount,
                        isActive = activeSlot == CredentialStore.SLOT_BACKUP,
                        accent = TourForestGreen,
                        tint = TourForestGreenTint,
                        border = TourForestGreenBorder,
                        waveColor = Color(0xFFECF6F0),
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
                        shape = RoundedCornerShape(20.dp),
                        color = TourCanvasWhite,
                        border = BorderStroke(1.dp, CardDividerColor)
                    ) {
                        SettingsSwitchItem(
                            headline = "Try backup account automatically",
                            supporting = "Switches to Account 2 if Account 1 hits its limit or refuses to connect",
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
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                            containerColor = TourCanvasWhite
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (hasAnySaved) MaterialTheme.colorScheme.error.copy(alpha = 0.6f) else CardDividerColor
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

                item(key = "security_footer") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = TourInkSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Saved locally on this phone only. Campus Wi-Fi uses local HTTP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TourInkSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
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

/**
 * Clean reference-inspired account card with:
 * - Solid left accent edge stripe
 * - Subtle solid curved background wave (no gradients)
 * - Diagonal top-right corner checkmark badge when active & saved
 * - Saved view mode with masked username, password peek toggle, green saved line, and pill Edit button
 * - Compact inline Edit mode with OutlinedTextFields and Save/Cancel controls
 */
@Composable
private fun ReferenceAccountCard(
    slot: Int,
    title: String,
    subtitle: String,
    saved: SavedAccount,
    isActive: Boolean,
    accent: Color,
    tint: Color,
    border: Color,
    waveColor: Color,
    onSave: (username: String, password: String) -> Unit,
    onSetActive: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var isEditing by remember(slot, saved.isConfigured) { mutableStateOf(!saved.isConfigured) }
    var username by remember(slot, saved.username) { mutableStateOf(saved.username) }
    var password by remember(slot, saved.password) { mutableStateOf(saved.password) }
    var showSavedPassword by remember(slot) { mutableStateOf(false) }
    var showEditPassword by remember(slot) { mutableStateOf(false) }
    var errorText by remember(slot) { mutableStateOf<String?>(null) }

    val canSave = username.isNotBlank() && password.isNotBlank()
    val cardShape = RoundedCornerShape(24.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = cardShape,
        color = TourCanvasWhite,
        shadowElevation = if (isActive && saved.isConfigured) 3.dp else 1.dp,
        border = BorderStroke(1.dp, if (isActive && saved.isConfigured) border else CardDividerColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
        ) {
            // Decorative solid curved wave on the right side + solid left accent bar + corner checkmark ribbon
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Soft solid wave hill in the right half (no gradient)
                val wavePath = Path().apply {
                    moveTo(w * 0.44f, h)
                    cubicTo(
                        w * 0.58f, h * 0.52f,
                        w * 0.72f, h * 0.16f,
                        w, h * 0.24f
                    )
                    lineTo(w, h)
                    close()
                }
                drawPath(path = wavePath, color = waveColor)

                // Solid vertical accent stripe along the left edge
                val stripeWidth = if (isActive && saved.isConfigured) 6.dp.toPx() else 4.dp.toPx()
                val stripeColor = if (saved.isConfigured) accent else border
                drawRect(
                    color = stripeColor,
                    size = androidx.compose.ui.geometry.Size(width = stripeWidth, height = h)
                )

                // Solid diagonal corner triangle badge in top-right when active & saved
                if (isActive && saved.isConfigured) {
                    val ribbonSize = 54.dp.toPx()
                    val cornerPath = Path().apply {
                        moveTo(w - ribbonSize, 0f)
                        lineTo(w, 0f)
                        lineTo(w, ribbonSize)
                        close()
                    }
                    drawPath(path = cornerPath, color = accent)
                }
            }

            if (isActive && saved.isConfigured) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Active account",
                    tint = TourCanvasWhite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 7.dp, end = 7.dp)
                        .size(18.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 18.dp, top = 18.dp, bottom = 14.dp)
            ) {
                // Header row: tinted rounded square avatar + title & subtitle (+ optional Use button)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(tint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TourInkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TourInkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!isActive && saved.isConfigured && !isEditing) {
                        TextButton(
                            onClick = onSetActive,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("account_${slot}_use_button")
                        ) {
                            Text("Use", fontWeight = FontWeight.Bold, color = accent)
                        }
                    } else if (isActive && saved.isConfigured) {
                        Spacer(modifier = Modifier.width(36.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AnimatedContent(
                    targetState = isEditing,
                    transitionSpec = {
                        (fadeIn(tween(180)) togetherWith fadeOut(tween(140)))
                            .using(SizeTransform(clip = false))
                    },
                    label = "account_card_mode_$slot"
                ) { editing ->
                    if (!editing && saved.isConfigured) {
                        // Saved view mode matching the reference image
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Masked username row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Username",
                                    tint = TourInkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = saved.maskedUsername,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = TourInkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Password row with eye toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = "Password",
                                    tint = TourInkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = if (showSavedPassword) saved.password else "•••••••••",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 16.sp,
                                        fontWeight = if (showSavedPassword) FontWeight.Medium else FontWeight.Bold,
                                        letterSpacing = if (showSavedPassword) 0.2.sp else 2.sp
                                    ),
                                    color = TourInkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { showSavedPassword = !showSavedPassword },
                                    modifier = Modifier.testTag("account_${slot}_toggle_password")
                                ) {
                                    Icon(
                                        imageVector = if (showSavedPassword) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = if (showSavedPassword) "Hide password" else "Show password",
                                        tint = TourInkSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = CardDividerColor,
                                thickness = 1.dp,
                                modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
                            )

                            // Bottom row: green saved indicator + pill Edit button
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(SavedCheckCircleColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = TourInkPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Credentials saved securely",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = TourForestGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                FilledTonalButton(
                                    onClick = {
                                        username = saved.username
                                        password = saved.password
                                        errorText = null
                                        isEditing = true
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = tint,
                                        contentColor = accent
                                    ),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("account_${slot}_edit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Edit", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        // Clean inline Edit / first-time entry mode
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = {
                                    username = it
                                    errorText = null
                                },
                                label = { Text("Username / roll number") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = null,
                                        tint = TourInkSecondary
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accent,
                                    unfocusedBorderColor = CardDividerColor,
                                    focusedContainerColor = TourCanvasWhite,
                                    unfocusedContainerColor = TourCanvasWhite
                                ),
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
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = TourInkSecondary
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accent,
                                    unfocusedBorderColor = CardDividerColor,
                                    focusedContainerColor = TourCanvasWhite,
                                    unfocusedContainerColor = TourCanvasWhite
                                ),
                                visualTransformation = if (showEditPassword) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showEditPassword = !showEditPassword }) {
                                        Icon(
                                            imageVector = if (showEditPassword) {
                                                Icons.Outlined.VisibilityOff
                                            } else {
                                                Icons.Outlined.Visibility
                                            },
                                            contentDescription = if (showEditPassword) "Hide password" else "Show password"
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

                            errorText?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (saved.isConfigured) {
                                    TextButton(
                                        onClick = {
                                            username = saved.username
                                            password = saved.password
                                            errorText = null
                                            showEditPassword = false
                                            isEditing = false
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Cancel", color = TourInkSecondary, fontWeight = FontWeight.Medium)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                }

                                Button(
                                    onClick = {
                                        if (!canSave) {
                                            errorText = "Enter username and password."
                                            return@Button
                                        }
                                        focusManager.clearFocus()
                                        showEditPassword = false
                                        onSave(username, password)
                                        isEditing = false
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent,
                                        contentColor = TourCanvasWhite
                                    ),
                                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("account_${slot}_save_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
