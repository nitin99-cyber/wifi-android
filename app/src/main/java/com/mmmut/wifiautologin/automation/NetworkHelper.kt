package com.mmmut.wifiautologin.automation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Resolves the active non-VPN Wi-Fi [Network] and (when permitted) its SSID
 * so the app can filter and display MMMUT-named campus Wi-Fi networks cleanly.
 */
object NetworkHelper {

    fun getActiveWifiNetwork(context: Context): Network? {
        val cm = context.applicationContext
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val active = cm.activeNetwork
        if (active != null && isUsableWifiNetwork(cm, active)) {
            return active
        }

        @Suppress("DEPRECATION")
        val networks = runCatching { cm.allNetworks }.getOrDefault(emptyArray())
        val captiveWifi = networks.firstOrNull { isUsableWifiNetwork(cm, it) && hasCaptivePortal(cm, it) }
        if (captiveWifi != null) return captiveWifi

        return networks.firstOrNull { isUsableWifiNetwork(cm, it) }
    }

    fun isWifiConnected(context: Context): Boolean = getActiveWifiNetwork(context) != null

    fun isCaptivePortal(context: Context, network: Network? = getActiveWifiNetwork(context)): Boolean {
        if (network == null) return false
        val cm = context.applicationContext
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return hasCaptivePortal(cm, network)
    }

    fun isValidated(context: Context, network: Network? = getActiveWifiNetwork(context)): Boolean {
        if (network == null) return false
        val cm = context.applicationContext
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun isUsableWifiNetwork(context: Context, network: Network): Boolean {
        val cm = context.applicationContext
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return isUsableWifiNetwork(cm, network)
    }

    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Returns the connected Wi-Fi SSID (without quotes), or null if hidden/unavailable.
     */
    fun getConnectedWifiSsid(context: Context, network: Network? = getActiveWifiNetwork(context)): String? {
        val appContext = context.applicationContext
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // Modern API 29+ path via NetworkCapabilities.transportInfo
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && network != null) {
            val caps = cm.getNetworkCapabilities(network)
            val info = caps?.transportInfo as? WifiInfo
            val cleaned = sanitizeSsid(info?.ssid)
            if (cleaned != null) return cleaned
        }

        // Fallback via WifiManager
        if (hasLocationPermission(appContext)) {
            val wm = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            @Suppress("DEPRECATION")
            val cleaned = sanitizeSsid(wm?.connectionInfo?.ssid)
            if (cleaned != null) return cleaned
        }
        return null
    }

    fun isMmmutSsid(ssid: String?): Boolean {
        return ssid?.contains("MMMUT", ignoreCase = true) == true
    }

    /**
     * Returns the SSID strictly when it belongs to MMMUT campus Wi-Fi, otherwise null.
     * Prevents displaying home/hotspot Wi-Fi names in the Quick Settings Tile.
     */
    fun getConnectedMmmutSsid(context: Context, network: Network? = getActiveWifiNetwork(context)): String? {
        val ssid = getConnectedWifiSsid(context, network) ?: return null
        return if (isMmmutSsid(ssid)) ssid else null
    }

    internal fun sanitizeSsid(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim().removePrefix("\"").removeSuffix("\"").trim()
        if (trimmed.isEmpty() || trimmed.equals("<unknown ssid>", ignoreCase = true) || trimmed == "0x") {
            return null
        }
        return trimmed
    }

    private fun isUsableWifiNetwork(cm: ConnectivityManager, network: Network): Boolean {
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
            !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun hasCaptivePortal(cm: ConnectivityManager, network: Network): Boolean {
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
    }
}
