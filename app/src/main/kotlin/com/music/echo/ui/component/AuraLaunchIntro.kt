package echo.music.iad1tya.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R

/**
 * AURA's cinematic launch intro.
 *
 * The moving glass rings and soft logo pulse are rendered natively in Compose so the
 * intro stays crisp at every display density and does not add a heavyweight video decode.
 */
@Composable
fun AuraLaunchIntroOverlay(
  visible: Boolean,
  onDismiss: () -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(animationSpec = tween(420)) +
      scaleIn(initialScale = 0.975f, animationSpec = tween(520)),
    exit = fadeOut(animationSpec = tween(300)) +
      scaleOut(targetScale = 0.985f, animationSpec = tween(300)),
  ) {
    // Keep the infinite transitions alive only while the overlay is visible.
      val motion = rememberInfiniteTransition(label = "auraIntroMotion")
      val ringRotation by
        motion.animateFloat(
          initialValue = 0f,
          targetValue = 360f,
          animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
          ),
          label = "auraIntroRingRotation",
        )
      val counterRotation by
        motion.animateFloat(
          initialValue = 360f,
          targetValue = 0f,
          animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
          ),
          label = "auraIntroCounterRotation",
        )
      val logoScale by
        motion.animateFloat(
          initialValue = 0.96f,
          targetValue = 1.04f,
          animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_700),
            repeatMode = RepeatMode.Reverse,
          ),
          label = "auraIntroLogoPulse",
        )
      val glowAlpha by
        motion.animateFloat(
          initialValue = 0.22f,
          targetValue = 0.52f,
          animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_900),
            repeatMode = RepeatMode.Reverse,
          ),
          label = "auraIntroGlow",
        )

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFF05070D), Color(0xFF0A1020), Color(0xFF05070D)),
          ),
        )
        .clickable(onClick = onDismiss),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .size(286.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(Color(0xFF315DAA).copy(alpha = glowAlpha), Color.Transparent),
            ),
          ),
      )
      Box(
        modifier = Modifier
          .size(214.dp)
          .graphicsLayer { rotationZ = ringRotation }
          .border(
            width = 1.4.dp,
            brush = Brush.sweepGradient(
              listOf(
                Color(0xFF8FE7FF),
                Color(0xFF4569D4).copy(alpha = 0.16f),
                Color(0xFFB3A0FF),
                Color.Transparent,
                Color(0xFF8FE7FF),
              ),
            ),
            shape = CircleShape,
          )
          .padding(9.dp)
          .border(
            width = 0.8.dp,
            color = Color.White.copy(alpha = 0.20f),
            shape = CircleShape,
          ),
      )
      Box(
        modifier = Modifier
          .size(174.dp)
          .graphicsLayer { rotationZ = counterRotation }
          .border(
            width = 1.dp,
            brush = Brush.linearGradient(
              listOf(Color.Transparent, Color(0xFF7DDCFF), Color.Transparent),
            ),
            shape = CircleShape,
          ),
      )
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Box(
          modifier = Modifier
            .size(116.dp)
            .graphicsLayer {
              scaleX = logoScale
              scaleY = logoScale
            }
            .clip(CircleShape)
            .background(Color(0xFF101827))
            .border(
              width = 1.2.dp,
              color = Color.White.copy(alpha = glowAlpha),
              shape = CircleShape,
            )
            .padding(13.dp),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(R.drawable.ic_launcher_nobg),
            contentDescription = "AURA Music logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Spacer(Modifier.height(26.dp))
        Text(
          text = "AURA",
          color = Color.White,
          fontSize = 31.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 7.sp,
        )
        Text(
          text = "MUSIC",
          color = Color(0xFF9CBFFF),
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 8.sp,
        )
        Spacer(Modifier.height(20.dp))
        Text(
          text = "SOUND. IN MOTION.",
          color = Color.White.copy(alpha = 0.66f),
          fontSize = 10.sp,
          fontWeight = FontWeight.Medium,
          letterSpacing = 2.4.sp,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}
