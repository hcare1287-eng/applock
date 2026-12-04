package com.example

import com.example.security.CryptoUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun sha256SaltedPinVerificationWorks() {
    val salt = CryptoUtils.generateSalt()
    val hash = CryptoUtils.sha256("2580", salt)
    assertEquals(64, hash.length)
    assertNotEquals("2580", hash)
    assertTrue(CryptoUtils.verifyHash("2580", salt, hash))
    assertFalse(CryptoUtils.verifyHash("1234", salt, hash))
  }
}
