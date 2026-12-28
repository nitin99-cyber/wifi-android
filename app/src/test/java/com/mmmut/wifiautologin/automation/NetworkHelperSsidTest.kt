package com.mmmut.wifiautologin.automation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkHelperSsidTest {

    @Test
    fun sanitizesAndFiltersMmmutSsidsOnly() {
        assertEquals("MMMUT_Raman", NetworkHelper.sanitizeSsid("\"MMMUT_Raman\""))
        assertNull(NetworkHelper.sanitizeSsid("<unknown ssid>"))
        assertNull(NetworkHelper.sanitizeSsid("0x"))
        assertNull(NetworkHelper.sanitizeSsid("   "))

        assertTrue(NetworkHelper.isMmmutSsid("MMMUT_Raman"))
        assertTrue(NetworkHelper.isMmmutSsid("mmmut-campus"))
        assertFalse(NetworkHelper.isMmmutSsid("probook"))
        assertFalse(NetworkHelper.isMmmutSsid("Speedperform"))
        assertFalse(NetworkHelper.isMmmutSsid(null))
    }
}
