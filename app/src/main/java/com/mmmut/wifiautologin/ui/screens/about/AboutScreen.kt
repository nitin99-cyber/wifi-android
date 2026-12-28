package com.mmmut.wifiautologin.ui.screens.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.mmmut.wifiautologin.ui.theme.TourInkPrimary
import com.mmmut.wifiautologin.ui.theme.TourInkSecondary
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlue
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueTint

private val FlatDividerColor = Color(0xFFECEEF0)
private val FlatIconTint = Color(0xFF5F6368)
private val FlatTitleColor = Color(0xFF1F2937)
private val FlatBodyColor = Color(0xFF6B7280)

private data class AboutStep(val title: String, val detail: String)
private data class AboutFlatItem(val icon: ImageVector, val title: String, val detail: String)

private val howItWorksSteps = listOf(
    AboutStep("Add your accounts", "Save Account 1 and an optional backup Account 2 in the Accounts tab."),
    AboutStep("Turn on Automatic sign-in", "Enable the toggle on the Home page once."),
    AboutStep("Quiet background wake", "Android wakes the app briefly when you join Wi-Fi without draining battery."),
    AboutStep("Verify campus network", "Confirms you are really on MMMUT Wi-Fi before sending any login."),
    AboutStep("Automatic backup switch", "Tries Account 2 automatically if Account 1 hits its device limit."),
    AboutStep("One-tap shortcuts", "Sign in or out anytime from Home, the widget, or the pull-down tile.")
)

private val privacyItems = listOf(
    AboutFlatItem(
        icon = Icons.Outlined.Lock,
        title = "Stored only on your phone",
        detail = "Saved usernames and passwords stay encrypted locally and are never backed up to the cloud."
    ),
    AboutFlatItem(
        icon = Icons.Outlined.VisibilityOff,
        title = "No ads or tracking",
        detail = "Zero analytics, advertising IDs, or personal telemetry collected anywhere in the app."
    ),
    AboutFlatItem(
        icon = Icons.Outlined.Wifi,
        title = "Plain campus Wi-Fi note",
        detail = "The MMMUT portal uses local HTTP rather than HTTPS, just like logging in through a browser."
    ),
    AboutFlatItem(
        icon = Icons.Outlined.PauseCircleOutline,
        title = "Smart retry pause",
        detail = "Wrong passwords pause auto sign-in for 5 minutes so your account is never spammed."
    )
)

private val regulationItems = listOf(
    AboutFlatItem(
        icon = Icons.Outlined.Storage,
        title = "On-device data protection",
        detail = "No external server stores, reads, or shares your saved campus credentials."
    ),
    AboutFlatItem(
        icon = Icons.Outlined.VerifiedUser,
        title = "Least-privilege permissions",
        detail = "Location is optional and only used to read the connected Wi-Fi network name."
    ),
    AboutFlatItem(
        icon = Icons.Outlined.DeleteOutline,
        title = "User control and deletion",
        detail = "Edit, pause, or permanently remove both saved accounts at any time."
    ),
    AboutFlatItem(
        icon = Icons.Outlined.Info,
        title = "Transparent security disclosure",
        detail = "Clearly notes how the campus network transfers login details so you stay informed."
    ),
    AboutFlatItem(
        icon = Icons.Outlined.Gavel,
        title = "Fair campus network usage",
        detail = "Respects MMMUT IT policies by stopping on bad credentials and pausing after manual sign-out."
    )
)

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
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                // Flat app intro directly on white canvas (no card or border)
                item(key = "intro") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(TourRoyalBlueTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Wifi,
                                    contentDescription = null,
                                    tint = TourRoyalBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "MMMUT Wi-Fi",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FlatTitleColor
                                )
                                Text(
                                    text = "Version ${BuildConfig.VERSION_NAME} • Campus Utility",
                                    fontSize = 13.sp,
                                    color = FlatBodyColor
                                )
                            }
                        }

                        Text(
                            text = "A lightweight utility that signs you in to MMMUT campus Wi-Fi automatically, keeps a backup login ready, and puts one-tap controls on your home screen and pull-down menu.",
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp,
                            color = TourInkSecondary
                        )
                    }
                    FlatDivider()
                }

                // Section 1: Flat stepped timeline
                item(key = "how_header") {
                    FlatSectionLabel("How this app works")
                }
                item(key = "how_steps") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                    ) {
                        howItWorksSteps.forEachIndexed { index, step ->
                            FlatTimelineStepRow(
                                number = index + 1,
                                title = step.title,
                                detail = step.detail,
                                isLast = index == howItWorksSteps.lastIndex
                            )
                        }
                    }
                    FlatDivider()
                }

                // Section 2: Privacy and safety
                item(key = "privacy_header") {
                    FlatSectionLabel("Privacy and safety")
                }
                item(key = "privacy_list") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        privacyItems.forEach { item ->
                            FlatInfoRow(item)
                        }
                    }
                    FlatDivider()
                }

                // Section 3: Regulations
                item(key = "regulations_header") {
                    FlatSectionLabel("Regulations followed")
                }
                item(key = "regulations_list") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        regulationItems.forEach { item ->
                            FlatInfoRow(item)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Minimal flat footer
                item(key = "footer") {
                    Text(
                        text = "MMMUT Wi-Fi • Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodySmall,
                        color = FlatBodyColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FlatSectionLabel(text: String) {
    Text(
        text = text,
        color = TourRoyalBlue,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun FlatDivider() {
    HorizontalDivider(
        color = FlatDividerColor,
        thickness = 1.dp,
        modifier = Modifier.padding(top = 12.dp)
    )
}

@Composable
private fun FlatTimelineStepRow(
    number: Int,
    title: String,
    detail: String,
    isLast: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(28.dp)
                .fillMaxHeight()
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(TourRoyalBlueTint),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TourRoyalBlue
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .weight(1f)
                        .padding(vertical = 4.dp)
                        .background(FlatDividerColor)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 4.dp else 16.dp)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = FlatTitleColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = FlatBodyColor
            )
        }
    }
}

@Composable
private fun FlatInfoRow(item: AboutFlatItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = FlatIconTint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(22.dp)
        )
        Spacer(modifier = Modifier.width(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = FlatTitleColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.detail,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = FlatBodyColor
            )
        }
    }
}
