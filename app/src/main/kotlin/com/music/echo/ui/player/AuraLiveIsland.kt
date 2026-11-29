package echo.music.iad1tya.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.AuraLiveIslandEnabledKey
import echo.music.iad1tya.extensions.togglePlayPause
import echo.music.iad1tya.utils.rememberPreference

/** Lightweight in-app Dynamic Island; it avoids backdrop blur and system-overlay permissions. */
@Composable
fun AuraLiveIsland(modifier: Modifier = Modifier) {
  val playerConnection = LocalPlayerConnection.current ?: return
  val enabled by rememberPreference(AuraLiveIslandEnabledKey, defaultValue = true)
  val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
  val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
  var expanded by remember { mutableStateOf(false) }

  AnimatedVisibility(
    visible = enabled && isPlaying && mediaMetadata != null,
    enter = fadeIn(tween(180)) + expandVertically(expandFrom = Alignment.Top, animationSpec = tween(180)),
    exit = fadeOut(tween(130)) + shrinkVertically(shrinkTowards = Alignment.Top, animationSpec = tween(130)),
    modifier = modifier,
  ) {
    val shape = RoundedCornerShape(26.dp)
    val scheme = MaterialTheme.colorScheme
    Box(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier =
          Modifier.widthIn(max = 380.dp)
            .clip(shape)
            .background(
              Brush.linearGradient(
                listOf(
                  scheme.surfaceContainerHigh.copy(alpha = 0.96f),
                  scheme.surface.copy(alpha = 0.90f),
                  scheme.surfaceContainer.copy(alpha = 0.96f),
                ),
              ),
            )
            .border(
              1.dp,
              Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.34f), scheme.primary.copy(alpha = 0.22f), Color.White.copy(alpha = 0.12f)),
              ),
              shape,
            )
            .clickable { expanded = !expanded }
            .animateContentSize(tween(190))
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
      ) {
        Box(
          modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(scheme.surfaceVariant),
          contentAlignment = Alignment.Center,
        ) {
          if (!mediaMetadata?.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
              model = mediaMetadata?.thumbnailUrl,
              contentDescription = null,
              modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)),
            )
          } else {
            Icon(painter = painterResource(R.drawable.music_note), contentDescription = null, tint = scheme.primary)
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = mediaMetadata?.title.orEmpty().ifBlank { stringResource(R.string.app_name) },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = scheme.onSurface,
          )
          Text(
            text = if (expanded) mediaMetadata?.artists?.joinToString { it.name }.orEmpty() else stringResource(R.string.aura_live_island_now_playing),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.6.sp),
            color = scheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = { playerConnection.togglePlayPause() }, modifier = Modifier.size(38.dp)) {
          Icon(
            painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
            contentDescription = stringResource(if (isPlaying) R.string.aura_live_island_pause else R.string.aura_live_island_play),
            tint = scheme.onSurface,
            modifier = Modifier.size(19.dp),
          )
        }
      }
    }
  }
}
