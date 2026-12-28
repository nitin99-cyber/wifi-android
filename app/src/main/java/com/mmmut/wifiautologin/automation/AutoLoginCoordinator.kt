package com.mmmut.wifiautologin.automation

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import com.mmmut.wifiautologin.core.LoginStatus
import com.mmmut.wifiautologin.core.PortalClient
import com.mmmut.wifiautologin.core.PortalConfig
import com.mmmut.wifiautologin.core.PortalResult
import com.mmmut.wifiautologin.core.RetryPolicy
import com.mmmut.wifiautologin.data.AppStateStore
import com.mmmut.wifiautologin.data.AuthEvent
import com.mmmut.wifiautologin.data.CredentialStore
import com.mmmut.wifiautologin.tile.WifiLoginTileService
import com.mmmut.wifiautologin.widget.WifiLoginWidgetProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

/**
 * Single-flight, app-scoped orchestrator supporting:
 * - 2 encrypted Wi-Fi accounts with active selection & optional backup fallback
 * - Real local event history persisted in [AppStateStore]
 * - Zero-polling OS captive portal trigger, Manual, Widget, and Quick Settings Tile
 */
object AutoLoginCoordinator {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val mutex = Mutex()
    private val portalClient = PortalClient()
    private val retryPolicy = RetryPolicy()

    @Volatile private var hydrated = false
    @Volatile private var activeOperation: LoginStatus? = null

    data class UiState(
        val status: LoginStatus = LoginStatus.READY,
        val message: String = "Sign in to access campus internet.",
        val updatedAtMs: Long = 0L,
        val loginCount: Int = 0,
        val activeSlot: Int = CredentialStore.SLOT_PRIMARY,
        val isRetryLocked: Boolean = false
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val portalHostLabel: String by lazy {
        runCatching {
            val u = URL(PortalConfig.DEFAULT_LOGIN_URL)
            "${u.host}:${if (u.port > 0) u.port else u.defaultPort}"
        }.getOrDefault("172.16.1.3:8090")
    }

    fun hydrateFromStore(context: Context) {
        val appContext = context.applicationContext
        val store = AppStateStore(appContext)
        if (!hydrated) {
            retryPolicy.restore(store.getRetryState())
            hydrated = true
        }

        var status = store.getLastStatus()
        var message = store.getLastMessage()
        if (!mutex.isLocked && status.isBusy) {
            status = LoginStatus.READY
            message = "Sign in to access campus internet."
            store.saveStatus(status, message)
        }

        val activeSlot = store.getActiveAccountSlot()
        val credHash = CredentialStore.getInstance(appContext).getAccount(activeSlot).credentialHash()
        _state.value = UiState(
            status = status,
            message = message,
            updatedAtMs = store.getLastUpdatedMs(),
            loginCount = store.getLoginCount(),
            activeSlot = activeSlot,
            isRetryLocked = retryPolicy.isAuthLocked(System.currentTimeMillis(), credHash)
        )
    }

    fun onCredentialsUpdated(context: Context) {
        val appContext = context.applicationContext
        retryPolicy.reset()
        AppStateStore(appContext).saveRetryState(retryPolicy.snapshot())
        hydrateFromStore(appContext)
    }

    fun launchLogin(
        context: Context,
        wifiNetwork: Network? = null,
        isAutomatic: Boolean = false,
        source: String = if (isAutomatic) "Auto" else "Manual",
        slotOverride: Int? = null,
        onComplete: ((PortalResult) -> Unit)? = null
    ) {
        val appContext = context.applicationContext
        appScope.launch {
            val result = login(
                context = appContext,
                wifiNetwork = wifiNetwork,
                isAutomatic = isAutomatic,
                source = source,
                slotOverride = slotOverride
            )
            onComplete?.invoke(result)
        }
    }

    fun launchLogout(
        context: Context,
        wifiNetwork: Network? = null,
        isManual: Boolean = true,
        source: String = if (isManual) "Manual" else "Auto",
        onComplete: ((PortalResult) -> Unit)? = null
    ) {
        val appContext = context.applicationContext
        appScope.launch {
            val result = logout(appContext, wifiNetwork, isManual, source)
            onComplete?.invoke(result)
        }
    }

    suspend fun login(
        context: Context,
        wifiNetwork: Network? = null,
        isAutomatic: Boolean = false,
        source: String = if (isAutomatic) "Auto" else "Manual",
        slotOverride: Int? = null
    ): PortalResult = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        if (!mutex.tryLock()) {
            val op = activeOperation ?: LoginStatus.LOGGING_IN
            val msg = if (op == LoginStatus.LOGGING_OUT) "Sign out already in progress" else "Sign in already in progress"
            return@withContext PortalResult(op, msg)
        }

        val stateStore = AppStateStore(appContext)
        if (!hydrated) {
            retryPolicy.restore(stateStore.getRetryState())
            hydrated = true
        }
        val previousStatus = stateStore.getLastStatus()
        activeOperation = LoginStatus.LOGGING_IN
        var publishedTerminal = false

        try {
            val credStore = CredentialStore.getInstance(appContext)
            val requestedSlot = (slotOverride ?: credStore.getActiveSlot()).coerceIn(1, 2)
            val primaryAccount = credStore.getAccount(requestedSlot)

            if (!primaryAccount.isConfigured) {
                val msg = "Add your campus username and password in Settings."
                publish(appContext, stateStore, LoginStatus.AUTH_ERROR, msg, recordEvent = true, slot = requestedSlot, maskedUser = "Not saved", source = source)
                publishedTerminal = true
                return@withContext PortalResult(LoginStatus.AUTH_ERROR, msg)
            }

            val network = when {
                wifiNetwork != null && NetworkHelper.isUsableWifiNetwork(appContext, wifiNetwork) -> wifiNetwork
                else -> NetworkHelper.getActiveWifiNetwork(appContext)
            }
            if (network == null) {
                val msg = "Connect to campus Wi-Fi first."
                publish(appContext, stateStore, LoginStatus.NO_WIFI, msg, recordEvent = false, slot = requestedSlot, maskedUser = primaryAccount.maskedUsername, source = source)
                publishedTerminal = true
                return@withContext PortalResult(LoginStatus.NO_WIFI, msg)
            }

            if (isAutomatic) {
                when (val decision = retryPolicy.evaluateAutoAttempt(System.currentTimeMillis(), primaryAccount.credentialHash())) {
                    is RetryPolicy.Decision.Skip -> {
                        publishedTerminal = true
                        return@withContext PortalResult(stateStore.getLastStatus(), decision.reason)
                    }
                    RetryPolicy.Decision.Proceed -> Unit
                }

                // Fast-path when Android confirms an MMMUT* SSID (e.g., MMMUT_Raman, MMMUT_ITRC):
                // skip redundant GET probe so auto-login is instant right after DHCP completes.
                val rawSsid = NetworkHelper.getConnectedWifiSsid(appContext, network)
                if (rawSsid != null && !NetworkHelper.isMmmutSsid(rawSsid)) {
                    publishedTerminal = true
                    return@withContext PortalResult(LoginStatus.NO_WIFI, "Not connected to an MMMUT Wi-Fi network.")
                }
                if (rawSsid == null) {
                    var isCampusPortal = portalClient.verifyPortalSignature(network)
                    if (!isCampusPortal) {
                        delay(600L)
                        isCampusPortal = portalClient.verifyPortalSignature(network)
                    }
                    if (!isCampusPortal) {
                        val msg = "Not MMMUT campus portal — skipped auto sign-in."
                        publish(appContext, stateStore, LoginStatus.PORTAL_DETECTED, msg, recordEvent = false, slot = requestedSlot, maskedUser = primaryAccount.maskedUsername, source = source)
                        publishedTerminal = true
                        return@withContext PortalResult(LoginStatus.PORTAL_DETECTED, msg)
                    }
                }
            } else {
                retryPolicy.onManualAttempt()
                stateStore.saveRetryState(retryPolicy.snapshot())
            }

            val otherSlot = if (requestedSlot == CredentialStore.SLOT_PRIMARY) {
                CredentialStore.SLOT_BACKUP
            } else {
                CredentialStore.SLOT_PRIMARY
            }
            val backupAccount = credStore.getAccount(otherSlot)
            val accountsToTry = buildList {
                add(primaryAccount)
                if (stateStore.isAutoSwitchBackupEnabled() && backupAccount.isConfigured) {
                    add(backupAccount)
                }
            }

            var finalResult = PortalResult(LoginStatus.ERROR, "Unable to reach portal.")

            for ((idx, account) in accountsToTry.withIndex()) {
                val statusMsg = if (idx == 0) {
                    if (isAutomatic) "Campus portal verified — signing in…" else "Authenticating with the campus network…"
                } else {
                    "Trying ${account.label}…"
                }
                publish(appContext, stateStore, LoginStatus.LOGGING_IN, statusMsg, recordEvent = false, slot = account.slot, maskedUser = account.maskedUsername, source = source)

                val maxAttempts = if (isAutomatic) PortalConfig.MAX_AUTO_RETRIES + 1 else 1
                var lastError: Throwable? = null
                var shouldTryNextAccount = false

                for (attempt in 0 until maxAttempts) {
                    val responseResult = portalClient.login(account.username, account.password, network)
                    if (responseResult.isSuccess) {
                        val res = responseResult.getOrThrow()
                        val msg = res.message ?: res.loginStatus.label
                        when (res.loginStatus) {
                            LoginStatus.CONNECTED -> {
                                retryPolicy.onSuccess(System.currentTimeMillis())
                                stateStore.saveRetryState(retryPolicy.snapshot())
                                credStore.setActiveSlot(account.slot)
                                // Tell Android immediately to re-probe connectivity so "Sign in to network" clears!
                                reportConnectivityChanged(appContext, network, hasConnectivity = true)
                                val mmmutName = NetworkHelper.getConnectedMmmutSsid(appContext, network) ?: "MMMUT Wi-Fi"
                                if (!res.alreadySignedIn && previousStatus != LoginStatus.CONNECTED) {
                                    stateStore.incrementLoginCount()
                                }
                                if (stateStore.isNotificationsEnabled() && (!res.alreadySignedIn || isAutomatic)) {
                                    StatusNotifier.notify(
                                        appContext,
                                        "Signed in to $mmmutName",
                                        "${account.label} (${account.maskedUsername})"
                                    )
                                }
                                publish(
                                    appContext, stateStore, LoginStatus.CONNECTED, msg,
                                    recordEvent = true, slot = account.slot, maskedUser = account.maskedUsername, source = source
                                )
                                publishedTerminal = true
                                return@withContext PortalResult(LoginStatus.CONNECTED, msg, res.rawStatus)
                            }
                            LoginStatus.AUTH_ERROR -> {
                                finalResult = PortalResult(LoginStatus.AUTH_ERROR, msg, res.rawStatus, shouldLockoutAuth = true)
                                if (idx < accountsToTry.lastIndex) {
                                    shouldTryNextAccount = true
                                    break
                                } else {
                                    retryPolicy.onAuthFailure(System.currentTimeMillis(), account.credentialHash())
                                    stateStore.saveRetryState(retryPolicy.snapshot())
                                    publish(
                                        appContext, stateStore, LoginStatus.AUTH_ERROR, msg,
                                        recordEvent = true, slot = account.slot, maskedUser = account.maskedUsername, source = source
                                    )
                                    if (isAutomatic && stateStore.isNotificationsEnabled()) {
                                        StatusNotifier.notify(appContext, "Wi-Fi sign-in failed", msg)
                                    }
                                    publishedTerminal = true
                                    return@withContext finalResult
                                }
                            }
                            else -> {
                                finalResult = PortalResult(res.loginStatus, msg, res.rawStatus)
                                publish(
                                    appContext, stateStore, res.loginStatus, msg,
                                    recordEvent = true, slot = account.slot, maskedUser = account.maskedUsername, source = source
                                )
                                publishedTerminal = true
                                return@withContext finalResult
                            }
                        }
                    } else {
                        lastError = responseResult.exceptionOrNull()
                        if (isAutomatic && retryPolicy.shouldRetryTransientError(attempt, lastError)) {
                            delay(retryPolicy.backoffDelayMs(attempt))
                            continue
                        }
                        break
                    }
                }

                if (shouldTryNextAccount) continue

                val errMsg = friendlyNetworkError(lastError)
                finalResult = PortalResult(LoginStatus.ERROR, errMsg)
                publish(
                    appContext, stateStore, LoginStatus.ERROR, errMsg,
                    recordEvent = true, slot = account.slot, maskedUser = account.maskedUsername, source = source
                )
                break
            }

            finalResult
        } catch (e: CancellationException) {
            if (!publishedTerminal) {
                withContext(NonCancellable) {
                    publish(appContext, stateStore, LoginStatus.ERROR, "Sign-in timed out. Try again.", recordEvent = false, slot = stateStore.getActiveAccountSlot(), maskedUser = stateStore.getMaskedUsername(), source = source)
                }
            }
            throw e
        } finally {
            activeOperation = null
            mutex.unlock()
        }
    }

    suspend fun logout(
        context: Context,
        wifiNetwork: Network? = null,
        isManual: Boolean = true,
        source: String = if (isManual) "Manual" else "Auto"
    ): PortalResult = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        if (!mutex.tryLock()) {
            val op = activeOperation ?: LoginStatus.LOGGING_OUT
            val msg = if (op == LoginStatus.LOGGING_IN) "Sign in already in progress" else "Sign out already in progress"
            return@withContext PortalResult(op, msg)
        }

        val stateStore = AppStateStore(appContext)
        if (!hydrated) {
            retryPolicy.restore(stateStore.getRetryState())
            hydrated = true
        }
        activeOperation = LoginStatus.LOGGING_OUT
        var publishedTerminal = false

        try {
            val credStore = CredentialStore.getInstance(appContext)
            val account = credStore.getActiveAccount()

            if (!account.isConfigured) {
                val msg = "No saved username to sign out."
                publish(appContext, stateStore, LoginStatus.DISCONNECTED, msg, recordEvent = false, slot = account.slot, maskedUser = "Not saved", source = source)
                publishedTerminal = true
                return@withContext PortalResult(LoginStatus.DISCONNECTED, msg)
            }

            val network = when {
                wifiNetwork != null && NetworkHelper.isUsableWifiNetwork(appContext, wifiNetwork) -> wifiNetwork
                else -> NetworkHelper.getActiveWifiNetwork(appContext)
            }
            if (network == null) {
                val msg = "No active Wi-Fi connection."
                publish(appContext, stateStore, LoginStatus.NO_WIFI, msg, recordEvent = false, slot = account.slot, maskedUser = account.maskedUsername, source = source)
                publishedTerminal = true
                return@withContext PortalResult(LoginStatus.NO_WIFI, msg)
            }

            publish(appContext, stateStore, LoginStatus.LOGGING_OUT, "Ending your current session…", recordEvent = false, slot = account.slot, maskedUser = account.maskedUsername, source = source)
            val result = portalClient.logout(account.username, network)
            result.fold(
                onSuccess = { res ->
                    if (res.loginStatus == LoginStatus.DISCONNECTED && isManual) {
                        retryPolicy.onManualLogout(System.currentTimeMillis())
                        stateStore.saveRetryState(retryPolicy.snapshot())
                    }
                    if (res.loginStatus == LoginStatus.DISCONNECTED) {
                        // Tell Android immediately that this network no longer has internet
                        reportConnectivityChanged(appContext, network, hasConnectivity = false)
                    }
                    val msg = res.message ?: res.loginStatus.label
                    if (res.loginStatus == LoginStatus.DISCONNECTED && stateStore.isNotificationsEnabled()) {
                        StatusNotifier.notify(appContext, "Signed out from MMMUT Wi-Fi", msg)
                    }
                    publish(
                        appContext, stateStore, res.loginStatus, msg,
                        recordEvent = true, slot = account.slot, maskedUser = account.maskedUsername, source = source
                    )
                    publishedTerminal = true
                    PortalResult(res.loginStatus, msg, res.rawStatus)
                },
                onFailure = { err ->
                    val errMsg = friendlyNetworkError(err)
                    publish(
                        appContext, stateStore, LoginStatus.ERROR, errMsg,
                        recordEvent = true, slot = account.slot, maskedUser = account.maskedUsername, source = source
                    )
                    publishedTerminal = true
                    PortalResult(LoginStatus.ERROR, errMsg)
                }
            )
        } catch (e: CancellationException) {
            if (!publishedTerminal) {
                withContext(NonCancellable) {
                    publish(appContext, stateStore, LoginStatus.ERROR, "Sign-out timed out. Try again.", recordEvent = false, slot = stateStore.getActiveAccountSlot(), maskedUser = stateStore.getMaskedUsername(), source = source)
                }
            }
            throw e
        } finally {
            activeOperation = null
            mutex.unlock()
        }
    }

    fun refreshConnectivityState(context: Context) {
        val appContext = context.applicationContext
        if (mutex.isLocked) return

        val stateStore = AppStateStore(appContext)
        val current = stateStore.getLastStatus()
        if (current.isBusy) return

        val wifi = NetworkHelper.getActiveWifiNetwork(appContext)
        when {
            wifi == null -> publishIfChanged(appContext, stateStore, LoginStatus.NO_WIFI, "Connect to campus Wi-Fi first.")
            else -> {
                val rawSsid = NetworkHelper.getConnectedWifiSsid(appContext, wifi)
                if (rawSsid != null && !NetworkHelper.isMmmutSsid(rawSsid)) {
                    publishIfChanged(appContext, stateStore, LoginStatus.NO_WIFI, "Not connected to an MMMUT Wi-Fi network.")
                    return
                }
                if (NetworkHelper.isCaptivePortal(appContext, wifi)) {
                    if (stateStore.isAutoLoginEnabled()) {
                        launchLogin(appContext, wifiNetwork = wifi, isAutomatic = true, source = "Auto")
                    } else if (current != LoginStatus.AUTH_ERROR) {
                        publishIfChanged(appContext, stateStore, LoginStatus.PORTAL_DETECTED, "Campus portal detected. Tap Sign in.")
                    }
                } else if (NetworkHelper.isValidated(appContext, wifi)) {
                    if (current == LoginStatus.NO_WIFI || current == LoginStatus.READY || current == LoginStatus.PORTAL_DETECTED) {
                        publishIfChanged(appContext, stateStore, LoginStatus.CONNECTED, "Internet access is available.")
                    }
                } else if (stateStore.isAutoLoginEnabled() && current != LoginStatus.AUTH_ERROR) {
                    launchLogin(appContext, wifiNetwork = wifi, isAutomatic = true, source = "Auto")
                }
            }
        }
    }

    fun notifyCredentialsSaved(context: Context) {
        val appContext = context.applicationContext
        val stateStore = AppStateStore(appContext)
        if (!mutex.isLocked && stateStore.getLastStatus() == LoginStatus.AUTH_ERROR) {
            publish(
                appContext, stateStore, LoginStatus.READY, "Credentials updated. Ready to sign in.",
                recordEvent = false, slot = stateStore.getActiveAccountSlot(),
                maskedUser = stateStore.getMaskedUsername(), source = "Manual"
            )
        } else {
            hydrateFromStore(appContext)
            runCatching { WifiLoginWidgetProvider.updateAllWidgets(appContext) }
        }
    }

    private fun publishIfChanged(
        context: Context,
        stateStore: AppStateStore,
        status: LoginStatus,
        message: String
    ) {
        if (stateStore.getLastStatus() == status && stateStore.getLastMessage() == message) return
        publish(
            context, stateStore, status, message,
            recordEvent = false,
            slot = stateStore.getActiveAccountSlot(),
            maskedUser = stateStore.getMaskedUsername(),
            source = "System"
        )
    }

    private fun publish(
        context: Context,
        stateStore: AppStateStore,
        status: LoginStatus,
        message: String,
        recordEvent: Boolean,
        slot: Int,
        maskedUser: String,
        source: String
    ) {
        val now = System.currentTimeMillis()
        stateStore.saveStatus(status, message, now)
        if (recordEvent) {
            stateStore.appendHistory(
                AuthEvent(
                    timestampMs = now,
                    status = status,
                    message = message,
                    accountSlot = slot,
                    maskedUser = maskedUser,
                    source = source
                )
            )
        }
        val activeSlot = stateStore.getActiveAccountSlot()
        val activeHash = CredentialStore.getInstance(context).getAccount(activeSlot).credentialHash()
        _state.value = UiState(
            status = status,
            message = message,
            updatedAtMs = now,
            loginCount = stateStore.getLoginCount(),
            activeSlot = activeSlot,
            isRetryLocked = retryPolicy.isAuthLocked(now, activeHash)
        )
        runCatching { WifiLoginWidgetProvider.updateAllWidgets(context) }
        runCatching { WifiLoginTileService.requestRefresh(context) }
    }

    private fun reportConnectivityChanged(context: Context, network: Network, hasConnectivity: Boolean) {
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            cm.reportNetworkConnectivity(network, hasConnectivity)
        }
    }

    private fun friendlyNetworkError(error: Throwable?): String {
        return when (error) {
            is SocketTimeoutException -> "Portal timed out. Check campus Wi-Fi."
            is ConnectException, is NoRouteToHostException -> "Cannot reach $portalHostLabel."
            is UnknownHostException -> "Campus portal is unavailable."
            else -> {
                val msg = error?.message
                if (msg.isNullOrBlank()) "Try again when the campus network is available." else msg.take(80)
            }
        }
    }
}
