package com.mmmut.wifiautologin.data

import android.content.Context
import android.content.SharedPreferences
import com.mmmut.wifiautologin.core.LoginStatus
import com.mmmut.wifiautologin.core.RetryPolicy
import org.json.JSONArray
import org.json.JSONObject

enum class AppearanceMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromName(name: String?): AppearanceMode =
            values().firstOrNull { it.name == name } ?: SYSTEM
    }
}

data class AuthEvent(
    val timestampMs: Long,
    val status: LoginStatus,
    val message: String,
    val accountSlot: Int,
    val maskedUser: String,
    val source: String
)

/**
 * Lightweight non-sensitive app state, theme preferences, 2-account selection,
 * update feed configuration, and local authentication event history.
 * Fast to read from widgets, Quick Settings tile, and receivers without touching Keystore.
 */
class AppStateStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isOnboardingDone(): Boolean = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    fun setOnboardingDone(done: Boolean) = prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()

    fun isFeatureTourDone(): Boolean = prefs.getBoolean(KEY_FEATURE_TOUR_DONE, false)
    fun setFeatureTourDone(done: Boolean) = prefs.edit().putBoolean(KEY_FEATURE_TOUR_DONE, done).apply()

    fun isAutoLoginEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_LOGIN, false)
    fun setAutoLoginEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_AUTO_LOGIN, enabled).apply()

    fun isNotificationsEnabled(): Boolean = prefs.getBoolean(KEY_NOTIFICATIONS, true)
    fun setNotificationsEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply()

    fun isAutoSwitchBackupEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_SWITCH_BACKUP, false)
    fun setAutoSwitchBackupEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(KEY_AUTO_SWITCH_BACKUP, enabled).apply()

    fun getActiveAccountSlot(): Int = prefs.getInt(KEY_ACTIVE_ACCOUNT_SLOT, CredentialStore.SLOT_PRIMARY)
    fun setActiveAccountSlot(slot: Int) =
        prefs.edit().putInt(KEY_ACTIVE_ACCOUNT_SLOT, slot.coerceIn(1, 2)).apply()

    fun getAppearanceMode(): AppearanceMode =
        AppearanceMode.fromName(prefs.getString(KEY_APPEARANCE_MODE, AppearanceMode.SYSTEM.name))

    fun setAppearanceMode(mode: AppearanceMode) =
        prefs.edit().putString(KEY_APPEARANCE_MODE, mode.name).apply()

    fun isDynamicColorEnabled(): Boolean = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)
    fun setDynamicColorEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()

    fun getUpdateFeedUrl(): String = prefs.getString(KEY_UPDATE_FEED_URL, "") ?: ""
    fun setUpdateFeedUrl(url: String) = prefs.edit().putString(KEY_UPDATE_FEED_URL, url.trim()).apply()

    fun getMaskedUsername(): String = prefs.getString(KEY_MASKED_USER, "Not saved") ?: "Not saved"
    fun setMaskedUsername(masked: String) = prefs.edit().putString(KEY_MASKED_USER, masked).apply()

    fun getLastStatus(): LoginStatus =
        LoginStatus.fromName(prefs.getString(KEY_LAST_STATUS, LoginStatus.READY.name))

    fun getLastMessage(): String =
        prefs.getString(KEY_LAST_MESSAGE, "Sign in to access campus internet.") ?: ""

    fun getLastUpdatedMs(): Long = prefs.getLong(KEY_LAST_UPDATED_MS, 0L)

    fun saveStatus(status: LoginStatus, message: String, timestampMs: Long = System.currentTimeMillis()) {
        if (getLastStatus() == status && getLastMessage() == message && getLastUpdatedMs() > 0L) {
            return
        }
        prefs.edit()
            .putString(KEY_LAST_STATUS, status.name)
            .putString(KEY_LAST_MESSAGE, message)
            .putLong(KEY_LAST_UPDATED_MS, timestampMs)
            .apply()
    }

    fun getLoginCount(): Int = prefs.getInt(KEY_LOGIN_COUNT, 0)

    fun incrementLoginCount(): Int {
        synchronized(COUNT_LOCK) {
            val next = prefs.getInt(KEY_LOGIN_COUNT, 0) + 1
            prefs.edit().putInt(KEY_LOGIN_COUNT, next).apply()
            return next
        }
    }

    fun getRetryState(): RetryPolicy.PersistedState = RetryPolicy.PersistedState(
        authLockedUntilMs = prefs.getLong(KEY_AUTH_LOCK_UNTIL, 0L),
        lockedCredentialHash = prefs.getInt(KEY_AUTH_LOCK_HASH, 0),
        manualLogoutUntilMs = prefs.getLong(KEY_MANUAL_LOGOUT_UNTIL, 0L)
    )

    fun saveRetryState(state: RetryPolicy.PersistedState) {
        prefs.edit()
            .putLong(KEY_AUTH_LOCK_UNTIL, state.authLockedUntilMs)
            .putInt(KEY_AUTH_LOCK_HASH, state.lockedCredentialHash)
            .putLong(KEY_MANUAL_LOGOUT_UNTIL, state.manualLogoutUntilMs)
            .apply()
    }

    fun getHistory(): List<AuthEvent> {
        val raw = prefs.getString(KEY_HISTORY_JSON, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        AuthEvent(
                            timestampMs = obj.optLong("ts"),
                            status = LoginStatus.fromName(obj.optString("st")),
                            message = obj.optString("msg"),
                            accountSlot = obj.optInt("slot", 1),
                            maskedUser = obj.optString("user"),
                            source = obj.optString("src", "Manual")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun appendHistory(event: AuthEvent) {
        synchronized(HISTORY_LOCK) {
            val current = getHistory().toMutableList()
            current.add(0, event)
            val trimmed = current.take(MAX_HISTORY_ITEMS)
            val array = JSONArray()
            trimmed.forEach { item ->
                array.put(
                    JSONObject().apply {
                        put("ts", item.timestampMs)
                        put("st", item.status.name)
                        put("msg", item.message.take(160))
                        put("slot", item.accountSlot)
                        put("user", item.maskedUser)
                        put("src", item.source)
                    }
                )
            }
            prefs.edit().putString(KEY_HISTORY_JSON, array.toString()).apply()
        }
    }

    fun clearHistory() {
        synchronized(HISTORY_LOCK) {
            prefs.edit().remove(KEY_HISTORY_JSON).apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "mmmut_wifi_state"
        private const val MAX_HISTORY_ITEMS = 50

        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_FEATURE_TOUR_DONE = "feature_tour_done"
        private const val KEY_AUTO_LOGIN = "auto_login_enabled"
        private const val KEY_NOTIFICATIONS = "notifications_enabled"
        private const val KEY_AUTO_SWITCH_BACKUP = "auto_switch_backup"
        private const val KEY_ACTIVE_ACCOUNT_SLOT = "active_account_slot"
        private const val KEY_APPEARANCE_MODE = "appearance_mode"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color_enabled"
        private const val KEY_UPDATE_FEED_URL = "update_feed_url"
        private const val KEY_MASKED_USER = "masked_username"
        private const val KEY_LAST_STATUS = "last_status"
        private const val KEY_LAST_MESSAGE = "last_message"
        private const val KEY_LAST_UPDATED_MS = "last_updated_ms"
        private const val KEY_LOGIN_COUNT = "login_count"
        private const val KEY_AUTH_LOCK_UNTIL = "auth_lock_until_ms"
        private const val KEY_AUTH_LOCK_HASH = "auth_lock_hash"
        private const val KEY_MANUAL_LOGOUT_UNTIL = "manual_logout_until_ms"
        private const val KEY_HISTORY_JSON = "auth_history_json"

        private val COUNT_LOCK = Any()
        private val HISTORY_LOCK = Any()
    }
}
