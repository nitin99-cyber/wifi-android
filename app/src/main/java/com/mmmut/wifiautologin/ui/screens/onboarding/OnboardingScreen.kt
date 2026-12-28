package com.mmmut.wifiautologin.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmmut.wifiautologin.ui.theme.OranienbaumFontFamily
import com.mmmut.wifiautologin.ui.theme.TourCanvasWhite
import com.mmmut.wifiautologin.ui.theme.TourInkPrimary
import com.mmmut.wifiautologin.ui.theme.TourInkSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    isReplay: Boolean,
    onFinish: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { tourSteps.size })
    val scope = rememberCoroutineScope()
    val currentStep = tourSteps[pagerState.currentPage]
    val isLastStep = pagerState.currentPage == tourSteps.lastIndex

    val animatedAccent by animateColorAsState(
        targetValue = currentStep.accent,
        animationSpec = tween(durationMillis = 320),
        label = "step_accent"
    )
    val animatedTint by animateColorAsState(
        targetValue = currentStep.tint,
        animationSpec = tween(durationMillis = 320),
        label = "step_tint"
    )

    // Full-screen solid Light Mode Material Design 3 canvas
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TourCanvasWhite)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            // Top bar: plain step counter + interactive progress dots + Skip / Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${tourSteps.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = animatedAccent,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                )

                // Tappable animated progress pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(tourSteps.size) { index ->
                        val selected = index == pagerState.currentPage
                        val pillWidth by animateDpAsState(
                            targetValue = if (selected) 24.dp else 8.dp,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "dot_width_$index"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (selected) animatedAccent else currentStep.border,
                            animationSpec = tween(240),
                            label = "dot_color_$index"
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = pillWidth, height = 8.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = if (isLastStep) "" else if (isReplay) "Close" else "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = TourInkSecondary
                    )
                }
            }

            // Swipeable 6-step full-screen pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val step = tourSteps[pageIndex]
                val isCurrentPage = pagerState.currentPage == pageIndex
                TourStepContent(
                    step = step,
                    isActive = isCurrentPage
                )
            }

            // Bottom action bar: solid Material 3 navigation
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TourCanvasWhite,
                border = BorderStroke(1.dp, currentStep.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pagerState.currentPage > 0) {
                        TextButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            modifier = Modifier.testTag("onboarding_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = TourInkPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Back",
                                style = MaterialTheme.typography.labelLarge,
                                color = TourInkPrimary
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(88.dp))
                    }

                    Button(
                        onClick = {
                            if (isLastStep) {
                                onFinish()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = animatedAccent,
                            contentColor = TourCanvasWhite
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag(if (isLastStep) "onboarding_done_button" else "onboarding_next_button")
                    ) {
                        AnimatedContent(
                            targetState = isLastStep,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "cta_label"
                        ) { last ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (last) {
                                        if (isReplay) "Done" else "Get started"
                                    } else {
                                        "Next"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = if (last) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TourStepContent(
    step: TourStep,
    isActive: Boolean
) {
    var revealed by remember(step.badge) { mutableStateOf(false) }
    LaunchedEffect(isActive) {
        if (isActive) {
            revealed = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Hero image or animated vector card
        AnimatedVisibility(
            visible = revealed,
            enter = fadeIn(tween(280)) + slideInVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it / 12 }
            )
        ) {
            TourHeroVisual(step = step)
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Multicolor solid Oranienbaum display headline (no gradients, no neon, no cyan)
        val headlineText = remember(step.headlineParts) {
            buildAnnotatedString {
                step.headlineParts.forEach { part ->
                    withStyle(SpanStyle(color = part.color)) {
                        append(part.text)
                    }
                }
            }
        }
        Text(
            text = headlineText,
            fontFamily = OranienbaumFontFamily,
            fontSize = 35.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.25).sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Plain-language summary
        Text(
            text = step.summary,
            style = MaterialTheme.typography.bodyLarge,
            color = TourInkSecondary,
            lineHeight = 24.sp
        )

        if (step.guideSteps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = step.tint,
                border = BorderStroke(1.dp, step.border)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    step.guideSteps.forEachIndexed { idx, line ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(step.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TourCanvasWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TourInkPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        if (step.note != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = TourCanvasWhite,
                border = BorderStroke(1.dp, step.border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = step.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = step.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TourInkSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
