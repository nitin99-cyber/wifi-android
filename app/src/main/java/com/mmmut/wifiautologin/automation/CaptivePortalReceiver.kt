package com.mmmut.wifiautologin.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.util.Log
import androidx.core.content.IntentCompat
import com.mmmut.wifiautologin.core.PortalConfig
import com.mmmut.wifiautologin.data.AppStateStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Lightweight receiver woken immediately by Android when connecting to Wi-Fi.
 * - Exits immediately (0 HTTP) when auto-login is off, on a known non-MMMUT Wi-Fi,
 *   or when the network already has validated internet.
 * - Otherwise probes 172.16.1.3:8090/ and signs in instantly + notifies user!
 */
class CaptivePortalReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_CAPTIVE_PORTAL_FOUND) return
        val appContext = context.applicationContext
        val stateStore = AppStateStore(appContext)
        if (!stateStore.isOnboardingDone() || !stateStore.isAutoLoginEnabled()) return

        val network = IntentCompat.getParcelableExtra(
            intent,
            ConnectivityManager.EXTRA_NETWORK,
            Network::class.java
        ) ?: return

        if (!NetworkHelper.isUsableWifiNetwork(appContext, network)) return

        // If SSID is readable and definitely not MMMUT (e.g., home Wi-Fi/hotspot), skip immediately
        val ssid = NetworkHelper.getConnectedWifiSsid(appContext, network)
        if (ssid != null && !NetworkHelper.isMmmutSsid(ssid)) {
            Log.d(TAG, "Ignoring non-MMMUT Wi-Fi network")
            return
        }

        // Skip if Android already validated working internet on this connection
        if (NetworkHelper.isValidated(appContext, network) && !NetworkHelper.isCaptivePortal(appContext, network)) {
            return
        }

        Log.i(TAG, "Wi-Fi detected (${ssid ?: "unknown SSID"}) — checking MMMUT portal")
        val pendingResult = goAsync()
        AutoLoginCoordinator.appScope.launch {
            try {
                withTimeoutOrNull(PortalConfig.RECEIVER_TIMEOUT_MS + 1500L) {
                    // Brief wait so DHCP/ARP settles cleanly right after Wi-Fi association
                    delay(450L)
                    AutoLoginCoordinator.login(
                        context = appContext,
                        wifiNetwork = network,
                        isAutomatic = true,
                        source = "Auto"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Auto-login receiver error: ${e.message}", e)
            } finally {
                runCatching { pendingResult.finish() }
            }
        }
    }

    companion object {
        private const val TAG = "CaptivePortalReceiver"
        const val ACTION_CAPTIVE_PORTAL_FOUND = "com.mmmut.wifiautologin.ACTION_CAPTIVE_PORTAL_FOUND"
    }
}
