package com.example.ui

import android.os.Build
import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputMethodRequest

/**
 * Wraps Compose text fields so IME keyboards do not store suggestions or learn from typed input.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NoLearningTextInput(content: @Composable () -> Unit) {
  InterceptPlatformTextInput(
    interceptor = { request, nextHandler ->
      val modifiedRequest =
        PlatformTextInputMethodRequest { outAttributes ->
          val inputConnection = request.createInputConnection(outAttributes)
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            outAttributes.imeOptions =
              outAttributes.imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
          }
          outAttributes.inputType =
            (outAttributes.inputType or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) and
              InputType.TYPE_TEXT_FLAG_AUTO_CORRECT.inv()
          inputConnection
        }
      nextHandler.startInputMethod(modifiedRequest)
    },
    content = content,
  )
}
