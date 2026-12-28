package com.mmmut.wifiautologin.automation

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.util.Log

/**
 * Battery-optimal background trigger using OS-managed NetworkCallback PendingIntent.
 *
 * Registers for TRANSPORT_WIFI + NET_CAPABILITY_INTERNET (NOT restricted to
 * NET_CAPABILITY_CAPTIVE_PORTAL) so Android wakes [CaptivePortalReceiver] immediately
 * when connecting to MMMUT Wi-Fi — even if Android's captive portal probe is delayed
 * or skipped by the OEM ROM. Still ~0% idle battery (zero polling).
 */
object CaptivePortalScheduler {
    private const val TAG = "CaptivePortalScheduler"
    private const val REQUEST_CODE = 1910

    @Volatile
    private var registeredInProcess = false

    fun ensureRegistered(context: Context): Boolean {
        if (registeredInProcess && findExistingPendingIntent(context.applicationContext) != null) {
            return true
        }
        return register(context)
    }

    fun register(context: Context): Boolean {
        val appContext = context.applicationContext
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val pendingIntent = buildPendingIntent(appContext, createIfMissing = true) ?: return false

        runCatching { cm.unregisterNetworkCallback(pendingIntent) }

        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        return try {
            cm.registerNetworkCallback(request, pendingIntent)
            registeredInProcess = true
            Log.i(TAG, "Registered OS Wi-Fi auto-login trigger")
            true
        } catch (e: Exception) {
            registeredInProcess = false
            Log.w(TAG, "Failed to register Wi-Fi auto-login callback: ${e.message}", e)
            false
        }
    }

    fun unregister(context: Context) {
        val appContext = context.applicationContext
        val existing = findExistingPendingIntent(appContext)
        registeredInProcess = false
        if (existing == null) return
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        runCatching { cm.unregisterNetworkCallback(existing) }
        runCatching { existing.cancel() }
    }

    private fun findExistingPendingIntent(context: Context): PendingIntent? {
        return buildPendingIntent(context, createIfMissing = false)
    }

    private fun buildPendingIntent(context: Context, createIfMissing: Boolean): PendingIntent? {
        val intent = Intent(context, CaptivePortalReceiver::class.java).apply {
            action = CaptivePortalReceiver.ACTION_CAPTIVE_PORTAL_FOUND
        }
        var flags = if (createIfMissing) {
            PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_NO_CREATE
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            flags = flags or PendingIntent.FLAG_MUTABLE
        }
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)
    }
}
