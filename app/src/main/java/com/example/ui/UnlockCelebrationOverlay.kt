package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.browser.UnlockCelebrationState
import com.example.security.UnlockComboPicker
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private data class HeartFlowerTheme(
  val backdropTop: Color,
  val backdropBottom: Color,
  val cardColor: Color,
  val cardBorder: Color,
  val textColor: Color,
  val buttonTextColor: Color,
  val heartPrimary: Color,
  val heartSecondary: Color,
  val heartHighlight: Color,
  val flowerPrimary: Color,
  val flowerSecondary: Color,
  val flowerCenter: Color,
  val leaf: Color,
  val sparkle: Color,
)

private data class ProceduralParticle(
  val xFrac: Float,
  val yFrac: Float,
  val sizeScale: Float,
  val speed: Float,
  val phase: Float,
  val swayAmp: Float,
  val tiltOffset: Float,
  val kind: Int,
)

private data class ProceduralSceneConfig(
  val theme: HeartFlowerTheme,
  val choreography: Int,
  val ambientLayer: Int,
  val medallionStyle: Int,
  val petalCount: Int,
  val spinDir: Float,
  val speedMultiplier: Float,
  val swayAmplitude: Float,
  val glowCenterOffset: Offset,
  val particles: List<ProceduralParticle>,
  val ambientParticles: List<ProceduralParticle>,
)

private fun Float.wrapHue(): Float = ((this % 360f) + 360f) % 360f

private fun Random.nextRange(min: Float, max: Float): Float = min + nextFloat() * (max - min)

private fun buildProceduralConfig(
  choreographyIndex: Int,
  seed: Long,
): ProceduralSceneConfig {
  val rng = Random(seed)

  // Romantic dark backdrop hues: indigo-violet, plum, burgundy, rosewood, midnight berry
  val darkBaseHue = rng.nextRange(250f, 375f).wrapHue()
  val darkBottomHue = (darkBaseHue + rng.nextRange(12f, 34f)).wrapHue()
  val backdropTop =
    Color.hsl(
      hue = darkBaseHue,
      saturation = rng.nextRange(0.40f, 0.62f),
      lightness = rng.nextRange(0.08f, 0.13f),
    )
  val backdropBottom =
    Color.hsl(
      hue = darkBottomHue,
      saturation = rng.nextRange(0.45f, 0.68f),
      lightness = rng.nextRange(0.13f, 0.19f),
    )
  val cardColor =
    Color.hsl(
      hue = (darkBaseHue + 8f).wrapHue(),
      saturation = rng.nextRange(0.42f, 0.58f),
      lightness = rng.nextRange(0.12f, 0.17f),
    )

  // Glowing romantic hearts: ruby, rose, sakura pink, coral-peach, magenta, berry
  val heartHue = rng.nextRange(312f, 378f).wrapHue()
  val heartSecondaryHue = (heartHue + rng.nextRange(-22f, 24f)).wrapHue()
  val heartPrimary =
    Color.hsl(
      hue = heartHue,
      saturation = rng.nextRange(0.80f, 0.96f),
      lightness = rng.nextRange(0.56f, 0.66f),
    )
  val heartSecondary =
    Color.hsl(
      hue = heartSecondaryHue,
      saturation = rng.nextRange(0.75f, 0.94f),
      lightness = rng.nextRange(0.68f, 0.78f),
    )
  val heartHighlight =
    Color.hsl(
      hue = heartHue,
      saturation = rng.nextRange(0.70f, 1.0f),
      lightness = rng.nextRange(0.88f, 0.96f),
    )

  // Flower palette: either sister rose/lilac or luminous contrasting marigold/sky/orchid
  val flowerHueOptions =
    listOf(
      (heartHue + rng.nextRange(18f, 45f)).wrapHue(),
      (heartHue - rng.nextRange(25f, 60f)).wrapHue(),
      rng.nextRange(32f, 52f),   // warm marigold / sunflower gold
      rng.nextRange(190f, 215f), // sky lotus
      rng.nextRange(270f, 310f), // lavender / orchid
    )
  val flowerHue = flowerHueOptions[rng.nextInt(flowerHueOptions.size)]
  val flowerPrimary =
    Color.hsl(
      hue = flowerHue,
      saturation = rng.nextRange(0.76f, 0.95f),
      lightness = rng.nextRange(0.58f, 0.70f),
    )
  val flowerSecondary =
    Color.hsl(
      hue = (flowerHue + rng.nextRange(-18f, 18f)).wrapHue(),
      saturation = rng.nextRange(0.70f, 0.92f),
      lightness = rng.nextRange(0.74f, 0.85f),
    )
  val flowerCenter =
    Color.hsl(
      hue = rng.nextRange(42f, 56f),
      saturation = rng.nextRange(0.88f, 1.0f),
      lightness = rng.nextRange(0.70f, 0.84f),
    )
  val leaf =
    Color.hsl(
      hue = rng.nextRange(142f, 168f),
      saturation = rng.nextRange(0.60f, 0.82f),
      lightness = rng.nextRange(0.50f, 0.64f),
    )
  val sparkle =
    Color.hsl(
      hue = rng.nextRange(38f, 60f),
      saturation = rng.nextRange(0.85f, 1.0f),
      lightness = rng.nextRange(0.80f, 0.92f),
    )

  val theme =
    HeartFlowerTheme(
      backdropTop = backdropTop,
      backdropBottom = backdropBottom,
      cardColor = cardColor,
      cardBorder = heartSecondary,
      textColor = Color.hsl(heartHue, 0.35f, 0.96f),
      buttonTextColor = Color.White,
      heartPrimary = heartPrimary,
      heartSecondary = heartSecondary,
      heartHighlight = heartHighlight,
      flowerPrimary = flowerPrimary,
      flowerSecondary = flowerSecondary,
      flowerCenter = flowerCenter,
      leaf = leaf,
      sparkle = sparkle,
    )

  val particleCount = rng.nextInt(26, 39)
  val particles =
    List(particleCount) { idx ->
      ProceduralParticle(
        xFrac = rng.nextRange(0.05f, 0.95f),
        yFrac = rng.nextRange(0.06f, 0.94f),
        sizeScale = rng.nextRange(0.74f, 1.38f),
        speed = rng.nextRange(0.62f, 1.32f),
        phase = rng.nextRange(0f, 1f),
        swayAmp = rng.nextRange(0.55f, 1.45f),
        tiltOffset = rng.nextRange(-28f, 28f),
        kind = idx % 4,
      )
    }

  val ambientParticles =
    List(22) { idx ->
      ProceduralParticle(
        xFrac = rng.nextRange(0.04f, 0.96f),
        yFrac = rng.nextRange(0.05f, 0.92f),
        sizeScale = rng.nextRange(0.60f, 1.25f),
        speed = rng.nextRange(0.45f, 1.15f),
        phase = rng.nextRange(0f, 1f),
        swayAmp = rng.nextRange(0.6f, 1.4f),
        tiltOffset = rng.nextRange(-20f, 20f),
        kind = idx % 3,
      )
    }

  val safeChoreo =
    ((choreographyIndex % UnlockComboPicker.CHOREOGRAPHY_COUNT) +
      UnlockComboPicker.CHOREOGRAPHY_COUNT) % UnlockComboPicker.CHOREOGRAPHY_COUNT

  return ProceduralSceneConfig(
    theme = theme,
    choreography = safeChoreo,
    ambientLayer = rng.nextInt(7),
    medallionStyle = rng.nextInt(7),
    petalCount = rng.nextInt(5, 10),
    spinDir = if (rng.nextBoolean()) 1f else -1f,
    speedMultiplier = rng.nextRange(0.84f, 1.24f),
    swayAmplitude = rng.nextRange(0.75f, 1.35f),
    glowCenterOffset = Offset(rng.nextRange(-0.12f, 0.12f), rng.nextRange(-0.10f, 0.08f)),
    particles = particles,
    ambientParticles = ambientParticles,
  )
}

@Composable
fun UnlockCelebrationOverlay(
  celebration: UnlockCelebrationState,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val config =
    remember(celebration.id, celebration.choreographyIndex, celebration.seed) {
      buildProceduralConfig(celebration.choreographyIndex, celebration.seed)
    }
  val theme = config.theme

  val hasMessage = !celebration.message.isNullOrBlank()
  val teddyIntroProgress = remember(celebration.id) { Animatable(0f) }
  val messageRevealProgress = remember(celebration.id) { Animatable(0f) }
  val exitProgress = remember(celebration.id) { Animatable(0f) }
  var elapsedSeconds by remember(celebration.id) { mutableFloatStateOf(0f) }
  var isTeddyIntroFinished by remember(celebration.id) { mutableStateOf(false) }
  var isDismissing by remember(celebration.id) { mutableStateOf(false) }
  val coroutineScope = rememberCoroutineScope()

  val triggerContinueToSite: () -> Unit =
    remember(celebration.id) {
      {
        if (!isDismissing) {
          isDismissing = true
          coroutineScope.launch {
            exitProgress.animateTo(
              1f,
              animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            )
            onDismiss()
          }
        }
      }
    }

  BackHandler(enabled = true) { triggerContinueToSite() }

  LaunchedEffect(celebration.id, hasMessage) {
    val introJob =
      launch {
        teddyIntroProgress.animateTo(
          1f,
          animationSpec = tween(durationMillis = 3000, easing = LinearEasing),
        )
        isTeddyIntroFinished = true
        if (!hasMessage && !isDismissing) {
          // 30-minute message cooldown active: dismiss directly at peak full-screen heart bloom
          // so BrowserScreen dissolves seamlessly into the website with rose-gold shimmer.
          isDismissing = true
          onDismiss()
        }
      }
    if (hasMessage) {
      launch {
        // Begin revealing the message screen right as the full-screen heart pop-up peaks (~2.70s)
        kotlinx.coroutines.delay(2700L)
        messageRevealProgress.animateTo(
          1f,
          animationSpec = spring(dampingRatio = 0.76f, stiffness = 240f),
        )
      }
      val startNanos = withFrameNanos { it }
      while (isActive) {
        withFrameNanos { frameNanos ->
          elapsedSeconds = ((frameNanos - startNanos) / 1_000_000_000f).coerceAtLeast(0f)
        }
      }
    }
    introJob.join()
  }

  val k = teddyIntroProgress.value
  val t = ((elapsedSeconds - 2.70f).coerceAtLeast(0f) / 2.2f) * config.speedMultiplier
  val idle = ((elapsedSeconds - 2.70f).coerceAtLeast(0f) / 1.5f) * config.speedMultiplier
  val teddyStageFadeOut =
    if (!hasMessage) {
      0f
    } else if (isTeddyIntroFinished) {
      1f
    } else {
      ((k - 0.89f) / 0.11f).coerceIn(0f, 1f)
    }
  val teddyStageAlpha = 1f - teddyStageFadeOut
  val msgAlpha = if (hasMessage) messageRevealProgress.value.coerceIn(0f, 1f) else 0f
  val overallAlpha = 1f - exitProgress.value
  val cardScale =
    (0.80f + 0.20f * messageRevealProgress.value) * (1f + 0.06f * exitProgress.value)
  val cdOverlay = stringResource(R.string.cd_unlock_celebration)
  val greetingText = stringResource(R.string.teddy_greeting_hi)
  val textMeasurer = rememberTextMeasurer()

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .semantics { contentDescription = cdOverlay }
        .testTag("unlock_celebration_overlay")
        .graphicsLayer { alpha = overallAlpha }
        .background(
          if (hasMessage) {
            Brush.verticalGradient(
              colors =
                listOf(
                  theme.backdropTop.copy(alpha = 0.94f),
                  theme.backdropBottom.copy(alpha = 0.96f),
                ),
            )
          } else {
            Brush.verticalGradient(colors = listOf(Color.Black, Color.Black))
          },
        ),
  ) {
    // Full-screen Canvas: 5s pure black teddy + flying kiss + full-screen heart pop-up -> dark floral hearts scene.
    Canvas(modifier = Modifier.fillMaxSize()) {
      if (hasMessage && msgAlpha > 0.01f) {
        drawProceduralScene(
          config = config,
          t = t,
          idle = idle,
          enter = msgAlpha,
        )
      }
      if (teddyStageAlpha > 0.01f) {
        drawRect(color = Color.Black.copy(alpha = teddyStageAlpha))
        drawSweetTeddyKissFinale(
          theme = theme,
          teddyVariant = celebration.teddyVariant,
          k = k,
          stageAlpha = teddyStageAlpha,
          greetingText = greetingText,
          textMeasurer = textMeasurer,
        )
      }
    }

    // Center flash pop-up message card with procedurally chosen cute heart & flower medallion.
    if (hasMessage && msgAlpha > 0.01f) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier =
          Modifier
            .align(Alignment.Center)
            .padding(horizontal = 24.dp)
            .padding(bottom = 52.dp)
            .widthIn(max = 420.dp)
            .graphicsLayer {
              alpha = msgAlpha
              scaleX = cardScale
              scaleY = cardScale
              translationY = (1f - messageRevealProgress.value) * 32f
            },
      ) {
      Canvas(modifier = Modifier.size(168.dp)) {
        drawMedallion(
          config = config,
          idle = idle,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Surface(
        shape = RoundedCornerShape(28.dp),
        color = theme.cardColor.copy(alpha = 0.92f),
        border = BorderStroke(1.6.dp, theme.cardBorder.copy(alpha = 0.78f)),
        shadowElevation = 14.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = celebration.message.orEmpty(),
            style =
              MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp,
                lineHeight = 27.sp,
              ),
            color = theme.textColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("unlock_celebration_message"),
          )
        }
      }
      }
    }

    // Bottom Continue button directly opens the site in classy style (no teddy animation after Continue).
    val cdContinue = stringResource(R.string.cd_continue_to_site)
    if (msgAlpha > 0.01f) {
      Box(
        modifier =
          Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .windowInsetsPadding(
              WindowInsets.navigationBars.union(
                WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal),
              ),
            )
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .graphicsLayer {
              alpha = msgAlpha
              translationY = (1f - messageRevealProgress.value) * 36f
            },
        contentAlignment = Alignment.Center,
      ) {
        Button(
          onClick = triggerContinueToSite,
          shape = RoundedCornerShape(999.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = theme.heartPrimary,
              contentColor = theme.buttonTextColor,
            ),
          border = BorderStroke(1.5.dp, theme.heartHighlight.copy(alpha = 0.55f)),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
          contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
          modifier =
            Modifier
              .widthIn(min = 210.dp, max = 340.dp)
              .heightIn(min = 52.dp)
              .semantics { contentDescription = cdContinue }
              .testTag("unlock_continue_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = stringResource(R.string.action_continue),
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 16.sp,
                ),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

private fun DrawScope.drawMedallion(
  config: ProceduralSceneConfig,
  idle: Float,
) {
  val theme = config.theme
  val center = Offset(size.width / 2f, size.height * 0.56f)
  val unit = size.minDimension * 0.27f
  val pulse = 1f + 0.09f * abs(sin(idle * 2f * PI).toFloat())
  val sway = sin(idle * 2f * PI).toFloat() * 7f * config.spinDir
  val floatY = -abs(sin(idle * 2f * PI).toFloat()) * unit * 0.16f
  val petals = config.petalCount

  when (config.medallionStyle) {
    0 -> {
      // Big glowing heart cradled by twin blossoms & fluttering mini-hearts
      drawCuteFlower(
        center = Offset(center.x - unit * 1.15f, center.y + unit * 0.12f),
        radius = unit * 0.44f,
        petalColor = theme.flowerSecondary,
        innerColor = theme.flowerPrimary,
        centerColor = theme.flowerCenter,
        petalCount = petals,
        rotationDegrees = -idle * 45f * config.spinDir,
      )
      drawCuteFlower(
        center = Offset(center.x + unit * 1.15f, center.y + unit * 0.12f),
        radius = unit * 0.44f,
        petalColor = theme.flowerPrimary,
        innerColor = theme.flowerSecondary,
        centerColor = theme.flowerCenter,
        petalCount = petals,
        rotationDegrees = idle * 45f * config.spinDir,
      )
      drawGlowingHeart(
        center = Offset(center.x, center.y + floatY),
        radius = unit * 0.98f * pulse,
        primary = theme.heartPrimary,
        highlight = theme.heartHighlight,
        tiltDegrees = sway * 0.6f,
      )
      drawGlowingHeart(
        center = Offset(center.x - unit * 0.78f, center.y - unit * 0.78f + floatY),
        radius = unit * 0.28f,
        primary = theme.heartSecondary,
        highlight = theme.heartHighlight,
        tiltDegrees = -18f,
      )
      drawGlowingHeart(
        center = Offset(center.x + unit * 0.78f, center.y - unit * 0.78f + floatY),
        radius = unit * 0.28f,
        primary = theme.heartSecondary,
        highlight = theme.heartHighlight,
        tiltDegrees = 18f,
      )
    }

    1 -> {
      // Twin leaning hearts sharing a blooming center flower
      drawGlowingHeart(
        center = Offset(center.x - unit * 0.64f, center.y + floatY * 0.6f),
        radius = unit * 0.72f * pulse,
        primary = theme.heartPrimary,
        highlight = theme.heartHighlight,
        tiltDegrees = -14f + sway * 0.4f,
      )
      drawGlowingHeart(
        center = Offset(center.x + unit * 0.64f, center.y + floatY * 0.6f),
        radius = unit * 0.72f * pulse,
        primary = theme.heartSecondary,
        highlight = theme.heartHighlight,
        tiltDegrees = 14f - sway * 0.4f,
      )
      drawCuteFlower(
        center = Offset(center.x, center.y - unit * 0.98f + floatY),
        radius = unit * 0.50f,
        petalColor = theme.flowerPrimary,
        innerColor = theme.flowerSecondary,
        centerColor = theme.flowerCenter,
        petalCount = petals,
        rotationDegrees = idle * 60f * config.spinDir,
      )
    }

    2 -> {
      // Nested triple heart wearing a 3-flower crown
      drawGlowingHeart(
        center = Offset(center.x, center.y + unit * 0.08f + floatY),
        radius = unit * 1.06f * pulse,
        primary = theme.heartSecondary,
        highlight = theme.heartHighlight,
        tiltDegrees = sway * 0.4f,
      )
      drawGlowingHeart(
        center = Offset(center.x, center.y + unit * 0.14f + floatY),
        radius = unit * 0.64f * pulse,
        primary = theme.heartPrimary,
        highlight = theme.heartHighlight,
        tiltDegrees = sway * 0.4f,
      )
      listOf(-0.62f, 0f, 0.62f).forEachIndexed { idx, xOff ->
        val yOff = if (idx == 1) -unit * 0.92f else -unit * 0.72f
        drawCuteFlower(
          center = Offset(center.x + unit * xOff, center.y + yOff + floatY),
          radius = unit * (if (idx == 1) 0.42f else 0.31f),
          petalColor = if (idx % 2 == 0) theme.flowerPrimary else theme.flowerSecondary,
          innerColor = theme.flowerSecondary,
          centerColor = theme.flowerCenter,
          petalCount = petals,
          rotationDegrees = sway * 2f + idx * 24f,
        )
      }
    }

    3 -> {
      // Orbiting ring of alternating mini-hearts & flowers around center heart
      for (i in 0 until 8) {
        val a = (i / 8f) * 2f * PI.toFloat() + idle * 2f * PI.toFloat() * 0.25f * config.spinDir
        val p = Offset(center.x + cos(a) * unit * 1.18f, center.y + sin(a) * unit * 0.94f)
        if (i % 2 == 0) {
          drawCuteFlower(
            center = p,
            radius = unit * 0.32f,
            petalColor = theme.flowerPrimary,
            innerColor = theme.flowerSecondary,
            centerColor = theme.flowerCenter,
            petalCount = petals,
            rotationDegrees = idle * 50f * config.spinDir,
          )
        } else {
          drawGlowingHeart(
            center = p,
            radius = unit * 0.27f,
            primary = theme.heartSecondary,
            highlight = theme.heartHighlight,
            tiltDegrees = sin(a) * 16f,
          )
        }
      }
      drawGlowingHeart(
        center = Offset(center.x, center.y + floatY),
        radius = unit * 0.84f * pulse,
        primary = theme.heartPrimary,
        highlight = theme.heartHighlight,
        tiltDegrees = sway * 0.5f,
      )
    }

    4 -> {
      // Trio of cascading glowing hearts & twinkling sparkles
      drawGlowingHeart(
        center = Offset(center.x - unit * 0.90f, center.y + unit * 0.26f - floatY * 0.5f),
        radius = unit * 0.46f,
        primary = theme.heartSecondary,
        highlight = theme.heartHighlight,
        tiltDegrees = -22f + sway * 0.5f,
      )
      drawGlowingHeart(
        center = Offset(center.x + unit * 0.90f, center.y - unit * 0.14f + floatY * 0.5f),
        radius = unit * 0.52f,
        primary = theme.heartSecondary,
        highlight = theme.heartHighlight,
        tiltDegrees = 20f - sway * 0.5f,
      )
      drawGlowingHeart(
        center = Offset(center.x, center.y + floatY),
        radius = unit * 0.92f * pulse,
        primary = theme.heartPrimary,
        highlight = theme.heartHighlight,
        tiltDegrees = sway * 0.4f,
      )
      drawSparkle(
        center = Offset(center.x - unit * 0.98f, center.y - unit * 0.64f),
        radius = unit * 0.22f * pulse,
        color = theme.sparkle,
      )
      drawSparkle(
        center = Offset(center.x + unit * 0.98f, center.y + unit * 0.54f),
        radius = unit * 0.20f * pulse,
        color = theme.sparkle,
      )
    }

    5 -> {
      // Blooming lotus/mandala flower behind a radiant glowing heart
      drawCuteFlower(
        center = Offset(center.x, center.y + floatY * 0.5f),
        radius = unit * 1.42f,
        petalColor = theme.flowerSecondary.copy(alpha = 0.65f),
        innerColor = theme.flowerPrimary.copy(alpha = 0.65f),
        centerColor = theme.flowerCenter,
        petalCount = petals + 2,
        rotationDegrees = idle * 32f * config.spinDir,
      )
      drawGlowingHeart(
        center = Offset(center.x, center.y + floatY),
        radius = unit * 0.86f * pulse,
        primary = theme.heartPrimary,
        highlight = theme.heartHighlight,
        tiltDegrees = sway * 0.4f,
      )
    }

    else -> {
      // Winged floral arch framing two sweet hearts
      for (step in -2..2) {
        val frac = step / 2f
        val x = center.x + frac * unit * 1.25f
        val y = center.y - unit * 0.72f + (frac * frac) * unit * 0.34f
        drawCuteFlower(
          center = Offset(x, y),
          radius = unit * (0.34f - abs(frac) * 0.06f),
          petalColor = if (step % 2 == 0) theme.flowerPrimary else theme.flowerSecondary,
          innerColor = theme.flowerSecondary,
          centerColor = theme.flowerCenter,
          petalCount = petals,
          rotationDegrees = idle * 40f * config.spinDir + step * 18f,
        )
      }
      drawGlowingHeart(
        center = Offset(center.x - unit * 0.34f, center.y + unit * 0.24f + floatY),
        radius = unit * 0.68f * pulse,
        primary = theme.heartPrimary,
        highlight = theme.heartHighlight,
        tiltDegrees = -10f,
      )
      drawGlowingHeart(
        center = Offset(center.x + unit * 0.46f, center.y + unit * 0.32f - floatY * 0.5f),
        radius = unit * 0.44f * pulse,
        primary = theme.heartSecondary,
        highlight = theme.heartHighlight,
        tiltDegrees = 16f,
      )
    }
  }
}

private fun DrawScope.drawProceduralScene(
  config: ProceduralSceneConfig,
  t: Float,
  idle: Float,
  enter: Float,
) {
  val theme = config.theme
  val w = size.width
  val h = size.height
  val cx = w / 2f
  val cy = h / 2f
  val minDim = size.minDimension

  // Seeded warm ambient glow behind center
  val glowCenter =
    Offset(
      cx + w * config.glowCenterOffset.x,
      cy + h * config.glowCenterOffset.y,
    )
  drawCircle(
    brush =
      Brush.radialGradient(
        colors =
          listOf(
            theme.heartPrimary.copy(alpha = 0.26f * enter),
            theme.flowerSecondary.copy(alpha = 0.11f * enter),
            Color.Transparent,
          ),
        center = glowCenter,
        radius = minDim * 0.72f,
      ),
    center = glowCenter,
    radius = minDim * 0.72f,
  )

  // Secondary layered ambient motion for virtually infinite variety
  drawAmbientLayer(config, t, idle, enter, w, h, cx, cy, minDim)

  // Primary choreography
  val particles = config.particles
  val petals = config.petalCount
  val dir = config.spinDir

  when (config.choreography) {
    0 -> {
      // Shower of Glowing Hearts & Falling Petals + Corner Blossoms
      particles.forEach { p ->
        val yProgress = ((t * p.speed * 0.65f + p.phase) % 1.16f) - 0.08f
        val sway = sin((t * 4.2f + p.phase * 8f) * PI).toFloat() * minDim * 0.032f * p.swayAmp
        val pos = Offset(w * p.xFrac + sway, h * yProgress)
        drawTypedParticle(p, pos, minDim, theme, petals, t, dir)
      }
      drawCornerFlowers(theme, minDim, w, h, idle * 60f * dir, enter, petals)
    }

    1 -> {
      // Dual Counter-Rotating Heart & Blossom Vortex
      particles.forEachIndexed { i, p ->
        val itemDir = if (i % 2 == 0) dir else -dir
        val angle = p.phase * 2f * PI.toFloat() + itemDir * t * p.speed * 1.9f * PI.toFloat()
        val radius = minDim * (0.18f + (i % 6) * 0.062f) * (0.65f + 0.35f * enter)
        val pos = Offset(cx + cos(angle) * radius, cy + sin(angle) * radius)
        drawTypedParticle(p, pos, minDim, theme, petals, t, itemDir)
      }
    }

    2 -> {
      // Rising Love Bubbles — Plump Floating Hearts & Blooms
      particles.forEach { p ->
        val rise = 1.08f - ((t * p.speed * 0.62f + p.phase) % 1.20f)
        val sway = sin(t * 5f + p.phase * 10f) * 16f * p.swayAmp * config.swayAmplitude
        val pos = Offset(w * p.xFrac + sway, h * rise)
        drawTypedParticle(p, pos, minDim, theme, petals, t, dir)
      }
    }

    3 -> {
      // Beating Heart Clusters & Flower Halo Around Screen
      val anchors =
        listOf(
          Offset(w * 0.15f, h * 0.21f),
          Offset(w * 0.85f, h * 0.21f),
          Offset(w * 0.14f, h * 0.74f),
          Offset(w * 0.86f, h * 0.74f),
          Offset(w * 0.50f, h * 0.12f),
          Offset(w * 0.50f, h * 0.81f),
          Offset(w * 0.28f, h * 0.14f),
          Offset(w * 0.72f, h * 0.78f),
        )
      anchors.forEachIndexed { idx, p ->
        val popScale = (0.78f + 0.24f * sin((idle * 2f + idx * 0.35f) * PI).toFloat()) * enter
        if (idx % 2 == 0) {
          drawGlowingHeart(
            center = p,
            radius = minDim * 0.056f * popScale,
            primary = theme.heartPrimary,
            highlight = theme.heartHighlight,
            tiltDegrees = (if (idx % 4 == 0) -12f else 12f) + config.swayAmplitude * 3f,
          )
          drawGlowingHeart(
            center = Offset(p.x + minDim * 0.05f, p.y - minDim * 0.05f),
            radius = minDim * 0.026f * popScale,
            primary = theme.heartSecondary,
            highlight = theme.heartHighlight,
            tiltDegrees = 18f,
          )
        } else {
          drawCuteFlower(
            center = p,
            radius = minDim * 0.060f * popScale,
            petalColor = theme.flowerPrimary,
            innerColor = theme.flowerSecondary,
            centerColor = theme.flowerCenter,
            petalCount = petals,
            rotationDegrees = idle * 55f * dir + idx * 18f,
          )
        }
        drawSparkle(
          center = Offset(p.x - minDim * 0.055f, p.y - minDim * 0.05f),
          radius = minDim * 0.022f * popScale,
          color = theme.sparkle,
        )
      }
    }

    4 -> {
      // Radial Love Fireworks Burst & Breathing Pulse
      val burstProgress = (t * 1.35f).coerceIn(0f, 1f)
      val breathe = 1f + 0.06f * sin(t * 2.5f * PI).toFloat()
      particles.forEachIndexed { i, p ->
        val angle = (i.toFloat() / particles.size) * 2f * PI.toFloat() + dir * t * 0.22f
        val dist =
          minDim * (0.14f + 0.54f * burstProgress) * (0.72f + p.xFrac * 0.42f) * breathe
        val pos = Offset(cx + cos(angle) * dist, cy + sin(angle) * dist)
        drawTypedParticle(p, pos, minDim, theme, petals, t, dir)
      }
    }

    5 -> {
      // Double Orbiting Wreath of Hearts & Flowers
      val half = particles.size / 2
      particles.forEachIndexed { i, p ->
        val isOuter = i < half
        val ringCount = if (isOuter) half else (particles.size - half)
        val idxInRing = if (isOuter) i else (i - half)
        val ringDir = if (isOuter) dir else -dir
        val angle =
          (idxInRing.toFloat() / ringCount.coerceAtLeast(1)) * 2f * PI.toFloat() +
            ringDir * t * (if (isOuter) 1.8f else 1.4f) * PI.toFloat()
        val rx = minDim * (if (isOuter) 0.44f else 0.28f) * enter
        val ry = minDim * (if (isOuter) 0.36f else 0.22f) * enter
        val pos = Offset(cx + cos(angle) * rx, cy + sin(angle) * ry)
        drawTypedParticle(p, pos, minDim, theme, petals, t, ringDir)
      }
    }

    6 -> {
      // Parting Curtains of Hearts & Flowers Sweeping Left & Right
      val openOffset = 0.2f + 0.8f * enter
      for (row in 0 until 8) {
        val y = h * (0.10f + row * 0.112f)
        val wave = sin((t * 3.0f + row * 0.5f) * PI).toFloat() * 14f * config.swayAmplitude
        val leftPos = Offset(w * 0.09f * openOffset + wave, y)
        val rightPos = Offset(w - w * 0.09f * openOffset - wave, y)
        if (row % 2 == 0) {
          drawGlowingHeart(
            center = leftPos,
            radius = minDim * 0.042f,
            primary = theme.heartPrimary,
            highlight = theme.heartHighlight,
            tiltDegrees = -14f,
          )
          drawGlowingHeart(
            center = rightPos,
            radius = minDim * 0.042f,
            primary = theme.heartSecondary,
            highlight = theme.heartHighlight,
            tiltDegrees = 14f,
          )
        } else {
          drawCuteFlower(
            center = leftPos,
            radius = minDim * 0.046f,
            petalColor = theme.flowerPrimary,
            innerColor = theme.flowerSecondary,
            centerColor = theme.flowerCenter,
            petalCount = petals,
            rotationDegrees = row * 20f + t * 90f * dir,
          )
          drawCuteFlower(
            center = rightPos,
            radius = minDim * 0.046f,
            petalColor = theme.flowerSecondary,
            innerColor = theme.flowerPrimary,
            centerColor = theme.flowerCenter,
            petalCount = petals,
            rotationDegrees = -row * 20f - t * 90f * dir,
          )
        }
      }
    }

    7 -> {
      // Sweeping Rainbow Arcs of Hearts & Blossoms
      particles.forEachIndexed { i, p ->
        val progress = ((t * 0.82f + i.toFloat() / particles.size) % 1f)
        val isTop = i % 2 == 0
        val x = if (isTop) w * progress else w * (1f - progress)
        val arcY =
          if (isTop) {
            h * (0.24f + 0.04f * (i % 3)) - sin(progress * PI).toFloat() * h * 0.15f
          } else {
            h * (0.74f - 0.04f * (i % 3)) + sin(progress * PI).toFloat() * h * 0.12f
          }
        drawTypedParticle(p, Offset(x, arcY), minDim, theme, petals, t, dir)
      }
    }

    8 -> {
      // Blooming Kaleidoscope Mandala of Hearts & Flowers
      val layers = listOf(0.24f, 0.37f, 0.50f)
      layers.forEachIndexed { layerIdx, radiusFrac ->
        val items = 8 + layerIdx * 4
        val layerDir = if (layerIdx % 2 == 0) dir else -dir
        for (i in 0 until items) {
          val a = (i.toFloat() / items) * 2f * PI.toFloat() + layerDir * t * 1.4f * PI.toFloat()
          val r = minDim * radiusFrac * enter
          val pos = Offset(cx + cos(a) * r, cy + sin(a) * r)
          if ((i + layerIdx) % 2 == 0) {
            drawGlowingHeart(
              center = pos,
              radius = minDim * (0.028f + layerIdx * 0.007f),
              primary = if (layerIdx % 2 == 0) theme.heartPrimary else theme.heartSecondary,
              highlight = theme.heartHighlight,
              tiltDegrees = sin(a) * 16f,
            )
          } else {
            drawCuteFlower(
              center = pos,
              radius = minDim * (0.032f + layerIdx * 0.007f),
              petalColor = theme.flowerPrimary,
              innerColor = theme.flowerSecondary,
              centerColor = theme.flowerCenter,
              petalCount = petals,
              rotationDegrees = a * 180f / PI.toFloat(),
            )
          }
        }
      }
    }

    9 -> {
      // Starry Heart Garden — Swaying Flowers + Rising Hearts
      val stemCount = 9
      for (i in 0 until stemCount) {
        val x = w * (0.08f + i * 0.105f)
        val stemTopY = h * (0.86f - (i % 3) * 0.035f)
        val swayX = sin((idle * 2f + i * 0.35f) * PI).toFloat() * 14f * config.swayAmplitude
        drawLine(
          color = theme.leaf.copy(alpha = 0.78f),
          start = Offset(x, h),
          end = Offset(x + swayX, stemTopY),
          strokeWidth = 5f,
        )
        drawCuteFlower(
          center = Offset(x + swayX, stemTopY),
          radius = minDim * 0.044f,
          petalColor = if (i % 2 == 0) theme.flowerPrimary else theme.flowerSecondary,
          innerColor = theme.flowerSecondary,
          centerColor = theme.flowerCenter,
          petalCount = petals,
          rotationDegrees = swayX * 2f,
        )
      }
      particles.forEach { p ->
        val syFrac = 1.05f - ((t * p.speed * 0.34f + p.phase) % 1.15f)
        val glow = 0.45f + 0.55f * abs(sin((idle * 2f + p.phase * 4f) * PI).toFloat())
        drawGlowingHeart(
          center = Offset(w * p.xFrac, h * syFrac),
          radius = minDim * 0.026f * p.sizeScale * glow,
          primary = if (p.kind % 2 == 0) theme.heartPrimary else theme.heartSecondary,
          highlight = theme.heartHighlight,
          tiltDegrees = p.tiltOffset,
        )
      }
    }

    10 -> {
      // Spiral Galaxy of Hearts & Blossoms
      particles.forEachIndexed { i, p ->
        val arm = i % 3
        val frac = (i.toFloat() / particles.size)
        val theta =
          frac * 4.5f * PI.toFloat() +
            (arm * 2f * PI.toFloat() / 3f) +
            dir * t * 1.4f * PI.toFloat()
        val r = minDim * (0.14f + 0.42f * frac) * enter
        val pos = Offset(cx + cos(theta) * r, cy + sin(theta) * r)
        drawTypedParticle(p, pos, minDim, theme, petals, t, dir)
      }
    }

    else -> {
      // 11: Criss-Cross Diagonal Love Cascade
      particles.forEachIndexed { i, p ->
        val progress = (t * p.speed * 0.55f + p.phase) % 1.15f
        val x = if (i % 2 == 0) w * (progress - 0.06f) else w * (1.06f - progress)
        val y = h * ((p.yFrac + progress * 0.7f) % 1.12f - 0.06f)
        drawTypedParticle(p, Offset(x, y), minDim, theme, petals, t, dir)
      }
    }
  }
}

private fun DrawScope.drawAmbientLayer(
  config: ProceduralSceneConfig,
  t: Float,
  idle: Float,
  enter: Float,
  w: Float,
  h: Float,
  cx: Float,
  cy: Float,
  minDim: Float,
) {
  val theme = config.theme
  when (config.ambientLayer) {
    0 -> {
      // Twinkling Starlight Field
      config.ambientParticles.forEach { p ->
        val twinkle = 0.25f + 0.75f * abs(sin((idle * 1.8f + p.phase * 6f) * PI).toFloat())
        drawSparkle(
          center = Offset(w * p.xFrac, h * p.yFrac),
          radius = minDim * 0.018f * p.sizeScale * twinkle * enter,
          color = theme.sparkle.copy(alpha = 0.75f * twinkle),
        )
      }
    }

    1 -> {
      // Soft Pulsing Aura Rings
      for (ring in 0 until 3) {
        val phase = (t * 0.45f + ring / 3f) % 1f
        val radius = minDim * (0.18f + phase * 0.52f)
        drawCircle(
          color = theme.heartSecondary.copy(alpha = (1f - phase) * 0.22f * enter),
          radius = radius,
          center = Offset(cx, cy),
          style = Stroke(width = 3f),
        )
      }
    }

    2 -> {
      // Soft Bokeh Translucent Hearts
      config.ambientParticles.take(10).forEach { p ->
        val driftY = (p.yFrac - (t * 0.14f * p.speed)) % 1.0f
        val wrappedY = if (driftY < 0f) driftY + 1f else driftY
        drawGlowingHeart(
          center = Offset(w * p.xFrac, h * wrappedY),
          radius = minDim * 0.055f * p.sizeScale * enter,
          primary = theme.heartSecondary.copy(alpha = 0.18f),
          highlight = theme.heartHighlight.copy(alpha = 0.15f),
          tiltDegrees = p.tiltOffset,
        )
      }
    }

    3 -> {
      // Gently Drifting Rose Petals
      config.ambientParticles.forEach { p ->
        val fallY = (t * 0.25f * p.speed + p.phase) % 1.12f - 0.06f
        val sway = sin((t * 3f + p.phase * 6f) * PI).toFloat() * 18f
        drawFloatingPetal(
          center = Offset(w * p.xFrac + sway, h * fallY),
          size = minDim * 0.028f * p.sizeScale,
          color = theme.flowerSecondary.copy(alpha = 0.45f),
          angleDegrees = t * 140f + p.tiltOffset * 4f,
        )
      }
    }

    4 -> {
      // Shimmering Firefly Dust
      config.ambientParticles.forEach { p ->
        val x = w * p.xFrac + sin(t * 2.2f + p.phase * 9f) * 20f
        val y = h * p.yFrac + cos(t * 1.9f + p.phase * 7f) * 20f
        val alpha = 0.25f + 0.55f * abs(sin((idle + p.phase) * 2f * PI).toFloat())
        drawCircle(
          color = theme.sparkle.copy(alpha = alpha * enter),
          radius = minDim * 0.009f * p.sizeScale,
          center = Offset(x, y),
        )
      }
    }

    5 -> {
      // Corner Mini-Flowers Framing the Screen
      drawCornerFlowers(
        theme = theme,
        minDim = minDim * 0.72f,
        w = w,
        h = h,
        rotationOffset = idle * 45f * config.spinDir,
        enter = enter,
        petalCount = config.petalCount,
      )
    }

    else -> {
      // Gentle Diagonal Shimmering Heart Sparks
      config.ambientParticles.take(14).forEach { p ->
        val prog = (t * 0.30f * p.speed + p.phase) % 1f
        val x = w * ((p.xFrac + prog * 0.4f) % 1f)
        val y = h * ((p.yFrac - prog * 0.4f + 1f) % 1f)
        drawSparkle(
          center = Offset(x, y),
          radius = minDim * 0.016f * p.sizeScale * enter,
          color = theme.heartHighlight.copy(alpha = 0.48f),
        )
      }
    }
  }
}

private fun DrawScope.drawTypedParticle(
  p: ProceduralParticle,
  pos: Offset,
  minDim: Float,
  theme: HeartFlowerTheme,
  petalCount: Int,
  t: Float,
  dir: Float,
) {
  when (p.kind) {
    0, 1 ->
      drawGlowingHeart(
        center = pos,
        radius = minDim * 0.029f * p.sizeScale,
        primary = if (p.kind == 0) theme.heartPrimary else theme.heartSecondary,
        highlight = theme.heartHighlight,
        tiltDegrees = p.tiltOffset + sin((t * 3f + p.phase * 6f) * PI).toFloat() * 16f,
      )
    2 ->
      drawCuteFlower(
        center = pos,
        radius = minDim * 0.034f * p.sizeScale,
        petalColor = if (p.phase > 0.5f) theme.flowerPrimary else theme.flowerSecondary,
        innerColor = theme.flowerSecondary,
        centerColor = theme.flowerCenter,
        petalCount = petalCount,
        rotationDegrees = t * 150f * dir + p.tiltOffset * 4f,
      )
    else ->
      drawFloatingPetal(
        center = pos,
        size = minDim * 0.032f * p.sizeScale,
        color = if (p.phase > 0.5f) theme.flowerSecondary else theme.heartSecondary,
        angleDegrees = t * 210f * dir + p.tiltOffset * 5f,
      )
  }
}

private fun DrawScope.drawCornerFlowers(
  theme: HeartFlowerTheme,
  minDim: Float,
  w: Float,
  h: Float,
  rotationOffset: Float,
  enter: Float,
  petalCount: Int,
) {
  val corners =
    listOf(
      Offset(w * 0.14f, h * 0.16f),
      Offset(w * 0.86f, h * 0.16f),
      Offset(w * 0.14f, h * 0.80f),
      Offset(w * 0.86f, h * 0.80f),
    )
  corners.forEachIndexed { idx, c ->
    drawCuteFlower(
      center = c,
      radius = minDim * 0.062f * enter,
      petalColor = if (idx % 2 == 0) theme.flowerPrimary else theme.flowerSecondary,
      innerColor = theme.flowerSecondary,
      centerColor = theme.flowerCenter,
      petalCount = petalCount,
      rotationDegrees = rotationOffset + idx * 30f,
    )
  }
}

private fun DrawScope.drawGlowingHeart(
  center: Offset,
  radius: Float,
  primary: Color,
  highlight: Color,
  tiltDegrees: Float = 0f,
) {
  if (radius <= 0.5f) return
  rotate(degrees = tiltDegrees, pivot = center) {
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(primary.copy(alpha = 0.36f), Color.Transparent),
          center = center,
          radius = radius * 1.55f,
        ),
      center = center,
      radius = radius * 1.55f,
    )

    val path =
      Path().apply {
        moveTo(center.x, center.y + radius * 0.78f)
        cubicTo(
          center.x - radius * 1.24f,
          center.y + radius * 0.08f,
          center.x - radius * 0.78f,
          center.y - radius * 0.92f,
          center.x,
          center.y - radius * 0.30f,
        )
        cubicTo(
          center.x + radius * 0.78f,
          center.y - radius * 0.92f,
          center.x + radius * 1.24f,
          center.y + radius * 0.08f,
          center.x,
          center.y + radius * 0.78f,
        )
        close()
      }
    drawPath(path = path, color = primary)

    drawCircle(
      color = highlight.copy(alpha = 0.58f),
      radius = radius * 0.16f,
      center = Offset(center.x - radius * 0.36f, center.y - radius * 0.28f),
    )
  }
}

private fun DrawScope.drawCuteFlower(
  center: Offset,
  radius: Float,
  petalColor: Color,
  innerColor: Color,
  centerColor: Color,
  petalCount: Int,
  rotationDegrees: Float,
) {
  if (radius <= 0.5f) return
  rotate(degrees = rotationDegrees, pivot = center) {
    val petalRadius = radius * 0.44f
    val orbit = radius * 0.52f
    for (i in 0 until petalCount) {
      val angle = (i.toFloat() / petalCount) * 2f * PI.toFloat()
      val px = center.x + cos(angle) * orbit
      val py = center.y + sin(angle) * orbit
      drawCircle(
        color = if (i % 2 == 0) petalColor else innerColor,
        radius = petalRadius,
        center = Offset(px, py),
      )
    }
    drawCircle(color = centerColor, radius = radius * 0.34f, center = center)
  }
}

private fun DrawScope.drawFloatingPetal(
  center: Offset,
  size: Float,
  color: Color,
  angleDegrees: Float,
) {
  rotate(degrees = angleDegrees, pivot = center) {
    drawRoundRect(
      color = color.copy(alpha = 0.85f),
      topLeft = Offset(center.x - size * 0.55f, center.y - size * 0.32f),
      size = Size(size * 1.1f, size * 0.64f),
      cornerRadius = CornerRadius(size * 0.5f, size * 0.5f),
    )
  }
}

private fun DrawScope.drawSparkle(
  center: Offset,
  radius: Float,
  color: Color,
) {
  if (radius <= 0.5f) return
  val path =
    Path().apply {
      moveTo(center.x, center.y - radius)
      quadraticTo(center.x, center.y, center.x + radius, center.y)
      quadraticTo(center.x, center.y, center.x, center.y + radius)
      quadraticTo(center.x, center.y, center.x - radius, center.y)
      quadraticTo(center.x, center.y, center.x, center.y - radius)
      close()
    }
  drawPath(path = path, color = color)
}

private fun easeInOutCubic(x: Float): Float {
  val t = x.coerceIn(0f, 1f)
  return if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).let { it * it * it } / 2f
}

private fun easeOutBack(x: Float): Float {
  val t = x.coerceIn(0f, 1f)
  val c1 = 1.70158f
  val c3 = c1 + 1f
  val u = t - 1f
  return 1f + c3 * u * u * u + c1 * u * u
}

/**
 * 3-second cinematic intro immediately after Unlock on a pure black background:
 * 0.00 - 0.12 (0.00s - 0.36s): Pure black stage settles & sweet teddy bounces in
 * 0.10 - 0.36 (0.30s - 1.08s): Teddy raises paw, waves energetically and pops a "Hii! ♡" bubble
 * 0.35 - 0.56 (1.05s - 1.68s): Teddy brings paw to mouth, winks & blows a flying kiss
 * 0.51 - 0.72 (1.53s - 2.16s): Glowing heart blooms in teddy's cupped hand
 * 0.70 - 0.94 (2.10s - 2.82s): Heart lifts & expands into a full-screen radiant pop-up
 * 0.89 - 1.00 (2.67s - 3.00s): Softly crossfades into the dark hearts & flowers message card (or dismisses cleanly during cooldown)
 */
private fun DrawScope.drawSweetTeddyKissFinale(
  theme: HeartFlowerTheme,
  teddyVariant: Int,
  k: Float,
  stageAlpha: Float,
  greetingText: String,
  textMeasurer: TextMeasurer,
) {
  val w = size.width
  val h = size.height
  val cx = w / 2f
  val cy = h / 2f
  val minDim = size.minDimension
  val maxDim = size.maxDimension
  val sAlpha = stageAlpha.coerceIn(0f, 1f)

  // 1) Teddy entrance & presence (0.04 -> 0.17)
  val teddyEnter = easeOutBack(((k - 0.04f) / 0.13f).coerceIn(0f, 1f))
  // Teddy softly recedes as the full-screen heart takes over (0.72 -> 0.90)
  val teddyFade = 1f - easeInOutCubic(((k - 0.72f) / 0.18f).coerceIn(0f, 1f))
  val teddyScale = (0.35f + 0.65f * teddyEnter)
  val teddyY = cy + (1f - teddyEnter) * minDim * 0.22f

  // Soft warm spotlight on pure black stage behind teddy
  if (teddyEnter > 0.01f && teddyFade > 0.01f) {
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              Color(0xFFFF8FAB).copy(alpha = 0.20f * teddyEnter * teddyFade * sAlpha),
              Color(0xFFFFB3C6).copy(alpha = 0.07f * teddyEnter * teddyFade * sAlpha),
              Color.Transparent,
            ),
          center = Offset(cx, cy),
          radius = minDim * 0.56f,
        ),
      center = Offset(cx, cy),
      radius = minDim * 0.56f,
    )
  }

  // Friendly blink while waving Hii around k = 0.20..0.26
  val blink =
    if (k in 0.20f..0.26f) {
      sin(((k - 0.20f) / 0.06f) * PI).toFloat()
    } else {
      0f
    }

  // Right hand: Rest -> High "Hii!" Wave (0.10..0.35) -> Mouth Kiss (0.35..0.46) -> Hold Heart (0.46..0.73) -> Rest
  val handLocalOffset = computeRightHandLocalOffset(k)
  val wavePawTilt =
    if (k in 0.14f..0.35f) {
      sin(((k - 0.14f) / 0.21f) * 4f * PI).toFloat() * 18f
    } else {
      0f
    }
  val unit = minDim * 0.22f * teddyScale
  val teddyCenter = Offset(cx, teddyY - unit * 0.44f)
  val hipPivot = Offset(teddyCenter.x, teddyCenter.y + unit * 1.15f)
  val tilt =
    when {
      k in 0.13f..0.35f -> sin(((k - 0.13f) / 0.22f) * PI).toFloat() * 5.5f
      k in 0.36f..0.54f -> -sin(((k - 0.36f) / 0.18f) * PI).toFloat() * 6.0f
      else -> 0f
    }

  val heldPawPos =
    rotateOffset(
      localOffset = Offset(handLocalOffset.x * unit, (handLocalOffset.y - 1.15f) * unit),
      pivot = hipPivot,
      degrees = tilt,
    )

  if (teddyEnter > 0.01f && teddyFade > 0.01f) {
    drawSweetBlackStageTeddy(
      center = teddyCenter,
      radius = unit,
      teddyVariant = teddyVariant,
      tiltDegrees = tilt,
      blinkAmount = blink,
      isWinkingForKiss = k in 0.40f..0.52f,
      rightHandLocal = handLocalOffset,
      rightHandTiltDegrees = wavePawTilt,
      alpha = (teddyEnter * 1.4f).coerceIn(0f, 1f) * teddyFade * sAlpha,
    )
  }

  // Cute bouncing "Hii! ♡" speech bubble while teddy waves first (0.12 -> 0.39)
  if (k in 0.12f..0.39f && teddyFade > 0.01f) {
    val enterBubble = easeOutBack(((k - 0.12f) / 0.08f).coerceIn(0f, 1f))
    val exitBubble = 1f - easeInOutCubic(((k - 0.32f) / 0.07f).coerceIn(0f, 1f))
    val bubbleAlpha = (enterBubble * 1.3f).coerceIn(0f, 1f) * exitBubble * teddyFade * sAlpha
    if (bubbleAlpha > 0.02f) {
      val style = cuteTeddyStyleFor(teddyVariant)
      val fontSize = (unit * 0.15f).coerceIn(14f, 24f).sp
      val layout =
        textMeasurer.measure(
          text = greetingText,
          style =
            TextStyle(
              color = Color(0xFF881337).copy(alpha = bubbleAlpha),
              fontSize = fontSize,
              fontWeight = FontWeight.Bold,
            ),
        )
      val padH = unit * 0.18f
      val padV = unit * 0.10f
      val bubbleW = (layout.size.width + padH * 2f) * (0.72f + 0.28f * enterBubble)
      val bubbleH = (layout.size.height + padV * 2f) * (0.72f + 0.28f * enterBubble)
      val rawX = teddyCenter.x + unit * 0.92f
      val rawY = teddyCenter.y - unit * 0.72f - (1f - enterBubble) * unit * 0.10f
      val bubbleCx = rawX.coerceIn(bubbleW * 0.56f, w - bubbleW * 0.56f)
      val bubbleCy = rawY.coerceAtLeast(bubbleH * 0.85f)
      val topLeft = Offset(bubbleCx - bubbleW / 2f, bubbleCy - bubbleH / 2f)

      // Cute speech tail pointing down-left toward teddy
      val tailPath =
        Path().apply {
          moveTo(bubbleCx - bubbleW * 0.18f, topLeft.y + bubbleH * 0.82f)
          lineTo(bubbleCx - bubbleW * 0.34f, topLeft.y + bubbleH + unit * 0.14f)
          lineTo(bubbleCx - bubbleW * 0.02f, topLeft.y + bubbleH * 0.88f)
          close()
        }
      drawPath(path = tailPath, color = Color.White.copy(alpha = bubbleAlpha))
      drawRoundRect(
        color = Color.White.copy(alpha = bubbleAlpha),
        topLeft = topLeft,
        size = Size(bubbleW, bubbleH),
        cornerRadius = CornerRadius(bubbleH * 0.5f, bubbleH * 0.5f),
      )
      drawRoundRect(
        color = style.bowRose.copy(alpha = 0.85f * bubbleAlpha),
        topLeft = topLeft,
        size = Size(bubbleW, bubbleH),
        cornerRadius = CornerRadius(bubbleH * 0.5f, bubbleH * 0.5f),
        style = Stroke(width = (unit * 0.028f).coerceAtLeast(2f)),
      )
      drawText(
        textLayoutResult = layout,
        topLeft = Offset(bubbleCx - layout.size.width / 2f, bubbleCy - layout.size.height / 2f),
      )
    }
  }

  // 2) Flying Kiss leaving teddy's mouth/paw toward the viewer (0.41 -> 0.62)
  if (k in 0.41f..0.62f) {
    val fk = (k - 0.41f) / 0.21f
    val flyEase = easeInOutCubic(fk)
    val startMouth = Offset(teddyCenter.x + unit * 0.22f, teddyCenter.y + unit * 0.24f)
    val targetViewer = Offset(cx + minDim * 0.08f, cy - minDim * 0.14f)
    val kissPos =
      Offset(
        startMouth.x + (targetViewer.x - startMouth.x) * flyEase,
        startMouth.y + (targetViewer.y - startMouth.y) * flyEase - sin(fk * PI).toFloat() * minDim * 0.06f,
      )
    val kissSize = minDim * (0.06f + 0.19f * flyEase)
    val kissAlpha =
      (fk * 3.5f).coerceIn(0f, 1f) * (1f - ((fk - 0.68f) / 0.32f).coerceIn(0f, 1f)) * sAlpha

    // Sparkling trail behind flying kiss
    for (tIdx in 1..5) {
      val trailP = (flyEase - tIdx * 0.11f).coerceIn(0f, 1f)
      val tp =
        Offset(
          startMouth.x + (targetViewer.x - startMouth.x) * trailP,
          startMouth.y + (targetViewer.y - startMouth.y) * trailP - sin(trailP * PI).toFloat() * minDim * 0.06f,
        )
      drawGlowingHeart(
        center = tp,
        radius = minDim * (0.022f - tIdx * 0.0025f) * kissAlpha,
        primary = theme.heartSecondary.copy(alpha = kissAlpha * 0.85f),
        highlight = theme.heartHighlight.copy(alpha = kissAlpha * 0.85f),
        tiltDegrees = -14f + tIdx * 8f,
      )
    }

    drawVirtualKissLips(
      center = kissPos,
      width = kissSize,
      lipPrimary = Color(0xFFFF3366).copy(alpha = kissAlpha),
      lipDeep = Color(0xFFD91448).copy(alpha = kissAlpha),
      lipHighlight = Color(0xFFFFD1DF).copy(alpha = kissAlpha * 0.8f),
      tiltDegrees = -10f + sin(fk * PI).toFloat() * 8f,
    )
  }

  // 3) Heart Blooming in Teddy's Hand (0.51 -> 0.72) & 4) Expanding Full-Screen Pop-Up (0.70 -> 0.94)
  if (k >= 0.51f) {
    val bloomP = easeOutBack(((k - 0.51f) / 0.20f).coerceIn(0f, 1f))
    val expandP = easeInOutCubic(((k - 0.70f) / 0.24f).coerceIn(0f, 1f))

    val handOrigin = Offset(heldPawPos.x, heldPawPos.y - unit * 0.24f)
    val currentCenter =
      Offset(
        handOrigin.x + (cx - handOrigin.x) * expandP,
        handOrigin.y + (cy - handOrigin.y) * expandP,
      )

    // Petals blooming around teddy's hand while heart buds
    if (expandP < 0.55f) {
      val petalAlpha =
        ((k - 0.51f) / 0.08f).coerceIn(0f, 1f) * (1f - (expandP / 0.55f).coerceIn(0f, 1f)) * sAlpha
      for (pIdx in 0 until 8) {
        val a = (pIdx / 8f) * 2f * PI.toFloat() + k * 2.5f
        val r = minDim * (0.055f + 0.06f * bloomP)
        val pPos = Offset(handOrigin.x + cos(a) * r, handOrigin.y + sin(a) * r)
        drawSparkle(
          center = pPos,
          radius = minDim * 0.019f * petalAlpha,
          color = theme.sparkle.copy(alpha = petalAlpha),
        )
      }
    }

    val baseHandRadius = minDim * 0.095f * bloomP
    val fullScreenRadius = maxDim * 1.15f
    val heartRadius = baseHandRadius + (fullScreenRadius - baseHandRadius) * (expandP * expandP * 0.65f + expandP * 0.35f)

    if (expandP > 0.05f) {
      for (ring in 0 until 2) {
        val rp = ((expandP - ring * 0.16f) / 0.84f).coerceIn(0f, 1f)
        drawCircle(
          color = Color(0xFFFF8FAB).copy(alpha = (1f - rp) * 0.38f * sAlpha),
          radius = minDim * (0.12f + rp * 0.85f),
          center = currentCenter,
          style = Stroke(width = (7f - rp * 5f).coerceAtLeast(1.5f)),
        )
      }
    }

    if (expandP in 0.05f..0.92f) {
      val swirlAlpha = sin(expandP * PI).toFloat() * sAlpha
      for (i in 0 until 14) {
        val a = (i / 14f) * 2f * PI.toFloat() + expandP * 2.2f
        val d = minDim * (0.16f + expandP * 0.44f)
        drawGlowingHeart(
          center = Offset(cx + cos(a) * d, cy + sin(a) * d),
          radius = minDim * 0.024f * swirlAlpha,
          primary = Color(0xFFFF758F).copy(alpha = swirlAlpha * 0.9f),
          highlight = Color(0xFFFFE5EC).copy(alpha = swirlAlpha * 0.9f),
          tiltDegrees = cos(a) * 20f,
        )
      }
    }

    drawGlowingHeart(
      center = currentCenter,
      radius = heartRadius,
      primary = Color(0xFFE11D48).copy(alpha = sAlpha),
      highlight = Color(0xFFFFC2D1).copy(alpha = sAlpha),
      tiltDegrees = (1f - expandP) * -6f,
    )
  }
}

private fun lerpOffset(a: Offset, b: Offset, t: Float): Offset {
  val f = t.coerceIn(0f, 1f)
  return Offset(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f)
}

private fun rotateOffset(localOffset: Offset, pivot: Offset, degrees: Float): Offset {
  val rad = degrees * (PI / 180.0)
  val c = cos(rad).toFloat()
  val s = sin(rad).toFloat()
  return Offset(
    pivot.x + localOffset.x * c - localOffset.y * s,
    pivot.y + localOffset.x * s + localOffset.y * c,
  )
}

private fun computeRightHandLocalOffset(k: Float): Offset {
  val rest = Offset(0.90f, 0.90f)
  val waveBase = Offset(1.06f, 0.12f)
  val kissMouth = Offset(0.38f, 0.34f)
  val holdHeart = Offset(1.02f, 0.52f)
  return when {
    k < 0.08f -> rest
    k < 0.14f -> lerpOffset(rest, waveBase, easeInOutCubic((k - 0.08f) / 0.06f))
    k < 0.35f -> {
      val wp = (k - 0.14f) / 0.21f
      val swing = sin(wp * 4f * PI).toFloat()
      Offset(waveBase.x + swing * 0.14f, waveBase.y - abs(swing) * 0.04f)
    }
    k < 0.42f -> lerpOffset(waveBase, kissMouth, easeInOutCubic((k - 0.35f) / 0.07f))
    k < 0.46f -> kissMouth
    k < 0.53f -> lerpOffset(kissMouth, holdHeart, easeInOutCubic((k - 0.46f) / 0.07f))
    k < 0.73f -> holdHeart
    k < 0.85f -> lerpOffset(holdHeart, rest, easeInOutCubic((k - 0.73f) / 0.12f))
    else -> rest
  }
}

private data class CuteTeddyStyle(
  val furPure: Color,
  val furSoft: Color,
  val furShade: Color,
  val furDeepShade: Color,
  val earTipTint: Color?,
  val pinkInner: Color,
  val pinkInnerDeep: Color,
  val cheekRose: Color,
  val heartPrimary: Color,
  val heartHighlight: Color,
  val bowRose: Color,
  val bowDeep: Color,
  val bowHighlight: Color,
  val pedestalTop: Color,
  val pedestalMid: Color,
  val pedestalDeep: Color,
  val pedestalRim: Color,
  val pedestalGlow: Color,
  val accessoryKind: Int,
  val leftArmPose: Int,
)

private fun cuteTeddyStyleFor(variant: Int): CuteTeddyStyle {
  val safe = ((variant % 10) + 10) % 10
  return when (safe) {
    // 0: Sakura Rose-Bow Snowy Teddy holding a tiny pink blossom
    0 ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFFFF8FB),
        furShade = Color(0xFFE6DFEE),
        furDeepShade = Color(0xFFD5CCE0),
        earTipTint = null,
        pinkInner = Color(0xFFFFC2D4),
        pinkInnerDeep = Color(0xFFFF9BB8),
        cheekRose = Color(0xFFFF7096),
        heartPrimary = Color(0xFFFF8FAB),
        heartHighlight = Color(0xFFFFE5EC),
        bowRose = Color(0xFFFF4D79),
        bowDeep = Color(0xFFE11D48),
        bowHighlight = Color(0xFFFFCCD8),
        pedestalTop = Color(0xFF7D2955),
        pedestalMid = Color(0xFF4F1836),
        pedestalDeep = Color(0xFF280B1B),
        pedestalRim = Color(0xFFFFB3C6),
        pedestalGlow = Color(0xFFFF7096),
        accessoryKind = 0,
        leftArmPose = 1,
      )
    // 1: Golden Crown Princess Pearl-White Teddy
    1 ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFFFFBF7),
        furShade = Color(0xFFEDE2E6),
        furDeepShade = Color(0xFFDDD0D7),
        earTipTint = null,
        pinkInner = Color(0xFFFFCAD4),
        pinkInnerDeep = Color(0xFFFF99AC),
        cheekRose = Color(0xFFFF758F),
        heartPrimary = Color(0xFFFF6B8B),
        heartHighlight = Color(0xFFFFE6EC),
        bowRose = Color(0xFFF59E0B),
        bowDeep = Color(0xFFD97706),
        bowHighlight = Color(0xFFFEF08A),
        pedestalTop = Color(0xFF7A2248),
        pedestalMid = Color(0xFF4D142E),
        pedestalDeep = Color(0xFF270917),
        pedestalRim = Color(0xFFFDE047),
        pedestalGlow = Color(0xFFFBBF24),
        accessoryKind = 1,
        leftArmPose = 0,
      )
    // 2: Pastel Lavender Ribbon-Ear White Teddy
    2 ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFFCF8FF),
        furShade = Color(0xFFE4DCF0),
        furDeepShade = Color(0xFFD1C6E3),
        earTipTint = null,
        pinkInner = Color(0xFFE9D5FF),
        pinkInnerDeep = Color(0xFFC084FC),
        cheekRose = Color(0xFFF472B6),
        heartPrimary = Color(0xFFA855F7),
        heartHighlight = Color(0xFFF3E8FF),
        bowRose = Color(0xFFA855F7),
        bowDeep = Color(0xFF7E22CE),
        bowHighlight = Color(0xFFE9D5FF),
        pedestalTop = Color(0xFF5B217D),
        pedestalMid = Color(0xFF3C1457),
        pedestalDeep = Color(0xFF1F0930),
        pedestalRim = Color(0xFFD8B4FE),
        pedestalGlow = Color(0xFFC084FC),
        accessoryKind = 2,
        leftArmPose = 2,
      )
    // 3: Sakura Flower-Crown Milk-White Teddy
    3 ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFFFF7FA),
        furShade = Color(0xFFE8DFEC),
        furDeepShade = Color(0xFFD8CCE0),
        earTipTint = null,
        pinkInner = Color(0xFFFFC8DD),
        pinkInnerDeep = Color(0xFFFF8FAB),
        cheekRose = Color(0xFFFF6B9D),
        heartPrimary = Color(0xFFFB7185),
        heartHighlight = Color(0xFFFFE4E6),
        bowRose = Color(0xFFFB7185),
        bowDeep = Color(0xFFE11D48),
        bowHighlight = Color(0xFFFECDD3),
        pedestalTop = Color(0xFF7D244C),
        pedestalMid = Color(0xFF521633),
        pedestalDeep = Color(0xFF290A19),
        pedestalRim = Color(0xFFFECDD3),
        pedestalGlow = Color(0xFFFB7185),
        accessoryKind = 3,
        leftArmPose = 1,
      )
    // 4: Cozy Sky-Blue Scarf Snowy Teddy
    4 ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFF8FBFF),
        furShade = Color(0xFFDCE6F2),
        furDeepShade = Color(0xFFC6D5E8),
        earTipTint = null,
        pinkInner = Color(0xFFFFC6DA),
        pinkInnerDeep = Color(0xFFFF9BBE),
        cheekRose = Color(0xFFFF7AA2),
        heartPrimary = Color(0xFF60A5FA),
        heartHighlight = Color(0xFFDBEAFE),
        bowRose = Color(0xFF60A5FA),
        bowDeep = Color(0xFF2563EB),
        bowHighlight = Color(0xFFBFDBFE),
        pedestalTop = Color(0xFF1E3A7A),
        pedestalMid = Color(0xFF152754),
        pedestalDeep = Color(0xFF0A142E),
        pedestalRim = Color(0xFF93C5FD),
        pedestalGlow = Color(0xFF60A5FA),
        accessoryKind = 4,
        leftArmPose = 0,
      )
    // 5: Sweet Strawberry Beret Cream-White Teddy
    5 ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFFFF6F9),
        furShade = Color(0xFFEADDE5),
        furDeepShade = Color(0xFFD9C7D4),
        earTipTint = null,
        pinkInner = Color(0xFFFFB3C6),
        pinkInnerDeep = Color(0xFFFF7597),
        cheekRose = Color(0xFFFF5C8A),
        heartPrimary = Color(0xFFF43F5E),
        heartHighlight = Color(0xFFFFE4E6),
        bowRose = Color(0xFFF43F5E),
        bowDeep = Color(0xFFBE123C),
        bowHighlight = Color(0xFFFDA4AF),
        pedestalTop = Color(0xFF831843),
        pedestalMid = Color(0xFF540E2B),
        pedestalDeep = Color(0xFF2B0616),
        pedestalRim = Color(0xFFFDA4AF),
        pedestalGlow = Color(0xFFF43F5E),
        accessoryKind = 5,
        leftArmPose = 3,
      )
    // 6: Little Angel Halo & Wings Snow-White Teddy
    6 ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFFFFCFF),
        furShade = Color(0xFFE6E4F2),
        furDeepShade = Color(0xFFD2D0E6),
        earTipTint = null,
        pinkInner = Color(0xFFFFD1E1),
        pinkInnerDeep = Color(0xFFFF9EBF),
        cheekRose = Color(0xFFFF759F),
        heartPrimary = Color(0xFFFF8FAB),
        heartHighlight = Color(0xFFFFF0F5),
        bowRose = Color(0xFFFBBF24),
        bowDeep = Color(0xFFD97706),
        bowHighlight = Color(0xFFFEF3C7),
        pedestalTop = Color(0xFF5E2B7A),
        pedestalMid = Color(0xFF3E1B54),
        pedestalDeep = Color(0xFF1F0C2B),
        pedestalRim = Color(0xFFFDE68A),
        pedestalGlow = Color(0xFFFCE7F3),
        accessoryKind = 6,
        leftArmPose = 2,
      )
    // 7: Peach-Milk Dipped-Ear White Teddy
    7 ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFFFF9F3),
        furShade = Color(0xFFF0DFD3),
        furDeepShade = Color(0xFFE0C8BA),
        earTipTint = Color(0xFFFFB59E),
        pinkInner = Color(0xFFFFD4C4),
        pinkInnerDeep = Color(0xFFFF9E80),
        cheekRose = Color(0xFFFF7A7A),
        heartPrimary = Color(0xFFFF8A65),
        heartHighlight = Color(0xFFFFECE5),
        bowRose = Color(0xFF34D399),
        bowDeep = Color(0xFF059669),
        bowHighlight = Color(0xFFA7F3D0),
        pedestalTop = Color(0xFF782C3E),
        pedestalMid = Color(0xFF4F1B28),
        pedestalDeep = Color(0xFF290C13),
        pedestalRim = Color(0xFFFDBA74),
        pedestalGlow = Color(0xFFFB923C),
        accessoryKind = 7,
        leftArmPose = 3,
      )
    // 8: Kawaii Oversized Ear-Bow & Floating Heart White Teddy
    8 ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFFFF8FC),
        furShade = Color(0xFFE6DCEB),
        furDeepShade = Color(0xFFD6C8DE),
        earTipTint = null,
        pinkInner = Color(0xFFFFB8D0),
        pinkInnerDeep = Color(0xFFFF80AB),
        cheekRose = Color(0xFFFF5C93),
        heartPrimary = Color(0xFFEC4899),
        heartHighlight = Color(0xFFFCE7F3),
        bowRose = Color(0xFFEC4899),
        bowDeep = Color(0xFFBE185D),
        bowHighlight = Color(0xFFFBCFE8),
        pedestalTop = Color(0xFF83185E),
        pedestalMid = Color(0xFF520E3B),
        pedestalDeep = Color(0xFF29061D),
        pedestalRim = Color(0xFFF9A8D4),
        pedestalGlow = Color(0xFFEC4899),
        accessoryKind = 8,
        leftArmPose = 0,
      )
    // 9: Pastel Mint Cozy Pom-Pom Beanie White Teddy
    else ->
      CuteTeddyStyle(
        furPure = Color(0xFFFFFFFF),
        furSoft = Color(0xFFF8FFFC),
        furShade = Color(0xFFDCEEE8),
        furDeepShade = Color(0xFFC4DFD7),
        earTipTint = null,
        pinkInner = Color(0xFFFFC4D6),
        pinkInnerDeep = Color(0xFFFF94B4),
        cheekRose = Color(0xFFFF7096),
        heartPrimary = Color(0xFF2DD4BF),
        heartHighlight = Color(0xFFCCFBF1),
        bowRose = Color(0xFF2DD4BF),
        bowDeep = Color(0xFF0D9488),
        bowHighlight = Color(0xFF99F6E4),
        pedestalTop = Color(0xFF134E4A),
        pedestalMid = Color(0xFF0D3634),
        pedestalDeep = Color(0xFF061B1A),
        pedestalRim = Color(0xFF5EEAD4),
        pedestalGlow = Color(0xFF2DD4BF),
        accessoryKind = 9,
        leftArmPose = 1,
      )
  }
}

private fun DrawScope.drawCuteSatinBow(
  center: Offset,
  widthScale: Float,
  bowRose: Color,
  bowDeep: Color,
  bowHighlight: Color,
  tiltDegrees: Float = 0f,
) {
  rotate(degrees = tiltDegrees, pivot = center) {
    val leftWing =
      Path().apply {
        moveTo(center.x, center.y)
        cubicTo(
          center.x - widthScale * 0.52f,
          center.y - widthScale * 0.56f,
          center.x - widthScale * 1.08f,
          center.y - widthScale * 0.34f,
          center.x - widthScale * 0.90f,
          center.y + widthScale * 0.16f,
        )
        quadraticTo(center.x - widthScale * 0.70f, center.y + widthScale * 0.54f, center.x, center.y)
        close()
      }
    val rightWing =
      Path().apply {
        moveTo(center.x, center.y)
        cubicTo(
          center.x + widthScale * 0.52f,
          center.y - widthScale * 0.56f,
          center.x + widthScale * 1.08f,
          center.y - widthScale * 0.34f,
          center.x + widthScale * 0.90f,
          center.y + widthScale * 0.16f,
        )
        quadraticTo(center.x + widthScale * 0.70f, center.y + widthScale * 0.54f, center.x, center.y)
        close()
      }
    drawPath(path = leftWing, color = bowRose)
    drawPath(path = rightWing, color = bowRose)
    drawCircle(color = bowDeep, radius = widthScale * 0.24f, center = center)
    drawCircle(
      color = bowHighlight,
      radius = widthScale * 0.14f,
      center = Offset(center.x - widthScale * 0.05f, center.y - widthScale * 0.05f),
    )
  }
}

private fun DrawScope.drawSweetBlackStageTeddy(
  center: Offset,
  radius: Float,
  teddyVariant: Int,
  tiltDegrees: Float,
  blinkAmount: Float,
  isWinkingForKiss: Boolean,
  rightHandLocal: Offset,
  rightHandTiltDegrees: Float,
  alpha: Float,
) {
  if (radius <= 1f || alpha <= 0.01f) return
  val style = cuteTeddyStyleFor(teddyVariant)
  val furPure = style.furPure.copy(alpha = alpha)
  val furSoft = style.furSoft.copy(alpha = alpha)
  val furShade = style.furShade.copy(alpha = alpha)
  val furDeepShade = style.furDeepShade.copy(alpha = alpha)
  val bellyGlow = Color(0xFFFFFBFE).copy(alpha = alpha)
  val pinkInner = style.pinkInner.copy(alpha = alpha)
  val pinkInnerDeep = style.pinkInnerDeep.copy(alpha = alpha)
  val snoutLight = Color(0xFFFFFFFF).copy(alpha = alpha)
  val snoutShade = Color(0xFFF6EFF5).copy(alpha = alpha)
  val eyeInk = Color(0xFF281920).copy(alpha = alpha)
  val irisSoft = Color(0xFF5D3443).copy(alpha = alpha)
  val noseInk = Color(0xFF3A232B).copy(alpha = alpha)
  val cheekRose = style.cheekRose
  val bowRose = style.bowRose.copy(alpha = alpha)
  val bowDeep = style.bowDeep.copy(alpha = alpha)
  val bowHighlight = style.bowHighlight.copy(alpha = alpha)

  val hipPivot = Offset(center.x, center.y + radius * 1.15f)
  val groundY = center.y + radius * 1.84f

  // 0) Clean, sleek glowing stage floor beneath the teddy's feet
  drawOval(
    brush =
      Brush.radialGradient(
        colors =
          listOf(
            style.pedestalGlow.copy(alpha = 0.28f * alpha),
            style.pedestalRim.copy(alpha = 0.08f * alpha),
            Color.Transparent,
          ),
        center = Offset(center.x, groundY + radius * 0.04f),
        radius = radius * 1.40f,
      ),
    topLeft = Offset(center.x - radius * 1.40f, groundY - radius * 0.26f),
    size = Size(radius * 2.80f, radius * 0.62f),
  )
  drawOval(
    brush =
      Brush.radialGradient(
        colors =
          listOf(
            style.pedestalTop.copy(alpha = 0.72f * alpha),
            style.pedestalMid.copy(alpha = 0.78f * alpha),
            style.pedestalDeep.copy(alpha = 0.90f * alpha),
          ),
        center = Offset(center.x, groundY - radius * 0.02f),
        radius = radius * 1.15f,
      ),
    topLeft = Offset(center.x - radius * 1.15f, groundY - radius * 0.16f),
    size = Size(radius * 2.30f, radius * 0.38f),
  )
  drawOval(
    color = style.pedestalRim.copy(alpha = 0.32f * alpha),
    topLeft = Offset(center.x - radius * 1.14f, groundY - radius * 0.155f),
    size = Size(radius * 2.28f, radius * 0.37f),
    style = Stroke(width = (radius * 0.018f).coerceAtLeast(1f)),
  )

  // Soft contact shadows right under each standing foot
  listOf(-0.34f, 0.34f).forEach { fxRatio ->
    drawOval(
      color = Color.Black.copy(alpha = 0.52f * alpha),
      topLeft = Offset(center.x + radius * (fxRatio - 0.25f), groundY - radius * 0.02f),
      size = Size(radius * 0.50f, radius * 0.12f),
    )
  }

  // 1) Normal, plump 3D standing plush legs & natural rounded paws planted on stage
  listOf(-1f to -4f, 1f to 4f).forEach { (side, legTilt) ->
    val legCenter = Offset(center.x + side * radius * 0.33f, center.y + radius * 1.44f)
    rotate(degrees = legTilt, pivot = legCenter) {
      drawRoundRect(
        brush =
          Brush.radialGradient(
            colors = listOf(furPure, furSoft, furShade),
            center = Offset(legCenter.x - radius * 0.05f, legCenter.y - radius * 0.12f),
            radius = radius * 0.44f,
          ),
        topLeft = Offset(legCenter.x - radius * 0.22f, legCenter.y - radius * 0.32f),
        size = Size(radius * 0.44f, radius * 0.66f),
        cornerRadius = CornerRadius(radius * 0.22f, radius * 0.22f),
      )
    }

    val footCenter = Offset(center.x + side * radius * 0.35f, groundY - radius * 0.09f)
    rotate(degrees = side * 6f, pivot = footCenter) {
      drawOval(
        brush =
          Brush.radialGradient(
            colors = listOf(furPure, furSoft, furShade),
            center = Offset(footCenter.x - radius * 0.05f, footCenter.y - radius * 0.06f),
            radius = radius * 0.28f,
          ),
        topLeft = Offset(footCenter.x - radius * 0.23f, footCenter.y - radius * 0.14f),
        size = Size(radius * 0.46f, radius * 0.28f),
      )
    }
  }

  rotate(degrees = tiltDegrees, pivot = hipPivot) {
    // Optional fluffy angel wings behind shoulders (variant 6)
    if (style.accessoryKind == 6) {
      listOf(-1f, 1f).forEach { dir ->
        val wingRoot = Offset(center.x + dir * radius * 0.56f, center.y + radius * 0.74f)
        val wingPath =
          Path().apply {
            moveTo(wingRoot.x, wingRoot.y)
            cubicTo(
              wingRoot.x + dir * radius * 0.58f,
              wingRoot.y - radius * 0.34f,
              wingRoot.x + dir * radius * 0.66f,
              wingRoot.y + radius * 0.14f,
              wingRoot.x + dir * radius * 0.34f,
              wingRoot.y + radius * 0.24f,
            )
            quadraticTo(
              wingRoot.x + dir * radius * 0.26f,
              wingRoot.y + radius * 0.38f,
              wingRoot.x,
              wingRoot.y + radius * 0.18f,
            )
            close()
          }
        drawPath(
          path = wingPath,
          brush =
            Brush.radialGradient(
              colors = listOf(furPure, Color(0xFFFFF1F6).copy(alpha = alpha), furShade),
              center = Offset(wingRoot.x + dir * radius * 0.26f, wingRoot.y),
              radius = radius * 0.52f,
            ),
        )
      }
    }

    // 2) Round fluffy snowy-white ears with pastel sakura-pink inner hollows
    val earRadius = radius * 0.36f
    val leftEar = Offset(center.x - radius * 0.66f, center.y - radius * 0.58f)
    val rightEar = Offset(center.x + radius * 0.66f, center.y - radius * 0.58f)
    listOf(leftEar, rightEar).forEach { ear ->
      val earColors =
        if (style.earTipTint != null) {
          listOf(style.earTipTint.copy(alpha = alpha), furSoft, furShade)
        } else {
          listOf(furPure, furSoft, furShade)
        }
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = earColors,
            center = Offset(ear.x - earRadius * 0.24f, ear.y - earRadius * 0.24f),
            radius = earRadius * 1.25f,
          ),
        radius = earRadius,
        center = ear,
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(pinkInnerDeep, pinkInner),
            center = Offset(ear.x, ear.y + earRadius * 0.08f),
            radius = earRadius * 0.58f,
          ),
        radius = earRadius * 0.56f,
        center = ear,
      )
    }

    // 3) Left chubby white plush arm (pose varies by teddy variant) + pink paw pad & toe beans
    val leftShoulder = Offset(center.x - radius * 0.48f, center.y + radius * 0.64f)
    val leftHand =
      when (style.leftArmPose) {
        0 -> Offset(center.x - radius * 1.00f, center.y + radius * 0.38f) // friendly wave
        1, 3 -> Offset(center.x - radius * 0.96f, center.y + radius * 0.58f) // holding flower or heart
        else -> Offset(center.x - radius * 0.90f, center.y + radius * 0.90f) // cute resting pose
      }
    val leftElbow =
      when (style.leftArmPose) {
        0 -> Offset(center.x - radius * 0.86f, center.y + radius * 0.62f)
        1, 3 -> Offset(center.x - radius * 0.86f, center.y + radius * 0.70f)
        else -> Offset(center.x - radius * 0.84f, center.y + radius * 0.70f)
      }
    val leftArmPath =
      Path().apply {
        moveTo(leftShoulder.x, leftShoulder.y)
        quadraticTo(leftElbow.x, leftElbow.y, leftHand.x, leftHand.y)
      }
    drawPath(
      path = leftArmPath,
      color = furShade,
      style = Stroke(width = radius * 0.45f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
    )
    drawPath(
      path = leftArmPath,
      color = furSoft,
      style = Stroke(width = radius * 0.34f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
    )

    // 4) Squishable chubby marshmallow torso + themed tummy heart emblem
    val bodyCenter = Offset(center.x, center.y + radius * 0.86f)
    drawOval(
      brush =
        Brush.radialGradient(
          colors = listOf(furPure, furSoft, furShade),
          center = Offset(bodyCenter.x - radius * 0.18f, bodyCenter.y - radius * 0.24f),
          radius = radius * 0.94f,
        ),
      topLeft = Offset(bodyCenter.x - radius * 0.76f, bodyCenter.y - radius * 0.68f),
      size = Size(radius * 1.52f, radius * 1.36f),
    )
    drawOval(
      brush =
        Brush.radialGradient(
          colors = listOf(bellyGlow, snoutShade),
          center = Offset(bodyCenter.x - radius * 0.06f, bodyCenter.y - radius * 0.10f),
          radius = radius * 0.54f,
        ),
      topLeft = Offset(bodyCenter.x - radius * 0.44f, bodyCenter.y - radius * 0.38f),
      size = Size(radius * 0.88f, radius * 0.84f),
    )
    drawGlowingHeart(
      center = Offset(bodyCenter.x, bodyCenter.y + radius * 0.12f),
      radius = radius * 0.19f,
      primary = style.heartPrimary.copy(alpha = 0.90f * alpha),
      highlight = style.heartHighlight.copy(alpha = 0.92f * alpha),
      tiltDegrees = 0f,
    )

    // Left resting/waving paw pad + 3 tiny pink toe beans + optional tiny held flower/heart
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(furPure, furSoft, furDeepShade),
          center = Offset(leftHand.x - radius * 0.06f, leftHand.y - radius * 0.06f),
          radius = radius * 0.27f,
        ),
      radius = radius * 0.25f,
      center = leftHand,
    )
    drawCircle(color = pinkInner, radius = radius * 0.118f, center = Offset(leftHand.x, leftHand.y + radius * 0.025f))
    listOf(-0.09f, 0f, 0.09f).forEachIndexed { idx, dx ->
      val dy = if (idx == 1) -0.11f else -0.08f
      drawCircle(
        color = pinkInner,
        radius = radius * 0.036f,
        center = Offset(leftHand.x + radius * dx, leftHand.y + radius * dy),
      )
    }
    if (style.leftArmPose == 1) {
      // Cute tiny blossom held in left paw
      drawLine(
        color = Color(0xFF4ADE80).copy(alpha = alpha),
        start = Offset(leftHand.x, leftHand.y - radius * 0.02f),
        end = Offset(leftHand.x - radius * 0.10f, leftHand.y - radius * 0.34f),
        strokeWidth = (radius * 0.042f).coerceAtLeast(1.8f),
        cap = androidx.compose.ui.graphics.StrokeCap.Round,
      )
      drawCuteFlower(
        center = Offset(leftHand.x - radius * 0.12f, leftHand.y - radius * 0.38f),
        radius = radius * 0.18f,
        petalColor = bowRose,
        innerColor = bowHighlight,
        centerColor = Color(0xFFFDE047).copy(alpha = alpha),
        petalCount = 5,
        rotationDegrees = -14f,
      )
    } else if (style.leftArmPose == 3) {
      // Tiny glowing heart floating right above left paw
      drawGlowingHeart(
        center = Offset(leftHand.x - radius * 0.06f, leftHand.y - radius * 0.34f),
        radius = radius * 0.14f,
        primary = style.heartPrimary.copy(alpha = alpha),
        highlight = style.heartHighlight.copy(alpha = alpha),
        tiltDegrees = -12f,
      )
    }

    // 5) Cozy neck accessory: winter scarf (variant 4) OR cute satin ribbon bow
    val bowCenter = Offset(center.x, center.y + radius * 0.68f)
    if (style.accessoryKind == 4) {
      // Snuggly pastel sky-blue scarf around neck + cute dangling tail
      drawOval(
        brush =
          Brush.verticalGradient(
            colors = listOf(bowHighlight, bowRose, bowDeep),
            startY = bowCenter.y - radius * 0.14f,
            endY = bowCenter.y + radius * 0.14f,
          ),
        topLeft = Offset(bowCenter.x - radius * 0.56f, bowCenter.y - radius * 0.12f),
        size = Size(radius * 1.12f, radius * 0.24f),
      )
      drawRoundRect(
        brush = Brush.verticalGradient(colors = listOf(bowRose, bowDeep)),
        topLeft = Offset(bowCenter.x - radius * 0.32f, bowCenter.y + radius * 0.02f),
        size = Size(radius * 0.22f, radius * 0.40f),
        cornerRadius = CornerRadius(radius * 0.08f, radius * 0.08f),
      )
      drawLine(
        color = bowHighlight,
        start = Offset(bowCenter.x - radius * 0.30f, bowCenter.y + radius * 0.32f),
        end = Offset(bowCenter.x - radius * 0.12f, bowCenter.y + radius * 0.32f),
        strokeWidth = (radius * 0.032f).coerceAtLeast(1.4f),
      )
    } else {
      drawCuteSatinBow(
        center = bowCenter,
        widthScale = radius * 0.31f,
        bowRose = bowRose,
        bowDeep = bowDeep,
        bowHighlight = bowHighlight,
      )
    }

    // 6) Chubby wide mochi-round snowy-white kawaii head + soft top fluff
    drawOval(
      brush =
        Brush.radialGradient(
          colors = listOf(furPure, furSoft, furShade),
          center = Offset(center.x - radius * 0.24f, center.y - radius * 0.26f),
          radius = radius * 1.18f,
        ),
      topLeft = Offset(center.x - radius * 0.95f, center.y - radius * 0.80f),
      size = Size(radius * 1.90f, radius * 1.60f),
    )
    // Soft plush curl on crown (hidden cleanly under hats if wearing beret/beanie)
    if (style.accessoryKind != 5 && style.accessoryKind != 9) {
      val tuftPath =
        Path().apply {
          moveTo(center.x - radius * 0.11f, center.y - radius * 0.77f)
          quadraticTo(center.x - radius * 0.02f, center.y - radius * 0.92f, center.x + radius * 0.04f, center.y - radius * 0.78f)
          quadraticTo(center.x + radius * 0.13f, center.y - radius * 0.89f, center.x + radius * 0.14f, center.y - radius * 0.76f)
        }
      drawPath(
        path = tuftPath,
        color = furPure,
        style = Stroke(width = radius * 0.095f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
      )
    }

    // 7) Soft glowing pastel rosy cheeks
    listOf(-0.49f, 0.49f).forEach { cxRatio ->
      val cheekCenter = Offset(center.x + radius * cxRatio, center.y + radius * 0.21f)
      drawOval(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                cheekRose.copy(alpha = 0.56f * alpha),
                cheekRose.copy(alpha = 0.22f * alpha),
                Color.Transparent,
              ),
            center = cheekCenter,
            radius = radius * 0.22f,
          ),
        topLeft = Offset(cheekCenter.x - radius * 0.19f, cheekCenter.y - radius * 0.13f),
        size = Size(radius * 0.38f, radius * 0.26f),
      )
    }

    // 8) Dainty cream-white puffed snout
    val muzzleCenter = Offset(center.x, center.y + radius * 0.21f)
    drawOval(
      brush =
        Brush.radialGradient(
          colors = listOf(snoutLight, snoutShade),
          center = Offset(muzzleCenter.x - radius * 0.05f, muzzleCenter.y - radius * 0.05f),
          radius = radius * 0.36f,
        ),
      topLeft = Offset(muzzleCenter.x - radius * 0.30f, muzzleCenter.y - radius * 0.20f),
      size = Size(radius * 0.60f, radius * 0.40f),
    )

    // 9) Big wide-set sparkling kawaii button eyes
    val leftEye = Offset(center.x - radius * 0.34f, center.y + radius * 0.01f)
    val rightEye = Offset(center.x + radius * 0.34f, center.y + radius * 0.01f)

    if (blinkAmount > 0.35f) {
      listOf(leftEye, rightEye).forEach { eye ->
        val lidPath =
          Path().apply {
            moveTo(eye.x - radius * 0.12f, eye.y + radius * 0.02f)
            quadraticTo(eye.x, eye.y - radius * 0.09f, eye.x + radius * 0.12f, eye.y + radius * 0.02f)
          }
        drawPath(
          path = lidPath,
          color = eyeInk,
          style = Stroke(width = radius * 0.055f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
      }
    } else {
      val eyeRadius = radius * 0.145f
      drawCircle(color = eyeInk, radius = eyeRadius, center = leftEye)
      drawCircle(
        color = irisSoft,
        radius = eyeRadius * 0.65f,
        center = Offset(leftEye.x + eyeRadius * 0.10f, leftEye.y + eyeRadius * 0.22f),
      )
      drawCircle(color = eyeInk, radius = eyeRadius * 0.56f, center = leftEye)
      drawCircle(
        color = Color.White.copy(alpha = 0.98f * alpha),
        radius = eyeRadius * 0.40f,
        center = Offset(leftEye.x - eyeRadius * 0.28f, leftEye.y - eyeRadius * 0.28f),
      )
      drawCircle(
        color = Color.White.copy(alpha = 0.85f * alpha),
        radius = eyeRadius * 0.18f,
        center = Offset(leftEye.x + eyeRadius * 0.30f, leftEye.y + eyeRadius * 0.32f),
      )

      if (isWinkingForKiss) {
        val winkPath =
          Path().apply {
            moveTo(rightEye.x - radius * 0.12f, rightEye.y + radius * 0.03f)
            quadraticTo(
              rightEye.x,
              rightEye.y - radius * 0.11f,
              rightEye.x + radius * 0.12f,
              rightEye.y + radius * 0.03f,
            )
          }
        drawPath(
          path = winkPath,
          color = eyeInk,
          style = Stroke(width = radius * 0.055f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
      } else {
        drawCircle(color = eyeInk, radius = eyeRadius, center = rightEye)
        drawCircle(
          color = irisSoft,
          radius = eyeRadius * 0.65f,
          center = Offset(rightEye.x + eyeRadius * 0.10f, rightEye.y + eyeRadius * 0.22f),
        )
        drawCircle(color = eyeInk, radius = eyeRadius * 0.56f, center = rightEye)
        drawCircle(
          color = Color.White.copy(alpha = 0.98f * alpha),
          radius = eyeRadius * 0.40f,
          center = Offset(rightEye.x - eyeRadius * 0.28f, rightEye.y - eyeRadius * 0.28f),
        )
        drawCircle(
          color = Color.White.copy(alpha = 0.85f * alpha),
          radius = eyeRadius * 0.18f,
          center = Offset(rightEye.x + eyeRadius * 0.30f, rightEye.y + eyeRadius * 0.32f),
        )
      }
    }

    // 10) Dainty glossy nose + sweet ":3" teddy smile (or rose kiss mouth)
    val noseCenter = Offset(center.x, center.y + radius * 0.12f)
    drawOval(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0xFF593844).copy(alpha = alpha), noseInk),
          center = Offset(noseCenter.x - radius * 0.03f, noseCenter.y - radius * 0.02f),
          radius = radius * 0.12f,
        ),
      topLeft = Offset(noseCenter.x - radius * 0.095f, noseCenter.y - radius * 0.06f),
      size = Size(radius * 0.19f, radius * 0.12f),
    )
    drawCircle(
      color = Color.White.copy(alpha = 0.82f * alpha),
      radius = radius * 0.024f,
      center = Offset(noseCenter.x - radius * 0.035f, noseCenter.y - radius * 0.02f),
    )

    if (isWinkingForKiss) {
      drawCircle(
        color = Color(0xFFFF4D79).copy(alpha = alpha),
        radius = radius * 0.075f,
        center = Offset(center.x + radius * 0.02f, center.y + radius * 0.28f),
      )
      drawCircle(
        color = Color(0xFFFFCCD8).copy(alpha = 0.85f * alpha),
        radius = radius * 0.026f,
        center = Offset(center.x, center.y + radius * 0.26f),
      )
    } else {
      drawLine(
        color = eyeInk,
        start = Offset(center.x, noseCenter.y + radius * 0.06f),
        end = Offset(center.x, center.y + radius * 0.23f),
        strokeWidth = radius * 0.038f,
        cap = androidx.compose.ui.graphics.StrokeCap.Round,
      )
      val smilePath =
        Path().apply {
          moveTo(center.x - radius * 0.13f, center.y + radius * 0.22f)
          quadraticTo(
            center.x - radius * 0.055f,
            center.y + radius * 0.305f,
            center.x,
            center.y + radius * 0.23f,
          )
          quadraticTo(
            center.x + radius * 0.055f,
            center.y + radius * 0.305f,
            center.x + radius * 0.13f,
            center.y + radius * 0.22f,
          )
        }
      drawPath(
        path = smilePath,
        color = eyeInk,
        style = Stroke(width = radius * 0.040f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
      )
    }

    // 10b) Unique adorable head/ear accessories per teddy variant!
    when (style.accessoryKind) {
      1 -> {
        // Golden Princess Mini-Crown with ruby heart jewel
        val crownBaseY = center.y - radius * 0.74f
        val crownPath =
          Path().apply {
            moveTo(center.x - radius * 0.26f, crownBaseY)
            lineTo(center.x - radius * 0.30f, crownBaseY - radius * 0.24f)
            lineTo(center.x - radius * 0.11f, crownBaseY - radius * 0.12f)
            lineTo(center.x, crownBaseY - radius * 0.32f)
            lineTo(center.x + radius * 0.11f, crownBaseY - radius * 0.12f)
            lineTo(center.x + radius * 0.30f, crownBaseY - radius * 0.24f)
            lineTo(center.x + radius * 0.26f, crownBaseY)
            close()
          }
        drawPath(
          path = crownPath,
          brush =
            Brush.verticalGradient(
              colors = listOf(Color(0xFFFEF08A).copy(alpha = alpha), Color(0xFFF59E0B).copy(alpha = alpha)),
              startY = crownBaseY - radius * 0.32f,
              endY = crownBaseY,
            ),
        )
        drawCircle(
          color = Color(0xFFFF3366).copy(alpha = alpha),
          radius = radius * 0.048f,
          center = Offset(center.x, crownBaseY - radius * 0.10f),
        )
      }
      2 -> {
        // Cute Pastel Lavender Satin Bow clipped on left ear
        drawCuteSatinBow(
          center = Offset(center.x - radius * 0.50f, center.y - radius * 0.64f),
          widthScale = radius * 0.25f,
          bowRose = bowRose,
          bowDeep = bowDeep,
          bowHighlight = bowHighlight,
          tiltDegrees = -24f,
        )
      }
      3 -> {
        // Trio of Blooming Pastel Sakura Flowers across crown
        drawCuteFlower(
          center = Offset(center.x - radius * 0.26f, center.y - radius * 0.76f),
          radius = radius * 0.16f,
          petalColor = Color(0xFFFF8FAB).copy(alpha = alpha),
          innerColor = Color(0xFFFFE5EC).copy(alpha = alpha),
          centerColor = Color(0xFFFDE047).copy(alpha = alpha),
          petalCount = 5,
          rotationDegrees = -15f,
        )
        drawCuteFlower(
          center = Offset(center.x, center.y - radius * 0.82f),
          radius = radius * 0.19f,
          petalColor = Color(0xFFFFB3C6).copy(alpha = alpha),
          innerColor = Color(0xFFFFFFFF).copy(alpha = alpha),
          centerColor = Color(0xFFFBBF24).copy(alpha = alpha),
          petalCount = 5,
          rotationDegrees = 12f,
        )
        drawCuteFlower(
          center = Offset(center.x + radius * 0.26f, center.y - radius * 0.76f),
          radius = radius * 0.16f,
          petalColor = Color(0xFFF472B6).copy(alpha = alpha),
          innerColor = Color(0xFFFCE7F3).copy(alpha = alpha),
          centerColor = Color(0xFFFDE047).copy(alpha = alpha),
          petalCount = 5,
          rotationDegrees = 25f,
        )
      }
      5 -> {
        // Tilted Strawberry-Pink Plush Beret with cream pom-pom
        rotate(degrees = -14f, pivot = Offset(center.x - radius * 0.08f, center.y - radius * 0.74f)) {
          drawOval(
            brush =
              Brush.radialGradient(
                colors = listOf(bowHighlight, bowRose, bowDeep),
                center = Offset(center.x - radius * 0.14f, center.y - radius * 0.86f),
                radius = radius * 0.56f,
              ),
            topLeft = Offset(center.x - radius * 0.52f, center.y - radius * 0.96f),
            size = Size(radius * 0.94f, radius * 0.36f),
          )
          drawCircle(
            color = Color(0xFFFFF1F2).copy(alpha = alpha),
            radius = radius * 0.075f,
            center = Offset(center.x - radius * 0.04f, center.y - radius * 1.00f),
          )
        }
      }
      6 -> {
        // Floating Glowing Angel Halo above head
        val haloCenter = Offset(center.x, center.y - radius * 1.02f)
        drawOval(
          color = Color(0xFFFEF08A).copy(alpha = 0.30f * alpha),
          topLeft = Offset(haloCenter.x - radius * 0.42f, haloCenter.y - radius * 0.13f),
          size = Size(radius * 0.84f, radius * 0.26f),
          style = Stroke(width = radius * 0.10f),
        )
        drawOval(
          color = Color(0xFFFDE047).copy(alpha = 0.95f * alpha),
          topLeft = Offset(haloCenter.x - radius * 0.38f, haloCenter.y - radius * 0.10f),
          size = Size(radius * 0.76f, radius * 0.20f),
          style = Stroke(width = (radius * 0.048f).coerceAtLeast(2f)),
        )
      }
      8 -> {
        // Oversized kawaii pink bow on right ear + floating sparkly mini-heart above crown
        drawCuteSatinBow(
          center = Offset(center.x + radius * 0.48f, center.y - radius * 0.62f),
          widthScale = radius * 0.30f,
          bowRose = bowRose,
          bowDeep = bowDeep,
          bowHighlight = bowHighlight,
          tiltDegrees = 22f,
        )
        drawGlowingHeart(
          center = Offset(center.x - radius * 0.06f, center.y - radius * 1.04f),
          radius = radius * 0.13f,
          primary = bowRose,
          highlight = bowHighlight,
          tiltDegrees = -10f,
        )
      }
      9 -> {
        // Cozy Pastel-Mint Knitted Beanie Cap with fluffy white pom-pom
        val capTopY = center.y - radius * 0.98f
        val capBottomY = center.y - radius * 0.62f
        val capPath =
          Path().apply {
            moveTo(center.x - radius * 0.46f, capBottomY)
            cubicTo(
              center.x - radius * 0.40f,
              capTopY - radius * 0.04f,
              center.x + radius * 0.40f,
              capTopY - radius * 0.04f,
              center.x + radius * 0.46f,
              capBottomY,
            )
            close()
          }
        drawPath(
          path = capPath,
          brush = Brush.verticalGradient(colors = listOf(bowHighlight, bowRose)),
        )
        drawRoundRect(
          color = bowDeep,
          topLeft = Offset(center.x - radius * 0.48f, capBottomY - radius * 0.09f),
          size = Size(radius * 0.96f, radius * 0.14f),
          cornerRadius = CornerRadius(radius * 0.07f, radius * 0.07f),
        )
        drawCircle(
          color = furPure,
          radius = radius * 0.12f,
          center = Offset(center.x, capTopY - radius * 0.04f),
        )
      }
    }

    // 11) Right white plush arm & paw drawn AFTER face/body so waving Hii, blowing kiss & cradling heart stays crisp in front!
    val rightShoulder = Offset(center.x + radius * 0.48f, center.y + radius * 0.64f)
    val rightHand = Offset(center.x + rightHandLocal.x * radius, center.y + rightHandLocal.y * radius)
    val rightElbow =
      Offset(
        center.x + radius * (if (rightHandLocal.y < 0.30f) 1.04f else 0.96f),
        (rightShoulder.y + rightHand.y) * 0.5f + radius * (if (rightHandLocal.y < 0.30f) 0.18f else 0.10f),
      )
    val rightArmPath =
      Path().apply {
        moveTo(rightShoulder.x, rightShoulder.y)
        quadraticTo(rightElbow.x, rightElbow.y, rightHand.x, rightHand.y)
      }
    drawPath(
      path = rightArmPath,
      color = furShade,
      style = Stroke(width = radius * 0.45f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
    )
    drawPath(
      path = rightArmPath,
      color = furSoft,
      style = Stroke(width = radius * 0.34f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
    )
    rotate(degrees = rightHandTiltDegrees, pivot = rightHand) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(furPure, furSoft, furDeepShade),
            center = Offset(rightHand.x - radius * 0.06f, rightHand.y - radius * 0.06f),
            radius = radius * 0.27f,
          ),
        radius = radius * 0.25f,
        center = rightHand,
      )
      drawCircle(color = pinkInner, radius = radius * 0.118f, center = Offset(rightHand.x, rightHand.y + radius * 0.025f))
      listOf(-0.09f, 0f, 0.09f).forEachIndexed { idx, dx ->
        val dy = if (idx == 1) -0.11f else -0.08f
        drawCircle(
          color = pinkInner,
          radius = radius * 0.036f,
          center = Offset(rightHand.x + radius * dx, rightHand.y + radius * dy),
        )
      }
    }
  }
}

private fun DrawScope.drawVirtualKissLips(
  center: Offset,
  width: Float,
  lipPrimary: Color,
  lipDeep: Color,
  lipHighlight: Color,
  tiltDegrees: Float,
) {
  if (width <= 1f) return
  val h = width * 0.56f
  rotate(degrees = tiltDegrees, pivot = center) {
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(lipPrimary.copy(alpha = lipPrimary.alpha * 0.35f), Color.Transparent),
          center = center,
          radius = width * 0.72f,
        ),
      center = center,
      radius = width * 0.72f,
    )

    val upperLip =
      Path().apply {
        moveTo(center.x - width * 0.50f, center.y + h * 0.02f)
        cubicTo(
          center.x - width * 0.34f,
          center.y - h * 0.52f,
          center.x - width * 0.14f,
          center.y - h * 0.56f,
          center.x,
          center.y - h * 0.24f,
        )
        cubicTo(
          center.x + width * 0.14f,
          center.y - h * 0.56f,
          center.x + width * 0.34f,
          center.y - h * 0.52f,
          center.x + width * 0.50f,
          center.y + h * 0.02f,
        )
        quadraticTo(
          center.x + width * 0.18f,
          center.y - h * 0.06f,
          center.x,
          center.y + h * 0.03f,
        )
        quadraticTo(
          center.x - width * 0.18f,
          center.y - h * 0.06f,
          center.x - width * 0.50f,
          center.y + h * 0.02f,
        )
        close()
      }
    drawPath(path = upperLip, color = lipDeep)

    val lowerLip =
      Path().apply {
        moveTo(center.x - width * 0.45f, center.y + h * 0.06f)
        quadraticTo(
          center.x,
          center.y + h * 0.11f,
          center.x + width * 0.45f,
          center.y + h * 0.06f,
        )
        cubicTo(
          center.x + width * 0.32f,
          center.y + h * 0.58f,
          center.x - width * 0.32f,
          center.y + h * 0.58f,
          center.x - width * 0.45f,
          center.y + h * 0.06f,
        )
        close()
      }
    drawPath(path = lowerLip, color = lipPrimary)

    drawOval(
      color = lipHighlight,
      topLeft = Offset(center.x - width * 0.16f, center.y + h * 0.25f),
      size = Size(width * 0.32f, h * 0.12f),
    )
    drawCircle(
      color = lipHighlight,
      radius = width * 0.045f,
      center = Offset(center.x - width * 0.16f, center.y - h * 0.25f),
    )
  }
}
