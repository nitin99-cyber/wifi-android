package com.mmmut.wifiautologin.core

enum class LoginStatus(val label: String, val isConnected: Boolean) {
    READY("Ready", false),
    CONNECTED("Connected", true),
    DISCONNECTED("Signed Out", false),
    LOGGING_IN("Signing In…", false),
    LOGGING_OUT("Signing Out…", false),
    PORTAL_DETECTED("Portal Ready", false),
    AUTH_ERROR("Auth Failed", false),
    NO_WIFI("No Wi-Fi", false),
    ERROR("Unreachable", false);

    val isBusy: Boolean
        get() = this == LOGGING_IN || this == LOGGING_OUT

    companion object {
        fun fromName(name: String?): LoginStatus {
            return values().firstOrNull { it.name == name } ?: READY
        }
    }
}

data class PortalResponse(
    val rawStatus: String?,
    val message: String?,
    val loginStatus: LoginStatus,
    val rawXml: String = "",
    val alreadySignedIn: Boolean = false,
    val httpStatusCode: Int = 200
)

data class PortalResult(
    val status: LoginStatus,
    val message: String,
    val rawStatus: String? = null,
    val shouldLockoutAuth: Boolean = false
)
