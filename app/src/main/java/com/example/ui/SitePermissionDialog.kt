package com.example.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PermDeviceInformation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R

@Composable
fun SitePermissionDialog(
  host: String,
  needsCamera: Boolean,
  needsMic: Boolean,
  onAllow: () -> Unit,
  onDeny: () -> Unit,
) {
  val capabilityLabel =
    when {
      needsCamera && needsMic -> stringResource(R.string.permission_camera_and_microphone)
      needsCamera -> stringResource(R.string.permission_camera)
      else -> stringResource(R.string.permission_microphone)
    }

  AlertDialog(
    onDismissRequest = onDeny,
    icon = {
      Icon(
        imageVector = Icons.Rounded.PermDeviceInformation,
        contentDescription = null,
      )
    },
    title = { Text(text = stringResource(R.string.permission_site_title)) },
    text = { Text(text = stringResource(R.string.permission_site_message, host, capabilityLabel)) },
    confirmButton = {
      TextButton(
        onClick = onAllow,
        modifier = Modifier.testTag("site_permission_allow_button"),
      ) {
        Text(stringResource(R.string.permission_allow))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDeny,
        modifier = Modifier.testTag("site_permission_deny_button"),
      ) {
        Text(stringResource(R.string.permission_deny))
      }
    },
  )
}
