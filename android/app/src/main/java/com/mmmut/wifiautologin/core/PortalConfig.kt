package com.mmmut.wifiautologin.core

object PortalConfig {
    const val DEFAULT_LOGIN_URL = "http://172.16.1.3:8090/login.xml"
    const val PRODUCT_TYPE = "0"
    const val MODE_LOGIN = "191"
    const val MODE_LOGOUT = "193"

    // Timeouts kept tight so receiver/background runs stay safely under Android's 10s ANR limit
    const val CONNECT_TIMEOUT_MS = 2500
    const val READ_TIMEOUT_MS = 2500
    const val PROBE_TIMEOUT_MS = 2200
    const val MAX_RESPONSE_BYTES = 65_536

    // Battery-friendly retry & cooldown policy
    const val MAX_AUTO_RETRIES = 1
    const val INITIAL_RETRY_DELAY_MS = 600L
    const val DUPLICATE_COOLDOWN_MS = 5_000L
    const val SUCCESS_DEBOUNCE_MS = 12_000L
    const val AUTH_ERROR_LOCKOUT_MS = 5 * 60_000L // 5 min pause on wrong credentials
    const val MANUAL_LOGOUT_SUPPRESS_MS = 60_000L // 1 min quiet window after manual sign-out
    const val RECEIVER_TIMEOUT_MS = 7_000L
}
