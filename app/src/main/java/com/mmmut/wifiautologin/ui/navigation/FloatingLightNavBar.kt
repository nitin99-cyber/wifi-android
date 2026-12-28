package com.mmmut.wifiautologin.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmmut.wifiautologin.ui.theme.TourCanvasWhite
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlue

private val InactiveNavTint = Color(0xFF5F6368)
private val NavDividerColor = Color(0xFFE5E7EB)

/**
 * Light-mode floating bottom navigation bar with sharp rectangular outer corners
 * and a GPU-translated rounded inner pill synced 1:1 with the active page offset.
 */
@Composable
fun FloatingLightNavBar(
    tabs: List<TopLevelTab>,
    selectedIndex: Int,
    indicatorPositionProvider: () -> Float,
    onSelectTab: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    // Pure rectangle sharp corners (0.dp) around the whole nav bar container
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        color = TourCanvasWhite,
        shadowElevation = 6.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(thickness = 1.dp, color = NavDividerColor)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .height(66.dp)
            ) {
                // Rounded edges strictly inside: GPU-translated pill with zero per-frame relayout
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                translationX = indicatorPositionProvider() * size.width
                            }
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(TourRoyalBlue)
                    )
                    repeat((tabs.size - 1).coerceAtLeast(0)) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val selected = index == selectedIndex
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) TourCanvasWhite else InactiveNavTint,
                            animationSpec = tween(durationMillis = 160),
                            label = "nav_content_${tab.destination.route}"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(
                                    role = Role.Tab,
                                    onClick = { onSelectTab(tab.destination) }
                                )
                                .testTag("nav_tab_${tab.destination.route}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = contentColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
