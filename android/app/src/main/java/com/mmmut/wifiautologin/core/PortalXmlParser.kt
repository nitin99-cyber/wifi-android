package com.mmmut.wifiautologin.core

/**
 * Pure-Kotlin Cyberoam/Sophos captive portal XML parser.
 * - Strips XML comments before parsing and HTML detection
 * - Preserves text surrounding CDATA segments and avoids entity-decoding inside CDATA
 * - Classifies status against the raw portal message BEFORE {username} substitution
 * - Treats unrecognized logout responses as ERROR rather than fake DISCONNECTED
 * - Rejects HTML or malformed responses cleanly
 */
object PortalXmlParser {

    private val COMMENT_REGEX = Regex("<!--.*?-->", setOf(RegexOption.DOT_MATCHES_ALL))
    private val HTML_HINT_REGEX = Regex(
        pattern = "^\\s*(?:<\\?xml[^>]*>\\s*)?(?:<!doctype\\s+html|<html\\b|<head\\b|<body\\b|<script\\b)",
        options = setOf(RegexOption.IGNORE_CASE)
    )
    private val CDATA_SPLIT_REGEX = Regex("<!\\[CDATA\\[(.*?)]]>", setOf(RegexOption.DOT_MATCHES_ALL))

    fun parse(
        xmlText: String,
        username: String = "",
        isLogoutRequest: Boolean = false,
        httpStatusCode: Int = 200
    ): PortalResponse {
        val withoutComments = COMMENT_REGEX.replace(xmlText, "").trim()
        if (withoutComments.isEmpty()) {
            return PortalResponse(
                rawStatus = null,
                message = "Empty response from portal",
                loginStatus = LoginStatus.ERROR,
                rawXml = xmlText,
                httpStatusCode = httpStatusCode
            )
        }

        if (HTML_HINT_REGEX.containsMatchIn(withoutComments)) {
            return PortalResponse(
                rawStatus = null,
                message = "Unexpected HTML page instead of MMMUT portal XML",
                loginStatus = LoginStatus.ERROR,
                rawXml = xmlText,
                httpStatusCode = httpStatusCode
            )
        }

        val rawStatus = extractTagValue(withoutComments, "status")?.trim()
        val rawMessage = extractTagValue(withoutComments, "message")?.trim()
        val rawLogoutMessage = extractTagValue(withoutComments, "logoutmessage")?.trim()

        if (rawStatus == null && rawMessage == null && rawLogoutMessage == null) {
            return PortalResponse(
                rawStatus = null,
                message = "Malformed portal response",
                loginStatus = LoginStatus.ERROR,
                rawXml = xmlText,
                httpStatusCode = httpStatusCode
            )
        }

        val chosenRawMessage = when {
            isLogoutRequest && !rawMessage.isNullOrBlank() -> rawMessage
            isLogoutRequest && !rawLogoutMessage.isNullOrBlank() -> rawLogoutMessage
            !rawMessage.isNullOrBlank() -> rawMessage
            else -> rawStatus ?: ""
        }

        // Classify BEFORE substituting {username} so usernames containing words like
        // "limit", "wrong", "blocked", or "failed" can never skew status classification.
        val status = if (httpStatusCode >= 500) {
            LoginStatus.ERROR
        } else {
            classify(rawStatus, chosenRawMessage, isLogoutRequest)
        }

        val lowerRawMsg = chosenRawMessage.lowercase()
        val alreadySignedIn = !isLogoutRequest && (
            lowerRawMsg.contains("already logged in") ||
                lowerRawMsg.contains("already signed in")
            )

        val cleanedMessage = decodeHtmlEntitiesForDisplay(chosenRawMessage)
        val resolvedMessage = if (username.isNotBlank()) {
            cleanedMessage.replace("{username}", username, ignoreCase = true)
        } else {
            cleanedMessage
        }

        return PortalResponse(
            rawStatus = rawStatus,
            message = resolvedMessage.ifBlank { status.label },
            loginStatus = status,
            rawXml = xmlText,
            alreadySignedIn = alreadySignedIn,
            httpStatusCode = httpStatusCode
        )
    }

    internal fun extractTagValue(xml: String, tagName: String): String? {
        val openRegex = Regex("<\\s*${Regex.escape(tagName)}\\b[^>]*>", RegexOption.IGNORE_CASE)
        val closeRegex = Regex("</\\s*${Regex.escape(tagName)}\\s*>", RegexOption.IGNORE_CASE)

        val openMatch = openRegex.find(xml) ?: return null
        if (openMatch.value.trimEnd().endsWith("/>")) return ""
        val contentStart = openMatch.range.last + 1

        // Skip over CDATA blocks when finding the matching close tag
        var index = contentStart
        while (index < xml.length) {
            val cdataStart = xml.indexOf("<![CDATA[", index)
            val closeMatch = closeRegex.find(xml, index) ?: return null
            if (cdataStart != -1 && cdataStart < closeMatch.range.first) {
                val cdataEnd = xml.indexOf("]]>", cdataStart + 9)
                if (cdataEnd == -1) return null
                index = cdataEnd + 3
            } else {
                val inner = xml.substring(contentStart, closeMatch.range.first)
                return decodeOutsideCdata(inner)
            }
        }
        return null
    }

    private fun decodeOutsideCdata(raw: String): String {
        val result = StringBuilder()
        var cursor = 0
        for (match in CDATA_SPLIT_REGEX.findAll(raw)) {
            if (match.range.first > cursor) {
                result.append(decodeXmlEntities(raw.substring(cursor, match.range.first)))
            }
            // Preserve CDATA contents literally without double-decoding entities
            result.append(match.groupValues[1])
            cursor = match.range.last + 1
        }
        if (cursor < raw.length) {
            result.append(decodeXmlEntities(raw.substring(cursor)))
        }
        return result.toString()
    }

    private fun decodeXmlEntities(text: String): String {
        return text
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&amp;", "&")
    }

    private fun decodeHtmlEntitiesForDisplay(text: String): String {
        // Sophos/Cyberoam sometimes puts HTML entities (e.g. "You&#39;ve signed out") inside CDATA
        return text
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&quot;", "\"")
            .replace("&#34;", "\"")
    }

    private fun classify(rawStatus: String?, message: String, isLogoutRequest: Boolean): LoginStatus {
        val st = rawStatus?.uppercase() ?: ""
        val msg = message.lowercase()

        if (isLogoutRequest) {
            return when {
                st == "LOGIN" || st == "LOGOUT" || st == "OFFLINE" ||
                    msg.contains("signed out") || msg.contains("logged out") -> LoginStatus.DISCONNECTED
                st == "LIVE" -> LoginStatus.CONNECTED
                else -> LoginStatus.ERROR
            }
        }

        if (st == "LIVE" ||
            msg.contains("you are signed in") ||
            msg.contains("already logged in") ||
            msg.contains("already signed in")
        ) {
            return LoginStatus.CONNECTED
        }

        val isAuthFailure = msg.contains("invalid") ||
            msg.contains("incorrect") ||
            msg.contains("wrong") ||
            msg.contains("login failed") ||
            msg.contains("authentication failed") ||
            msg.contains("exceeded") ||
            msg.contains("maximum") ||
            msg.contains("blocked") ||
            msg.contains("data transfer") ||
            msg.contains("disabled") ||
            msg.contains("not allowed") ||
            msg.contains("limit") ||
            msg.contains("expired")

        if (isAuthFailure) {
            return LoginStatus.AUTH_ERROR
        }

        return when (st) {
            "LOGIN", "LOGOUT", "OFFLINE" -> LoginStatus.DISCONNECTED
            "CHALLENGE" -> LoginStatus.PORTAL_DETECTED
            else -> LoginStatus.ERROR
        }
    }
}
