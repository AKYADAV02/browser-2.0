package com.example.browser

import android.app.Application
import android.webkit.WebViewDatabase
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.security.PinLockStore
import com.example.security.PinVerificationOutcome
import com.example.security.UnlockComboPicker
import com.example.security.UrlHostMatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

  private val pinLockStore = PinLockStore(application.applicationContext)
  private val unlockComboPicker = UnlockComboPicker(application.applicationContext)

  private val initialTab = BrowserTabState()
  private val _uiState =
    MutableStateFlow(
      BrowserUiState(
        tabs = listOf(initialTab),
        activeTabId = initialTab.id,
        lockedHosts = pinLockStore.getLockedHosts(),
        hasPin = pinLockStore.hasPin(),
      ),
    )
  val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

  private val _commands = MutableSharedFlow<WebViewCommand>(extraBufferCapacity = 32)
  val commands: SharedFlow<WebViewCommand> = _commands.asSharedFlow()

  private var lockoutTickerJob: Job? = null

  init {
    // Clear WebView form data on every app launch per privacy requirements.
    runCatching { WebViewDatabase.getInstance(application.applicationContext).clearFormData() }
  }

  fun isUrlBlockedForTab(tabId: String, url: String?): Boolean {
    val state = _uiState.value
    val lockedHost = UrlHostMatcher.findMatchingLockedHost(url, state.lockedHosts) ?: return false
    val tab = state.tabs.firstOrNull { it.id == tabId } ?: return true
    return lockedHost !in tab.unlockedHosts
  }

  fun onAddressSubmitted(rawInput: String) {
    val resolvedUrl = UrlHostMatcher.resolveInputToUrl(rawInput)
    val state = _uiState.value
    val activeTab = state.activeTab
    val nextUnlockedHosts =
      updatedUnlockedHostsForNavigation(
        currentUrl = activeTab.url,
        targetUrl = resolvedUrl,
        currentUnlockedHosts = activeTab.unlockedHosts,
        lockedHosts = state.lockedHosts,
      )
    if (nextUnlockedHosts != activeTab.unlockedHosts) {
      updateTab(activeTab.id) { it.copy(unlockedHosts = nextUnlockedHosts) }
    }
    if (resolvedUrl == BrowserTabState.ABOUT_BLANK) {
      updateTab(activeTab.id) {
        it.copy(
          url = BrowserTabState.ABOUT_BLANK,
          title = "",
          progress = 0,
          isLoading = false,
          unlockedHosts = nextUnlockedHosts,
        )
      }
      _commands.tryEmit(WebViewCommand.LoadUrl(activeTab.id, BrowserTabState.ABOUT_BLANK))
      return
    }
    navigateOrPromptPin(
      tabId = activeTab.id,
      targetUrl = resolvedUrl,
      pendingAction = PendingNavAction.LoadUrl(resolvedUrl),
    )
  }

  fun requestReload(tabId: String, currentWebViewUrl: String?) {
    val tab = _uiState.value.tabs.firstOrNull { it.id == tabId } ?: return
    val effectiveUrl = currentWebViewUrl ?: tab.url
    if (effectiveUrl == BrowserTabState.ABOUT_BLANK) return
    val lockedHost = UrlHostMatcher.findMatchingLockedHost(effectiveUrl, _uiState.value.lockedHosts)
    if (lockedHost != null && lockedHost !in tab.unlockedHosts) {
      openUnlockDialog(tabId, lockedHost, effectiveUrl, PendingNavAction.Reload)
    } else {
      _commands.tryEmit(WebViewCommand.Reload(tabId))
    }
  }

  fun requestGoBack(tabId: String, targetBackUrl: String?) {
    val state = _uiState.value
    val tab = state.tabs.firstOrNull { it.id == tabId } ?: return
    if (!tab.canGoBack) return
    val nextUnlockedHosts =
      updatedUnlockedHostsForNavigation(
        currentUrl = tab.url,
        targetUrl = targetBackUrl,
        currentUnlockedHosts = tab.unlockedHosts,
        lockedHosts = state.lockedHosts,
      )
    if (nextUnlockedHosts != tab.unlockedHosts) {
      updateTab(tabId) { it.copy(unlockedHosts = nextUnlockedHosts) }
    }
    val lockedHost = UrlHostMatcher.findMatchingLockedHost(targetBackUrl, state.lockedHosts)
    if (lockedHost != null && lockedHost !in nextUnlockedHosts && targetBackUrl != null) {
      openUnlockDialog(tabId, lockedHost, targetBackUrl, PendingNavAction.GoBack)
    } else {
      _commands.tryEmit(WebViewCommand.GoBack(tabId))
    }
  }

  fun requestGoForward(tabId: String, targetForwardUrl: String?) {
    val state = _uiState.value
    val tab = state.tabs.firstOrNull { it.id == tabId } ?: return
    if (!tab.canGoForward) return
    val nextUnlockedHosts =
      updatedUnlockedHostsForNavigation(
        currentUrl = tab.url,
        targetUrl = targetForwardUrl,
        currentUnlockedHosts = tab.unlockedHosts,
        lockedHosts = state.lockedHosts,
      )
    if (nextUnlockedHosts != tab.unlockedHosts) {
      updateTab(tabId) { it.copy(unlockedHosts = nextUnlockedHosts) }
    }
    val lockedHost =
      UrlHostMatcher.findMatchingLockedHost(targetForwardUrl, state.lockedHosts)
    if (lockedHost != null && lockedHost !in nextUnlockedHosts && targetForwardUrl != null) {
      openUnlockDialog(tabId, lockedHost, targetForwardUrl, PendingNavAction.GoForward)
    } else {
      _commands.tryEmit(WebViewCommand.GoForward(tabId))
    }
  }

  fun onBlockedNavigation(tabId: String, targetUrl: String, pendingAction: PendingNavAction) {
    val state = _uiState.value
    val lockedHost =
      UrlHostMatcher.findMatchingLockedHost(targetUrl, state.lockedHosts) ?: return
    val tab = state.tabs.firstOrNull { it.id == tabId } ?: return
    if (lockedHost in tab.unlockedHosts) return
    // Avoid overwriting an already active unlock prompt for the same tab and target
    val existing = state.pinDialog
    if (existing is PinDialogState.UnlockSite && existing.tabId == tabId && existing.targetUrl == targetUrl) {
      return
    }
    openUnlockDialog(tabId, lockedHost, targetUrl, pendingAction)
  }

  private fun navigateOrPromptPin(
    tabId: String,
    targetUrl: String,
    pendingAction: PendingNavAction,
  ) {
    val state = _uiState.value
    val tab = state.tabs.firstOrNull { it.id == tabId } ?: return
    val lockedHost = UrlHostMatcher.findMatchingLockedHost(targetUrl, state.lockedHosts)
    if (lockedHost != null && lockedHost !in tab.unlockedHosts) {
      openUnlockDialog(tabId, lockedHost, targetUrl, pendingAction)
    } else {
      _commands.tryEmit(WebViewCommand.LoadUrl(tabId, targetUrl))
    }
  }

  private fun openUnlockDialog(
    tabId: String,
    lockedHost: String,
    targetUrl: String,
    pendingAction: PendingNavAction,
  ) {
    val remaining = pinLockStore.getLockoutRemainingSeconds()
    _uiState.update {
      it.copy(
        pinDialog =
          PinDialogState.UnlockSite(
            tabId = tabId,
            lockedHost = lockedHost,
            targetUrl = targetUrl,
            pendingAction = pendingAction,
            lockoutRemainingSeconds = remaining,
          ),
      )
    }
    if (remaining > 0) startLockoutTicker()
  }

  fun onPageStarted(tabId: String, url: String, canGoBack: Boolean, canGoForward: Boolean) {
    val lockedHosts = _uiState.value.lockedHosts
    updateTab(tabId) {
      it.copy(
        url = url,
        isLoading = url != BrowserTabState.ABOUT_BLANK,
        progress = if (url == BrowserTabState.ABOUT_BLANK) 0 else 10,
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        unlockedHosts =
          updatedUnlockedHostsForNavigation(
            currentUrl = it.url,
            targetUrl = url,
            currentUnlockedHosts = it.unlockedHosts,
            lockedHosts = lockedHosts,
          ),
      )
    }
  }

  fun onVisitedHistoryUpdated(tabId: String, url: String, canGoBack: Boolean, canGoForward: Boolean) {
    val lockedHosts = _uiState.value.lockedHosts
    updateTab(tabId) {
      it.copy(
        url = url,
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        unlockedHosts =
          updatedUnlockedHostsForNavigation(
            currentUrl = it.url,
            targetUrl = url,
            currentUnlockedHosts = it.unlockedHosts,
            lockedHosts = lockedHosts,
          ),
      )
    }
  }

  fun onPageFinished(
    tabId: String,
    url: String,
    title: String?,
    canGoBack: Boolean,
    canGoForward: Boolean,
  ) {
    val lockedHosts = _uiState.value.lockedHosts
    updateTab(tabId) {
      it.copy(
        url = url,
        title = title.orEmpty(),
        isLoading = false,
        progress = 100,
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        unlockedHosts =
          updatedUnlockedHostsForNavigation(
            currentUrl = it.url,
            targetUrl = url,
            currentUnlockedHosts = it.unlockedHosts,
            lockedHosts = lockedHosts,
          ),
      )
    }
  }

  fun onProgressChanged(tabId: String, newProgress: Int) {
    updateTab(tabId) {
      val isBlank = it.url == BrowserTabState.ABOUT_BLANK
      it.copy(
        progress = if (isBlank) 0 else newProgress.coerceIn(0, 100),
        isLoading = !isBlank && newProgress in 1..99,
      )
    }
  }

  fun onTitleReceived(tabId: String, title: String?) {
    if (title.isNullOrBlank()) return
    updateTab(tabId) { it.copy(title = title) }
  }

  fun onRenderProcessGone(tabId: String) {
    updateTab(tabId) {
      it.copy(
        url = BrowserTabState.ABOUT_BLANK,
        title = "",
        progress = 0,
        isLoading = false,
        canGoBack = false,
        canGoForward = false,
        unlockedHosts = emptySet(),
        rendererVersion = it.rendererVersion + 1,
      )
    }
  }

  fun openTabsSheet() {
    _uiState.update { it.copy(isTabsSheetOpen = true) }
  }

  fun closeTabsSheet() {
    _uiState.update { it.copy(isTabsSheetOpen = false) }
  }

  fun switchToTab(tabId: String) {
    if (_uiState.value.tabs.none { it.id == tabId }) return
    _uiState.update { it.copy(activeTabId = tabId, isTabsSheetOpen = false) }
  }

  fun openNewTab() {
    val newTab = BrowserTabState()
    _uiState.update {
      it.copy(
        tabs = it.tabs + newTab,
        activeTabId = newTab.id,
        isTabsSheetOpen = false,
      )
    }
  }

  fun closeTab(tabId: String) {
    val current = _uiState.value
    val index = current.tabs.indexOfFirst { it.id == tabId }
    if (index == -1) return

    _commands.tryEmit(WebViewCommand.DestroyTab(tabId))

    if (current.tabs.size == 1) {
      val replacement = BrowserTabState()
      _uiState.update {
        it.copy(
          tabs = listOf(replacement),
          activeTabId = replacement.id,
          isTabsSheetOpen = false,
          unlockCelebration = null,
        )
      }
      return
    }

    val remainingTabs = current.tabs.filterNot { it.id == tabId }
    val nextActiveId =
      if (current.activeTabId == tabId) {
        val fallbackIndex = (index - 1).coerceAtLeast(0)
        remainingTabs[fallbackIndex].id
      } else {
        current.activeTabId
      }

    _uiState.update {
      it.copy(
        tabs = remainingTabs,
        activeTabId = nextActiveId,
        unlockCelebration =
          if (it.unlockCelebration?.tabId == tabId) null else it.unlockCelebration,
      )
    }
  }

  fun onMenuToggleSiteLock() {
    val state = _uiState.value
    val activeTab = state.activeTab
    val host = UrlHostMatcher.extractNormalizedHost(activeTab.url) ?: return
    val matchingLocked = UrlHostMatcher.findAllMatchingLockedHosts(activeTab.url, state.lockedHosts)

    if (matchingLocked.isNotEmpty()) {
      val remaining = pinLockStore.getLockoutRemainingSeconds()
      _uiState.update {
        it.copy(
          pinDialog =
            PinDialogState.RemoveSiteLock(
              hostToUnlock = host,
              matchingLockedHosts = matchingLocked,
              lockoutRemainingSeconds = remaining,
            ),
        )
      }
      if (remaining > 0) startLockoutTicker()
    } else if (!pinLockStore.hasPin()) {
      _uiState.update {
        it.copy(
          pinDialog =
            PinDialogState.CreatePinAndLock(
              hostToLock = host,
              tabId = activeTab.id,
            ),
        )
      }
    } else {
      pinLockStore.addLockedHost(host)
      val updatedLocked = pinLockStore.getLockedHosts()
      _uiState.update { current ->
        current.copy(
          lockedHosts = updatedLocked,
          tabs =
            current.tabs.map { tab ->
              if (tab.id == activeTab.id) {
                tab.copy(unlockedHosts = tab.unlockedHosts + host)
              } else {
                tab
              }
            },
        )
      }
    }
  }

  fun onMenuChangePin() {
    if (!pinLockStore.hasPin()) {
      _uiState.update { it.copy(pinDialog = PinDialogState.CreatePinOnly()) }
    } else {
      val remaining = pinLockStore.getLockoutRemainingSeconds()
      _uiState.update {
        it.copy(
          pinDialog = PinDialogState.ChangePin(lockoutRemainingSeconds = remaining),
        )
      }
      if (remaining > 0) startLockoutTicker()
    }
  }

  fun dismissPinDialog() {
    _uiState.update { it.copy(pinDialog = null) }
  }

  fun dismissUnlockCelebration() {
    _uiState.update { it.copy(unlockCelebration = null) }
  }

  fun submitUnlockSitePin(pinInput: String) {
    val dialog = _uiState.value.pinDialog as? PinDialogState.UnlockSite ?: return
    val chars = pinInput.toCharArray()
    val outcome =
      try {
        pinLockStore.attemptVerify(chars)
      } finally {
        chars.fill('\u0000')
      }

    when (outcome) {
      is PinVerificationOutcome.Success -> {
        val animSpec = unlockComboPicker.nextAnimationSpec()
        val unlockMessage = unlockComboPicker.nextMessageIfReady()
        val celebration =
          UnlockCelebrationState(
            tabId = dialog.tabId,
            message = unlockMessage,
            choreographyIndex = animSpec.choreographyIndex,
            seed = animSpec.seed,
            teddyVariant = animSpec.teddyVariant,
          )
        _uiState.update { state ->
          state.copy(
            pinDialog = null,
            unlockCelebration = celebration,
            tabs =
              state.tabs.map { tab ->
                if (tab.id == dialog.tabId) {
                  tab.copy(unlockedHosts = tab.unlockedHosts + dialog.lockedHost)
                } else {
                  tab
                }
              },
          )
        }
        when (val action = dialog.pendingAction) {
          is PendingNavAction.LoadUrl ->
            _commands.tryEmit(WebViewCommand.LoadUrl(dialog.tabId, action.url))
          is PendingNavAction.Reload ->
            _commands.tryEmit(WebViewCommand.Reload(dialog.tabId))
          is PendingNavAction.GoBack ->
            _commands.tryEmit(WebViewCommand.GoBack(dialog.tabId))
          is PendingNavAction.GoForward ->
            _commands.tryEmit(WebViewCommand.GoForward(dialog.tabId))
        }
      }
      is PinVerificationOutcome.Incorrect -> {
        _uiState.update {
          it.copy(
            pinDialog =
              dialog.copy(
                errorText = "Incorrect PIN. ${outcome.attemptsRemaining} attempts remaining.",
                lockoutRemainingSeconds = 0,
              ),
          )
        }
      }
      is PinVerificationOutcome.LockedOut -> {
        _uiState.update {
          it.copy(
            pinDialog =
              dialog.copy(
                errorText = null,
                lockoutRemainingSeconds = outcome.remainingSeconds,
              ),
          )
        }
        startLockoutTicker()
      }
    }
  }

  fun submitCreatePin(pinInput: String, confirmInput: String) {
    val dialog = _uiState.value.pinDialog
    if (pinInput.length < PinLockStore.MIN_PIN_LENGTH) {
      updatePinCreationError(dialog, "PIN must be at least ${PinLockStore.MIN_PIN_LENGTH} characters.")
      return
    }
    if (pinInput != confirmInput) {
      updatePinCreationError(dialog, "PINs do not match.")
      return
    }

    val chars = pinInput.toCharArray()
    try {
      pinLockStore.setPin(chars)
    } finally {
      chars.fill('\u0000')
    }

    when (dialog) {
      is PinDialogState.CreatePinAndLock -> {
        pinLockStore.addLockedHost(dialog.hostToLock)
        val updatedLocked = pinLockStore.getLockedHosts()
        _uiState.update { state ->
          state.copy(
            hasPin = true,
            lockedHosts = updatedLocked,
            pinDialog = null,
            tabs =
              state.tabs.map { tab ->
                if (tab.id == dialog.tabId) {
                  tab.copy(unlockedHosts = tab.unlockedHosts + dialog.hostToLock)
                } else {
                  tab
                }
              },
          )
        }
      }
      is PinDialogState.CreatePinOnly -> {
        _uiState.update { it.copy(hasPin = true, pinDialog = null) }
      }
      else -> Unit
    }
  }

  private fun updatePinCreationError(dialog: PinDialogState?, message: String) {
    when (dialog) {
      is PinDialogState.CreatePinAndLock ->
        _uiState.update { it.copy(pinDialog = dialog.copy(errorText = message)) }
      is PinDialogState.CreatePinOnly ->
        _uiState.update { it.copy(pinDialog = dialog.copy(errorText = message)) }
      else -> Unit
    }
  }

  fun submitRemoveSiteLock(pinInput: String) {
    val dialog = _uiState.value.pinDialog as? PinDialogState.RemoveSiteLock ?: return
    val chars = pinInput.toCharArray()
    val outcome =
      try {
        pinLockStore.attemptVerify(chars)
      } finally {
        chars.fill('\u0000')
      }

    when (outcome) {
      is PinVerificationOutcome.Success -> {
        pinLockStore.removeLockedHosts(dialog.matchingLockedHosts)
        val updatedLocked = pinLockStore.getLockedHosts()
        _uiState.update { state ->
          state.copy(
            lockedHosts = updatedLocked,
            pinDialog = null,
            tabs =
              state.tabs.map { tab ->
                tab.copy(unlockedHosts = tab.unlockedHosts - dialog.matchingLockedHosts)
              },
          )
        }
      }
      is PinVerificationOutcome.Incorrect -> {
        _uiState.update {
          it.copy(
            pinDialog =
              dialog.copy(
                errorText = "Incorrect PIN. ${outcome.attemptsRemaining} attempts remaining.",
                lockoutRemainingSeconds = 0,
              ),
          )
        }
      }
      is PinVerificationOutcome.LockedOut -> {
        _uiState.update {
          it.copy(
            pinDialog =
              dialog.copy(
                errorText = null,
                lockoutRemainingSeconds = outcome.remainingSeconds,
              ),
          )
        }
        startLockoutTicker()
      }
    }
  }

  fun submitChangePin(currentPinInput: String, newPinInput: String, confirmPinInput: String) {
    val dialog = _uiState.value.pinDialog as? PinDialogState.ChangePin ?: return
    val remaining = pinLockStore.getLockoutRemainingSeconds()
    if (remaining > 0) {
      _uiState.update { it.copy(pinDialog = dialog.copy(lockoutRemainingSeconds = remaining)) }
      startLockoutTicker()
      return
    }

    if (newPinInput.length < PinLockStore.MIN_PIN_LENGTH) {
      _uiState.update {
        it.copy(
          pinDialog =
            dialog.copy(errorText = "PIN must be at least ${PinLockStore.MIN_PIN_LENGTH} characters."),
        )
      }
      return
    }
    if (newPinInput != confirmPinInput) {
      _uiState.update { it.copy(pinDialog = dialog.copy(errorText = "PINs do not match.")) }
      return
    }

    val currentChars = currentPinInput.toCharArray()
    val outcome =
      try {
        pinLockStore.attemptVerify(currentChars)
      } finally {
        currentChars.fill('\u0000')
      }

    when (outcome) {
      is PinVerificationOutcome.Success -> {
        val newChars = newPinInput.toCharArray()
        try {
          pinLockStore.setPin(newChars)
        } finally {
          newChars.fill('\u0000')
        }
        _uiState.update { it.copy(hasPin = true, pinDialog = null) }
      }
      is PinVerificationOutcome.Incorrect -> {
        _uiState.update {
          it.copy(
            pinDialog =
              dialog.copy(
                errorText = "Incorrect PIN. ${outcome.attemptsRemaining} attempts remaining.",
                lockoutRemainingSeconds = 0,
              ),
          )
        }
      }
      is PinVerificationOutcome.LockedOut -> {
        _uiState.update {
          it.copy(
            pinDialog =
              dialog.copy(
                errorText = null,
                lockoutRemainingSeconds = outcome.remainingSeconds,
              ),
          )
        }
        startLockoutTicker()
      }
    }
  }

  /**
   * Re-locks every tab in memory and returns IDs of tabs currently displaying a locked page so
   * the WebView pool can immediately replace them with about:blank.
   */
  fun onAppBackgrounded(webViewUrlsByTabId: Map<String, String?>): Set<String> {
    val state = _uiState.value
    val lockedTabIds = mutableSetOf<String>()

    state.tabs.forEach { tab ->
      val stateLocked = UrlHostMatcher.findMatchingLockedHost(tab.url, state.lockedHosts) != null
      val webUrlLocked =
        UrlHostMatcher.findMatchingLockedHost(webViewUrlsByTabId[tab.id], state.lockedHosts) != null
      if (stateLocked || webUrlLocked) {
        lockedTabIds.add(tab.id)
      }
    }

    _uiState.update { current ->
      current.copy(
        pinDialog = null,
        unlockCelebration = null,
        tabs =
          current.tabs.map { tab ->
            if (tab.id in lockedTabIds) {
              tab.copy(
                url = BrowserTabState.ABOUT_BLANK,
                title = "",
                progress = 0,
                isLoading = false,
                unlockedHosts = emptySet(),
              )
            } else {
              tab.copy(unlockedHosts = emptySet())
            }
          },
      )
    }
    return lockedTabIds
  }

  private fun startLockoutTicker() {
    lockoutTickerJob?.cancel()
    lockoutTickerJob =
      viewModelScope.launch {
        while (true) {
          val remaining = pinLockStore.getLockoutRemainingSeconds()
          val currentDialog = _uiState.value.pinDialog
          val updatedDialog =
            when (currentDialog) {
              is PinDialogState.UnlockSite ->
                currentDialog.copy(lockoutRemainingSeconds = remaining)
              is PinDialogState.RemoveSiteLock ->
                currentDialog.copy(lockoutRemainingSeconds = remaining)
              is PinDialogState.ChangePin ->
                currentDialog.copy(lockoutRemainingSeconds = remaining)
              else -> currentDialog
            }
          if (updatedDialog != currentDialog) {
            _uiState.update { it.copy(pinDialog = updatedDialog) }
          }
          if (remaining <= 0) break
          delay(500L)
        }
      }
  }

  private fun updateTab(tabId: String, transform: (BrowserTabState) -> BrowserTabState) {
    _uiState.update { state ->
      state.copy(
        tabs = state.tabs.map { if (it.id == tabId) transform(it) else it },
      )
    }
  }

  companion object {
    /**
     * Re-locks a previously unlocked host immediately whenever a tab navigates back or away
     * from that locked website, while keeping subpage navigation within the same locked site
     * smooth and unlocked.
     */
    internal fun updatedUnlockedHostsForNavigation(
      currentUrl: String?,
      targetUrl: String?,
      currentUnlockedHosts: Set<String>,
      lockedHosts: Set<String>,
    ): Set<String> {
      if (currentUnlockedHosts.isEmpty()) return currentUnlockedHosts
      val currentLockedHost =
        UrlHostMatcher.findMatchingLockedHost(currentUrl, lockedHosts) ?: return currentUnlockedHosts
      val targetLockedHost = UrlHostMatcher.findMatchingLockedHost(targetUrl, lockedHosts)
      return if (currentLockedHost != targetLockedHost) {
        currentUnlockedHosts - currentLockedHost
      } else {
        currentUnlockedHosts
      }
    }
  }
}
