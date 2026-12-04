package com.example

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.browser.BrowserViewModel
import com.example.browser.DownloadHelper
import com.example.browser.DownloadOutcome
import com.example.browser.TabWebViewPool
import com.example.ui.BrowserScreen
import com.example.ui.theme.VeilBrowserTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

  private val viewModel: BrowserViewModel by viewModels()
  private var webViewPool: TabWebViewPool? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Block screenshots and hide app contents in recent apps screen.
    window.setFlags(
      WindowManager.LayoutParams.FLAG_SECURE,
      WindowManager.LayoutParams.FLAG_SECURE,
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      window.decorView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
    }

    enableEdgeToEdge()

    setContent {
      VeilBrowserTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()

        val pool =
          remember(this) {
            TabWebViewPool(
              context = this,
              viewModel = viewModel,
              onDownload = { url, userAgent, contentDisposition, mimeType ->
                val outcome =
                  DownloadHelper.enqueueDownload(
                    context = applicationContext,
                    url = url,
                    userAgent = userAgent,
                    contentDisposition = contentDisposition,
                    mimeType = mimeType,
                  )
                coroutineScope.launch {
                  when (outcome) {
                    is DownloadOutcome.Started ->
                      snackbarHostState.showSnackbar(
                        getString(R.string.download_started, outcome.fileName),
                      )
                    DownloadOutcome.UnsupportedScheme ->
                      snackbarHostState.showSnackbar(
                        getString(R.string.download_unsupported),
                      )
                    DownloadOutcome.Failed -> Unit
                  }
                }
              },
            ).also { webViewPool = it }
          }

        LaunchedEffect(pool) {
          viewModel.commands.collect { command -> pool.executeCommand(command) }
        }

        BrowserScreen(
          uiState = uiState,
          viewModel = viewModel,
          webViewPool = pool,
          snackbarHostState = snackbarHostState,
        )
      }
    }
  }

  override fun onStop() {
    super.onStop()
    CookieManager.getInstance().flush()
    if (!isChangingConfigurations) {
      val pool = webViewPool
      val lockedTabIds = viewModel.onAppBackgrounded(pool?.getAllCurrentUrls().orEmpty())
      pool?.blankTabs(lockedTabIds)
    }
  }

  override fun onDestroy() {
    if (!isChangingConfigurations) {
      webViewPool?.destroyAll()
      webViewPool = null
    }
    super.onDestroy()
  }
}
