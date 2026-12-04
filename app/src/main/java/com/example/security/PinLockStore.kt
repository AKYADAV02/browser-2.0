package com.example.security

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PinLockStore(
  private val prefs: SharedPreferences,
  private val nowProvider: () -> Long = { System.currentTimeMillis() },
) {

  constructor(
    context: Context,
    nowProvider: () -> Long = { System.currentTimeMillis() },
  ) : this(
    prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    nowProvider = nowProvider,
  )

  fun hasPin(): Boolean = !prefs.getString(KEY_PIN_HASH, null).isNullOrEmpty()

  fun setPin(pin: CharArray) {
    require(pin.size >= MIN_PIN_LENGTH) { "PIN must be at least $MIN_PIN_LENGTH characters" }
    val salt = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(salt)
    val derived = pbkdf2(pin, salt, PBKDF2_ITERATIONS)
    val encoded =
      buildString {
        append(PBKDF2_ITERATIONS)
        append(':')
        append(bytesToHex(salt))
        append(':')
        append(bytesToHex(derived))
      }
    derived.fill(0)
    prefs
      .edit()
      .putString(KEY_PIN_HASH, encoded)
      .putInt(KEY_FAILED_ATTEMPTS, 0)
      .putLong(KEY_LOCKOUT_UNTIL_MS, 0L)
      .apply()
  }

  fun verifyPin(pin: CharArray): Boolean {
    val stored = prefs.getString(KEY_PIN_HASH, null) ?: return false
    val parts = stored.split(':')
    if (parts.size != 3) return false
    val iterations = parts[0].toIntOrNull() ?: return false
    val salt = hexToBytes(parts[1]) ?: return false
    val expectedHash = hexToBytes(parts[2]) ?: return false
    val actualHash = pbkdf2(pin, salt, iterations)
    val matches = MessageDigest.isEqual(expectedHash, actualHash)
    actualHash.fill(0)
    return matches
  }

  fun getLockoutRemainingSeconds(): Int {
    val now = nowProvider()
    val lockoutUntil = prefs.getLong(KEY_LOCKOUT_UNTIL_MS, 0L)
    if (lockoutUntil <= now) {
      if (lockoutUntil != 0L) {
        prefs.edit().putLong(KEY_LOCKOUT_UNTIL_MS, 0L).apply()
      }
      return 0
    }
    val remainingMs = (lockoutUntil - now).coerceAtMost(LOCKOUT_DURATION_MS)
    return ((remainingMs + 999L) / 1000L).toInt()
  }

  fun attemptVerify(pin: CharArray): PinVerificationOutcome {
    val remainingSec = getLockoutRemainingSeconds()
    if (remainingSec > 0) {
      return PinVerificationOutcome.LockedOut(remainingSec)
    }

    return if (verifyPin(pin)) {
      prefs
        .edit()
        .putInt(KEY_FAILED_ATTEMPTS, 0)
        .putLong(KEY_LOCKOUT_UNTIL_MS, 0L)
        .apply()
      PinVerificationOutcome.Success
    } else {
      val nextFailures = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
      if (nextFailures >= MAX_FAILED_ATTEMPTS) {
        val lockoutUntil = nowProvider() + LOCKOUT_DURATION_MS
        prefs
          .edit()
          .putInt(KEY_FAILED_ATTEMPTS, 0)
          .putLong(KEY_LOCKOUT_UNTIL_MS, lockoutUntil)
          .apply()
        PinVerificationOutcome.LockedOut((LOCKOUT_DURATION_MS / 1000L).toInt())
      } else {
        prefs.edit().putInt(KEY_FAILED_ATTEMPTS, nextFailures).apply()
        PinVerificationOutcome.Incorrect(MAX_FAILED_ATTEMPTS - nextFailures)
      }
    }
  }

  fun getLockedHosts(): Set<String> {
    val raw = prefs.getStringSet(KEY_LOCKED_HOSTS, emptySet()) ?: emptySet()
    return raw.map { UrlHostMatcher.normalizeHost(it) }.filter { it.isNotEmpty() }.toSet()
  }

  fun addLockedHost(host: String) {
    val normalized = UrlHostMatcher.normalizeHost(host)
    if (normalized.isEmpty()) return
    val updated = getLockedHosts().toMutableSet().apply { add(normalized) }
    prefs.edit().putStringSet(KEY_LOCKED_HOSTS, updated).apply()
  }

  fun removeLockedHosts(hosts: Set<String>) {
    if (hosts.isEmpty()) return
    val normalizedToRemove = hosts.map { UrlHostMatcher.normalizeHost(it) }.toSet()
    val updated = getLockedHosts().toMutableSet().apply { removeAll(normalizedToRemove) }
    prefs.edit().putStringSet(KEY_LOCKED_HOSTS, updated).apply()
  }

  private fun pbkdf2(pin: CharArray, salt: ByteArray, iterations: Int): ByteArray {
    val spec = PBEKeySpec(pin, salt, iterations, KEY_LENGTH_BITS)
    return try {
      val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
      factory.generateSecret(spec).encoded
    } finally {
      spec.clearPassword()
    }
  }

  private fun bytesToHex(bytes: ByteArray): String {
    val chars = CharArray(bytes.size * 2)
    val hexDigits = "0123456789abcdef"
    for (i in bytes.indices) {
      val v = bytes[i].toInt() and 0xFF
      chars[i * 2] = hexDigits[v ushr 4]
      chars[i * 2 + 1] = hexDigits[v and 0x0F]
    }
    return String(chars)
  }

  private fun hexToBytes(hex: String): ByteArray? {
    if (hex.length % 2 != 0) return null
    val result = ByteArray(hex.length / 2)
    for (i in result.indices) {
      val hi = hex[i * 2].digitToIntOrNull(16) ?: return null
      val lo = hex[i * 2 + 1].digitToIntOrNull(16) ?: return null
      result[i] = ((hi shl 4) or lo).toByte()
    }
    return result
  }

  companion object {
    const val MIN_PIN_LENGTH = 4
    const val MAX_FAILED_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MS = 30_000L

    private const val PREFS_NAME = "veil_lock_store"
    private const val KEY_PIN_HASH = "pin_hash"
    private const val KEY_LOCKED_HOSTS = "locked_hosts"
    private const val KEY_FAILED_ATTEMPTS = "failed_attempts"
    private const val KEY_LOCKOUT_UNTIL_MS = "lockout_until_ms"

    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val KEY_LENGTH_BITS = 256
  }
}

sealed interface PinVerificationOutcome {
  data object Success : PinVerificationOutcome

  data class Incorrect(val attemptsRemaining: Int) : PinVerificationOutcome

  data class LockedOut(val remainingSeconds: Int) : PinVerificationOutcome
}
