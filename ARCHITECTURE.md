# Architecture — Core vs. UI Separation

This project keeps **Core Business Logic** and **UI Presentation** strictly separated so team members can redesign screens, themes, or navigation **without risking any change to Wi-Fi authentication, encryption, or background automation**.

---

## Package Boundaries

```text
android/app/src/main/java/com/mmmut/wifiautologin/
│
├── core/          # [CORE - DO NOT EDIT FOR UI CHANGES] Pure Kotlin portal engine
│   ├── PortalConfig.kt         # Endpoints, timeouts, retry & lockout constants
│   ├── PortalModels.kt         # LoginStatus, PortalResponse, PortalResult
│   ├── PortalXmlParser.kt      # Cyberoam/Sophos XML parser & HTML entity decoder
│   ├── PortalClient.kt         # Wi-Fi-bound HttpURLConnection client + root probe
│   └── RetryPolicy.kt          # Thread-safe cooldown, NTP skew guard, auth lockout
│
├── data/          # [CORE - DO NOT EDIT FOR UI CHANGES] Persistence layer
│   ├── CredentialStore.kt      # Encrypted 2-account Keystore storage (AES-256)
│   └── AppStateStore.kt        # Non-sensitive prefs, theme mode, activity history
│
├── automation/    # [CORE - DO NOT EDIT FOR UI CHANGES] Zero-polling OS engine
│   ├── NetworkHelper.kt        # Wi-Fi resolution, captive portal & MMMUT SSID check
│   ├── CaptivePortalScheduler.kt  # OS-managed NetworkCallback PendingIntent
│   ├── CaptivePortalReceiver.kt   # Wakes on Wi-Fi connect, auto signs in
│   ├── BootReceiver.kt         # Re-registers trigger after reboot/update
│   ├── StatusNotifier.kt       # Sign-in / sign-out notifications
│   └── AutoLoginCoordinator.kt # Single-flight Mutex orchestrator (all triggers)
│
├── update/        # [CORE - DO NOT EDIT FOR UI CHANGES] Self-hosted APK updater
│   ├── AppUpdateModels.kt      # UpdateManifest & UpdateState
│   └── AppUpdateManager.kt     # HTTPS manifest check, SHA-256 verify, FileProvider
│
├── widget/        # [SYSTEM SURFACE] Compact Material 3 home-screen widget
│   ├── WifiLoginWidgetProvider.kt
│   └── WifiWidgetActionReceiver.kt
│
├── tile/          # [SYSTEM SURFACE] Quick Settings Tile (MMMUT-only SSID)
│   └── WifiLoginTileService.kt
│
└── ui/            # [UI ONLY - SAFE FOR DESIGNERS & UI CONTRIBUTORS]
    ├── MainActivity.kt         # Single Compose entry point
    ├── theme/                  # Material 3 colors, typography, shapes, dynamic color
    ├── state/                  # MainViewModel & AuthenticationUiState mapper
    ├── navigation/             # Adaptive NavigationBar / NavigationRail
    ├── components/             # Reusable Material 3 components & update dialog
    └── screens/                # Home, Activity, Settings, Credentials, Onboarding, About
```

---

## Rules for Contributors

1. **Working on UI / Theme / Layout?** Edit only files inside `ui/` (and `res/` widget XML if updating widget visuals). You can read state from `MainViewModel.uiState` and call its intent methods (`signIn()`, `signOut()`, `saveAccount()`, etc.).
2. **Never put network requests, Keystore reads, or retry logic inside composables.**
3. **Never touch `core/`, `data/`, `automation/`, or `update/` for visual changes.**
4. **Pull Request check:** Before merging any UI change, run:
   ```powershell
   gradle testDebugUnitTest lintDebug assembleDebug
   ```
   All unit tests in `app/src/test/` verify the core layer independently of UI.
