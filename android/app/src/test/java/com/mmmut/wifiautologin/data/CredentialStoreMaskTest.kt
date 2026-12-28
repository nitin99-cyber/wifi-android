package com.mmmut.wifiautologin.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CredentialStoreMaskTest {

    @Test
    fun masksUsernamesWithoutExposingFullShortIds() {
        assertEquals("Not saved", CredentialStore.mask(""))
        assertEquals("Not saved", CredentialStore.mask("   "))
        assertEquals("••", CredentialStore.mask("a"))
        assertEquals("••", CredentialStore.mask("ab"))
        assertEquals("a•••c", CredentialStore.mask("abc"))
        assertEquals("a•••e", CredentialStore.mask("abcde"))
        assertEquals("20•••34", CredentialStore.mask("2023001234"))
    }
}
