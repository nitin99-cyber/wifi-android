package com.mmmut.wifiautologin.ui.screens.about

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmmut.wifiautologin.BuildConfig
import com.mmmut.wifiautologin.ui.theme.OranienbaumFontFamily
import com.mmmut.wifiautologin.ui.theme.TourCanvasWhite
import com.mmmut.wifiautologin.ui.theme.TourCardSurface
import com.mmmut.wifiautologin.ui.theme.TourDeepIndigo
import com.mmmut.wifiautologin.ui.theme.TourDeepIndigoBorder
import com.mmmut.wifiautologin.ui.theme.TourDeepIndigoTint
import com.mmmut.wifiautologin.ui.theme.TourForestGreen
import com.mmmut.wifiautologin.ui.theme.TourForestGreenBorder
import com.mmmut.wifiautologin.ui.theme.TourForestGreenTint
import com.mmmut.wifiautologin.ui.theme.TourInkPrimary
import com.mmmut.wifiautologin.ui.theme.TourInkSecondary
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlue
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueBorder
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueTint
import com.mmmut.wifiautologin.ui.theme.TourSlateNavy
import com.mmmut.wifiautologin.ui.theme.TourSlateNavyBorder
import com.mmmut.wifiautologin.ui.theme.TourSlateNavyTint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen() {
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
                        text = "About",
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
                .background(TourCanvasWhite)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "about_app") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = TourRoyalBlueTint,
                        border = BorderStroke(1.dp, TourRoyalBlueBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(TourCanvasWhite),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Wifi,
                                        contentDescription = null,
                                        tint = TourRoyalBlue,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "MMMUT Wi-Fi",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TourInkPrimary
                                    )
                                    Text(
                                        text = "Version ${BuildConfig.VERSION_NAME}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TourInkSecondary
                                    )
                                }
                            }
                            Text(
                                text = "A lightweight campus utility that signs you in to MMMUT Wi-Fi automatically, lets you keep a backup login ready, and gives one-tap control from your home screen and pull-down menu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TourInkSecondary
                            )
                        }
                    }
                }

                item(key = "how_it_works") {
                    AboutSectionCard(
                        icon = Icons.Outlined.Info,
                        title = "How this app works",
                        accent = TourDeepIndigo,
                        tint = TourDeepIndigoTint,
                        border = TourDeepIndigoBorder
                    ) {
                        val steps = listOf(
                            "Save Account 1 (and an optional backup Account 2) on the Accounts page.",
                            "Turn on Automatic sign-in on the Home page.",
                            "When you join MMMUT Wi-Fi, Android wakes the app briefly without draining battery.",
                            "The app checks that you are really on campus Wi-Fi before sending your login.",
                            "If Account 1 refuses or hits its limit, Account 2 is tried automatically.",
                            "Check live status on Home, or tap the pull-down shortcut / widget anytime."
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            steps.forEachIndexed { idx, line ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(TourDeepIndigo),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TourCanvasWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TourInkPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "privacy_safety") {
                    AboutSectionCard(
                        icon = Icons.Outlined.Security,
                        title = "Privacy and safety",
                        accent = TourForestGreen,
                        tint = TourForestGreenTint,
                        border = TourForestGreenBorder
                    ) {
                        BulletLines(
                            listOf(
                                "Stored only on your phone: Saved usernames and passwords are encrypted locally and never backed up to the cloud.",
                                "No ads or tracking: The app collects zero analytics, ad IDs, or personal telemetry.",
                                "Plain campus Wi-Fi note: The MMMUT campus login page itself uses local HTTP (not HTTPS), just like logging in through a browser.",
                                "Smart retry pause: Wrong passwords pause auto sign-in for 5 minutes so your account is not spammed."
                            )
                        )
                    }
                }

                item(key = "regulations") {
                    AboutSectionCard(
                        icon = Icons.Outlined.Gavel,
                        title = "Regulations this app follows",
                        accent = TourSlateNavy,
                        tint = TourSlateNavyTint,
                        border = TourSlateNavyBorder
                    ) {
                        BulletLines(
                            listOf(
                                "On-device data protection: Follows strict local-only storage principles—no external server stores or shares your credentials.",
                                "Least-privilege Android permissions: Asks only for what is needed. Location is optional and only used to read the Wi-Fi network name.",
                                "User control and right to delete: You can edit, pause, or permanently remove both saved accounts at any moment.",
                                "Transparent security disclosure: Honestly notes how the campus Wi-Fi network transfers login details so you can make informed choices.",
                                "Fair campus network usage: Respects MMMUT IT policies—stops retrying on failed credentials and pauses after manual sign-out."
                            )
                        )
                    }
                }

                item(key = "bottom_space") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun AboutSectionCard(
    icon: ImageVector,
    title: String,
    accent: Color,
    tint: Color,
    border: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = TourCanvasWhite,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(tint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TourInkPrimary
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = TourCardSurface
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun BulletLines(lines: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        lines.forEach { line ->
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TourInkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TourInkSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
