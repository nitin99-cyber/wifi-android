package com.mmmut.wifiautologin.ui.screens.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.mmmut.wifiautologin.R
import com.mmmut.wifiautologin.ui.theme.TourDeepIndigo
import com.mmmut.wifiautologin.ui.theme.TourDeepIndigoBorder
import com.mmmut.wifiautologin.ui.theme.TourDeepIndigoTint
import com.mmmut.wifiautologin.ui.theme.TourForestGreen
import com.mmmut.wifiautologin.ui.theme.TourForestGreenBorder
import com.mmmut.wifiautologin.ui.theme.TourForestGreenTint
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlue
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueBorder
import com.mmmut.wifiautologin.ui.theme.TourRoyalBlueTint
import com.mmmut.wifiautologin.ui.theme.TourSlateNavy
import com.mmmut.wifiautologin.ui.theme.TourSlateNavyBorder
import com.mmmut.wifiautologin.ui.theme.TourSlateNavyTint
import com.mmmut.wifiautologin.ui.theme.TourTerracotta
import com.mmmut.wifiautologin.ui.theme.TourTerracottaBorder
import com.mmmut.wifiautologin.ui.theme.TourTerracottaTint
import com.mmmut.wifiautologin.ui.theme.TourWarmAmber
import com.mmmut.wifiautologin.ui.theme.TourWarmAmberBorder
import com.mmmut.wifiautologin.ui.theme.TourWarmAmberTint

internal data class HeadlinePart(
    val text: String,
    val color: Color
)

internal enum class TourVisualType {
    WELCOME_ART,
    ACCOUNTS_ANIMATED,
    BATTERY_AUTO_ART,
    QUICK_SETTINGS_ART,
    WIDGET_ART,
    STATUS_READY_ANIMATED
}

internal data class TourStep(
    val badge: String,
    val headlineParts: List<HeadlinePart>,
    val summary: String,
    val accent: Color,
    val tint: Color,
    val border: Color,
    val visualType: TourVisualType,
    @DrawableRes val imageRes: Int? = null,
    val imageDescription: String = "",
    val guideSteps: List<String> = emptyList(),
    val note: String? = null
)

internal val tourSteps = listOf(
    TourStep(
        badge = "WELCOME",
        headlineParts = listOf(
            HeadlinePart("Campus Wi-Fi, ", Color(0xFF111827)),
            HeadlinePart("signed in ", TourRoyalBlue),
            HeadlinePart("without the hassle", Color(0xFF111827))
        ),
        summary = "Stop typing your roll number and password on the campus Wi-Fi login page every day. Set this up once and let the app handle it for you.",
        accent = TourRoyalBlue,
        tint = TourRoyalBlueTint,
        border = TourRoyalBlueBorder,
        visualType = TourVisualType.WELCOME_ART,
        imageRes = R.drawable.img_tour_welcome,
        imageDescription = "Phone connected to campus Wi-Fi with a green checkmark",
        guideSteps = listOf(
            "Works automatically with the MMMUT Wi-Fi login page.",
            "No browser tabs to open or refresh each morning."
        )
    ),
    TourStep(
        badge = "TWO ACCOUNTS",
        headlineParts = listOf(
            HeadlinePart("Keep ", Color(0xFF111827)),
            HeadlinePart("two accounts ", TourForestGreen),
            HeadlinePart("locked safely", Color(0xFF111827))
        ),
        summary = "Add your main campus Wi-Fi login and an optional backup login. Everything stays locked inside your phone and is never shared anywhere.",
        accent = TourForestGreen,
        tint = TourForestGreenTint,
        border = TourForestGreenBorder,
        visualType = TourVisualType.ACCOUNTS_ANIMATED,
        guideSteps = listOf(
            "Go to Settings → Saved accounts to enter your login.",
            "If your first account cannot connect, the app quietly tries your backup."
        ),
        note = "You can switch between Account 1 and Account 2 anytime right from the Home screen."
    ),
    TourStep(
        badge = "AUTO SIGN-IN",
        headlineParts = listOf(
            HeadlinePart("Signs in ", Color(0xFF111827)),
            HeadlinePart("automatically, ", TourWarmAmber),
            HeadlinePart("saves battery", TourForestGreen)
        ),
        summary = "The app does not run in the background all day. It stays asleep until your phone joins MMMUT Wi-Fi, then wakes up briefly to sign you in.",
        accent = TourWarmAmber,
        tint = TourWarmAmberTint,
        border = TourWarmAmberBorder,
        visualType = TourVisualType.BATTERY_AUTO_ART,
        imageRes = R.drawable.img_tour_auto_battery,
        imageDescription = "Full green battery beside warm amber lightning icon and royal blue Wi-Fi waves",
        guideSteps = listOf(
            "Turn on Automatic sign-in on the Home screen.",
            "Before sending your login, the app checks that you are really on MMMUT Wi-Fi."
        ),
        note = "If you connect to home Wi-Fi or a hotspot, it leaves your login alone."
    ),
    TourStep(
        badge = "PULL-DOWN SHORTCUT",
        headlineParts = listOf(
            HeadlinePart("Add the ", Color(0xFF111827)),
            HeadlinePart("pull-down ", TourDeepIndigo),
            HeadlinePart("one-tap button", TourRoyalBlue)
        ),
        summary = "Put MMMUT Wi-Fi right inside the top pull-down menu next to Wi-Fi and Flashlight so you can sign in with a single tap from anywhere.",
        accent = TourDeepIndigo,
        tint = TourDeepIndigoTint,
        border = TourDeepIndigoBorder,
        visualType = TourVisualType.QUICK_SETTINGS_ART,
        imageRes = R.drawable.img_tour_quick_settings,
        imageDescription = "Android Quick Settings panel showing the MMMUT Wi-Fi Signed in shortcut tile",
        guideSteps = listOf(
            "Swipe down twice from the top of your screen.",
            "Tap the Edit (pencil) button below your buttons.",
            "Drag MMMUT Wi-Fi up into your active buttons.",
            "Tap it once anytime to sign in right away."
        )
    ),
    TourStep(
        badge = "HOME-SCREEN BUTTON",
        headlineParts = listOf(
            HeadlinePart("Place a ", Color(0xFF111827)),
            HeadlinePart("one-tap widget ", TourTerracotta),
            HeadlinePart("on your home screen", Color(0xFF111827))
        ),
        summary = "Add a compact button right on your home screen. It shows Sign in when you need internet and switches to Sign out when you are already connected.",
        accent = TourTerracotta,
        tint = TourTerracottaTint,
        border = TourTerracottaBorder,
        visualType = TourVisualType.WIDGET_ART,
        imageRes = R.drawable.img_tour_widget,
        imageDescription = "MMMUT Wi-Fi home-screen widget showing Connected status and Sign out button",
        guideSteps = listOf(
            "Touch and hold any empty spot on your home screen.",
            "Tap Widgets in the menu that pops up.",
            "Find MMMUT Wi-Fi and drag it onto your screen.",
            "Tap Sign in or Sign out with just one tap."
        )
    ),
    TourStep(
        badge = "ALL SET",
        headlineParts = listOf(
            HeadlinePart("Track activity & ", Color(0xFF111827)),
            HeadlinePart("stay connected ", TourSlateNavy),
            HeadlinePart("every day", TourForestGreen)
        ),
        summary = "You are ready to go. Check past sign-ins anytime, turn on gentle status alerts, and keep automatic sign-in working smoothly on your phone.",
        accent = TourSlateNavy,
        tint = TourSlateNavyTint,
        border = TourSlateNavyBorder,
        visualType = TourVisualType.STATUS_READY_ANIMATED,
        guideSteps = listOf(
            "Open Activity to see when your phone signed in or switched accounts.",
            "If your phone pauses automatic sign-in, tap Keep auto sign-in active in Settings."
        ),
        note = "You can replay this guide anytime from Settings → Replay guide."
    )
)
