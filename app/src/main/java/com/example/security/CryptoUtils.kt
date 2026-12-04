package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom

object CryptoUtils {

  private val secureRandom = SecureRandom()

  fun generateSalt(): String {
    val bytes = ByteArray(16)
    secureRandom.nextBytes(bytes)
    return bytes.joinToString("") { "%02x".format(it) }
  }

  fun sha256(input: String, salt: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val bytes = digest.digest("$salt:$input".toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }

  fun verifyHash(rawInput: String, salt: String, expectedHash: String): Boolean {
    if (salt.isEmpty() || expectedHash.isEmpty()) return false
    val computed = sha256(rawInput, salt)
    return MessageDigest.isEqual(
      computed.toByteArray(Charsets.UTF_8),
      expectedHash.toByteArray(Charsets.UTF_8),
    )
  }
}
