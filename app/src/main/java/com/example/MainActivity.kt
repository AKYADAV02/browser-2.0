package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.browser.BrowserViewModel
import com.example.browser.DownloadHelper
import com.example.browser.DownloadOutcome
import com.example.browser.TabWebViewPool
import com.example.ui.BrowserScreen
import com.example.ui.SitePermissionDialog
import com.example.ui.theme.VeilBrowserTheme
import kotlinx.coroutines.launch

private data class PendingSitePermission(
  val host: String,
  val request: PermissionRequest,
  val needsCamera: Boolean,
  val needsMic: Boolean,
)

class MainActivity : ComponentActivity() {

  private val viewModel: BrowserViewModel by viewModels()
  private var webViewPool: TabWebViewPool? = null
  private var pendingFilePathCallback: ValueCallback<Array<Uri>>? = null
  private var isAwaitingExternalPickerOrPermission = false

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

        var pendingSitePermission by remember { mutableStateOf<PendingSitePermission?>(null) }
        var awaitingRuntimePermission by remember { mutableStateOf<PendingSitePermission?>(null) }

        val fileChooserLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult(),
          ) { result ->
            isAwaitingExternalPickerOrPermission = false
            val callback = pendingFilePathCallback
            pendingFilePathCallback = null
            if (callback != null) {
              val uris = extractSelectedUris(result.resultCode, result.data)
              callback.onReceiveValue(uris)
            }
          }

        val runtimePermissionLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions(),
          ) { grants ->
            isAwaitingExternalPickerOrPermission = false
            val pending = awaitingRuntimePermission
            awaitingRuntimePermission = null
            if (pending != null) {
              grantAllowedResources(
                pending = pending,
                grants = grants,
                onDeniedNotice = { host ->
                  coroutineScope.launch {
                    snackbarHostState.showSnackbar(getString(R.string.permission_denied_notice, host))
                  }
                },
              )
            }
          }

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
              onShowFileChooser = { callback, params ->
                pendingFilePathCallback?.onReceiveValue(null)
                pendingFilePathCallback = callback

                val chooserIntent = buildMediaChooserIntent(params)
                try {
                  isAwaitingExternalPickerOrPermission = true
                  fileChooserLauncher.launch(chooserIntent)
                  true
                } catch (_: Exception) {
                  isAwaitingExternalPickerOrPermission = false
                  pendingFilePathCallback = null
                  callback.onReceiveValue(null)
                  false
                }
              },
              onWebPermissionRequest = { host, request ->
                val resources = request.resources ?: emptyArray()
                val needsCamera = resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
                val needsMic = resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
                if (!needsCamera && !needsMic) {
                  request.deny()
                } else {
                  pendingSitePermission?.request?.deny()
                  pendingSitePermission =
                    PendingSitePermission(
                      host = host,
                      request = request,
                      needsCamera = needsCamera,
                      needsMic = needsMic,
                    )
                }
              },
              onWebPermissionCanceled = { request ->
                if (pendingSitePermission?.request == request) {
                  pendingSitePermission = null
                }
                if (awaitingRuntimePermission?.request == request) {
                  awaitingRuntimePermission = null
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

        pendingSitePermission?.let { pending ->
          SitePermissionDialog(
            host = pending.host,
            needsCamera = pending.needsCamera,
            needsMic = pending.needsMic,
            onAllow = {
              pendingSitePermission = null
              val missingPermissions = buildList {
                if (
                  pending.needsCamera &&
                    ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.CAMERA) !=
                      PackageManager.PERMISSION_GRANTED
                ) {
                  add(Manifest.permission.CAMERA)
                }
                if (
                  pending.needsMic &&
                    ContextCompat.checkSelfPermission(
                      this@MainActivity,
                      Manifest.permission.RECORD_AUDIO,
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                  add(Manifest.permission.RECORD_AUDIO)
                }
              }

              if (missingPermissions.isEmpty()) {
                grantAllowedResources(
                  pending = pending,
                  grants =
                    mapOf(
                      Manifest.permission.CAMERA to pending.needsCamera,
                      Manifest.permission.RECORD_AUDIO to pending.needsMic,
                    ),
                  onDeniedNotice = {},
                )
              } else {
                awaitingRuntimePermission = pending
                isAwaitingExternalPickerOrPermission = true
                runtimePermissionLauncher.launch(missingPermissions.toTypedArray())
              }
            },
            onDeny = {
              pendingSitePermission = null
              pending.request.deny()
            },
          )
        }
      }
    }
  }

  private fun grantAllowedResources(
    pending: PendingSitePermission,
    grants: Map<String, Boolean>,
    onDeniedNotice: (String) -> Unit,
  ) {
    val cameraOk =
      pending.needsCamera &&
        (grants[Manifest.permission.CAMERA] == true ||
          ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED)
    val micOk =
      pending.needsMic &&
        (grants[Manifest.permission.RECORD_AUDIO] == true ||
          ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED)

    val allowed = buildList {
      if (cameraOk) add(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
      if (micOk) add(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
    }

    if (allowed.isNotEmpty()) {
      pending.request.grant(allowed.toTypedArray())
    } else {
      pending.request.deny()
      onDeniedNotice(pending.host)
    }
  }

  private fun buildMediaChooserIntent(params: WebChromeClient.FileChooserParams): Intent {
    val mimeTypes =
      params.acceptTypes
        ?.flatMap { it.split(',') }
        ?.map { it.trim() }
        ?.filter { it.contains('/') }
        ?.distinct()
        .orEmpty()

    val contentIntent =
      Intent(Intent.ACTION_GET_CONTENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        when (mimeTypes.size) {
          0 -> type = "*/*"
          1 -> type = mimeTypes.first()
          else -> {
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes.toTypedArray())
          }
        }
        if (params.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE) {
          putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
      }

    return Intent.createChooser(contentIntent, getString(R.string.file_chooser_title))
  }

  private fun extractSelectedUris(resultCode: Int, data: Intent?): Array<Uri>? {
    if (resultCode != Activity.RESULT_OK || data == null) return null

    val clipData = data.clipData
    if (clipData != null && clipData.itemCount > 0) {
      val list =
        (0 until clipData.itemCount).mapNotNull { index -> clipData.getItemAt(index)?.uri }
      if (list.isNotEmpty()) return list.toTypedArray()
    }

    data.data?.let { singleUri ->
      return arrayOf(singleUri)
    }

    return WebChromeClient.FileChooserParams.parseResult(resultCode, data)
  }

  override fun onStop() {
    super.onStop()
    CookieManager.getInstance().flush()
    if (!isChangingConfigurations && !isAwaitingExternalPickerOrPermission) {
      val pool = webViewPool
      val lockedTabIds = viewModel.onAppBackgrounded(pool?.getAllCurrentUrls().orEmpty())
      pool?.blankTabs(lockedTabIds)
    }
  }

  override fun onDestroy() {
    pendingFilePathCallback?.onReceiveValue(null)
    pendingFilePathCallback = null
    if (!isChangingConfigurations) {
      webViewPool?.destroyAll()
      webViewPool = null
    }
    super.onDestroy()
  }
}
