package com.mmmut.wifiautologin.ui.state

import com.mmmut.wifiautologin.core.LoginStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WifiUiStateTest {

    @Test
    fun mapsAllCoreStatusesToTypedUiStates() {
        assertEquals(AuthenticationUiState.Idle, mapAuthState(LoginStatus.READY, "", false))
        assertEquals(AuthenticationUiState.Idle, mapAuthState(LoginStatus.DISCONNECTED, "", false))
        assertEquals(AuthenticationUiState.Connecting, mapAuthState(LoginStatus.LOGGING_IN, "", false))
        assertEquals(AuthenticationUiState.SigningOut, mapAuthState(LoginStatus.LOGGING_OUT, "", false))
        assertEquals(AuthenticationUiState.NoWifi, mapAuthState(LoginStatus.NO_WIFI, "", false))
        assertTrue(mapAuthState(LoginStatus.CONNECTED, "OK", false) is AuthenticationUiState.Authenticated)
        assertTrue(mapAuthState(LoginStatus.PORTAL_DETECTED, "Portal", false) is AuthenticationUiState.PortalUnavailable)
        assertTrue(mapAuthState(LoginStatus.AUTH_ERROR, "Bad", false) is AuthenticationUiState.InvalidCredentials)
        assertEquals(AuthenticationUiState.RetryLocked, mapAuthState(LoginStatus.AUTH_ERROR, "Bad", true))
        assertTrue(mapAuthState(LoginStatus.ERROR, "Err", false) is AuthenticationUiState.Error)
    }
}
