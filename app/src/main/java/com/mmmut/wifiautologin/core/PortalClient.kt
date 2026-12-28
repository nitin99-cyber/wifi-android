package com.mmmut.wifiautologin.core

import android.net.Network
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Lightweight zero-dependency Cyberoam/Sophos captive portal HTTP client.
 * - Binds requests directly to a specific Wi-Fi [Network]
 * - Disconnects active sockets immediately when the coroutine is cancelled
 * - Reads responses with a strict 64 KB cap to prevent OOM / drip timeouts
 * - Rejects redirects before reading the body
 */
open class PortalClient(
    private val endpointUrl: String = PortalConfig.DEFAULT_LOGIN_URL,
    private val probeUrl: String = defaultProbeUrl(endpointUrl),
    private val connectTimeoutMs: Int = PortalConfig.CONNECT_TIMEOUT_MS,
    private val readTimeoutMs: Int = PortalConfig.READ_TIMEOUT_MS,
    private val maxResponseBytes: Int = PortalConfig.MAX_RESPONSE_BYTES,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {

    /**
     * Lightweight unauthenticated probe against the portal root (e.g. http://172.16.1.3:8090/)
     * to confirm the host is the MMMUT Cyberoam/Sophos portal before auto-sending credentials.
     * Note: GET /login.xml returns 404 empty body on live Sophos/Cyberoam servers, whereas
     * GET / returns 200 OK containing `/javascript/cyberoamAjax.js`.
     */
    suspend fun verifyPortalSignature(wifiNetwork: Network? = null): Boolean =
        withContext(Dispatchers.IO) {
            val url = URL(probeUrl)
            val connection = openConnection(url, wifiNetwork)
            val cancelHandle = currentCoroutineContext().job.invokeOnCompletion {
                runCatching { connection.disconnect() }
            }
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = PortalConfig.PROBE_TIMEOUT_MS
                connection.readTimeout = PortalConfig.PROBE_TIMEOUT_MS
                connection.useCaches = false
                connection.instanceFollowRedirects = false
                connection.setRequestProperty("Connection", "close")

                val code = connection.responseCode
                if (code in 300..399) return@withContext false
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.use { readBoundedUtf8(it, 32_768) } ?: ""
                val serverHeader = (connection.getHeaderField("Server") ?: "").lowercase()
                val lowerBody = body.lowercase()
                lowerBody.contains("cyberoamajax") ||
                    lowerBody.contains("cyberoam") ||
                    lowerBody.contains("sophos") ||
                    lowerBody.contains("requestresponse") ||
                    lowerBody.contains("<status>") ||
                    serverHeader.contains("cyberoam") ||
                    serverHeader.contains("sophos")
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            } finally {
                cancelHandle.dispose()
                runCatching { connection.disconnect() }
            }
        }

    suspend fun login(
        username: String,
        password: String,
        wifiNetwork: Network? = null
    ): Result<PortalResponse> = withContext(Dispatchers.IO) {
        val cleanUser = username.trim()
        if (cleanUser.isBlank() || password.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Username and password are required"))
        }
        val params = linkedMapOf(
            "mode" to PortalConfig.MODE_LOGIN,
            "username" to cleanUser,
            "password" to password,
            "a" to clockMillis().toString(),
            "producttype" to PortalConfig.PRODUCT_TYPE
        )
        postForm(params, wifiNetwork, cleanUser, isLogoutRequest = false)
    }

    suspend fun logout(
        username: String,
        wifiNetwork: Network? = null
    ): Result<PortalResponse> = withContext(Dispatchers.IO) {
        val cleanUser = username.trim()
        if (cleanUser.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Username is required to sign out"))
        }
        val params = linkedMapOf(
            "mode" to PortalConfig.MODE_LOGOUT,
            "username" to cleanUser,
            "a" to clockMillis().toString(),
            "producttype" to PortalConfig.PRODUCT_TYPE
        )
        postForm(params, wifiNetwork, cleanUser, isLogoutRequest = true)
    }

    private suspend fun postForm(
        params: Map<String, String>,
        wifiNetwork: Network?,
        username: String,
        isLogoutRequest: Boolean
    ): Result<PortalResponse> {
        val url = URL(endpointUrl)
        val connection = openConnection(url, wifiNetwork)
        val cancelHandle = currentCoroutineContext().job.invokeOnCompletion {
            runCatching { connection.disconnect() }
        }
        return try {
            val encodedBody = encodeFormBody(params).toByteArray(Charsets.UTF_8)
            connection.requestMethod = "POST"
            connection.connectTimeout = connectTimeoutMs
            connection.readTimeout = readTimeoutMs
            connection.useCaches = false
            connection.instanceFollowRedirects = false
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            connection.setRequestProperty("Accept", "application/xml, text/xml, */*")
            connection.setRequestProperty("Connection", "close")
            connection.setFixedLengthStreamingMode(encodedBody.size)

            connection.outputStream.use { out ->
                out.write(encodedBody)
                out.flush()
            }

            val code = connection.responseCode
            if (code in 300..399) {
                return Result.failure(IOException("Unexpected redirect (HTTP $code) from portal"))
            }

            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val responseText = stream?.use { readBoundedUtf8(it, maxResponseBytes) } ?: ""

            if (code !in 200..299 && responseText.isBlank()) {
                return Result.failure(IOException("Portal returned HTTP $code"))
            }

            Result.success(
                PortalXmlParser.parse(
                    xmlText = responseText,
                    username = username,
                    isLogoutRequest = isLogoutRequest,
                    httpStatusCode = code
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            cancelHandle.dispose()
            runCatching { connection.disconnect() }
        }
    }

    protected open fun openConnection(url: URL, wifiNetwork: Network?): HttpURLConnection {
        val raw = if (wifiNetwork != null) wifiNetwork.openConnection(url) else url.openConnection()
        return raw as HttpURLConnection
    }

    companion object {
        internal fun defaultProbeUrl(endpointUrl: String): String {
            return runCatching {
                val u = URL(endpointUrl)
                val portPart = if (u.port > 0) ":${u.port}" else ""
                "${u.protocol}://${u.host}$portPart/"
            }.getOrDefault(endpointUrl)
        }

        internal fun encodeFormBody(params: Map<String, String>): String {
            return params.entries.joinToString("&") { (key, value) ->
                "${URLEncoder.encode(key, "UTF-8")}=${URLEncoder.encode(value, "UTF-8")}"
            }
        }

        internal fun readBoundedUtf8(input: InputStream, maxBytes: Int): String {
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(2048)
            var total = 0
            while (total < maxBytes) {
                val toRead = minOf(buffer.size, maxBytes - total)
                val read = input.read(buffer, 0, toRead)
                if (read == -1) break
                out.write(buffer, 0, read)
                total += read
            }
            return out.toString(Charsets.UTF_8.name())
        }
    }
}
