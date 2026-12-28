package com.mmmut.wifiautologin.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Self-hosted in-app APK updater for non-Play-Store distribution.
 *
 * Security & Android policy:
 * - Strictly requires HTTPS for both manifest JSON and APK download URLs
 * - Bounds manifest reads to 32 KB
 * - Supports optional SHA-256 verification before offering install
 * - Uses FileProvider scoped strictly to cacheDir/updates/
 * - Guides users through Android 8+ "Install unknown apps" permission cleanly
 */
object AppUpdateManager {
    private const val MAX_MANIFEST_BYTES = 32_768
    private const val CONNECT_TIMEOUT_MS = 6_000
    private const val READ_TIMEOUT_MS = 12_000
    private const val UPDATES_DIR = "updates"
    private const val APK_FILENAME = "mmmut-wifi-update.apk"

    suspend fun checkForUpdate(
        feedUrl: String,
        currentVersionCode: Int
    ): Result<UpdateManifest?> = withContext(Dispatchers.IO) {
        val cleanUrl = feedUrl.trim()
        if (cleanUrl.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Configure an HTTPS update URL first."))
        }
        if (!cleanUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext Result.failure(IllegalArgumentException("Update URL must use HTTPS."))
        }

        val connection = (URL(cleanUrl).openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Connection", "close")

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IOException("Update server returned HTTP $code"))
            }

            val jsonText = connection.inputStream.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(1024)
                var total = 0
                while (total < MAX_MANIFEST_BYTES) {
                    val read = input.read(buf, 0, minOf(buf.size, MAX_MANIFEST_BYTES - total))
                    if (read == -1) break
                    out.write(buf, 0, read)
                    total += read
                }
                out.toString(Charsets.UTF_8.name())
            }

            val manifest = parseManifest(jsonText)
                ?: return@withContext Result.failure(IOException("Invalid update manifest format."))

            if (!manifest.apkUrl.startsWith("https://", ignoreCase = true)) {
                return@withContext Result.failure(IOException("APK download link must use HTTPS."))
            }

            if (manifest.versionCode > currentVersionCode) {
                Result.success(manifest)
            } else {
                Result.success(null)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { connection.disconnect() }
        }
    }

    suspend fun downloadApk(
        context: Context,
        manifest: UpdateManifest,
        onProgress: (Float?) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!manifest.apkUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext Result.failure(IllegalArgumentException("APK URL must use HTTPS."))
        }

        val updatesDir = File(context.applicationContext.cacheDir, UPDATES_DIR).apply {
            if (!exists()) mkdirs()
        }
        val targetFile = File(updatesDir, APK_FILENAME)
        if (targetFile.exists()) targetFile.delete()

        val connection = (URL(manifest.apkUrl).openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("Connection", "close")

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IOException("Download failed (HTTP $code)"))
            }

            val totalLength = connection.contentLengthLong
            val digest = MessageDigest.getInstance("SHA-256")
            var downloaded = 0L

            connection.inputStream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        downloaded += read
                        val progress = if (totalLength > 0) {
                            (downloaded.toFloat() / totalLength.toFloat()).coerceIn(0f, 1f)
                        } else {
                            null
                        }
                        onProgress(progress)
                    }
                    output.flush()
                }
            }

            val expectedHash = manifest.sha256?.trim()?.lowercase()
            if (!expectedHash.isNullOrBlank()) {
                val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
                if (actualHash != expectedHash) {
                    targetFile.delete()
                    return@withContext Result.failure(SecurityException("APK checksum verification failed."))
                }
            }

            Result.success(targetFile)
        } catch (e: CancellationException) {
            targetFile.delete()
            throw e
        } catch (e: Exception) {
            targetFile.delete()
            Result.failure(e)
        } finally {
            runCatching { connection.disconnect() }
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun createUnknownSourcesSettingsIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        )
    }

    fun createInstallIntent(context: Context, apkFile: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    internal fun parseManifest(jsonText: String): UpdateManifest? {
        val text = jsonText.trim()
        if (!text.startsWith("{") || !text.endsWith("}")) return null

        val intField = { key: String ->
            Regex("\"${Regex.escape(key)}\"\\s*:\\s*(\\d+)")
                .find(text)?.groupValues?.get(1)?.toIntOrNull()
        }
        val stringField = { key: String ->
            Regex("\"${Regex.escape(key)}\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
                .find(text)?.groupValues?.get(1)
                ?.replace("\\\"", "\"")
                ?.replace("\\n", "\n")
                ?.replace("\\/", "/")
                ?.replace("\\\\", "\\")
                ?.trim()
        }

        val versionCode = intField("versionCode") ?: -1
        val versionName = stringField("versionName").orEmpty()
        val apkUrl = stringField("apkUrl").orEmpty()
        if (versionCode <= 0 || versionName.isBlank() || apkUrl.isBlank()) return null

        return UpdateManifest(
            versionCode = versionCode,
            versionName = versionName,
            releaseNotes = stringField("releaseNotes")
                ?.ifBlank { "Bug fixes and performance improvements." }
                ?: "Bug fixes and performance improvements.",
            apkUrl = apkUrl,
            sha256 = stringField("sha256")?.ifBlank { null }
        )
    }
}
