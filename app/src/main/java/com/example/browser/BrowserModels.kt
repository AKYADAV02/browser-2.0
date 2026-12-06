package com.example.browser

import java.util.UUID

data class BrowserTabState(
  val id: String = UUID.randomUUID().toString(),
  val url: String = ABOUT_BLANK,
  val title: String = "",
  val progress: Int = 0,
  val isLoading: Boolean = false,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val unlockedHosts: Set<String> = emptySet(),
  val rendererVersion: Int = 0,
) {
  companion object {
    const val ABOUT_BLANK = "about:blank"
  }
}

sealed interface PendingNavAction {
  data class LoadUrl(val url: String) : PendingNavAction

  data object Reload : PendingNavAction

  data object GoBack : PendingNavAction

  data object GoForward : PendingNavAction
}

sealed interface PinDialogState {
  data class UnlockSite(
    val tabId: String,
    val lockedHost: String,
    val targetUrl: String,
    val pendingAction: PendingNavAction,
    val errorText: String? = null,
    val lockoutRemainingSeconds: Int = 0,
  ) : PinDialogState

  data class CreatePinAndLock(
    val hostToLock: String,
    val tabId: String,
    val errorText: String? = null,
  ) : PinDialogState

  data class CreatePinOnly(
    val errorText: String? = null,
  ) : PinDialogState

  data class RemoveSiteLock(
    val hostToUnlock: String,
    val matchingLockedHosts: Set<String>,
    val errorText: String? = null,
    val lockoutRemainingSeconds: Int = 0,
  ) : PinDialogState

  data class ChangePin(
    val errorText: String? = null,
    val lockoutRemainingSeconds: Int = 0,
  ) : PinDialogState
}

sealed interface WebViewCommand {
  data class LoadUrl(val tabId: String, val url: String) : WebViewCommand

  data class Reload(val tabId: String) : WebViewCommand

  data class GoBack(val tabId: String) : WebViewCommand

  data class GoForward(val tabId: String) : WebViewCommand

  data class DestroyTab(val tabId: String) : WebViewCommand
}

data class UnlockCelebrationState(
  val id: String = UUID.randomUUID().toString(),
  val tabId: String,
  val message: String?,
  val choreographyIndex: Int,
  val seed: Long,
  val teddyVariant: Int = 0,
)

data class BrowserUiState(
  val tabs: List<BrowserTabState> = listOf(BrowserTabState()),
  val activeTabId: String = tabs.first().id,
  val lockedHosts: Set<String> = emptySet(),
  val hasPin: Boolean = false,
  val pinDialog: PinDialogState? = null,
  val isTabsSheetOpen: Boolean = false,
  val unlockCelebration: UnlockCelebrationState? = null,
) {
  val activeTab: BrowserTabState
    get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
}
