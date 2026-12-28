package com.mmmut.wifiautologin.ui.state

import com.mmmut.wifiautologin.core.LoginStatus
import com.mmmut.wifiautologin.data.AppearanceMode
import com.mmmut.wifiautologin.data.AuthEvent
import com.mmmut.wifiautologin.data.SavedAccount
import com.mmmut.wifiautologin.update.UpdateState

sealed interface AuthenticationUiState {
    data object Idle : AuthenticationUiState
    data object Connecting : AuthenticationUiState
    data class Authenticated(val message: String) : AuthenticationUiState
    data object SigningOut : AuthenticationUiState
    data object NoWifi : AuthenticationUiState
    data class PortalUnavailable(val message: String) : AuthenticationUiState
    data class InvalidCredentials(val message: String) : AuthenticationUiState
    data object RetryLocked : AuthenticationUiState
    data class Error(val message: String) : AuthenticationUiState

    val isBusy: Boolean
        get() = this is Connecting || this is SigningOut
}

data class MainUiState(
    val onboardingDone: Boolean = true,
    val featureTourDone: Boolean = false,
    val authState: AuthenticationUiState = AuthenticationUiState.Idle,
    val activeSlot: Int = 1,
    val accounts: List<SavedAccount> = emptyList(),
    val loginCount: Int = 0,
    val autoLoginEnabled: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val autoSwitchBackup: Boolean = true,
    val appearanceMode: AppearanceMode = AppearanceMode.LIGHT,
    val dynamicColorEnabled: Boolean = false,
    val history: List<AuthEvent> = emptyList(),
    val updateFeedUrl: String = "",
    val updateState: UpdateState = UpdateState.Idle,
    val encryptionAvailable: Boolean = true,
    val lastUpdatedMs: Long = 0L,
    val connectedMmmutSsid: String? = null,
    val hasLocationPermission: Boolean = false,
    // Skeleton slots ready for manual live measurement logic
    val pingMs: Int? = null,
    val latencyMs: Int? = null,
    val connectedDurationLabel: String? = null
) {
    val activeAccount: SavedAccount?
        get() = accounts.firstOrNull { it.slot == activeSlot }

    val configuredAccounts: List<SavedAccount>
        get() = accounts.filter { it.isConfigured }
}

fun mapAuthState(
    status: LoginStatus,
    message: String,
    isRetryLocked: Boolean
): AuthenticationUiState {
    if (isRetryLocked && status == LoginStatus.AUTH_ERROR) {
        return AuthenticationUiState.RetryLocked
    }
    return when (status) {
        LoginStatus.READY, LoginStatus.DISCONNECTED -> AuthenticationUiState.Idle
        LoginStatus.LOGGING_IN -> AuthenticationUiState.Connecting
        LoginStatus.LOGGING_OUT -> AuthenticationUiState.SigningOut
        LoginStatus.CONNECTED -> AuthenticationUiState.Authenticated(message)
        LoginStatus.NO_WIFI -> AuthenticationUiState.NoWifi
        LoginStatus.PORTAL_DETECTED -> AuthenticationUiState.PortalUnavailable(message)
        LoginStatus.AUTH_ERROR -> AuthenticationUiState.InvalidCredentials(message)
        LoginStatus.ERROR -> AuthenticationUiState.Error(message)
    }
}
