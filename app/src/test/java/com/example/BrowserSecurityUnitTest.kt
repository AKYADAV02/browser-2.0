package com.example

import android.content.SharedPreferences
import com.example.browser.BrowserViewModel
import com.example.security.PinLockStore
import com.example.security.PinVerificationOutcome
import com.example.security.UnlockComboPicker
import com.example.security.UnlockFlashMessages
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

  @Test
  fun `unlock combo picker cycles choreographies and emits unique unlimited seeds`() {
    val picker = UnlockComboPicker(random = kotlin.random.Random(42))
    val firstDeck =
      (0 until UnlockComboPicker.CHOREOGRAPHY_COUNT).map { picker.nextAnimationSpec() }
    assertEquals(
      UnlockComboPicker.CHOREOGRAPHY_COUNT,
      firstDeck.map { it.choreographyIndex }.toSet().size,
    )

    val specs = firstDeck + List(200) { picker.nextAnimationSpec() }
    assertEquals(specs.size, specs.map { it.seed }.toSet().size)

    for (i in 1 until specs.size) {
      assertTrue(
        "Expected distinct consecutive choreography",
        specs[i].choreographyIndex != specs[i - 1].choreographyIndex,
      )
      assertTrue("Expected distinct consecutive seed", specs[i].seed != specs[i - 1].seed)
    }
  }

  @Test
  fun `flash messages are shuffled and every line is shown once before repeating across restarts`() {
    val all = UnlockFlashMessages.messages
    assertEquals(241, all.size)
    assertTrue(all.all { it.isNotBlank() })

    val prefs = InMemorySharedPreferences()
    val firstSession = UnlockComboPicker(prefs = prefs, random = kotlin.random.Random(7))
    val firstHalf = List(100) { firstSession.nextMessage() }

    // Simulate app close & reopen mid-cycle using same SharedPreferences.
    val secondSession = UnlockComboPicker(prefs = prefs, random = kotlin.random.Random(99))
    val remainingCount = all.size - 100
    val secondHalf = List(remainingCount) { secondSession.nextMessage() }

    val fullCycle = firstHalf + secondHalf
    assertEquals(all.size, fullCycle.size)
    assertEquals(all.toSet(), fullCycle.toSet())
    assertFalse("Messages must be shuffled, not shown in sequential row", fullCycle == all)

    // Next cycle after all lines end never repeats the last shown line immediately.
    val firstOfNextCycle = secondSession.nextMessage()
    assertTrue(firstOfNextCycle != fullCycle.last())
  }

  @Test
  fun `good morning messages show only once per IST day between 5am and 11am and cycle without repeat`() {
    val prefs = InMemorySharedPreferences()
    val ist = java.util.TimeZone.getTimeZone("Asia/Kolkata")
    fun istMillis(year: Int, monthZeroBased: Int, day: Int, hour: Int, minute: Int): Long {
      return java.util.Calendar.getInstance(ist).apply {
        set(year, monthZeroBased, day, hour, minute, 0)
        set(java.util.Calendar.MILLISECOND, 0)
      }.timeInMillis
    }

    var nowMs = istMillis(2026, java.util.Calendar.DECEMBER, 6, 4, 59)
    val gmPool = UnlockFlashMessages.goodMorningMessages
    assertEquals(180, gmPool.size)
    assertTrue(gmPool.all { it.isNotBlank() })

    val gmSample = listOf("GM 1", "GM 2", "GM 3")
    val regPool = listOf("Reg 1", "Reg 2")
    val picker =
      UnlockComboPicker(
        prefs = prefs,
        random = kotlin.random.Random(12),
        nowProvider = { nowMs },
      )

    // 04:59 IST -> outside window, shows regular message
    assertTrue(picker.nextMessage(regPool, gmSample) in regPool)

    // 05:00 IST -> inside window, 1st unlock of day shows Good Morning message
    nowMs = istMillis(2026, java.util.Calendar.DECEMBER, 6, 5, 0)
    val day1Gm = picker.nextMessage(regPool, gmSample)
    assertTrue(day1Gm in gmSample)

    // 08:30 IST same day -> already shown today, falls back to regular message
    nowMs = istMillis(2026, java.util.Calendar.DECEMBER, 6, 8, 30)
    assertTrue(picker.nextMessage(regPool, gmSample) in regPool)

    // Even after app restart same day at 10:59 IST -> still blocked for today
    nowMs = istMillis(2026, java.util.Calendar.DECEMBER, 6, 10, 59)
    val reopenedSameDay =
      UnlockComboPicker(
        prefs = prefs,
        random = kotlin.random.Random(99),
        nowProvider = { nowMs },
      )
    assertTrue(reopenedSameDay.nextMessage(regPool, gmSample) in regPool)

    // 11:01 IST next day -> outside window
    nowMs = istMillis(2026, java.util.Calendar.DECEMBER, 7, 11, 1)
    assertTrue(reopenedSameDay.nextMessage(regPool, gmSample) in regPool)

    // Next two IST mornings (Dec 8 at 07:15 and Dec 9 at 11:00) show remaining 2 unique GM lines
    nowMs = istMillis(2026, java.util.Calendar.DECEMBER, 8, 7, 15)
    val day2Gm = reopenedSameDay.nextMessage(regPool, gmSample)
    nowMs = istMillis(2026, java.util.Calendar.DECEMBER, 9, 11, 0)
    val day3Gm = reopenedSameDay.nextMessage(regPool, gmSample)

    assertEquals(gmSample.toSet(), setOf(day1Gm, day2Gm, day3Gm))
  }

  @Test
  fun `backing out or leaving a locked website relocks it while subpage navigation stays unlocked`() {
    val lockedHosts = setOf("secret.com", "vault.org")

    // Navigating within the same locked site keeps it unlocked.
    assertEquals(
      setOf("secret.com"),
      BrowserViewModel.updatedUnlockedHostsForNavigation(
        currentUrl = "https://secret.com/home",
        targetUrl = "https://app.secret.com/profile",
        currentUnlockedHosts = setOf("secret.com"),
        lockedHosts = lockedHosts,
      ),
    )

    // Backing out from secret.com to an unlocked site or about:blank immediately re-locks it.
    assertTrue(
      BrowserViewModel.updatedUnlockedHostsForNavigation(
        currentUrl = "https://secret.com/home",
        targetUrl = "https://www.google.com/",
        currentUnlockedHosts = setOf("secret.com"),
        lockedHosts = lockedHosts,
      ).isEmpty(),
    )
    assertTrue(
      BrowserViewModel.updatedUnlockedHostsForNavigation(
        currentUrl = "https://secret.com/home",
        targetUrl = "about:blank",
        currentUnlockedHosts = setOf("secret.com"),
        lockedHosts = lockedHosts,
      ).isEmpty(),
    )

    // Moving from one locked site to another re-locks the previous site while keeping the new one.
    assertEquals(
      setOf("vault.org"),
      BrowserViewModel.updatedUnlockedHostsForNavigation(
        currentUrl = "https://secret.com/home",
        targetUrl = "https://vault.org/inbox",
        currentUnlockedHosts = setOf("secret.com", "vault.org"),
        lockedHosts = lockedHosts,
      ),
    )

    // Late callback on an unlocked origin before entering the newly unlocked host preserves it.
    assertEquals(
      setOf("secret.com"),
      BrowserViewModel.updatedUnlockedHostsForNavigation(
        currentUrl = "https://www.google.com/",
        targetUrl = "https://www.google.com/",
        currentUnlockedHosts = setOf("secret.com"),
        lockedHosts = lockedHosts,
      ),
    )
  }

  @Test
  fun `unlock message obeys 30 minute persistent cooldown without skipping deck items`() {
    val prefs = InMemorySharedPreferences()
    val ist = java.util.TimeZone.getTimeZone("Asia/Kolkata")
    var nowMs =
      java.util.Calendar.getInstance(ist).apply {
        set(2026, java.util.Calendar.DECEMBER, 6, 14, 0, 0)
        set(java.util.Calendar.MILLISECOND, 0)
      }.timeInMillis

    val regPool = listOf("Msg 1", "Msg 2", "Msg 3")
    val gmPool = emptyList<String>()
    val picker =
      UnlockComboPicker(
        prefs = prefs,
        random = kotlin.random.Random(21),
        nowProvider = { nowMs },
      )

    // First unlock ever shows immediately
    val first = picker.nextMessageIfReady(messages = regPool, goodMorningMessages = gmPool)
    assertNotNull(first)

    // Unlocks within 30 minutes return null and do not consume any message from the deck
    nowMs += 5 * 60 * 1000L
    assertNull(picker.nextMessageIfReady(messages = regPool, goodMorningMessages = gmPool))

    nowMs += 24 * 60 * 1000L // +29 minutes total
    val restartedPicker =
      UnlockComboPicker(
        prefs = prefs,
        random = kotlin.random.Random(77),
        nowProvider = { nowMs },
      )
    assertNull(restartedPicker.nextMessageIfReady(messages = regPool, goodMorningMessages = gmPool))

    // At exactly +30 minutes, the next message shows
    nowMs += 1 * 60 * 1000L
    val second = restartedPicker.nextMessageIfReady(messages = regPool, goodMorningMessages = gmPool)
    assertNotNull(second)

    // Advance another 30 minutes -> third unique message shows (no items skipped during cooldown)
    nowMs += 30 * 60 * 1000L
    val third = restartedPicker.nextMessageIfReady(messages = regPool, goodMorningMessages = gmPool)
    assertNotNull(third)

    assertEquals(regPool.toSet(), setOf(first!!, second!!, third!!))
  }

  @Test
  fun `teddy variant changes every unlock without back-to-back repeats across restarts`() {
    val prefs = InMemorySharedPreferences()
    val picker = UnlockComboPicker(prefs = prefs, random = kotlin.random.Random(101))

    val firstCycle = List(UnlockComboPicker.TEDDY_VARIANT_COUNT) {
      picker.nextAnimationSpec().teddyVariant
    }
    assertEquals(
      (0 until UnlockComboPicker.TEDDY_VARIANT_COUNT).toSet(),
      firstCycle.toSet(),
    )

    // Simulated restart must not repeat the last teddy variant on the very next unlock
    val restartedPicker = UnlockComboPicker(prefs = prefs, random = kotlin.random.Random(202))
    val nextAfterRestart = restartedPicker.nextAnimationSpec().teddyVariant
    assertTrue(nextAfterRestart != firstCycle.last())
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
