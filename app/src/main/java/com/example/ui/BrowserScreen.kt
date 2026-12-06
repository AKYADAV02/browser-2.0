package com.example.ui

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.browser.BrowserTabState
import com.example.browser.BrowserUiState
import com.example.browser.BrowserViewModel
import com.example.browser.TabWebViewPool
import com.example.security.UrlHostMatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Composable
fun BrowserScreen(
  uiState: BrowserUiState,
  viewModel: BrowserViewModel,
  webViewPool: TabWebViewPool,
  snackbarHostState: SnackbarHostState,
) {
  val activeTab = uiState.activeTab
  val focusManager = LocalFocusManager.current
  val currentHost = UrlHostMatcher.extractNormalizedHost(activeTab.url)
  val isSiteLocked =
    UrlHostMatcher.findMatchingLockedHost(activeTab.url, uiState.lockedHosts) != null

  var menuExpanded by remember { mutableStateOf(false) }
  var isAddressFocused by remember { mutableStateOf(false) }
  var addressFieldValue by remember { mutableStateOf(TextFieldValue("")) }

  // Keep address bar synced with active tab URL whenever unfocused or when tab changes.
  LaunchedEffect(activeTab.id, activeTab.url, isAddressFocused, uiState.pinDialog) {
    if (!isAddressFocused) {
      val displayUrl =
        if (activeTab.url == BrowserTabState.ABOUT_BLANK) "" else activeTab.url
      addressFieldValue = TextFieldValue(displayUrl)
    }
  }

  // Light transition pulse whenever switching or opening tabs.
  val tabTransitionAlpha = remember { Animatable(1f) }
  val tabTransitionScale = remember { Animatable(1f) }
  LaunchedEffect(activeTab.id) {
    tabTransitionAlpha.snapTo(0.86f)
    tabTransitionScale.snapTo(0.985f)
    launch {
      tabTransitionAlpha.animateTo(
        1f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      )
    }
    launch {
      tabTransitionScale.animateTo(
        1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 480f),
      )
    }
  }

  // Classy website-enter transition with soft zoom + rose-gold silk shimmer right after finale.
  val isCelebrating = uiState.unlockCelebration != null
  var wasCelebrating by remember { mutableStateOf(false) }
  val siteEnterAlpha = remember { Animatable(1f) }
  val siteEnterScale = remember { Animatable(1f) }
  val siteRevealShimmer = remember { Animatable(0f) }
  LaunchedEffect(isCelebrating) {
    if (isCelebrating) {
      wasCelebrating = true
    } else if (wasCelebrating) {
      wasCelebrating = false
      siteEnterAlpha.snapTo(0.08f)
      siteEnterScale.snapTo(0.93f)
      siteRevealShimmer.snapTo(0.01f)
      launch {
        siteEnterAlpha.animateTo(
          1f,
          animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        )
      }
      launch {
        siteEnterScale.animateTo(
          1f,
          animationSpec = spring(dampingRatio = 0.80f, stiffness = 260f),
        )
      }
      launch {
        siteRevealShimmer.animateTo(
          1f,
          animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        )
        siteRevealShimmer.snapTo(0f)
      }
    }
  }

  var backSwipeProgress by remember { mutableFloatStateOf(0f) }
  val canHandleBack = activeTab.canGoBack || uiState.tabs.size > 1

  PredictiveBackHandler(enabled = canHandleBack) { progress: Flow<BackEventCompat> ->
    try {
      progress.collect { event -> backSwipeProgress = event.progress }
      backSwipeProgress = 0f
      if (activeTab.canGoBack) {
        viewModel.requestGoBack(activeTab.id, webViewPool.peekBackUrl(activeTab.id))
      } else if (uiState.tabs.size > 1) {
        viewModel.closeTab(activeTab.id)
      }
    } catch (e: CancellationException) {
      backSwipeProgress = 0f
      throw e
    }
  }

  val submitAddress: () -> Unit = {
    val text = addressFieldValue.text
    focusManager.clearFocus()
    viewModel.onAddressSubmitted(text)
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      containerColor = MaterialTheme.colorScheme.background,
    ) { _ ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .graphicsLayer {
            val scale = 1f - (0.05f * backSwipeProgress)
            scaleX = scale
            scaleY = scale
          },
    ) {
      // Top address bar
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier =
          Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
              WindowInsets.statusBars.union(
                WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal),
              ),
            ),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          val pillBorderColor by
            animateColorAsState(
              targetValue =
                if (isAddressFocused) {
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                } else {
                  Color.Transparent
                },
              animationSpec = tween(durationMillis = 160),
              label = "address_border",
            )
          val pillBgColor by
            animateColorAsState(
              targetValue =
                if (isAddressFocused) {
                  MaterialTheme.colorScheme.surfaceVariant
                } else {
                  MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                },
              animationSpec = tween(durationMillis = 160),
              label = "address_bg",
            )

          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = pillBgColor,
              border = BorderStroke(1.2.dp, pillBorderColor),
              modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxSize().padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                val iconKind =
                  when {
                    isSiteLocked -> 0
                    activeTab.url == BrowserTabState.ABOUT_BLANK -> 1
                    else -> 2
                  }
                AnimatedContent(
                  targetState = iconKind,
                  transitionSpec = {
                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.82f, animationSpec = tween(150)))
                      .togetherWith(fadeOut(tween(110)))
                  },
                  label = "address_leading_icon",
                ) { kind ->
                  Icon(
                    imageVector =
                      when (kind) {
                        0 -> Icons.Rounded.Lock
                        1 -> Icons.Rounded.Search
                        else -> Icons.Rounded.Public
                      },
                    contentDescription =
                      if (kind == 0) stringResource(R.string.cd_site_locked) else null,
                    tint =
                      if (kind == 0) {
                        MaterialTheme.colorScheme.primary
                      } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                      },
                    modifier = Modifier.size(18.dp),
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                  modifier = Modifier.weight(1f),
                  contentAlignment = Alignment.CenterStart,
                ) {
                  if (addressFieldValue.text.isEmpty()) {
                    Text(
                      text = stringResource(R.string.address_placeholder),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  NoLearningTextInput {
                    BasicTextField(
                      value = addressFieldValue,
                      onValueChange = { addressFieldValue = it },
                      singleLine = true,
                      textStyle =
                        MaterialTheme.typography.bodyMedium.copy(
                          color = MaterialTheme.colorScheme.onSurface,
                        ),
                      cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                      keyboardOptions =
                        KeyboardOptions(
                          keyboardType = KeyboardType.Uri,
                          autoCorrectEnabled = false,
                          imeAction = ImeAction.Go,
                        ),
                      keyboardActions =
                        KeyboardActions(
                          onGo = { submitAddress() },
                          onDone = { submitAddress() },
                          onSearch = { submitAddress() },
                        ),
                      modifier =
                        Modifier
                          .fillMaxWidth()
                          .testTag("address_bar_input")
                          .onFocusChanged { focusState ->
                            val wasFocused = isAddressFocused
                            isAddressFocused = focusState.isFocused
                            if (focusState.isFocused && !wasFocused) {
                              val text = addressFieldValue.text
                              addressFieldValue =
                                addressFieldValue.copy(selection = TextRange(0, text.length))
                            } else if (!focusState.isFocused && wasFocused) {
                              val displayUrl =
                                if (activeTab.url == BrowserTabState.ABOUT_BLANK) {
                                  ""
                                } else {
                                  activeTab.url
                                }
                              addressFieldValue = TextFieldValue(displayUrl)
                            }
                          },
                    )
                  }
                }
                AnimatedVisibility(
                  visible = isAddressFocused && addressFieldValue.text.isNotEmpty(),
                  enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.8f, animationSpec = tween(140)),
                  exit = fadeOut(tween(110)) + scaleOut(targetScale = 0.8f, animationSpec = tween(110)),
                ) {
                  IconButton(
                    onClick = { addressFieldValue = TextFieldValue("") },
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("clear_address_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Close,
                      contentDescription = stringResource(R.string.cd_clear_address),
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }

          // Thin loading progress bar with smooth fade
          val animatedProgress by
            animateFloatAsState(
              targetValue = (activeTab.progress.coerceIn(0, 100) / 100f),
              animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
              label = "page_progress",
            )
          val progressAlpha by
            animateFloatAsState(
              targetValue = if (activeTab.isLoading) 1f else 0f,
              animationSpec = tween(durationMillis = 180),
              label = "progress_alpha",
            )
          Box(modifier = Modifier.fillMaxWidth().height(2.5.dp)) {
            HorizontalDivider(
              thickness = 1.dp,
              color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
              modifier = Modifier.align(Alignment.BottomCenter),
            )
            if (progressAlpha > 0.01f) {
              LinearProgressIndicator(
                progress = { animatedProgress },
                modifier =
                  Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = progressAlpha }
                    .testTag("loading_progress_bar"),
              )
            }
          }
        }
      }

      // Middle WebView content
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .graphicsLayer {
              alpha = tabTransitionAlpha.value * siteEnterAlpha.value
              scaleX = tabTransitionScale.value * siteEnterScale.value
              scaleY = tabTransitionScale.value * siteEnterScale.value
            },
      ) {
        AndroidView(
          factory = { ctx -> FrameLayout(ctx) },
          update = { container ->
            @Suppress("UNUSED_VARIABLE")
            val version = activeTab.rendererVersion
            val targetWebView = webViewPool.getOrCreate(activeTab.id)
            if (container.childCount != 1 || container.getChildAt(0) !== targetWebView) {
              container.removeAllViews()
              (targetWebView.parent as? ViewGroup)?.removeView(targetWebView)
              container.addView(
                targetWebView,
                FrameLayout.LayoutParams(
                  FrameLayout.LayoutParams.MATCH_PARENT,
                  FrameLayout.LayoutParams.MATCH_PARENT,
                ),
              )
            }
          },
          modifier = Modifier.fillMaxSize().testTag("browser_webview"),
        )

        // Real-browser start page with subtle ambient motion when tab is on about:blank.
        val startPageAlpha by
          animateFloatAsState(
            targetValue =
              if (activeTab.url == BrowserTabState.ABOUT_BLANK && !activeTab.isLoading) 1f else 0f,
            animationSpec = tween(durationMillis = 200),
            label = "start_page_alpha",
          )
        if (startPageAlpha > 0.01f) {
          Box(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = startPageAlpha }) {
            BlankCenterAmbientSurface(modifier = Modifier.fillMaxSize())
            BrowserStartPage(
              onNavigate = { input -> viewModel.onAddressSubmitted(input) },
              modifier = Modifier.fillMaxSize(),
            )
          }
        }

        val shimmerP = siteRevealShimmer.value
        if (shimmerP > 0f && shimmerP < 1f) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val fade = (1f - shimmerP).coerceIn(0f, 1f)
            val sweepStart = Offset(size.width * (shimmerP * 1.6f - 0.5f), 0f)
            val sweepEnd = Offset(sweepStart.x + size.width * 0.55f, size.height)
            drawRect(
              brush =
                Brush.linearGradient(
                  colors =
                    listOf(
                      Color.Transparent,
                      Color(0xFFFFB3C6).copy(alpha = 0.24f * fade),
                      Color(0xFFFFE5EC).copy(alpha = 0.30f * fade),
                      Color.Transparent,
                    ),
                  start = sweepStart,
                  end = sweepEnd,
                ),
            )
            drawRect(
              color = Color(0xFFE11D48).copy(alpha = 0.16f * fade * fade),
            )
          }
        }
      }

      // Bottom navigation bar
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier =
          Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
              WindowInsets.navigationBars
                .union(WindowInsets.ime)
                .union(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)),
            ),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
          )
          Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SpringIconButton(
              onClick = {
                viewModel.requestGoBack(activeTab.id, webViewPool.peekBackUrl(activeTab.id))
              },
              enabled = activeTab.canGoBack,
              testTag = "nav_back_button",
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
              )
            }

            SpringIconButton(
              onClick = {
                viewModel.requestGoForward(activeTab.id, webViewPool.peekForwardUrl(activeTab.id))
              },
              enabled = activeTab.canGoForward,
              testTag = "nav_forward_button",
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = stringResource(R.string.cd_forward),
              )
            }

            SpringIconButton(
              onClick = {
                if (activeTab.isLoading) {
                  webViewPool.getOrCreate(activeTab.id).stopLoading()
                } else {
                  viewModel.requestReload(
                    activeTab.id,
                    webViewPool.getCurrentWebViewUrl(activeTab.id),
                  )
                }
              },
              enabled = activeTab.url != BrowserTabState.ABOUT_BLANK || activeTab.isLoading,
              testTag = "nav_reload_button",
            ) {
              AnimatedContent(
                targetState = activeTab.isLoading,
                transitionSpec = {
                  (fadeIn(tween(140)) + scaleIn(initialScale = 0.8f, animationSpec = tween(140)))
                    .togetherWith(fadeOut(tween(110)))
                },
                label = "reload_stop_icon",
              ) { loading ->
                Icon(
                  imageVector = if (loading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                  contentDescription =
                    stringResource(
                      if (loading) R.string.cd_stop_loading else R.string.cd_reload,
                    ),
                )
              }
            }

            SpringIconButton(
              onClick = { viewModel.openTabsSheet() },
              testTag = "nav_tabs_button",
            ) {
              TabCountBadge(count = uiState.tabs.size)
            }

            Box {
              SpringIconButton(
                onClick = { menuExpanded = true },
                testTag = "nav_menu_button",
              ) {
                Icon(
                  imageVector = Icons.Rounded.MoreVert,
                  contentDescription = stringResource(R.string.cd_menu),
                )
              }

              DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
              ) {
                DropdownMenuItem(
                  text = {
                    Text(
                      stringResource(
                        if (isSiteLocked) R.string.menu_unlock_site else R.string.menu_lock_site,
                      ),
                    )
                  },
                  enabled = currentHost != null,
                  onClick = {
                    menuExpanded = false
                    viewModel.onMenuToggleSiteLock()
                  },
                  modifier = Modifier.testTag("menu_toggle_site_lock"),
                )
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.menu_change_pin)) },
                  onClick = {
                    menuExpanded = false
                    viewModel.onMenuChangePin()
                  },
                  modifier = Modifier.testTag("menu_change_pin"),
                )
              }
            }
          }
        }
      }
    }
    }

    uiState.unlockCelebration?.let { celebration ->
      UnlockCelebrationOverlay(
        celebration = celebration,
        onDismiss = { viewModel.dismissUnlockCelebration() },
      )
    }
  }

  if (uiState.isTabsSheetOpen) {
    TabsBottomSheet(
      tabs = uiState.tabs,
      activeTabId = uiState.activeTabId,
      lockedHosts = uiState.lockedHosts,
      onDismiss = { viewModel.closeTabsSheet() },
      onSelectTab = { viewModel.switchToTab(it) },
      onNewTab = { viewModel.openNewTab() },
      onCloseTab = { viewModel.closeTab(it) },
    )
  }

  uiState.pinDialog?.let { dialogState ->
    PinDialogHost(
      dialogState = dialogState,
      onDismiss = { viewModel.dismissPinDialog() },
      onUnlockSite = { viewModel.submitUnlockSitePin(it) },
      onCreatePin = { pin, confirm -> viewModel.submitCreatePin(pin, confirm) },
      onRemoveSiteLock = { viewModel.submitRemoveSiteLock(it) },
      onChangePin = { current, newPin, confirm ->
        viewModel.submitChangePin(current, newPin, confirm)
      },
    )
  }
}

@Composable
private fun BlankCenterAmbientSurface(modifier: Modifier = Modifier) {
  val bgColor = MaterialTheme.colorScheme.background
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary

  val infiniteTransition = rememberInfiniteTransition(label = "blank_ambient")
  val driftX by
    infiniteTransition.animateFloat(
      initialValue = 0.25f,
      targetValue = 0.75f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "drift_x",
    )
  val driftY by
    infiniteTransition.animateFloat(
      initialValue = 0.30f,
      targetValue = 0.68f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "drift_y",
    )
  val pulse by
    infiniteTransition.animateFloat(
      initialValue = 0.04f,
      targetValue = 0.09f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 4500, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )

  Canvas(modifier = modifier.background(bgColor)) {
    val radiusPrimary = size.minDimension * 0.55f
    val centerPrimary = Offset(size.width * driftX, size.height * driftY)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(primary.copy(alpha = pulse), Color.Transparent),
          center = centerPrimary,
          radius = radiusPrimary,
        ),
      center = centerPrimary,
      radius = radiusPrimary,
    )

    val radiusSecondary = size.minDimension * 0.45f
    val centerSecondary = Offset(size.width * (1f - driftX), size.height * (1f - driftY))
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(secondary.copy(alpha = pulse * 0.75f), Color.Transparent),
          center = centerSecondary,
          radius = radiusSecondary,
        ),
      center = centerSecondary,
      radius = radiusSecondary,
    )
  }
}

@Composable
private fun SpringIconButton(
  onClick: () -> Unit,
  enabled: Boolean = true,
  testTag: String,
  content: @Composable () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.86f else 1f,
      animationSpec =
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
      label = "btn_press_scale",
    )

  IconButton(
    onClick = onClick,
    enabled = enabled,
    interactionSource = interactionSource,
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .testTag(testTag),
  ) {
    content()
  }
}

@Composable
private fun TabCountBadge(count: Int) {
  val label = if (count > 99) "99+" else count.toString()
  val tint = LocalContentColor.current
  val bounceScale = remember { Animatable(1f) }

  LaunchedEffect(count) {
    bounceScale.snapTo(1.2f)
    bounceScale.animateTo(
      1f,
      animationSpec =
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
    )
  }

  Surface(
    shape = RoundedCornerShape(6.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.8.dp, tint),
    modifier =
      Modifier.size(22.dp).graphicsLayer {
        scaleX = bounceScale.value
        scaleY = bounceScale.value
      },
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        color = tint,
        fontSize = if (count > 9) 10.sp else 12.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 12.sp,
        maxLines = 1,
      )
    }
  }
}
