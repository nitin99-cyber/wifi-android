package com.mmmut.wifiautologin.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mmmut.wifiautologin.BuildConfig
import com.mmmut.wifiautologin.automation.AutoLoginCoordinator
import com.mmmut.wifiautologin.automation.CaptivePortalScheduler
import com.mmmut.wifiautologin.automation.NetworkHelper
import com.mmmut.wifiautologin.data.AppStateStore
import com.mmmut.wifiautologin.data.AppearanceMode
import com.mmmut.wifiautologin.data.CredentialStore
import com.mmmut.wifiautologin.update.AppUpdateManager
import com.mmmut.wifiautologin.update.UpdateManifest
import com.mmmut.wifiautologin.update.UpdateState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val stateStore = AppStateStore(appContext)

    private val _uiState = MutableStateFlow(
        MainUiState(
            onboardingDone = stateStore.isOnboardingDone(),
            featureTourDone = stateStore.isFeatureTourDone(),
            activeSlot = stateStore.getActiveAccountSlot(),
            loginCount = stateStore.getLoginCount(),
            autoLoginEnabled = stateStore.isAutoLoginEnabled(),
            notificationsEnabled = stateStore.isNotificationsEnabled(),
            autoSwitchBackup = stateStore.isAutoSwitchBackupEnabled(),
            appearanceMode = stateStore.getAppearanceMode(),
            dynamicColorEnabled = stateStore.isDynamicColorEnabled(),
            history = stateStore.getHistory(),
            updateFeedUrl = stateStore.getUpdateFeedUrl(),
            lastUpdatedMs = stateStore.getLastUpdatedMs()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        AutoLoginCoordinator.hydrateFromStore(appContext)
        loadAccountsAsync()

        viewModelScope.launch {
            AutoLoginCoordinator.state.collect { coord ->
                _uiState.update { current ->
                    current.copy(
                        authState = mapAuthState(coord.status, coord.message, coord.isRetryLocked),
                        activeSlot = coord.activeSlot,
                        loginCount = coord.loginCount,
                        lastUpdatedMs = coord.updatedAtMs,
                        history = stateStore.getHistory()
                    )
                }
            }
        }
    }

    fun refreshConnectivity() {
        viewModelScope.launch(Dispatchers.IO) {
            val mmmutSsid = NetworkHelper.getConnectedMmmutSsid(appContext)
            val hasLoc = NetworkHelper.hasLocationPermission(appContext)
            _uiState.update { it.copy(connectedMmmutSsid = mmmutSsid, hasLocationPermission = hasLoc) }
            AutoLoginCoordinator.refreshConnectivityState(appContext)
        }
    }

    fun refreshPermissions() {
        _uiState.update {
            it.copy(
                hasLocationPermission = NetworkHelper.hasLocationPermission(appContext),
                connectedMmmutSsid = NetworkHelper.getConnectedMmmutSsid(appContext)
            )
        }
    }

    fun loadAccountsAsync() {
        viewModelScope.launch(Dispatchers.IO) {
            val store = CredentialStore.getInstance(appContext)
            val accounts = store.getAllAccounts()
            val encOk = store.isEncryptionAvailable
            val active = store.getActiveSlot()
            _uiState.update {
                it.copy(
                    accounts = accounts,
                    activeSlot = active,
                    encryptionAvailable = encOk
                )
            }
        }
    }

    fun signIn(slotOverride: Int? = null) {
        AutoLoginCoordinator.launchLogin(
            context = appContext,
            isAutomatic = false,
            source = "Manual",
            slotOverride = slotOverride
        )
    }

    fun signOut() {
        AutoLoginCoordinator.launchLogout(
            context = appContext,
            isManual = true,
            source = "Manual"
        )
    }

    fun selectActiveSlot(slot: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val store = CredentialStore.getInstance(appContext)
            store.setActiveSlot(slot)
            AutoLoginCoordinator.hydrateFromStore(appContext)
            val label = store.getAccount(slot).label
            _messages.tryEmit("Active account: $label")
        }
    }

    fun saveAccount(slot: Int, label: String, username: String, password: String, setAsActive: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val store = CredentialStore.getInstance(appContext)
            val encryptedOk = store.saveAccount(slot, username, password, label)
            if (setAsActive) {
                store.setActiveSlot(slot)
            }
            AutoLoginCoordinator.onCredentialsUpdated(appContext)
            AutoLoginCoordinator.notifyCredentialsSaved(appContext)
            _uiState.update {
                it.copy(
                    accounts = store.getAllAccounts(),
                    activeSlot = store.getActiveSlot(),
                    encryptionAvailable = store.isEncryptionAvailable
                )
            }
            _messages.tryEmit(
                if (encryptedOk) "Credentials saved securely"
                else "Keystore unavailable — kept in memory only"
            )
        }
    }

    fun clearAccount(slot: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val store = CredentialStore.getInstance(appContext)
            store.clearAccount(slot)
            AutoLoginCoordinator.onCredentialsUpdated(appContext)
            AutoLoginCoordinator.notifyCredentialsSaved(appContext)
            _uiState.update {
                it.copy(
                    accounts = store.getAllAccounts(),
                    activeSlot = store.getActiveSlot()
                )
            }
            _messages.tryEmit("Account $slot cleared")
        }
    }

    fun clearAllAccounts() {
        viewModelScope.launch(Dispatchers.IO) {
            val store = CredentialStore.getInstance(appContext)
            store.clearAllAccounts()
            AutoLoginCoordinator.onCredentialsUpdated(appContext)
            AutoLoginCoordinator.notifyCredentialsSaved(appContext)
            _uiState.update {
                it.copy(
                    accounts = store.getAllAccounts(),
                    activeSlot = store.getActiveSlot()
                )
            }
            _messages.tryEmit("All saved credentials cleared")
        }
    }

    fun setAutoLoginEnabled(enabled: Boolean) {
        stateStore.setAutoLoginEnabled(enabled)
        _uiState.update { it.copy(autoLoginEnabled = enabled) }
        if (enabled) {
            val ok = CaptivePortalScheduler.register(appContext)
            _messages.tryEmit(
                if (ok) "Automatic sign-in enabled"
                else "Could not register system trigger. Try again."
            )
        } else {
            CaptivePortalScheduler.unregister(appContext)
            _messages.tryEmit("Automatic sign-in paused")
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        stateStore.setNotificationsEnabled(enabled)
        _uiState.update { it.copy(notificationsEnabled = enabled) }
        _messages.tryEmit(if (enabled) "Status notifications enabled" else "Status notifications off")
    }

    fun setAutoSwitchBackup(enabled: Boolean) {
        stateStore.setAutoSwitchBackupEnabled(enabled)
        _uiState.update { it.copy(autoSwitchBackup = enabled) }
    }

    fun setAppearanceMode(mode: AppearanceMode) {
        stateStore.setAppearanceMode(mode)
        _uiState.update { it.copy(appearanceMode = mode) }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        stateStore.setDynamicColorEnabled(enabled)
        _uiState.update { it.copy(dynamicColorEnabled = enabled) }
    }

    fun completeOnboarding() {
        stateStore.setOnboardingDone(true)
        _uiState.update { it.copy(onboardingDone = true) }
    }

    fun completeFeatureTour() {
        stateStore.setFeatureTourDone(true)
        _uiState.update { it.copy(featureTourDone = true) }
    }

    fun clearHistory() {
        stateStore.clearHistory()
        _uiState.update { it.copy(history = emptyList()) }
        _messages.tryEmit("Activity cleared")
    }

    fun setUpdateFeedUrl(url: String) {
        stateStore.setUpdateFeedUrl(url)
        _uiState.update { it.copy(updateFeedUrl = url.trim()) }
        _messages.tryEmit("Update source saved")
    }

    fun checkForUpdates() {
        val url = stateStore.getUpdateFeedUrl()
        if (url.isBlank()) {
            _uiState.update {
                it.copy(updateState = UpdateState.Error("Set an HTTPS update feed URL in Settings first."))
            }
            return
        }
        _uiState.update { it.copy(updateState = UpdateState.Checking) }
        viewModelScope.launch {
            val result = AppUpdateManager.checkForUpdate(url, BuildConfig.VERSION_CODE)
            result.onSuccess { manifest ->
                _uiState.update {
                    it.copy(
                        updateState = if (manifest != null) {
                            UpdateState.Available(manifest)
                        } else {
                            UpdateState.UpToDate
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(updateState = UpdateState.Error(err.message ?: "Unable to check for updates."))
                }
            }
        }
    }

    fun downloadUpdate(manifest: UpdateManifest) {
        _uiState.update { it.copy(updateState = UpdateState.Downloading(manifest, null)) }
        viewModelScope.launch {
            val result = AppUpdateManager.downloadApk(appContext, manifest) { progress ->
                _uiState.update { it.copy(updateState = UpdateState.Downloading(manifest, progress)) }
            }
            result.onSuccess { apkFile ->
                val canInstall = AppUpdateManager.canInstallPackages(appContext)
                _uiState.update {
                    it.copy(
                        updateState = if (canInstall) {
                            UpdateState.ReadyToInstall(manifest, apkFile)
                        } else {
                            UpdateState.PermissionRequired(manifest, apkFile)
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(updateState = UpdateState.Error(err.message ?: "Download failed."))
                }
            }
        }
    }

    fun recheckInstallPermission(manifest: UpdateManifest, apkFile: File) {
        if (AppUpdateManager.canInstallPackages(appContext)) {
            _uiState.update { it.copy(updateState = UpdateState.ReadyToInstall(manifest, apkFile)) }
        }
    }

    fun dismissUpdateState() {
        _uiState.update { it.copy(updateState = UpdateState.Idle) }
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    suspend fun getAccountSnapshot(slot: Int) = withContext(Dispatchers.IO) {
        CredentialStore.getInstance(appContext).getAccount(slot)
    }
}
