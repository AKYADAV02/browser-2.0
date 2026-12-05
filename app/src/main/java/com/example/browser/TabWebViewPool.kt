package com.example.browser

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.security.UrlHostMatcher
import java.io.ByteArrayInputStream

class TabWebViewPool(
  private val context: Context,
  private val viewModel: BrowserViewModel,
  private val onDownload: (url: String, userAgent: String, contentDisposition: String, mimeType: String) -> Unit,
  private val onShowFileChooser: (callback: ValueCallback<Array<Uri>>, params: WebChromeClient.FileChooserParams) -> Boolean,
  private val onWebPermissionRequest: (host: String, request: PermissionRequest) -> Unit,
  private val onWebPermissionCanceled: (request: PermissionRequest) -> Unit,
) {
  private val webViews = mutableMapOf<String, WebView>()
  private val mainHandler = Handler(Looper.getMainLooper())

  fun getOrCreate(tabId: String): WebView {
    webViews[tabId]?.let { return it }
    val created = createConfiguredWebView(tabId)
    webViews[tabId] = created
    return created
  }

  fun peekBackUrl(tabId: String): String? {
    val webView = webViews[tabId] ?: return null
    val list = webView.copyBackForwardList()
    val prevIndex = list.currentIndex - 1
    return if (prevIndex >= 0) list.getItemAtIndex(prevIndex)?.url else null
  }

  fun peekForwardUrl(tabId: String): String? {
    val webView = webViews[tabId] ?: return null
    val list = webView.copyBackForwardList()
    val nextIndex = list.currentIndex + 1
    return if (nextIndex in 0 until list.size) list.getItemAtIndex(nextIndex)?.url else null
  }

  fun getCurrentWebViewUrl(tabId: String): String? = webViews[tabId]?.url

  fun getAllCurrentUrls(): Map<String, String?> = webViews.mapValues { it.value.url }

  fun executeCommand(command: WebViewCommand) {
    when (command) {
      is WebViewCommand.LoadUrl -> {
        val webView = getOrCreate(command.tabId)
        webView.loadUrl(command.url)
      }
      is WebViewCommand.Reload -> {
        webViews[command.tabId]?.reload()
      }
      is WebViewCommand.GoBack -> {
        val webView = webViews[command.tabId] ?: return
        if (webView.canGoBack()) {
          webView.goBack()
        }
      }
      is WebViewCommand.GoForward -> {
        val webView = webViews[command.tabId] ?: return
        if (webView.canGoForward()) {
          webView.goForward()
        }
      }
      is WebViewCommand.DestroyTab -> {
        destroyTab(command.tabId)
      }
    }
  }

  fun blankTabs(tabIds: Set<String>) {
    tabIds.forEach { tabId ->
      val webView = webViews[tabId] ?: return@forEach
      webView.stopLoading()
      webView.loadUrl(BrowserTabState.ABOUT_BLANK)
    }
  }

  fun destroyTab(tabId: String) {
    val webView = webViews.remove(tabId) ?: return
    (webView.parent as? ViewGroup)?.removeView(webView)
    webView.stopLoading()
    webView.webChromeClient = null
    webView.webViewClient = WebViewClient()
    webView.clearHistory()
    webView.clearFormData()
    webView.destroy()
  }

  fun destroyAll() {
    val keys = webViews.keys.toList()
    keys.forEach { destroyTab(it) }
  }

  @SuppressLint("SetJavaScriptEnabled")
  private fun createConfiguredWebView(tabId: String): WebView {
    val webView = WebView(context)
    webView.layoutParams =
      ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT,
      )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      webView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
    }
    webView.isSaveEnabled = false

    webView.settings.apply {
      javaScriptEnabled = true
      domStorageEnabled = true
      databaseEnabled = true
      cacheMode = WebSettings.LOAD_DEFAULT
      useWideViewPort = true
      loadWithOverviewMode = true
      builtInZoomControls = true
      displayZoomControls = false
      setSupportZoom(true)
      setSupportMultipleWindows(false)
      mediaPlaybackRequiresUserGesture = false
      allowFileAccess = false
      allowContentAccess = false
      @Suppress("DEPRECATION")
      allowFileAccessFromFileURLs = false
      @Suppress("DEPRECATION")
      allowUniversalAccessFromFileURLs = false
      @Suppress("DEPRECATION")
      saveFormData = false
    }

    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
    cookieManager.setAcceptThirdPartyCookies(webView, true)

    webView.setDownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
      onDownload(url, userAgent, contentDisposition, mimetype)
    }

    webView.webChromeClient =
      object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
          viewModel.onProgressChanged(tabId, newProgress)
        }

        override fun onReceivedTitle(view: WebView?, title: String?) {
          viewModel.onTitleReceived(tabId, title)
        }

        override fun onShowFileChooser(
          webView: WebView?,
          filePathCallback: ValueCallback<Array<Uri>>?,
          fileChooserParams: FileChooserParams?,
        ): Boolean {
          if (filePathCallback == null || fileChooserParams == null) {
            filePathCallback?.onReceiveValue(null)
            return false
          }
          if (viewModel.isUrlBlockedForTab(tabId, webView?.url)) {
            filePathCallback.onReceiveValue(null)
            return false
          }
          return onShowFileChooser(filePathCallback, fileChooserParams)
        }

        override fun onPermissionRequest(request: PermissionRequest?) {
          val req = request ?: return
          mainHandler.post {
            val currentUrl = webViews[tabId]?.url ?: req.origin?.toString()
            if (viewModel.isUrlBlockedForTab(tabId, currentUrl)) {
              req.deny()
              return@post
            }
            val host =
              UrlHostMatcher.extractNormalizedHost(currentUrl)
                ?: req.origin?.host
                ?: "this site"
            onWebPermissionRequest(host, req)
          }
        }

        override fun onPermissionRequestCanceled(request: PermissionRequest?) {
          val req = request ?: return
          mainHandler.post { onWebPermissionCanceled(req) }
        }
      }

    webView.webViewClient =
      object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
          val req = request ?: return false
          val url = req.url?.toString() ?: return false
          val scheme = req.url?.scheme?.lowercase()

          if (scheme != "http" && scheme != "https" && scheme != "about") {
            if (scheme == "mailto" || scheme == "tel" || scheme == "sms") {
              try {
                context.startActivity(
                  Intent(Intent.ACTION_VIEW, req.url).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
              } catch (_: ActivityNotFoundException) {
                // Ignore if no handler exists
              }
            }
            return true
          }

          if (req.isForMainFrame && viewModel.isUrlBlockedForTab(tabId, url)) {
            mainHandler.post {
              viewModel.onBlockedNavigation(tabId, url, PendingNavAction.LoadUrl(url))
            }
            return true
          }
          return false
        }

        override fun shouldInterceptRequest(
          view: WebView?,
          request: WebResourceRequest?,
        ): WebResourceResponse? {
          val req = request ?: return null
          val url = req.url?.toString() ?: return null
          if (req.isForMainFrame && viewModel.isUrlBlockedForTab(tabId, url)) {
            mainHandler.post {
              view?.stopLoading()
              viewModel.onBlockedNavigation(tabId, url, PendingNavAction.LoadUrl(url))
            }
            return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
          }
          return null
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
          val currentUrl = url ?: return
          if (viewModel.isUrlBlockedForTab(tabId, currentUrl)) {
            view?.stopLoading()
            if (view?.canGoBack() == true) {
              view.loadUrl(BrowserTabState.ABOUT_BLANK)
            } else {
              view?.loadUrl(BrowserTabState.ABOUT_BLANK)
            }
            viewModel.onBlockedNavigation(tabId, currentUrl, PendingNavAction.LoadUrl(currentUrl))
            return
          }
          viewModel.onPageStarted(
            tabId = tabId,
            url = currentUrl,
            canGoBack = view?.canGoBack() == true,
            canGoForward = view?.canGoForward() == true,
          )
        }

        override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
          val currentUrl = url ?: return
          if (viewModel.isUrlBlockedForTab(tabId, currentUrl)) {
            view?.stopLoading()
            view?.loadUrl(BrowserTabState.ABOUT_BLANK)
            viewModel.onBlockedNavigation(tabId, currentUrl, PendingNavAction.LoadUrl(currentUrl))
            return
          }
          viewModel.onVisitedHistoryUpdated(
            tabId = tabId,
            url = currentUrl,
            canGoBack = view?.canGoBack() == true,
            canGoForward = view?.canGoForward() == true,
          )
        }

        override fun onPageFinished(view: WebView?, url: String?) {
          val currentUrl = url ?: return
          if (viewModel.isUrlBlockedForTab(tabId, currentUrl)) {
            view?.stopLoading()
            view?.loadUrl(BrowserTabState.ABOUT_BLANK)
            return
          }
          viewModel.onPageFinished(
            tabId = tabId,
            url = currentUrl,
            title = view?.title,
            canGoBack = view?.canGoBack() == true,
            canGoForward = view?.canGoForward() == true,
          )
        }

        override fun onRenderProcessGone(
          view: WebView?,
          detail: RenderProcessGoneDetail?,
        ): Boolean {
          webViews.remove(tabId)
          (view?.parent as? ViewGroup)?.removeView(view)
          view?.destroy()
          mainHandler.post { viewModel.onRenderProcessGone(tabId) }
          return true
        }
      }

    return webView
  }
}
