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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.constants.AuraHomeTitleMotionKey
import echo.music.iad1tya.constants.DataSaverEnabledKey
import echo.music.iad1tya.constants.ReduceMotionKey
import echo.music.iad1tya.utils.rememberPreference

/**
 * Lightweight 3D wordmark used only while the Home destination is visible.
 * Motion automatically yields to Reduce Motion and Data Saver.
 */
@Composable
fun AuraHomeBrandTitle(title: String, modifier: Modifier = Modifier) {
  val motionEnabled by rememberPreference(AuraHomeTitleMotionKey, true)
  val reduceMotion by rememberPreference(ReduceMotionKey, false)
  val dataSaverEnabled by rememberPreference(DataSaverEnabledKey, false)
  val animate = motionEnabled && !reduceMotion && !dataSaverEnabled

  val transition = rememberInfiniteTransition(label = "auraHomeWordmark")
  val tiltY by
    transition.animateFloat(
      initialValue = -2.2f,
      targetValue = 2.2f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "auraHomeWordmarkTilt",
    )
  val glow by
    transition.animateFloat(
      initialValue = 0.22f,
      targetValue = 0.42f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "auraHomeWordmarkGlow",
    )

  val primary = MaterialTheme.colorScheme.primary
  val titleStyle =
    MaterialTheme.typography.titleLarge.copy(
      fontWeight = FontWeight.ExtraBold,
      fontSize = 24.sp,
      letterSpacing = 0.15.sp,
    )

  Box(
    modifier =
      modifier.graphicsLayer {
        rotationY = if (animate) tiltY else 0f
        rotationX = if (animate) -tiltY * 0.18f else 0f
        cameraDistance = 26f * density
        transformOrigin = TransformOrigin(0f, 0.5f)
        shadowElevation = if (animate) 3.dp.toPx() else 0f
      },
  ) {
    Text(
      text = title,
      style = titleStyle,
      color = primary.copy(alpha = if (animate) glow else 0f),
      modifier = Modifier.offset(y = 1.dp).alpha(if (animate) 1f else 0f),
    )
    Text(
      text = title,
      style = titleStyle,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
