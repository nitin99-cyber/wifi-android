package com.mmmut.wifiautologin

import android.app.Application
import com.mmmut.wifiautologin.automation.AutoLoginCoordinator
import com.mmmut.wifiautologin.automation.CaptivePortalScheduler
import com.mmmut.wifiautologin.data.AppStateStore

class WifiAutoLoginApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AutoLoginCoordinator.hydrateFromStore(this)
        val stateStore = AppStateStore(this)
        // Idempotent registration only after onboarding & opt-in (avoids duplicate broadcasts)
        if (stateStore.isOnboardingDone() && stateStore.isAutoLoginEnabled()) {
            CaptivePortalScheduler.ensureRegistered(this)
        }
    }
}
