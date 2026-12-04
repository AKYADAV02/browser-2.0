package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.browser.PinDialogState

@Composable
fun PinDialogHost(
  dialogState: PinDialogState,
  onDismiss: () -> Unit,
  onUnlockSite: (String) -> Unit,
  onCreatePin: (String, String) -> Unit,
  onRemoveSiteLock: (String) -> Unit,
  onChangePin: (String, String, String) -> Unit,
) {
  when (dialogState) {
    is PinDialogState.UnlockSite ->
      SinglePinVerificationDialog(
        title = stringResource(R.string.pin_enter_title),
        subtitle = stringResource(R.string.pin_enter_subtitle, dialogState.lockedHost),
        confirmLabel = stringResource(R.string.action_unlock),
        pinLabel = stringResource(R.string.pin_label),
        errorText = dialogState.errorText,
        lockoutRemainingSeconds = dialogState.lockoutRemainingSeconds,
        onDismiss = onDismiss,
        onSubmit = onUnlockSite,
      )

    is PinDialogState.RemoveSiteLock ->
      SinglePinVerificationDialog(
        title = stringResource(R.string.pin_remove_title),
        subtitle = stringResource(R.string.pin_remove_subtitle, dialogState.hostToUnlock),
        confirmLabel = stringResource(R.string.action_confirm),
        pinLabel = stringResource(R.string.pin_current_label),
        errorText = dialogState.errorText,
        lockoutRemainingSeconds = dialogState.lockoutRemainingSeconds,
        onDismiss = onDismiss,
        onSubmit = onRemoveSiteLock,
      )

    is PinDialogState.CreatePinAndLock ->
      CreatePinDialog(
        subtitle = stringResource(R.string.pin_create_subtitle, dialogState.hostToLock),
        errorText = dialogState.errorText,
        onDismiss = onDismiss,
        onSubmit = onCreatePin,
      )

    is PinDialogState.CreatePinOnly ->
      CreatePinDialog(
        subtitle = stringResource(R.string.pin_create_only_subtitle),
        errorText = dialogState.errorText,
        onDismiss = onDismiss,
        onSubmit = onCreatePin,
      )

    is PinDialogState.ChangePin ->
      ChangePinDialog(
        errorText = dialogState.errorText,
        lockoutRemainingSeconds = dialogState.lockoutRemainingSeconds,
        onDismiss = onDismiss,
        onSubmit = onChangePin,
      )
  }
}

@Composable
private fun SinglePinVerificationDialog(
  title: String,
  subtitle: String,
  confirmLabel: String,
  pinLabel: String,
  errorText: String?,
  lockoutRemainingSeconds: Int,
  onDismiss: () -> Unit,
  onSubmit: (String) -> Unit,
) {
  var pin by remember { mutableStateOf("") }
  val isLockedOut = lockoutRemainingSeconds > 0

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(imageVector = Icons.Rounded.Lock, contentDescription = null) },
    title = { Text(text = title) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        PinInputField(
          value = pin,
          onValueChange = { pin = it },
          label = pinLabel,
          enabled = !isLockedOut,
          imeAction = ImeAction.Done,
          onImeAction = { if (!isLockedOut && pin.isNotEmpty()) onSubmit(pin) },
          modifier = Modifier.fillMaxWidth().testTag("pin_input"),
        )
        if (isLockedOut) {
          Text(
            text = stringResource(R.string.error_pin_locked_out, lockoutRemainingSeconds),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        } else if (!errorText.isNullOrBlank()) {
          Text(
            text = errorText,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onSubmit(pin) },
        enabled = !isLockedOut && pin.isNotEmpty(),
        modifier = Modifier.testTag("pin_confirm_button"),
      ) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("pin_cancel_button"),
      ) {
        Text(stringResource(R.string.action_cancel))
      }
    },
  )
}

@Composable
private fun CreatePinDialog(
  subtitle: String,
  errorText: String?,
  onDismiss: () -> Unit,
  onSubmit: (String, String) -> Unit,
) {
  var pin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(imageVector = Icons.Rounded.Lock, contentDescription = null) },
    title = { Text(text = stringResource(R.string.pin_create_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        PinInputField(
          value = pin,
          onValueChange = { pin = it },
          label = stringResource(R.string.pin_label),
          enabled = true,
          imeAction = ImeAction.Next,
          onImeAction = {},
          modifier = Modifier.fillMaxWidth().testTag("create_pin_input"),
        )
        PinInputField(
          value = confirmPin,
          onValueChange = { confirmPin = it },
          label = stringResource(R.string.pin_confirm_label),
          enabled = true,
          imeAction = ImeAction.Done,
          onImeAction = { onSubmit(pin, confirmPin) },
          modifier = Modifier.fillMaxWidth().testTag("confirm_pin_input"),
        )
        if (!errorText.isNullOrBlank()) {
          Text(
            text = errorText,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onSubmit(pin, confirmPin) },
        modifier = Modifier.testTag("pin_save_button"),
      ) {
        Text(stringResource(R.string.action_save))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("pin_cancel_button"),
      ) {
        Text(stringResource(R.string.action_cancel))
      }
    },
  )
}

@Composable
private fun ChangePinDialog(
  errorText: String?,
  lockoutRemainingSeconds: Int,
  onDismiss: () -> Unit,
  onSubmit: (String, String, String) -> Unit,
) {
  var currentPin by remember { mutableStateOf("") }
  var newPin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }
  val isLockedOut = lockoutRemainingSeconds > 0

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(imageVector = Icons.Rounded.Lock, contentDescription = null) },
    title = { Text(text = stringResource(R.string.pin_change_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = stringResource(R.string.pin_change_subtitle),
          style = MaterialTheme.typography.bodyMedium,
        )
        PinInputField(
          value = currentPin,
          onValueChange = { currentPin = it },
          label = stringResource(R.string.pin_current_label),
          enabled = !isLockedOut,
          imeAction = ImeAction.Next,
          onImeAction = {},
          modifier = Modifier.fillMaxWidth().testTag("current_pin_input"),
        )
        PinInputField(
          value = newPin,
          onValueChange = { newPin = it },
          label = stringResource(R.string.pin_new_label),
          enabled = !isLockedOut,
          imeAction = ImeAction.Next,
          onImeAction = {},
          modifier = Modifier.fillMaxWidth().testTag("new_pin_input"),
        )
        PinInputField(
          value = confirmPin,
          onValueChange = { confirmPin = it },
          label = stringResource(R.string.pin_confirm_label),
          enabled = !isLockedOut,
          imeAction = ImeAction.Done,
          onImeAction = { if (!isLockedOut) onSubmit(currentPin, newPin, confirmPin) },
          modifier = Modifier.fillMaxWidth().testTag("confirm_new_pin_input"),
        )
        if (isLockedOut) {
          Text(
            text = stringResource(R.string.error_pin_locked_out, lockoutRemainingSeconds),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 2.dp),
          )
        } else if (!errorText.isNullOrBlank()) {
          Text(
            text = errorText,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 2.dp),
          )
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onSubmit(currentPin, newPin, confirmPin) },
        enabled = !isLockedOut && currentPin.isNotEmpty(),
        modifier = Modifier.testTag("pin_save_button"),
      ) {
        Text(stringResource(R.string.action_save))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("pin_cancel_button"),
      ) {
        Text(stringResource(R.string.action_cancel))
      }
    },
  )
}

@Composable
private fun PinInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  enabled: Boolean,
  imeAction: ImeAction,
  onImeAction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var visible by remember { mutableStateOf(false) }

  NoLearningTextInput {
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      label = { Text(label) },
      singleLine = true,
      enabled = enabled,
      visualTransformation =
        if (visible) VisualTransformation.None else PasswordVisualTransformation(),
      keyboardOptions =
        KeyboardOptions(
          keyboardType = KeyboardType.Password,
          autoCorrectEnabled = false,
          imeAction = imeAction,
        ),
      keyboardActions =
        KeyboardActions(
          onDone = { onImeAction() },
        ),
      trailingIcon = {
        IconButton(onClick = { visible = !visible }) {
          Icon(
            imageVector =
              if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
            contentDescription = stringResource(R.string.cd_toggle_pin_visibility),
          )
        }
      },
      modifier = modifier,
    )
  }
}
