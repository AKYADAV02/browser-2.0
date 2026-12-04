package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import kotlinx.coroutines.launch

private data class StartShortcut(
  val label: String,
  val url: String,
  val icon: ImageVector,
  val tint: Color,
)

private val DefaultShortcuts =
  listOf(
    StartShortcut("Google", "https://www.google.com", Icons.Rounded.Search, Color(0xFF4285F4)),
    StartShortcut("YouTube", "https://m.youtube.com", Icons.Rounded.PlayArrow, Color(0xFFEF4444)),
    StartShortcut("Wikipedia", "https://en.wikipedia.org", Icons.Rounded.MenuBook, Color(0xFF64748B)),
    StartShortcut("GitHub", "https://github.com", Icons.Rounded.Code, Color(0xFF6366F1)),
    StartShortcut("Reddit", "https://www.reddit.com", Icons.Rounded.Forum, Color(0xFFF97316)),
    StartShortcut("DuckDuckGo", "https://duckduckgo.com", Icons.Rounded.Security, Color(0xFFEA580C)),
    StartShortcut("Maps", "https://maps.google.com", Icons.Rounded.Map, Color(0xFF10B981)),
    StartShortcut("News", "https://news.google.com", Icons.Rounded.Newspaper, Color(0xFF0EA5E9)),
  )

@Composable
fun BrowserStartPage(
  onNavigate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var query by remember { mutableStateOf("") }
  val focusManager = LocalFocusManager.current
  val entranceAlpha = remember { Animatable(0f) }
  val entranceOffsetY = remember { Animatable(18f) }

  LaunchedEffect(Unit) {
    launch {
      entranceAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
    }
    launch {
      entranceOffsetY.animateTo(0f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
    }
  }

  val submitQuery: () -> Unit = {
    val trimmed = query.trim()
    if (trimmed.isNotEmpty()) {
      focusManager.clearFocus()
      onNavigate(trimmed)
    }
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 28.dp)
        .graphicsLayer {
          alpha = entranceAlpha.value
          translationY = entranceOffsetY.value
        },
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.size(76.dp).testTag("start_page_logo"),
      ) {
        Image(
          painter = painterResource(id = R.drawable.veil_icon_fg),
          contentDescription = stringResource(R.string.app_name),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(22.dp))

      // Start page search box
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().height(54.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxSize().padding(start = 18.dp, end = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
          Box(
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (query.isEmpty()) {
              Text(
                text = stringResource(R.string.address_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            NoLearningTextInput {
              BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle =
                  MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                  ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions =
                  KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Search,
                  ),
                keyboardActions =
                  KeyboardActions(
                    onSearch = { submitQuery() },
                    onGo = { submitQuery() },
                    onDone = { submitQuery() },
                  ),
                modifier = Modifier.fillMaxWidth().testTag("start_page_search_input"),
              )
            }
          }
          AnimatedVisibility(
            visible = query.isNotBlank(),
            enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.8f, animationSpec = tween(140)),
            exit = fadeOut(tween(110)) + scaleOut(targetScale = 0.8f, animationSpec = tween(110)),
          ) {
            IconButton(
              onClick = submitQuery,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("start_page_go_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = stringResource(R.string.cd_start_search_go),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      // Static quick-access shortcuts grid (2 rows x 4 columns)
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        DefaultShortcuts.chunked(4).forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            rowItems.forEach { item ->
              ShortcutTile(
                shortcut = item,
                onClick = { onNavigate(item.url) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ShortcutTile(
  shortcut: StartShortcut,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 8.dp, horizontal = 4.dp)
        .testTag("shortcut_${shortcut.label.lowercase()}"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = shortcut.tint.copy(alpha = 0.14f),
      border = BorderStroke(1.dp, shortcut.tint.copy(alpha = 0.25f)),
      modifier = Modifier.size(52.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = shortcut.icon,
          contentDescription = shortcut.label,
          tint = shortcut.tint,
          modifier = Modifier.size(24.dp),
        )
      }
    }
    Text(
      text = shortcut.label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}
