package com.mmmut.wifiautologin.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ExtendedColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color
)

val LightExtendedColors = ExtendedColors(
    success = Color(0xFF146C2E),
    successContainer = Color(0xFFC4EED0),
    onSuccessContainer = Color(0xFF072711),
    warning = Color(0xFF8A5000),
    warningContainer = Color(0xFFFFDF9E),
    onWarningContainer = Color(0xFF2B1700)
)

val DarkExtendedColors = ExtendedColors(
    success = Color(0xFF6DD58C),
    successContainer = Color(0xFF0F5223),
    onSuccessContainer = Color(0xFFC4EED0),
    warning = Color(0xFFF3BF48),
    warningContainer = Color(0xFF613B00),
    onWarningContainer = Color(0xFFFFDF9E)
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
