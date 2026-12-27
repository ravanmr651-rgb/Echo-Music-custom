package echo.music.iad1tya.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** AURA-branded, optional startup intro. Kept Compose-only so it has no Echo artwork/assets. */
@Composable
fun AuraLaunchIntroOverlay(
  visible: Boolean,
  onDismiss: () -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(animationSpec = tween(320)),
    exit = fadeOut(animationSpec = tween(260)),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black)
          .clickable(onClick = onDismiss),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier.size(250.dp)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                colors = listOf(Color(0xFF293D66).copy(alpha = 0.48f), Color.Transparent),
              ),
            ),
      )
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Surface(
          modifier = Modifier.size(86.dp),
          shape = RoundedCornerShape(28.dp),
          color = Color(0xFF161B25),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = "A",
              color = Color.White,
              fontSize = 52.sp,
              fontWeight = FontWeight.Black,
            )
          }
        }
        Spacer(Modifier.height(22.dp))
        Text(
          text = "AURA",
          color = Color.White,
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 5.sp,
        )
        Text(
          text = "MUSIC",
          color = Color(0xFF9CBFFF),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          letterSpacing = 6.sp,
        )
        Spacer(Modifier.height(18.dp))
        Text(
          text = "SOUND. IN MOTION.",
          color = Color.White.copy(alpha = 0.62f),
          style = MaterialTheme.typography.labelSmall,
          letterSpacing = 2.sp,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}
