package com.mmmut.wifiautologin.core

import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.BufferedInputStream
import java.io.ByteArrayInputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class PortalClientTest {

    private lateinit var serverSocket: ServerSocket
    private val running = AtomicBoolean(true)
    private val executor = Executors.newSingleThreadExecutor()

    @Volatile private var lastRequestLine: String = ""
    @Volatile private var lastHeaders: String = ""
    @Volatile private var lastBody: String = ""
    @Volatile private var nextCode: Int = 200
    @Volatile private var nextReason: String = "OK"
    @Volatile private var nextResponse: String = ""
    @Volatile private var nextServerHeader: String? = null
    private var baseUrl: String = ""

    @Before
    fun setUp() {
        serverSocket = ServerSocket(0, 10, InetAddress.getByName("127.0.0.1"))
        baseUrl = "http://127.0.0.1:${serverSocket.localPort}/login.xml"
        executor.execute {
            while (running.get()) {
                val socket = try {
                    serverSocket.accept()
                } catch (_: Exception) {
                    break
                }
                socket.use { client ->
                    val input = BufferedInputStream(client.getInputStream())
                    val headerBuf = StringBuilder()
                    while (true) {
                        val b = input.read()
                        if (b == -1) break
                        headerBuf.append(b.toChar())
                        if (headerBuf.endsWith("\r\n\r\n")) break
                    }
                    lastHeaders = headerBuf.toString()
                    val headers = lastHeaders.split("\r\n")
                    lastRequestLine = headers.firstOrNull().orEmpty()
                    val contentLength = headers
                        .firstOrNull { it.startsWith("Content-Length:", ignoreCase = true) }
                        ?.substringAfter(":")
                        ?.trim()
                        ?.toIntOrNull() ?: 0

                    val bodyBytes = ByteArray(contentLength)
                    var read = 0
                    while (read < contentLength) {
                        val n = input.read(bodyBytes, read, contentLength - read)
                        if (n == -1) break
                        read += n
                    }
                    lastBody = String(bodyBytes, 0, read, Charsets.UTF_8)

                    val respBytes = nextResponse.toByteArray(Charsets.UTF_8)
                    val serverLine = nextServerHeader?.let { "Server: $it\r\n" } ?: ""
                    val httpResp = "HTTP/1.1 $nextCode $nextReason\r\n" +
                        serverLine +
                        "Content-Type: application/xml; charset=UTF-8\r\n" +
                        "Content-Length: ${respBytes.size}\r\n" +
                        "Connection: close\r\n\r\n"
                    val out = client.getOutputStream()
                    out.write(httpResp.toByteArray(Charsets.UTF_8))
                    out.write(respBytes)
                    out.flush()
                }
            }
        }
    }

    @After
    fun tearDown() {
        running.set(false)
        runCatching { serverSocket.close() }
        executor.shutdownNow()
    }

    @Test
    fun loginTrimsUsernameEncodesSpecialCharsAndSendsConnectionClose() = runBlocking {
        nextCode = 200
        nextReason = "OK"
        nextResponse = "<requestresponse><status><![CDATA[LIVE]]></status><message>You are signed in as {username}</message></requestresponse>"

        val client = PortalClient(endpointUrl = baseUrl, clockMillis = { 1700000000000L })
        val result = client.login("  2023001  ", "p@ss&word=1+2")

        assertTrue(result.isSuccess)
        val response = result.getOrThrow()
        assertEquals(LoginStatus.CONNECTED, response.loginStatus)
        assertEquals("You are signed in as 2023001", response.message)
        assertTrue(lastRequestLine.startsWith("POST /login.xml"))
        assertTrue(lastHeaders.contains("Connection: close", ignoreCase = true))
        assertEquals(
            "mode=191&username=2023001&password=p%40ss%26word%3D1%2B2&a=1700000000000&producttype=0",
            lastBody
        )
    }

    @Test
    fun verifyPortalSignatureProbesRootAndMatchesLiveCyberoamHtml() = runBlocking {
        val client = PortalClient(endpointUrl = baseUrl)
        assertEquals("http://127.0.0.1:${serverSocket.localPort}/", PortalClient.defaultProbeUrl(baseUrl))

        nextCode = 200
        nextServerHeader = null
        nextResponse = "<html><head><script src=\"/javascript/cyberoamAjax.js\"></script></head></html>"
        assertTrue(client.verifyPortalSignature())
        assertTrue(lastRequestLine.startsWith("GET / "))

        nextCode = 200
        nextServerHeader = "nginx"
        nextResponse = "<!DOCTYPE html><html><body>Welcome to Airport Free WiFi</body></html>"
        assertFalse(client.verifyPortalSignature())
    }

    @Test
    fun logoutSendsMode193AndParsesDisconnected() = runBlocking {
        nextCode = 200
        nextReason = "OK"
        nextResponse = "<requestresponse><status>LOGIN</status><message>You have signed out.</message></requestresponse>"

        val client = PortalClient(endpointUrl = baseUrl, clockMillis = { 1700000000123L })
        val result = client.logout("2023001")

        assertTrue(result.isSuccess)
        assertEquals(LoginStatus.DISCONNECTED, result.getOrThrow().loginStatus)
        assertEquals("mode=193&username=2023001&a=1700000000123&producttype=0", lastBody)
    }

    @Test
    fun failsFastOnBlankCredentials() = runBlocking {
        val client = PortalClient(endpointUrl = baseUrl)
        assertTrue(client.login("", "secret").isFailure)
        assertTrue(client.login("user", "  ").isFailure)
        assertTrue(client.logout("").isFailure)
    }

    @Test
    fun failsCleanlyOnRedirect() = runBlocking {
        nextCode = 302
        nextReason = "Found"
        nextResponse = ""

        val client = PortalClient(endpointUrl = baseUrl)
        val result = client.login("user", "pass")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("302") == true)
    }

    @Test
    fun http500WithXmlReturnsErrorNotAuthError() = runBlocking {
        nextCode = 500
        nextReason = "Internal Server Error"
        nextResponse = "<requestresponse><status>LOGIN</status><message>Login failed. Invalid credentials.</message></requestresponse>"

        val client = PortalClient(endpointUrl = baseUrl)
        val result = client.login("user", "badpass")
        assertTrue(result.isSuccess)
        assertEquals(LoginStatus.ERROR, result.getOrThrow().loginStatus)
    }

    @Test
    fun boundedReadCapsHugeStreamsSafely() {
        val huge = ByteArray(100_000) { 'A'.code.toByte() }
        val result = PortalClient.readBoundedUtf8(ByteArrayInputStream(huge), maxBytes = 1024)
        assertEquals(1024, result.length)
    }
}
