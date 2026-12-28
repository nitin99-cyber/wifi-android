package com.mmmut.wifiautologin.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmmut.wifiautologin.ui.state.MainUiState
import com.mmmut.wifiautologin.ui.theme.TourCanvasWhite
import com.mmmut.wifiautologin.ui.theme.TourForestGreen
import com.mmmut.wifiautologin.ui.theme.TourForestGreenBorder
import com.mmmut.wifiautologin.ui.theme.TourForestGreenTint
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlue
import com.mmmut.wifiautologin.ui.theme.TourWarmAmber

private val RowIconTint = Color(0xFF5F6368)
private val RowTitleColor = Color(0xFF1F2937)
private val RowSubtitleColor = Color(0xFF6B7280)
private val HairlineDividerColor = Color(0xFFECEEF0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onRequestLocationPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onSaveUpdateFeedUrl: (String) -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenFaq: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenAboutDeveloper: () -> Unit,
    onSubmitFeedback: (rating: Int, message: String) -> Unit = { _, _ -> }
) {
    var showUpdateUrlDialog by remember { mutableStateOf(false) }
    var showWidgetGuide by remember { mutableStateOf(false) }
    var showTileGuide by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = TourCanvasWhite,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TourCanvasWhite,
                    titleContentColor = RowTitleColor
                ),
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = RowTitleColor
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TourCanvasWhite)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) {
                // Top quick group (matches airy flat layout without header)
                item(key = "top_group") {
                    FlatSettingsRow(
                        icon = Icons.Outlined.LocationOn,
                        title = "Allow Wi-Fi name check",
                        subtitle = if (uiState.hasLocationPermission) "Allowed" else "Optional for pull-down shortcut",
                        onClick = onRequestLocationPermission,
                        testTag = "settings_wifi_check"
                    )
                    FlatSettingsRow(
                        icon = Icons.Outlined.BatterySaver,
                        title = "Keep auto sign-in active",
                        subtitle = "Battery settings helper",
                        onClick = onOpenBatterySettings,
                        testTag = "settings_battery"
                    )
                    FlatSettingsRow(
                        icon = Icons.Outlined.Replay,
                        title = "Replay guide",
                        onClick = onReplayOnboarding,
                        testTag = "settings_replay"
                    )
                    SectionHairlineDivider()
                }

                // Shortcuts section
                item(key = "shortcuts_group") {
                    FlatSectionHeader("Shortcuts")
                    FlatSettingsRow(
                        icon = Icons.Outlined.Widgets,
                        title = "Home-screen button",
                        subtitle = "One-tap Sign in / Sign out widget",
                        onClick = { showWidgetGuide = true },
                        testTag = "settings_widget"
                    )
                    FlatSettingsRow(
                        icon = Icons.Outlined.Tune,
                        title = "Pull-down shortcut button",
                        subtitle = "Top shade Quick Settings button",
                        onClick = { showTileGuide = true },
                        testTag = "settings_tile"
                    )
                    SectionHairlineDivider()
                }

                // Updates & Help section
                item(key = "app_group") {
                    FlatSectionHeader("Updates & Help")
                    FlatSettingsRow(
                        icon = Icons.Outlined.SystemUpdate,
                        title = "Check for updates",
                        subtitle = if (uiState.updateFeedUrl.isBlank()) "Not configured" else uiState.updateFeedUrl,
                        onClick = onCheckForUpdates,
                        testTag = "settings_check_updates"
                    )
                    FlatSettingsRow(
                        icon = Icons.Outlined.SystemUpdate,
                        title = "Update source URL",
                        subtitle = uiState.updateFeedUrl.ifBlank { "Set HTTPS update URL" },
                        onClick = { showUpdateUrlDialog = true },
                        testTag = "settings_update_url"
                    )
                    FlatSettingsRow(
                        icon = Icons.Outlined.HelpOutline,
                        title = "Help & FAQ",
                        onClick = onOpenFaq,
                        testTag = "settings_faq"
                    )
                    FlatSettingsRow(
                        icon = Icons.Outlined.Person,
                        title = "About developer",
                        subtitle = "Contact by email",
                        onClick = onOpenAboutDeveloper,
                        testTag = "settings_about_dev"
                    )
                    SectionHairlineDivider()
                }

                // Flat inline Feedback section (UI-only ready for database hookup)
                item(key = "feedback_group") {
                    FlatSectionHeader("Feedback")
                    FlatFeedbackSection(onSubmit = onSubmitFeedback)
                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }
    }

    if (showUpdateUrlDialog) {
        var urlDraft by remember(showUpdateUrlDialog) { mutableStateOf(uiState.updateFeedUrl) }
        AlertDialog(
            onDismissRequest = { showUpdateUrlDialog = false },
            title = { Text("Update source URL") },
            text = {
                Column {
                    Text("Enter an HTTPS link pointing to the app update file.")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = urlDraft,
                        onValueChange = { urlDraft = it },
                        label = { Text("HTTPS URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateUrlDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveUpdateFeedUrl(urlDraft)
                        showUpdateUrlDialog = false
                    }
                ) {
                    Text("Save")
                }
            }
        )
    }

    if (showWidgetGuide) {
        AlertDialog(
            onDismissRequest = { showWidgetGuide = false },
            title = { Text("Add home-screen button") },
            text = {
                Text("1. Touch and hold an empty spot on your home screen.\n2. Tap Widgets.\n3. Find MMMUT Wi-Fi and drag it onto your screen.\n4. Tap Sign in or Sign out with one tap.")
            },
            confirmButton = {
                TextButton(onClick = { showWidgetGuide = false }) { Text("Done") }
            }
        )
    }

    if (showTileGuide) {
        AlertDialog(
            onDismissRequest = { showTileGuide = false },
            title = { Text("Add pull-down shortcut") },
            text = {
                Text("1. Swipe down twice from the top of your screen.\n2. Tap the Edit (pencil) button.\n3. Drag MMMUT Wi-Fi into your active buttons.\n4. Tap it once anytime on campus Wi-Fi.")
            },
            confirmButton = {
                TextButton(onClick = { showTileGuide = false }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun FlatSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = TourRoyalBlue,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
private fun SectionHairlineDivider() {
    HorizontalDivider(
        color = HairlineDividerColor,
        thickness = 1.dp,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun FlatSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = if (subtitle == null) 16.dp else 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RowIconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(24.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                color = RowTitleColor
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = RowSubtitleColor
                )
            }
        }
    }
}

/**
 * Flat UI-only star rating and feedback form ready to be wired to a database backend.
 */
@Composable
private fun FlatFeedbackSection(
    onSubmit: (rating: Int, message: String) -> Unit
) {
    var selectedRating by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var submitted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Rate your experience",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = RowTitleColor
        )

        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (star in 1..5) {
                val filled = star <= selectedRating
                IconButton(
                    onClick = {
                        selectedRating = star
                        errorText = null
                        submitted = false
                    },
                    modifier = Modifier.testTag("feedback_star_$star")
                ) {
                    Icon(
                        imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = "Rate $star out of 5 stars",
                        tint = if (filled) TourWarmAmber else RowIconTint,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        OutlinedTextField(
            value = message,
            onValueChange = {
                message = it
                errorText = null
                submitted = false
            },
            label = { Text("Write feedback") },
            placeholder = { Text("Share a quick note…") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("feedback_message_input")
        )

        errorText?.let { err ->
            Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        AnimatedVisibility(visible = submitted) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = TourForestGreenTint,
                border = BorderStroke(1.dp, TourForestGreenBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = TourForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Feedback ready — thank you!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TourForestGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = {
                    if (selectedRating == 0) {
                        errorText = "Please tap a star rating first."
                        return@Button
                    }
                    if (message.isBlank()) {
                        errorText = "Please write a short feedback message."
                        return@Button
                    }
                    onSubmit(selectedRating, message.trim())
                    submitted = true
                    message = ""
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("feedback_submit_button")
            ) {
                Text("Submit", fontWeight = FontWeight.Bold)
            }
        }
    }
}
