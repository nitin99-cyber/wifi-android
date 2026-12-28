package com.mmmut.wifiautologin.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mmmut.wifiautologin.automation.AutoLoginCoordinator
import com.mmmut.wifiautologin.core.PortalConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Non-exported receiver strictly for this app's Home Screen Widget button PendingIntents.
 * Prevents third-party apps from spoofing login/logout/refresh broadcasts.
 */
class WifiWidgetActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in setOf(ACTION_LOGIN, ACTION_LOGOUT, ACTION_REFRESH)) return

        val appContext = context.applicationContext
        val pendingResult = goAsync()
        AutoLoginCoordinator.appScope.launch {
            try {
                withTimeoutOrNull(PortalConfig.RECEIVER_TIMEOUT_MS) {
                    when (action) {
                        ACTION_LOGIN -> AutoLoginCoordinator.login(appContext, isAutomatic = false, source = "Widget")
                        ACTION_LOGOUT -> AutoLoginCoordinator.logout(appContext, isManual = true, source = "Widget")
                        ACTION_REFRESH -> AutoLoginCoordinator.refreshConnectivityState(appContext)
                        else -> Unit
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                runCatching { WifiLoginWidgetProvider.updateAllWidgets(appContext) }
                runCatching { pendingResult.finish() }
            }
        }
    }

    companion object {
        const val ACTION_LOGIN = "com.mmmut.wifiautologin.ACTION_WIDGET_LOGIN"
        const val ACTION_LOGOUT = "com.mmmut.wifiautologin.ACTION_WIDGET_LOGOUT"
        const val ACTION_REFRESH = "com.mmmut.wifiautologin.ACTION_WIDGET_REFRESH"
    }
}
