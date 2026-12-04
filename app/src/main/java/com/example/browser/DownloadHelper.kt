package com.example.browser

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil

sealed interface DownloadOutcome {
  data class Started(val fileName: String) : DownloadOutcome

  data object UnsupportedScheme : DownloadOutcome

  data object Failed : DownloadOutcome
}

object DownloadHelper {
  fun enqueueDownload(
    context: Context,
    url: String,
    userAgent: String,
    contentDisposition: String,
    mimeType: String,
  ): DownloadOutcome {
    val parsed =
      try {
        Uri.parse(url)
      } catch (_: Exception) {
        return DownloadOutcome.Failed
      }
    val scheme = parsed.scheme?.lowercase()
    if (scheme != "http" && scheme != "https") {
      return DownloadOutcome.UnsupportedScheme
    }

    val fileName =
      URLUtil.guessFileName(url, contentDisposition, mimeType)
        .ifBlank { "download" }

    return try {
      val request =
        DownloadManager.Request(parsed).apply {
          if (mimeType.isNotBlank()) {
            setMimeType(mimeType)
          }
          val cookies = CookieManager.getInstance().getCookie(url)
          if (!cookies.isNullOrBlank()) {
            addRequestHeader("Cookie", cookies)
          }
          if (userAgent.isNotBlank()) {
            addRequestHeader("User-Agent", userAgent)
          }
          setTitle(fileName)
          setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
          setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        }
      val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
      manager.enqueue(request)
      DownloadOutcome.Started(fileName)
    } catch (_: Exception) {
      DownloadOutcome.Failed
    }
  }
}
