package com.mmmut.wifiautologin.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.MalformedURLException
import java.net.SocketTimeoutException

class RetryPolicyTest {

    @Test
    fun skipsDuplicateAttemptWithinCooldownAndRespectsSuccessDebounce() {
        val policy = RetryPolicy(duplicateCooldownMs = 5_000L, successDebounceMs = 12_000L)
        assertTrue(policy.evaluateAutoAttempt(nowMs = 10_000L, credentialHash = 42) is RetryPolicy.Decision.Proceed)
        assertTrue(policy.evaluateAutoAttempt(nowMs = 12_000L, credentialHash = 42) is RetryPolicy.Decision.Skip)

        policy.onSuccess(nowMs = 13_000L)
        assertTrue(policy.evaluateAutoAttempt(nowMs = 20_000L, credentialHash = 42) is RetryPolicy.Decision.Skip)
        assertTrue(policy.evaluateAutoAttempt(nowMs = 26_000L, credentialHash = 42) is RetryPolicy.Decision.Proceed)
    }

    @Test
    fun persistsAuthLockoutAcrossProcessRestartAndUnlocksOnCredentialChange() {
        val policy1 = RetryPolicy(duplicateCooldownMs = 1_000L, authLockoutMs = 60_000L)
        policy1.onAuthFailure(nowMs = 10_000L, credentialHash = 111)
        val saved = policy1.snapshot()

        // Simulate new process
        val policy2 = RetryPolicy(duplicateCooldownMs = 1_000L, authLockoutMs = 60_000L)
        policy2.restore(saved)
        assertTrue(policy2.evaluateAutoAttempt(nowMs = 20_000L, credentialHash = 111) is RetryPolicy.Decision.Skip)
        assertTrue(policy2.evaluateAutoAttempt(nowMs = 20_500L, credentialHash = 222) is RetryPolicy.Decision.Proceed)
    }

    @Test
    fun suppressesAutoReloginAfterManualLogoutUntilManualRetryOrExpiry() {
        val policy = RetryPolicy(duplicateCooldownMs = 1_000L, manualLogoutSuppressMs = 30_000L)
        policy.onManualLogout(nowMs = 10_000L)
        assertTrue(policy.evaluateAutoAttempt(nowMs = 15_000L, credentialHash = 42) is RetryPolicy.Decision.Skip)
        assertTrue(policy.evaluateAutoAttempt(nowMs = 45_000L, credentialHash = 42) is RetryPolicy.Decision.Proceed)

        policy.onManualLogout(nowMs = 50_000L)
        policy.onManualAttempt()
        assertTrue(policy.evaluateAutoAttempt(nowMs = 51_000L, credentialHash = 42) is RetryPolicy.Decision.Proceed)
    }

    @Test
    fun handlesBackwardNtpClockJumpGracefully() {
        val policy = RetryPolicy(duplicateCooldownMs = 5_000L, authLockoutMs = 60_000L)
        assertTrue(policy.evaluateAutoAttempt(nowMs = 1_000_000L, credentialHash = 42) is RetryPolicy.Decision.Proceed)
        // Clock jumps backward dramatically
        assertTrue(policy.evaluateAutoAttempt(nowMs = 500_000L, credentialHash = 42) is RetryPolicy.Decision.Proceed)

        policy.onAuthFailure(nowMs = 1_000_000L, credentialHash = 42)
        // Lockout far in future after huge backward clock skew clears cleanly
        assertFalse(policy.isAuthLocked(nowMs = 100_000L, credentialHash = 42))
    }

    @Test
    fun onlyRetriesAllowlistedTransientNetworkExceptions() {
        val policy = RetryPolicy(maxAutoRetries = 1, initialDelayMs = 600L)
        assertEquals(600L, policy.backoffDelayMs(0))
        assertEquals(1200L, policy.backoffDelayMs(1))

        assertTrue(policy.shouldRetryTransientError(0, SocketTimeoutException("timeout")))
        assertFalse(policy.shouldRetryTransientError(1, SocketTimeoutException("timeout")))
        assertFalse(policy.shouldRetryTransientError(0, SecurityException("denied")))
        assertFalse(policy.shouldRetryTransientError(0, MalformedURLException("bad url")))
        assertFalse(policy.shouldRetryTransientError(0, OutOfMemoryError("oom")))
    }
}
