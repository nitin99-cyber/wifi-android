package com.mmmut.wifiautologin.tile

import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.mmmut.wifiautologin.automation.AutoLoginCoordinator
import com.mmmut.wifiautologin.automation.NetworkHelper
import com.mmmut.wifiautologin.core.LoginStatus
import com.mmmut.wifiautologin.data.AppStateStore

/**
 * Quick Settings Tile for MMMUT campus Wi-Fi:
 * - Displays ONLY MMMUT-named Wi-Fi SSIDs (never exposes home/hotspot names like "probook")
 * - Explicitly reflects live state: Signed in / Signed out / Signing in / Auth failed / Not MMMUT Wi-Fi
 * - Tapping the tile ALWAYS performs smart sign-in automatically (never accidentally logs out)
 */
class WifiLoginTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTile()
    }

    override fun onClick() {
        super.onClick()
        val appContext = applicationContext
        if (!NetworkHelper.isWifiConnected(appContext)) {
            updateTile(Tile.STATE_UNAVAILABLE, "No Wi-Fi", "No Wi-Fi")
            return
        }

        val rawSsid = NetworkHelper.getConnectedWifiSsid(appContext)
        if (rawSsid != null && !NetworkHelper.isMmmutSsid(rawSsid)) {
            updateTile(Tile.STATE_UNAVAILABLE, "Not MMMUT Wi-Fi", "MMMUT only")
            return
        }

        val currentStatus = AppStateStore(appContext).getLastStatus()
        if (currentStatus.isBusy) return

        updateTile(Tile.STATE_ACTIVE, "Signing in…", "Signing in…")
        AutoLoginCoordinator.launchLogin(
            context = appContext,
            isAutomatic = false,
            source = "Tile"
        ) {
            syncTile()
        }
    }

    private fun syncTile() {
        val appContext = applicationContext
        if (!NetworkHelper.isWifiConnected(appContext)) {
            updateTile(Tile.STATE_UNAVAILABLE, "No Wi-Fi", "MMMUT Wi-Fi")
            return
        }

        val rawSsid = NetworkHelper.getConnectedWifiSsid(appContext)
        if (rawSsid != null && !NetworkHelper.isMmmutSsid(rawSsid)) {
            updateTile(Tile.STATE_UNAVAILABLE, "Not MMMUT Wi-Fi", "MMMUT only")
            return
        }

        val mmmutSsid = rawSsid // Guaranteed MMMUT-named or null
        when (AppStateStore(appContext).getLastStatus()) {
            LoginStatus.CONNECTED -> updateTile(
                Tile.STATE_ACTIVE,
                if (mmmutSsid != null) "Signed in • $mmmutSsid" else "Signed in",
                mmmutSsid ?: "Signed in"
            )
            LoginStatus.DISCONNECTED -> updateTile(
                Tile.STATE_INACTIVE,
                "Signed out",
                "Signed out"
            )
            LoginStatus.LOGGING_IN -> updateTile(
                Tile.STATE_ACTIVE,
                "Signing in…",
                "Signing in…"
            )
            LoginStatus.LOGGING_OUT -> updateTile(
                Tile.STATE_INACTIVE,
                "Signing out…",
                "Signing out…"
            )
            LoginStatus.AUTH_ERROR -> updateTile(
                Tile.STATE_INACTIVE,
                "Check login",
                "Auth failed"
            )
            LoginStatus.ERROR -> updateTile(
                Tile.STATE_INACTIVE,
                "Retry sign in",
                mmmutSsid ?: "Retry"
            )
            LoginStatus.NO_WIFI -> updateTile(
                Tile.STATE_UNAVAILABLE,
                "No Wi-Fi",
                "No Wi-Fi"
            )
            else -> updateTile(
                Tile.STATE_INACTIVE,
                mmmutSsid ?: "Tap to sign in",
                mmmutSsid ?: "MMMUT Wi-Fi"
            )
        }
    }

    private fun updateTile(state: Int, subtitle: String, compactLabel: String) {
        val tile = qsTile ?: return
        tile.state = state
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.label = "MMMUT Wi-Fi"
            tile.subtitle = subtitle
        } else {
            tile.label = compactLabel
        }
        tile.updateTile()
    }

    companion object {
        fun requestRefresh(context: Context) {
            runCatching {
                requestListeningState(
                    context.applicationContext,
                    ComponentName(context.applicationContext, WifiLoginTileService::class.java)
                )
            }
        }
    }
}
