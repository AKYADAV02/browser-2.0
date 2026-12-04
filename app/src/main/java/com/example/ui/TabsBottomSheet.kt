package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.browser.BrowserTabState
import com.example.security.UrlHostMatcher

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabsBottomSheet(
  tabs: List<BrowserTabState>,
  activeTabId: String,
  lockedHosts: Set<String>,
  onDismiss: () -> Unit,
  onSelectTab: (String) -> Unit,
  onNewTab: () -> Unit,
  onCloseTab: (String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.tabs_title, tabs.size),
          style = MaterialTheme.typography.titleMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { onCloseTab(activeTabId) },
            modifier = Modifier.testTag("close_current_tab_button"),
          ) {
            Text(stringResource(R.string.close_current_tab))
          }
          FilledTonalButton(
            onClick = onNewTab,
            modifier = Modifier.testTag("new_tab_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.new_tab))
          }
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(items = tabs, key = { it.id }) { tab ->
          val isActive = tab.id == activeTabId
          val isLocked = UrlHostMatcher.findMatchingLockedHost(tab.url, lockedHosts) != null
          val displayTitle =
            when {
              tab.title.isNotBlank() -> tab.title
              tab.url == BrowserTabState.ABOUT_BLANK -> stringResource(R.string.new_tab)
              else -> UrlHostMatcher.extractNormalizedHost(tab.url) ?: tab.url
            }
          val displaySubtitle =
            if (tab.url == BrowserTabState.ABOUT_BLANK) {
              stringResource(R.string.empty_page_title)
            } else {
              tab.url
            }

          val containerColor by
            animateColorAsState(
              targetValue =
                if (isActive) {
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                  MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                },
              animationSpec = tween(durationMillis = 160),
              label = "tab_card_bg",
            )

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = containerColor,
            border =
              if (isActive) {
                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
              } else {
                null
              },
            modifier =
              Modifier
                .fillMaxWidth()
                .animateItem()
                .clickable { onSelectTab(tab.id) }
                .testTag("tab_item_${tab.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.Language,
                contentDescription =
                  if (isLocked) stringResource(R.string.cd_site_locked) else null,
                tint =
                  if (isLocked) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = displayTitle,
                  style = MaterialTheme.typography.bodyLarge,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = displaySubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(
                onClick = { onCloseTab(tab.id) },
                modifier = Modifier.size(48.dp).testTag("close_tab_${tab.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.cd_close_tab),
                )
              }
            }
          }
        }
      }
    }
  }
}
