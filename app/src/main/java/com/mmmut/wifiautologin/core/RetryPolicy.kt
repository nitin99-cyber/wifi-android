package com.mmmut.wifiautologin.core

import java.io.EOFException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.ProtocolException
import java.net.SocketTimeoutException

/**
 * Thread-safe, battery-conscious retry, debounce, manual-logout suppression,
 * and wrong-credential lockout policy.
 * Guards against backward NTP clock adjustments and supports persistence across process death.
 */
class RetryPolicy(
    private val duplicateCooldownMs: Long = PortalConfig.DUPLICATE_COOLDOWN_MS,
    private val successDebounceMs: Long = PortalConfig.SUCCESS_DEBOUNCE_MS,
    private val authLockoutMs: Long = PortalConfig.AUTH_ERROR_LOCKOUT_MS,
    private val manualLogoutSuppressMs: Long = PortalConfig.MANUAL_LOGOUT_SUPPRESS_MS,
    private val maxAutoRetries: Int = PortalConfig.MAX_AUTO_RETRIES,
    private val initialDelayMs: Long = PortalConfig.INITIAL_RETRY_DELAY_MS
) {
    data class PersistedState(
        val authLockedUntilMs: Long = 0L,
        val lockedCredentialHash: Int = 0,
        val manualLogoutUntilMs: Long = 0L
    )

    sealed class Decision {
        object Proceed : Decision()
        data class Skip(val reason: String) : Decision()
    }

    private var lastAttemptTimeMs: Long = 0L
    private var lastSuccessTimeMs: Long = 0L
    private var authLockedUntilMs: Long = 0L
    private var lockedCredentialHash: Int = 0
    private var manualLogoutUntilMs: Long = 0L

    @Synchronized
    fun restore(state: PersistedState) {
        authLockedUntilMs = state.authLockedUntilMs
        lockedCredentialHash = state.lockedCredentialHash
        manualLogoutUntilMs = state.manualLogoutUntilMs
    }

    @Synchronized
    fun snapshot(): PersistedState = PersistedState(
        authLockedUntilMs = authLockedUntilMs,
        lockedCredentialHash = lockedCredentialHash,
        manualLogoutUntilMs = manualLogoutUntilMs
    )

    @Synchronized
    fun isAuthLocked(nowMs: Long, credentialHash: Int): Boolean {
        if (credentialHash != lockedCredentialHash) return false
        // Guard against NTP clock skew moving time dramatically backward
        if (authLockedUntilMs - nowMs > authLockoutMs * 2) {
            authLockedUntilMs = 0L
            return false
        }
        return nowMs < authLockedUntilMs
    }

    @Synchronized
    fun evaluateAutoAttempt(nowMs: Long, credentialHash: Int): Decision {
        if (credentialHash != lockedCredentialHash) {
            authLockedUntilMs = 0L
            lockedCredentialHash = credentialHash
        }

        if (isAuthLocked(nowMs, credentialHash)) {
            return Decision.Skip("Paused after authentication error — update credentials or tap Sign In")
        }

        if (manualLogoutUntilMs > 0L) {
            if (manualLogoutUntilMs - nowMs > manualLogoutSuppressMs * 2) {
                manualLogoutUntilMs = 0L
            } else if (nowMs < manualLogoutUntilMs) {
                return Decision.Skip("Paused briefly after manual sign-out")
            }
        }

        // Handle backward NTP clock jump gracefully (nowMs < lastSuccessTimeMs -> treat expired)
        if (lastSuccessTimeMs > 0L && nowMs >= lastSuccessTimeMs && nowMs - lastSuccessTimeMs < successDebounceMs) {
            return Decision.Skip("Recently connected")
        }

        if (lastAttemptTimeMs > 0L && nowMs >= lastAttemptTimeMs && nowMs - lastAttemptTimeMs < duplicateCooldownMs) {
            return Decision.Skip("Cooling down between attempts")
        }

        lastAttemptTimeMs = nowMs
        return Decision.Proceed
    }

    @Synchronized
    fun onSuccess(nowMs: Long) {
        lastSuccessTimeMs = nowMs
        authLockedUntilMs = 0L
        manualLogoutUntilMs = 0L
    }

    @Synchronized
    fun onAuthFailure(nowMs: Long, credentialHash: Int) {
        lockedCredentialHash = credentialHash
        authLockedUntilMs = nowMs + authLockoutMs
    }

    @Synchronized
    fun onManualLogout(nowMs: Long) {
        manualLogoutUntilMs = nowMs + manualLogoutSuppressMs
        lastSuccessTimeMs = 0L
    }

    @Synchronized
    fun onManualAttempt() {
        manualLogoutUntilMs = 0L
    }

    @Synchronized
    fun reset() {
        lastAttemptTimeMs = 0L
        lastSuccessTimeMs = 0L
        authLockedUntilMs = 0L
        manualLogoutUntilMs = 0L
    }

    fun backoffDelayMs(attemptIndex: Int): Long {
        if (attemptIndex < 0) return initialDelayMs
        return initialDelayMs shl attemptIndex.coerceAtMost(3)
    }

    fun shouldRetryTransientError(attemptIndex: Int, error: Throwable?): Boolean {
        if (attemptIndex >= maxAutoRetries) return false
        return error is SocketTimeoutException ||
            error is ConnectException ||
            error is EOFException ||
            error is InterruptedIOException ||
            error is NoRouteToHostException ||
            error is ProtocolException
    }
}
