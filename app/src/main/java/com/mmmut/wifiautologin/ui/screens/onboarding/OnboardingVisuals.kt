package com.mmmut.wifiautologin.ui.screens.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.mmmut.wifiautologin.ui.theme.TourCanvasWhite
import com.mmmut.wifiautologin.ui.theme.TourDeepIndigo
import com.mmmut.wifiautologin.ui.theme.TourForestGreen
import com.mmmut.wifiautologin.ui.theme.TourForestGreenTint
import com.mmmut.wifiautologin.ui.theme.TourInkPrimary
import com.mmmut.wifiautologin.ui.theme.TourInkSecondary
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlue
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueTint
import com.mmmut.wifiautologin.ui.theme.TourWarmAmber
import com.mmmut.wifiautologin.ui.theme.TourWarmAmberTint

@Composable
internal fun TourHeroVisual(
    step: TourStep,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tour_hero_motion")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f),
        shape = RoundedCornerShape(28.dp),
        color = step.tint,
        border = BorderStroke(1.5.dp, step.border),
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Subtle solid decorative circles for gentle Material motion (no gradients)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-14).dp, y = (-14).dp)
                    .scale(pulseScale)
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(step.border.copy(alpha = 0.55f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 18.dp, y = 18.dp)
                    .scale(pulseScale)
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(step.border.copy(alpha = 0.45f))
            )

            when (step.visualType) {
                TourVisualType.WELCOME_ART,
                TourVisualType.BATTERY_AUTO_ART,
                TourVisualType.QUICK_SETTINGS_ART,
                TourVisualType.WIDGET_ART -> {
                    val resId = step.imageRes
                    if (resId != null) {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(resId)
                        } else {
                            null
                        }
                        val isRealScreenshot =
                            step.visualType == TourVisualType.QUICK_SETTINGS_ART ||
                                step.visualType == TourVisualType.WIDGET_ART
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp)
                                .offset(y = floatOffset.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = if (isRealScreenshot) Color.Black else TourCanvasWhite,
                            border = BorderStroke(1.dp, step.border)
                        ) {
                            AsyncImage(
                                model = resId,
                                contentDescription = step.imageDescription,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(if (isRealScreenshot) 0.dp else 6.dp)
                            )
                        }
                    }
                }

                TourVisualType.ACCOUNTS_ANIMATED -> {
                    AnimatedAccountsScene(
                        floatOffset = floatOffset,
                        pulseScale = pulseScale
                    )
                }

                TourVisualType.STATUS_READY_ANIMATED -> {
                    AnimatedReadyScene(
                        floatOffset = floatOffset,
                        pulseScale = pulseScale
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedAccountsScene(
    floatOffset: Float,
    pulseScale: Float
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Primary account card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (floatOffset * 0.6f).dp),
            shape = RoundedCornerShape(18.dp),
            color = TourCanvasWhite,
            border = BorderStroke(1.5.dp, TourForestGreen)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(TourForestGreenTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = TourForestGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Main Account",
                        style = MaterialTheme.typography.titleSmall,
                        color = TourInkPrimary
                    )
                    Text(
                        text = "Signs in first automatically",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TourInkSecondary
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = TourForestGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Center animated shield badge
        Box(
            modifier = Modifier
                .scale(pulseScale)
                .size(42.dp)
                .clip(CircleShape)
                .background(TourForestGreen)
                .border(3.dp, TourCanvasWhite, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = "Protected on your phone",
                tint = TourCanvasWhite,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Backup account card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-floatOffset * 0.6f).dp),
            shape = RoundedCornerShape(18.dp),
            color = TourCanvasWhite,
            border = BorderStroke(1.5.dp, Color(0xFFBFDBFE))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(TourRoyalBlueTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = TourRoyalBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Backup Account",
                        style = MaterialTheme.typography.titleSmall,
                        color = TourInkPrimary
                    )
                    Text(
                        text = "Used if Main Account fails",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TourInkSecondary
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = TourRoyalBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AnimatedReadyScene(
    floatOffset: Float,
    pulseScale: Float
) {
    val dotTransition = rememberInfiniteTransition(label = "ready_dot")
    val dotAlpha by dotTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ready_dot_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Live status mini preview card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (floatOffset * 0.5f).dp),
            shape = RoundedCornerShape(18.dp),
            color = TourCanvasWhite,
            border = BorderStroke(1.5.dp, Color(0xFFCBD5E1))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(TourForestGreenTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Wifi,
                        contentDescription = null,
                        tint = TourForestGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Connected to MMMUT Wi-Fi",
                        style = MaterialTheme.typography.titleSmall,
                        color = TourInkPrimary
                    )
                    Text(
                        text = "Signed in automatically",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TourForestGreen
                    )
                }
                Box(
                    modifier = Modifier
                        .scale(pulseScale)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(TourForestGreen.copy(alpha = dotAlpha))
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Three mini status feature tiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniReadyTile(
                icon = Icons.Outlined.History,
                label = "Activity",
                tint = TourRoyalBlue,
                bg = TourRoyalBlueTint,
                modifier = Modifier.weight(1f)
            )
            MiniReadyTile(
                icon = Icons.Outlined.NotificationsActive,
                label = "Alerts",
                tint = TourWarmAmber,
                bg = TourWarmAmberTint,
                modifier = Modifier.weight(1f)
            )
            MiniReadyTile(
                icon = Icons.Outlined.BatterySaver,
                label = "Battery",
                tint = TourDeepIndigo,
                bg = Color(0xFFEEF2FF),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = TourForestGreen
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = TourCanvasWhite,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ready to use right now",
                    style = MaterialTheme.typography.labelMedium,
                    color = TourCanvasWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MiniReadyTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = TourCanvasWhite,
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TourInkPrimary
            )
        }
    }
}
