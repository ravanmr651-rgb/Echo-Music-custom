package echo.music.iad1tya.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Static AURA wordmark for the Home app bar.
 * Deliberately avoids an infinite animation so the feed stays focused on scroll performance.
 */
@Composable
fun AuraHomeBrandTitle(title: String, modifier: Modifier = Modifier) {
  Text(
    text = title,
    modifier = modifier,
    style =
      MaterialTheme.typography.titleLarge.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 25.sp,
        letterSpacing = (-0.65).sp,
        lineHeight = 29.sp,
      ),
    color = MaterialTheme.colorScheme.onSurface,
    maxLines = 1,
  )
}