package com.example

import android.content.SharedPreferences
import com.example.security.PinLockStore
import com.example.security.PinVerificationOutcome
import com.example.security.UrlHostMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowserSecurityUnitTest {

  @Test
  fun `url resolution adds https to bare domains and searches google for queries`() {
    assertEquals("https://example.com", UrlHostMatcher.resolveInputToUrl("example.com"))
    assertEquals(
      "https://sub.example.org/path?x=1",
      UrlHostMatcher.resolveInputToUrl("sub.example.org/path?x=1"),
    )
    assertEquals("http://localhost:8080", UrlHostMatcher.resolveInputToUrl("http://localhost:8080"))
    assertEquals("https://localhost:3000", UrlHostMatcher.resolveInputToUrl("localhost:3000"))
    assertEquals(
      "https://www.google.com/search?q=kotlin+compose",
      UrlHostMatcher.resolveInputToUrl("kotlin compose"),
    )
    assertEquals(
      "https://www.google.com/search?q=weather",
      UrlHostMatcher.resolveInputToUrl("weather"),
    )
  }

  @Test
  fun `host normalization ignores www and matches subdomains`() {
    val locked = setOf(UrlHostMatcher.normalizeHost("www.Example.COM"))
    assertEquals(setOf("example.com"), locked)

    assertEquals("example.com", UrlHostMatcher.findMatchingLockedHost("https://example.com", locked))
    assertEquals(
      "example.com",
      UrlHostMatcher.findMatchingLockedHost("https://www.example.com/login", locked),
    )
    assertEquals(
      "example.com",
      UrlHostMatcher.findMatchingLockedHost("https://mail.sub.example.com/inbox", locked),
    )
    assertNull(UrlHostMatcher.findMatchingLockedHost("https://notexample.com", locked))
    assertNull(UrlHostMatcher.findMatchingLockedHost("about:blank", locked))
  }

  @Test
  fun `pin lock store hashes pin with pbkdf2 and enforces 5 attempt 30s lockout`() {
    val prefs = InMemorySharedPreferences()
    var currentTimeMs = 1_000_000L
    val store = PinLockStore(prefs = prefs, nowProvider = { currentTimeMs })

    assertFalse(store.hasPin())
    store.setPin("s3cr3t".toCharArray())
    assertTrue(store.hasPin())

    val rawStored = prefs.getString("pin_hash", null)
    assertNotNull(rawStored)
    assertFalse(rawStored!!.contains("s3cr3t"))
    assertTrue(rawStored.startsWith("120000:"))

    assertEquals(PinVerificationOutcome.Success, store.attemptVerify("s3cr3t".toCharArray()))

    for (attempt in 1..4) {
      val outcome = store.attemptVerify("wrong".toCharArray())
      assertEquals(PinVerificationOutcome.Incorrect(5 - attempt), outcome)
    }

    val lockout = store.attemptVerify("wrong".toCharArray())
    assertEquals(PinVerificationOutcome.LockedOut(30), lockout)

    // Correct PIN is blocked during the 30-second window.
    currentTimeMs += 15_000L
    assertEquals(
      PinVerificationOutcome.LockedOut(15),
      store.attemptVerify("s3cr3t".toCharArray()),
    )

    // After 30 seconds pass, verification succeeds again.
    currentTimeMs += 15_000L
    assertEquals(PinVerificationOutcome.Success, store.attemptVerify("s3cr3t".toCharArray()))
  }

  @Test
  fun `locked hosts are persisted normalized and can be removed`() {
    val prefs = InMemorySharedPreferences()
    val store = PinLockStore(prefs = prefs)

    store.addLockedHost("WWW.Bank.Example.com")
    assertEquals(setOf("bank.example.com"), store.getLockedHosts())

    val matching =
      UrlHostMatcher.findAllMatchingLockedHosts(
        "https://app.bank.example.com/dashboard",
        store.getLockedHosts(),
      )
    assertEquals(setOf("bank.example.com"), matching)

    store.removeLockedHosts(matching)
    assertTrue(store.getLockedHosts().isEmpty())
  }
}

private class InMemorySharedPreferences : SharedPreferences {
  private val data = mutableMapOf<String, Any?>()

  override fun getAll(): MutableMap<String, *> = data.toMutableMap()

  override fun getString(key: String?, defValue: String?): String? =
    (data[key] as? String) ?: defValue

  @Suppress("UNCHECKED_CAST")
  override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
    (data[key] as? Set<String>)?.toMutableSet() ?: defValues

  override fun getInt(key: String?, defValue: Int): Int = (data[key] as? Int) ?: defValue

  override fun getLong(key: String?, defValue: Long): Long = (data[key] as? Long) ?: defValue

  override fun getFloat(key: String?, defValue: Float): Float = (data[key] as? Float) ?: defValue

  override fun getBoolean(key: String?, defValue: Boolean): Boolean =
    (data[key] as? Boolean) ?: defValue

  override fun contains(key: String?): Boolean = data.containsKey(key)

  override fun edit(): SharedPreferences.Editor = EditorImpl()

  override fun registerOnSharedPreferenceChangeListener(
    listener: SharedPreferences.OnSharedPreferenceChangeListener?,
  ) = Unit

  override fun unregisterOnSharedPreferenceChangeListener(
    listener: SharedPreferences.OnSharedPreferenceChangeListener?,
  ) = Unit

  private inner class EditorImpl : SharedPreferences.Editor {
    private val pending = mutableMapOf<String, Any?>()
    private var clearRequested = false

    override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
      if (key != null) pending[key] = value
    }

    override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor =
      apply {
        if (key != null) pending[key] = values?.toSet()
      }

    override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
      if (key != null) pending[key] = value
    }

    override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
      if (key != null) pending[key] = value
    }

    override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
      if (key != null) pending[key] = value
    }

    override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
      if (key != null) pending[key] = value
    }

    override fun remove(key: String?): SharedPreferences.Editor = apply {
      if (key != null) pending[key] = null
    }

    override fun clear(): SharedPreferences.Editor = apply { clearRequested = true }

    override fun commit(): Boolean {
      apply()
      return true
    }

    override fun apply() {
      if (clearRequested) {
        data.clear()
        clearRequested = false
      }
      for ((k, v) in pending) {
        if (v == null) data.remove(k) else data[k] = v
      }
      pending.clear()
    }
  }
}
