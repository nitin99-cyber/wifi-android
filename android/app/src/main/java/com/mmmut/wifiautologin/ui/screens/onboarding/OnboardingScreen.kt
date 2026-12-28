package com.mmmut.wifiautologin.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

private data class OnboardingStep(
    val title: String,
    val description: String,
    val icon: ImageVector
)

private val steps = listOf(
    OnboardingStep(
        title = "Welcome to MMMUT WiFi Auto Login",
        description = "Sign in to the MMMUT campus captive portal quickly and automatically without keeping a background polling service running.",
        icon = Icons.Outlined.Wifi
    ),
    OnboardingStep(
        title = "Save up to 2 campus accounts",
        description = "Go to Settings → Account & credentials to save a primary and backup account. Credentials are encrypted locally with Android Keystore.",
        icon = Icons.Outlined.Key
    ),
    OnboardingStep(
        title = "Enable automatic sign-in",
        description = "Turn on Automatic sign-in so Android wakes this app only when a captive portal Wi-Fi network appears. The app verifies the MMMUT portal before sending credentials.",
        icon = Icons.Outlined.Bolt
    ),
    OnboardingStep(
        title = "Status, widget, and Quick Settings Tile",
        description = "Monitor results on Home and Activity, or add the home-screen widget and Quick Settings Tile for one-tap control anywhere.",
        icon = Icons.Outlined.CheckCircle
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    isReplay: Boolean,
    onFinish: () -> Unit
) {
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val step = steps[stepIndex]

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Step ${stepIndex + 1} of ${steps.size}", style = MaterialTheme.typography.labelLarge) },
                actions = {
                    if (stepIndex < steps.lastIndex) {
                        TextButton(onClick = onFinish) {
                            Text(if (isReplay) "Close" else "Skip")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                LinearProgressIndicator(
                    progress = { (stepIndex + 1).toFloat() / steps.size },
                    modifier = Modifier.fillMaxWidth()
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center
                ) {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "onboarding_step"
                    ) { current ->
                        Column {
                            Icon(
                                imageVector = current.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = current.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = current.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (stepIndex > 0) {
                        TextButton(onClick = { stepIndex -= 1 }) {
                            Text("Back")
                        }
                    } else {
                        Spacer(modifier = Modifier.size(1.dp))
                    }

                    Button(
                        onClick = {
                            if (stepIndex < steps.lastIndex) {
                                stepIndex += 1
                            } else {
                                onFinish()
                            }
                        }
                    ) {
                        Text(if (stepIndex == steps.lastIndex) "Done" else "Next")
                    }
                }
            }
        }
    }
}
