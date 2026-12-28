# MMMUT WiFi Auto Login (Android)

Native **Jetpack Compose + Material Design 3** utility app that automatically signs in to the MMMUT campus Wi-Fi captive portal (`http://172.16.1.3:8090/login.xml`).

## Key Features
- **Zero-polling automatic sign-in** via Android's OS-managed `ConnectivityManager` callback.
- **2 encrypted Wi-Fi accounts** (Primary & Backup) using Android Keystore (`AES-256`) with optional automatic fallback.
- **MMMUT-only Quick Settings Tile** (always signs in on tap) & **compact Material 3 home-screen widget** (contextual `Sign out` when connected, `Sign in` otherwise).
- **Local activity history** (recent manual, auto, widget, and tile events).
- **In-app HTTPS APK updater** for non-Play-Store releases (with SHA-256 verification and Android install guidance).
- **Material You dynamic color**, light/dark/system theme, and adaptive `NavigationBar` / `NavigationRail`.

## Core vs. UI Separation
See [ARCHITECTURE.md](ARCHITECTURE.md). All UI code lives under `ui/`; all core authentication, encryption, automation, and update logic lives separately under `core/`, `data/`, `automation/`, and `update/`.

## Build & Test
```powershell
cd android
# Generate local.properties pointing to your Android SDK, then:
gradle testDebugUnitTest lintDebug assembleDebug
```

For release signing, provide `android/keystore.properties` or `MMMUT_KEYSTORE_*` environment variables (never commit keystores).
