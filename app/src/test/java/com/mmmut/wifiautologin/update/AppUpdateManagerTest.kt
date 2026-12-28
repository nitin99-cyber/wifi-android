package com.mmmut.wifiautologin.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun parsesValidManifest() {
        val json = """
            {
              "versionCode": 4,
              "versionName": "3.1.0",
              "releaseNotes": "Improved reliability",
              "apkUrl": "https://example.com/app-3.1.0.apk",
              "sha256": "abc123"
            }
        """.trimIndent()
        val m = AppUpdateManager.parseManifest(json)
        assertNotNull(m)
        assertEquals(4, m!!.versionCode)
        assertEquals("3.1.0", m.versionName)
        assertEquals("Improved reliability", m.releaseNotes)
        assertEquals("https://example.com/app-3.1.0.apk", m.apkUrl)
        assertEquals("abc123", m.sha256)
    }

    @Test
    fun rejectsInvalidOrIncompleteManifest() {
        assertNull(AppUpdateManager.parseManifest("not json"))
        assertNull(AppUpdateManager.parseManifest("""{"versionCode":0,"versionName":"1.0","apkUrl":"https://x/a.apk"}"""))
        assertNull(AppUpdateManager.parseManifest("""{"versionCode":5,"versionName":"","apkUrl":"https://x/a.apk"}"""))
        assertNull(AppUpdateManager.parseManifest("""{"versionCode":5,"versionName":"2.0","apkUrl":""}"""))
    }
}
