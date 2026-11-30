package echo.music.iad1tya.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.constants.AuraHomeTitleMotionKey
import echo.music.iad1tya.constants.AuraLowEndModeKey
import echo.music.iad1tya.constants.DataSaverEnabledKey
import echo.music.iad1tya.constants.ReduceMotionKey
import echo.music.iad1tya.utils.rememberPreference

/**
 * Animated Home wordmark. The animation is not composed when the user,
 * Reduce Motion, or Data Saver disables it.
 */
@Composable
fun AuraHomeBrandTitle(title: String, modifier: Modifier = Modifier) {
  val motionEnabled by rememberPreference(AuraHomeTitleMotionKey, true)
  val lowEndPerformance by rememberPreference(AuraLowEndModeKey, false)
  val reduceMotion by rememberPreference(ReduceMotionKey, false)
  val dataSaverEnabled by rememberPreference(DataSaverEnabledKey, false)

  val titleStyle =
    MaterialTheme.typography.titleLarge.copy(
      fontWeight = FontWeight.ExtraBold,
      fontSize = 24.sp,
      letterSpacing = 0.2.sp,
    )

  if (motionEnabled && !reduceMotion && !dataSaverEnabled && !lowEndPerformance) {
    AnimatedAuraHomeBrandTitle(title = title, modifier = modifier, style = titleStyle)
  } else {
    Text(
      text = title,
      modifier = modifier,
      style = titleStyle,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun AnimatedAuraHomeBrandTitle(
  title: String,
  modifier: Modifier,
  style: TextStyle,
) {
  val transition = rememberInfiniteTransition(label = "auraHomeWordmark")
  val tilt by
    transition.animateFloat(
      initialValue = -5f,
      targetValue = 5f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 4400, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "auraHomeWordmarkTilt",
    )
  val lift by
    transition.animateFloat(
      initialValue = -1.2f,
      targetValue = 1.2f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "auraHomeWordmarkLift",
    )
  val glow by
    transition.animateFloat(
      initialValue = 0.22f,
      targetValue = 0.58f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "auraHomeWordmarkGlow",
    )

  val primary = MaterialTheme.colorScheme.primary

  Box(
    modifier =
      modifier.graphicsLayer {
        rotationY = tilt
        rotationX = -tilt * 0.18f
        translationY = lift.dp.toPx()
        scaleX = 1f + glow * 0.012f
        scaleY = 1f + glow * 0.008f
        cameraDistance = 19f * density
        transformOrigin = TransformOrigin(0f, 0.5f)
        shadowElevation = 12.dp.toPx() * glow
      },
    contentAlignment = Alignment.CenterStart,
  ) {
    Text(
      text = title,
      style = style,
      color = primary.copy(alpha = 0.34f + glow * 0.3f),
      modifier = Modifier.offset(y = 1.5.dp),
    )
    Text(
      text = title,
      style = style,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
