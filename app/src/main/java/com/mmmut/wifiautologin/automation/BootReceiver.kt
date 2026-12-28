package com.mmmut.wifiautologin.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mmmut.wifiautologin.data.AppStateStore

/**
 * Re-registers the OS-managed captive portal callback after reboot or app update
 * only when onboarding is completed and auto-login is enabled.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val appContext = context.applicationContext
            val stateStore = AppStateStore(appContext)
            if (stateStore.isOnboardingDone() && stateStore.isAutoLoginEnabled()) {
                CaptivePortalScheduler.register(appContext)
            }
        }
    }
}
