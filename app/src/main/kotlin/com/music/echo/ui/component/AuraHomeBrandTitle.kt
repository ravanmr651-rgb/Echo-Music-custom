package echo.music.iad1tya.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.ui.theme.NothingRed
import echo.music.iad1tya.ui.theme.NothingTextStyles
import echo.music.iad1tya.ui.theme.isNothingTheme
import echo.music.iad1tya.ui.theme.nothing

/**
 * Static AURA wordmark for the Home app bar.
 * Deliberately avoids an infinite animation so the feed stays focused on scroll performance.
 */
@Composable
fun AuraHomeBrandTitle(title: String, modifier: Modifier = Modifier) {
  if (MaterialTheme.isNothingTheme) {
    val tokens = MaterialTheme.nothing
    Row(
      modifier = modifier,
      verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(Modifier.size(7.dp).clip(CircleShape).background(NothingRed))
      Text(
        text = title.uppercase(),
        style = NothingTextStyles.screenTitle,
        color = tokens.textPrimary,
        maxLines = 1,
      )
    }
  } else {
    // Keep the active Material typography: Cyberpunk supplies its Mono title style here,
    // while the regular theme uses AURA's selected font.
    Text(
      text = title,
      modifier = modifier,
      style =
        MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Black,
          fontSize = 25.sp,
          letterSpacing = (-0.65).sp,
          lineHeight = 29.sp,
        ),
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
    )
  }
}
