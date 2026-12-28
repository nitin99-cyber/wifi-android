package com.mmmut.wifiautologin.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PortalXmlParserTest {

    @Test
    fun parsesStandardLiveLoginXml() {
        val xml = """
            <?xml version='1.0' ?>
            <requestresponse>
                <status><![CDATA[LIVE]]></status>
                <message><![CDATA[You are signed in as {username}]]></message>
            </requestresponse>
        """.trimIndent()

        val result = PortalXmlParser.parse(xml, username = "2023001234", isLogoutRequest = false)
        assertEquals("LIVE", result.rawStatus)
        assertEquals("You are signed in as 2023001234", result.message)
        assertEquals(LoginStatus.CONNECTED, result.loginStatus)
        assertFalse(result.alreadySignedIn)
    }

    @Test
    fun flagsAlreadySignedInResponse() {
        val xml = "<requestresponse><status>LIVE</status><message>You are already logged in.</message></requestresponse>"
        val result = PortalXmlParser.parse(xml, username = "2023001")
        assertEquals(LoginStatus.CONNECTED, result.loginStatus)
        assertTrue(result.alreadySignedIn)
    }

    @Test
    fun parsesInvalidCredentialsAndExpiredAccountAsAuthError() {
        val invalid = """
            <requestresponse>
                <status><![CDATA[LOGIN]]></status>
                <message><![CDATA[Login failed. Invalid user name/password.]]></message>
            </requestresponse>
        """.trimIndent()
        assertEquals(LoginStatus.AUTH_ERROR, PortalXmlParser.parse(invalid).loginStatus)

        val expired = "<requestresponse><status>LOGIN</status><message>Account expired.</message></requestresponse>"
        assertEquals(LoginStatus.AUTH_ERROR, PortalXmlParser.parse(expired).loginStatus)
    }

    @Test
    fun usernameContainingFailureWordsDoesNotSkewClassification() {
        val xml = "<requestresponse><status>LOGIN</status><message>Welcome {username}</message></requestresponse>"
        val result = PortalXmlParser.parse(xml, username = "blocked_wrong_limit_user")
        assertEquals(LoginStatus.DISCONNECTED, result.loginStatus)
    }

    @Test
    fun unrecognizedLogoutErrorIsNotReportedAsDisconnected() {
        val xml = "<requestresponse><status>ERROR</status><message>Server busy</message></requestresponse>"
        val result = PortalXmlParser.parse(xml, username = "user1", isLogoutRequest = true)
        assertEquals(LoginStatus.ERROR, result.loginStatus)
    }

    @Test
    fun parsesLogoutResponseAsDisconnectedAndDecodesHtmlApostrophe() {
        val xml = """
            <requestresponse>
                <status><![CDATA[LOGIN]]></status>
                <message><![CDATA[You&#39;ve signed out]]></message>
            </requestresponse>
        """.trimIndent()

        val result = PortalXmlParser.parse(xml, username = "user1", isLogoutRequest = true)
        assertEquals(LoginStatus.DISCONNECTED, result.loginStatus)
        assertEquals("You've signed out", result.message)
    }

    @Test
    fun http500DoesNotTriggerAuthErrorLockout() {
        val xml = "<requestresponse><status>LOGIN</status><message>Login failed due to server error</message></requestresponse>"
        val result = PortalXmlParser.parse(xml, httpStatusCode = 500)
        assertEquals(LoginStatus.ERROR, result.loginStatus)
    }

    @Test
    fun preservesSurroundingTextAndSkipsEntityDecodeInsideCdata() {
        val xml = "<requestresponse><status>LIVE</status><message>OK &amp; <![CDATA[a&amp;b]]> &quot;done&quot;</message></requestresponse>"
        val result = PortalXmlParser.parse(xml)
        assertEquals("OK & a&amp;b \"done\"", result.message)
    }

    @Test
    fun ignoresXmlCommentsAndRejectsHtmlFragments() {
        val commented = "<!-- <status>LIVE</status> --><requestresponse><status>LOGIN</status><message>Signed out</message></requestresponse>"
        assertEquals(LoginStatus.DISCONNECTED, PortalXmlParser.parse(commented).loginStatus)

        assertEquals(LoginStatus.ERROR, PortalXmlParser.parse("<!DOCTYPE html><html><body>Other Router</body></html>").loginStatus)
        assertEquals(LoginStatus.ERROR, PortalXmlParser.parse("<!-- c --> <head><title>Login</title></head>").loginStatus)
        assertEquals(LoginStatus.ERROR, PortalXmlParser.parse("<script>alert(1)</script>").loginStatus)
    }

    @Test
    fun rejectsEmptyAndMalformedXml() {
        assertEquals(LoginStatus.ERROR, PortalXmlParser.parse("   ").loginStatus)
        assertEquals(LoginStatus.ERROR, PortalXmlParser.parse("just plain text").loginStatus)
    }
}
