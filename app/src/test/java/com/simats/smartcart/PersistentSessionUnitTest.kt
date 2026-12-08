package com.simats.smartcart

import com.simats.smartcart.data.SecureTokenStorage
import com.simats.smartcart.data.UserAccount
import com.simats.smartcart.data.UserAccountRepository
import com.simats.smartcart.network.AuthNetworkClient
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PersistentSessionUnitTest {

    @Before
    fun setUp() {
        SecureTokenStorage.clearToken()
        UserAccountRepository.currentUser = null
    }

    @After
    fun tearDown() {
        SecureTokenStorage.clearToken()
        UserAccountRepository.currentUser = null
    }

    @Test
    fun `fresh session returns NO_SESSION and no current user`() = runBlocking {
        assertFalse(SecureTokenStorage.hasValidToken())
        val result = AuthNetworkClient.restoreSession { 200 }
        assertEquals(AuthNetworkClient.SessionRestoreResult.NO_SESSION, result)
        assertNull(UserAccountRepository.currentUser)
    }

    @Test
    fun `valid saved token restores user and returns VALID`() = runBlocking {
        val sampleUser = UserAccount(id = 42, name = "Test Shopper", email = "shopper@example.com")
        SecureTokenStorage.saveToken("a".repeat(64), expiresAt = "2099-12-31 23:59:59", userId = 42)
        SecureTokenStorage.saveSessionUser(sampleUser)

        val result = AuthNetworkClient.restoreSession { 200 }
        assertEquals(AuthNetworkClient.SessionRestoreResult.VALID, result)
        assertTrue(SecureTokenStorage.hasValidToken())
        assertNotNull(UserAccountRepository.currentUser)
        assertEquals("shopper@example.com", UserAccountRepository.currentUser?.email)
        assertEquals(42, UserAccountRepository.currentUser?.id)
    }

    @Test
    fun `temporary network failure preserves token and user`() = runBlocking {
        val sampleUser = UserAccount(id = 42, name = "Test Shopper", email = "shopper@example.com")
        SecureTokenStorage.saveToken("b".repeat(64), expiresAt = "2099-12-31 23:59:59", userId = 42)
        SecureTokenStorage.saveSessionUser(sampleUser)

        val result = AuthNetworkClient.restoreSession { null }
        assertEquals(AuthNetworkClient.SessionRestoreResult.NETWORK_UNAVAILABLE, result)
        assertTrue(SecureTokenStorage.hasValidToken())
        assertNotNull(UserAccountRepository.currentUser)
        assertEquals("shopper@example.com", UserAccountRepository.currentUser?.email)
    }

    @Test
    fun `backend 401 clears token and returns EXPIRED_OR_INVALID`() = runBlocking {
        val sampleUser = UserAccount(id = 42, name = "Test Shopper", email = "shopper@example.com")
        SecureTokenStorage.saveToken("c".repeat(64), expiresAt = "2099-12-31 23:59:59", userId = 42)
        SecureTokenStorage.saveSessionUser(sampleUser)

        val result = AuthNetworkClient.restoreSession { 401 }
        assertEquals(AuthNetworkClient.SessionRestoreResult.EXPIRED_OR_INVALID, result)
        assertFalse(SecureTokenStorage.hasValidToken())
        assertNull(UserAccountRepository.currentUser)
    }

    @Test
    fun `locally expired token clears session without backend call`() = runBlocking {
        var validatorCalled = false
        SecureTokenStorage.saveToken("d".repeat(64), expiresAt = "2020-01-01 00:00:00", userId = 42)
        SecureTokenStorage.saveSessionUser(UserAccount(id = 42, name = "Expired", email = "exp@example.com"))

        val result = AuthNetworkClient.restoreSession {
            validatorCalled = true
            200
        }
        assertFalse(validatorCalled)
        assertEquals(AuthNetworkClient.SessionRestoreResult.EXPIRED_OR_INVALID, result)
        assertFalse(SecureTokenStorage.hasValidToken())
        assertNull(UserAccountRepository.currentUser)
    }

    @Test
    fun `explicit logout clears session so next restore returns NO_SESSION`() = runBlocking {
        SecureTokenStorage.saveToken("e".repeat(64), expiresAt = "2099-12-31 23:59:59", userId = 42)
        SecureTokenStorage.saveSessionUser(UserAccount(id = 42, name = "Logout", email = "out@example.com"))
        UserAccountRepository.restoreFromStorage()
        assertNotNull(UserAccountRepository.currentUser)

        UserAccountRepository.logout()
        val result = AuthNetworkClient.restoreSession { 200 }
        assertEquals(AuthNetworkClient.SessionRestoreResult.NO_SESSION, result)
        assertNull(UserAccountRepository.currentUser)
        assertFalse(SecureTokenStorage.hasValidToken())
    }
}
