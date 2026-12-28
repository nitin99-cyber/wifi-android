package com.mmmut.wifiautologin.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.File
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore

data class SavedAccount(
    val slot: Int,
    val label: String,
    val username: String,
    val password: String
) {
    val isConfigured: Boolean
        get() = username.isNotBlank() && password.isNotBlank()

    val maskedUsername: String
        get() = CredentialStore.mask(username)

    fun credentialHash(): Int = (username + "\u0000" + password).hashCode()
}

/**
 * Synchronized singleton storing up to 2 Wi-Fi portal accounts encrypted at rest
 * using Android Keystore (AES-256-GCM / AES-256-SIV).
 *
 * Security guarantees:
 * - Never silently falls back to plaintext SharedPreferences.
 * - Scrubs any legacy plaintext fallback file if present.
 * - Catches only specific Keystore/crypto exceptions during recovery.
 * - Transparently migrates legacy single-account credentials into slot 1.
 */
class CredentialStore private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences?

    private val memoryAccounts = mutableMapOf<Int, SavedAccount>()

    val isEncryptionAvailable: Boolean
        get() = prefs != null

    init {
        scrubLegacyFallback(appContext)
        prefs = createEncryptedPrefsWithRecovery(appContext)
        migrateLegacySingleAccountIfNeeded()
    }

    @Synchronized
    fun getAccount(slot: Int): SavedAccount {
        val safeSlot = slot.coerceIn(SLOT_PRIMARY, SLOT_BACKUP)
        val defaultLabel = defaultLabelFor(safeSlot)
        val store = prefs ?: return memoryAccounts[safeSlot]
            ?: SavedAccount(safeSlot, defaultLabel, "", "")
        val label = store.getString(keyLabel(safeSlot), defaultLabel)?.ifBlank { defaultLabel } ?: defaultLabel
        val user = store.getString(keyUser(safeSlot), "") ?: ""
        val pass = store.getString(keyPass(safeSlot), "") ?: ""
        return SavedAccount(safeSlot, label, user, pass)
    }

    @Synchronized
    fun getAllAccounts(): List<SavedAccount> = listOf(getAccount(SLOT_PRIMARY), getAccount(SLOT_BACKUP))

    @Synchronized
    fun getActiveSlot(): Int {
        val stateStore = AppStateStore(appContext)
        return stateStore.getActiveAccountSlot().coerceIn(SLOT_PRIMARY, SLOT_BACKUP)
    }

    @Synchronized
    fun setActiveSlot(slot: Int) {
        val safeSlot = slot.coerceIn(SLOT_PRIMARY, SLOT_BACKUP)
        val stateStore = AppStateStore(appContext)
        stateStore.setActiveAccountSlot(safeSlot)
        stateStore.setMaskedUsername(getAccount(safeSlot).maskedUsername)
    }

    @Synchronized
    fun getActiveAccount(): SavedAccount = getAccount(getActiveSlot())

    @Synchronized
    fun saveAccount(slot: Int, username: String, password: String, label: String? = null): Boolean {
        val safeSlot = slot.coerceIn(SLOT_PRIMARY, SLOT_BACKUP)
        val cleanUser = username.trim()
        val cleanLabel = label?.trim()?.ifBlank { defaultLabelFor(safeSlot) } ?: defaultLabelFor(safeSlot)
        memoryAccounts[safeSlot] = SavedAccount(safeSlot, cleanLabel, cleanUser, password)

        val store = prefs ?: return false
        store.edit()
            .putString(keyLabel(safeSlot), cleanLabel)
            .putString(keyUser(safeSlot), cleanUser)
            .putString(keyPass(safeSlot), password)
            .apply()

        if (getActiveSlot() == safeSlot) {
            AppStateStore(appContext).setMaskedUsername(mask(cleanUser))
        }
        return true
    }

    @Synchronized
    fun clearAccount(slot: Int) {
        val safeSlot = slot.coerceIn(SLOT_PRIMARY, SLOT_BACKUP)
        memoryAccounts.remove(safeSlot)
        prefs?.edit()
            ?.remove(keyLabel(safeSlot))
            ?.remove(keyUser(safeSlot))
            ?.remove(keyPass(safeSlot))
            ?.apply()
        if (getActiveSlot() == safeSlot) {
            // If the cleared slot was active and the other slot has credentials, switch cleanly
            val other = if (safeSlot == SLOT_PRIMARY) SLOT_BACKUP else SLOT_PRIMARY
            if (getAccount(other).isConfigured) {
                setActiveSlot(other)
            } else {
                AppStateStore(appContext).setMaskedUsername("Not saved")
            }
        }
    }

    @Synchronized
    fun clearAllAccounts() {
        memoryAccounts.clear()
        prefs?.edit()?.clear()?.apply()
        scrubLegacyFallback(appContext)
        val stateStore = AppStateStore(appContext)
        stateStore.setActiveAccountSlot(SLOT_PRIMARY)
        stateStore.setMaskedUsername("Not saved")
    }

    // Legacy convenience wrappers pointing at active account slot
    fun getUsername(): String = getActiveAccount().username
    fun getPassword(): String = getActiveAccount().password
    fun hasCredentials(): Boolean = getAllAccounts().any { it.isConfigured }
    fun maskedUsername(): String = getActiveAccount().maskedUsername

    private fun migrateLegacySingleAccountIfNeeded() {
        val store = prefs ?: return
        val legacyUser = store.getString(LEGACY_KEY_USERNAME, null)
        val legacyPass = store.getString(LEGACY_KEY_PASSWORD, null)
        if (!legacyUser.isNullOrBlank() && !legacyPass.isNullOrBlank()) {
            val slot1Empty = store.getString(keyUser(SLOT_PRIMARY), "").isNullOrBlank()
            val editor = store.edit()
            if (slot1Empty) {
                editor.putString(keyLabel(SLOT_PRIMARY), defaultLabelFor(SLOT_PRIMARY))
                    .putString(keyUser(SLOT_PRIMARY), legacyUser.trim())
                    .putString(keyPass(SLOT_PRIMARY), legacyPass)
                AppStateStore(appContext).setMaskedUsername(mask(legacyUser))
            }
            editor.remove(LEGACY_KEY_USERNAME).remove(LEGACY_KEY_PASSWORD).apply()
        }
    }

    private fun createEncryptedPrefsWithRecovery(context: Context): SharedPreferences? {
        return try {
            buildEncryptedPrefs(context)
        } catch (e: Exception) {
            if (e !is GeneralSecurityException && e !is IOException && e !is IllegalStateException) {
                throw e
            }
            deleteCorruptedKeyAndPrefs(context)
            try {
                buildEncryptedPrefs(context)
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun deleteCorruptedKeyAndPrefs(context: Context) {
        runCatching {
            val prefsFile = File(context.applicationInfo.dataDir, "shared_prefs/$PREFS_NAME.xml")
            if (prefsFile.exists()) prefsFile.delete()
            context.deleteSharedPreferences(PREFS_NAME)
        }
        runCatching {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (ks.containsAlias(MasterKey.DEFAULT_MASTER_KEY_ALIAS)) {
                ks.deleteEntry(MasterKey.DEFAULT_MASTER_KEY_ALIAS)
            }
        }
    }

    private fun buildEncryptedPrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private fun scrubLegacyFallback(context: Context) {
        runCatching {
            val fallbackName = "${PREFS_NAME}_fallback"
            val fallbackFile = File(context.applicationInfo.dataDir, "shared_prefs/$fallbackName.xml")
            if (fallbackFile.exists()) fallbackFile.delete()
            context.deleteSharedPreferences(fallbackName)
        }
    }

    companion object {
        const val SLOT_PRIMARY = 1
        const val SLOT_BACKUP = 2

        private const val PREFS_NAME = "wifi_credentials_enc"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val LEGACY_KEY_USERNAME = "username"
        private const val LEGACY_KEY_PASSWORD = "password"

        private fun keyLabel(slot: Int) = "account_${slot}_label"
        private fun keyUser(slot: Int) = "account_${slot}_username"
        private fun keyPass(slot: Int) = "account_${slot}_password"

        fun defaultLabelFor(slot: Int): String =
            if (slot == SLOT_BACKUP) "Backup account" else "Primary account"

        @Volatile
        private var instance: CredentialStore? = null

        fun getInstance(context: Context): CredentialStore {
            return instance ?: synchronized(this) {
                instance ?: CredentialStore(context.applicationContext).also { instance = it }
            }
        }

        internal fun mask(username: String): String {
            val clean = username.trim()
            if (clean.isBlank()) return "Not saved"
            return when {
                clean.length <= 2 -> "••"
                clean.length <= 5 -> "${clean.take(1)}•••${clean.takeLast(1)}"
                else -> "${clean.take(2)}•••${clean.takeLast(2)}"
            }
        }
    }
}
