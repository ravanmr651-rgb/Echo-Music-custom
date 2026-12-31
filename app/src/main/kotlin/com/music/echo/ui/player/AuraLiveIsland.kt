package echo.music.iad1tya.ui.player

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.AuraLiveIslandEnabledKey
import echo.music.iad1tya.constants.AuraLowEndModeKey
import echo.music.iad1tya.extensions.togglePlayPause
import echo.music.iad1tya.utils.rememberPreference
import echo.music.iad1tya.ui.theme.NothingRed
import echo.music.iad1tya.ui.theme.cyberpunk
import echo.music.iad1tya.ui.theme.isCyberpunkTheme
import echo.music.iad1tya.ui.theme.isNothingTheme
import echo.music.iad1tya.ui.theme.nothing
import kotlinx.coroutines.delay

/**
 * iPhone-inspired in-app Live Island.
 *
 * The island is drawn over the app content, not in the app bar, so it can sit just
 * below the status-bar/camera area without pushing the screen down. It deliberately
 * uses layered gradients and a static edge highlight instead of real-time blur.
 */
@Composable
fun AuraLiveIsland(modifier: Modifier = Modifier) {
  val playerConnection = LocalPlayerConnection.current ?: return
  val enabled by rememberPreference(AuraLiveIslandEnabledKey, defaultValue = true)
  val lowEndPerformance by rememberPreference(AuraLowEndModeKey, defaultValue = false)
  val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
  val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
  val isCyberpunk = MaterialTheme.isCyberpunkTheme
  val isNothing = MaterialTheme.isNothingTheme
  val cyber = MaterialTheme.cyberpunk
  val nothing = MaterialTheme.nothing

  var expanded by remember { mutableStateOf(false) }
  var compact by remember { mutableStateOf(true) }
  var docked by remember { mutableStateOf(false) }

  val visible = enabled && mediaMetadata != null

  LaunchedEffect(enabled, mediaMetadata?.id, isPlaying) {
    if (!enabled || mediaMetadata == null) {
      expanded = false
      compact = true
      docked = false
    } else if (isPlaying) {
      // New track: arrive as a wide island, then settle into the regular pill.
      expanded = false
      docked = false
      compact = false
      delay(2_400)
      compact = true
    } else {
      docked = false
      compact = true
    }
  }

  // Once the pill has stayed compact for 6.5 seconds, tuck it beside the camera cutout.
  // Opening the island, pausing playback, or changing tracks cancels this timer.
  LaunchedEffect(enabled, mediaMetadata?.id, isPlaying, compact, expanded, docked) {
    if (enabled && mediaMetadata != null && isPlaying && compact && !expanded && !docked) {
      delay(6_500)
      if (enabled && mediaMetadata != null && isPlaying && compact && !expanded && !docked) {
        docked = true
      }
    }
  }

  // Only the expanded card consumes Back. The compact camera orb must not
  // steal the system Back press; it remains tappable to return to the pill.
  BackHandler(enabled = expanded) {
    expanded = false
  }

  val targetWidth =
    when {
      docked -> 46.dp
      expanded -> 320.dp
      compact -> 126.dp
      else -> 232.dp
    }
  val targetHeight =
    when {
      docked -> 46.dp
      expanded -> 166.dp
      compact -> 44.dp
      else -> 56.dp
    }
  val islandWidth by
    animateDpAsState(
      targetValue = targetWidth,
      animationSpec =
        spring(
          dampingRatio =
            when {
              lowEndPerformance -> 0.95f
              isCyberpunk -> 0.76f
              isNothing -> 0.85f
              else -> 0.82f
            },
          stiffness =
            when {
              lowEndPerformance -> 680f
              isCyberpunk -> 620f
              isNothing -> 550f
              else -> 380f
            },
        ),
      label = "auraIslandWidth",
    )
  val islandHeight by
    animateDpAsState(
      targetValue = targetHeight,
      animationSpec =
        spring(
          dampingRatio =
            when {
              lowEndPerformance -> 0.95f
              isCyberpunk -> 0.76f
              isNothing -> 0.85f
              else -> 0.82f
            },
          stiffness =
            when {
              lowEndPerformance -> 680f
              isCyberpunk -> 620f
              isNothing -> 550f
              else -> 380f
            },
        ),
      label = "auraIslandHeight",
    )

  val scheme = MaterialTheme.colorScheme
  val islandText =
    when {
      isCyberpunk -> cyber.textPrimary
      isNothing -> nothing.textPrimary
      else -> Color.White
    }
  val islandMutedText =
    when {
      isCyberpunk -> cyber.textSecondary
      isNothing -> nothing.textSecondary
      else -> Color.White.copy(alpha = 0.68f)
    }
  val islandAccent =
    when {
      isCyberpunk -> cyber.accentCyan
      isNothing -> NothingRed
      else -> scheme.primary
    }
  val islandBackgroundBrush =
    when {
      isCyberpunk ->
        Brush.linearGradient(listOf(cyber.surface2, cyber.canvas, cyber.surface1))
      isNothing ->
        Brush.linearGradient(listOf(nothing.surface1, nothing.canvas, nothing.surface1))
      else ->
        Brush.linearGradient(
          listOf(Color(0xF51B1D24), Color(0xF0262932), Color(0xF20D0F14)),
        )
    }
  val islandBorderBrush =
    when {
      isCyberpunk ->
        Brush.linearGradient(listOf(cyber.accentCyan, cyber.accentMagenta, cyber.accentYellow))
      isNothing ->
        Brush.linearGradient(
          listOf(nothing.textPrimary.copy(alpha = 0.78f), NothingRed, nothing.border),
        )
      else ->
        Brush.linearGradient(
          listOf(
            Color.White.copy(alpha = 0.62f),
            scheme.primary.copy(alpha = 0.56f),
            Color.White.copy(alpha = 0.16f),
          ),
        )
    }
  val controlBandBrush =
    when {
      isCyberpunk ->
        Brush.verticalGradient(listOf(cyber.surface2, cyber.surface1))
      isNothing ->
        Brush.verticalGradient(listOf(nothing.surface2, nothing.surface1))
      else ->
        Brush.verticalGradient(
          listOf(Color.White.copy(alpha = 0.13f), Color.White.copy(alpha = 0.055f)),
        )
    }
  val controlBorder =
    when {
      isCyberpunk -> cyber.border
      isNothing -> nothing.border
      else -> Color.White.copy(alpha = 0.17f)
    }
  val controlButtonShape =
    if (isCyberpunk) cyber.pillShape else CircleShape
  val controlBandShape =
    when {
      isCyberpunk -> cyber.cardShape
      isNothing -> RoundedCornerShape(18.dp)
      else -> RoundedCornerShape(22.dp)
    }
  val playButtonBrush =
    when {
      isCyberpunk -> Brush.verticalGradient(listOf(cyber.accentCyan, cyber.accentMagenta))
      isNothing -> Brush.verticalGradient(listOf(nothing.textPrimary, nothing.surface2))
      else -> Brush.verticalGradient(listOf(Color.White, Color(0xFFE3E9F5)))
    }
  val playButtonContentColor =
    when {
      isCyberpunk -> cyber.canvas
      isNothing -> nothing.canvas
      else -> Color(0xFF151820)
    }
  val playButtonBorder =
    when {
      isCyberpunk -> cyber.accentYellow
      isNothing -> nothing.textPrimary.copy(alpha = 0.75f)
      else -> Color.White.copy(alpha = 0.92f)
    }

  Box(modifier = modifier) {
    // This transparent hit target makes a tap anywhere outside the expanded card collapse it.
    if (expanded && visible) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(Color.Transparent)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
            ) {
              expanded = false
            },
      )
    }

    AnimatedVisibility(
      visible = visible,
      modifier = Modifier.align(Alignment.TopCenter),
      enter =
        if (lowEndPerformance) {
          fadeIn(tween(135)) +
            slideInVertically(animationSpec = tween(165)) { -it / 3 }
        } else {
          fadeIn(tween(180)) +
            slideInVertically(
              animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
            ) { -it / 2 } +
            scaleIn(
              initialScale = 0.88f,
              animationSpec = spring(dampingRatio = 0.68f, stiffness = 430f),
            )
        },
      exit =
        if (lowEndPerformance) {
          fadeOut(tween(120)) + slideOutVertically(animationSpec = tween(135)) { -it / 4 }
        } else {
          fadeOut(tween(150)) +
            slideOutVertically(animationSpec = tween(170)) { -it / 3 } +
            scaleOut(targetScale = 0.94f, animationSpec = tween(150))
        },
    ) {
      Box(
        modifier =
          // Keep both pill and orb centered on the display camera cutout.
          Modifier.windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top))
            .padding(top = if (docked) 0.dp else 6.dp),
        contentAlignment = Alignment.TopCenter,
      ) {
        val shape =
          when {
            docked -> CircleShape
            expanded && isCyberpunk -> cyber.cardShape
            expanded && isNothing -> RoundedCornerShape(24.dp)
            expanded -> RoundedCornerShape(30.dp)
            isCyberpunk -> cyber.pillShape
            isNothing -> RoundedCornerShape(22.dp)
            else -> RoundedCornerShape(50)
          }

        Box(
          modifier =
            Modifier.width(islandWidth)
              .height(islandHeight)
              .shadow(if (lowEndPerformance) 5.dp else 12.dp, shape, clip = false)
              .clip(shape)
              .background(islandBackgroundBrush)
              .border(if (isCyberpunk) 1.5.dp else 1.dp, islandBorderBrush, shape)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
              ) {
                if (docked) {
                  // Tap the camera-side dot to bring the compact pill back.
                  docked = false
                  compact = true
                  expanded = false
                } else {
                  expanded = !expanded
                }
              }
              .padding(
                horizontal = if (docked) 4.dp else if (expanded) 15.dp else 11.dp,
                vertical = if (docked) 4.dp else if (expanded) 13.dp else 5.dp,
              ),
        ) {
          val contentMode = when {
            docked -> 3
            expanded -> 2
            compact -> 0
            else -> 1
          }

          AnimatedContent(
            targetState = contentMode,
            transitionSpec = {
              if (lowEndPerformance) {
                fadeIn(tween(125)) togetherWith fadeOut(tween(95))
              } else {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(190))) togetherWith
                  (fadeOut(tween(120)) + scaleOut(targetScale = 0.98f, animationSpec = tween(130)))
              }
            },
            label = "auraIslandContent",
          ) { mode ->
            when (mode) {
              3 -> {
                // Camera-side orb: use a single render-layer animation value for
                // convincing X/Y parallax without recomposing the whole island every frame.
                val dockTransition = rememberInfiniteTransition(label = "auraIslandDockOrb")
                val dockPhase =
                  dockTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec =
                      infiniteRepeatable(
                        tween(when { lowEndPerformance -> 3_800; isCyberpunk -> 2_200; isNothing -> 3_600; else -> 3_000 }),
                        repeatMode = RepeatMode.Reverse,
                      ),
                    label = "dockOrbPhase",
                  )
                val rimBrush =
                  Brush.sweepGradient(
                    listOf(
                      islandText.copy(alpha = 0.98f),
                      islandAccent.copy(alpha = 0.98f),
                      (if (isCyberpunk) cyber.accentMagenta else if (isNothing) NothingRed else scheme.tertiary).copy(alpha = 0.55f),
                      islandText.copy(alpha = 0.82f),
                      islandAccent.copy(alpha = 0.70f),
                    ),
                  )
                Box(
                  modifier =
                    Modifier.fillMaxSize()
                      .padding(1.dp)
                      .graphicsLayer {
                        val phase = dockPhase.value * 6.2831855f
                        val depth = if (lowEndPerformance) 17f else 34f
                        rotationY = kotlin.math.sin(phase) * depth
                        rotationX = kotlin.math.cos(phase) * (if (lowEndPerformance) 11f else 24f)
                        rotationZ = kotlin.math.sin(phase * 0.5f) * (if (lowEndPerformance) 3f else 7f)
                        val pulse = 0.985f + kotlin.math.cos(phase) * 0.018f
                        scaleX = pulse
                        scaleY = pulse
                        cameraDistance = 48.dp.toPx()
                      }
                      .clip(CircleShape)
                      .background(
                        Brush.radialGradient(
                          listOf(
                            islandText.copy(alpha = 0.34f),
                            islandAccent.copy(alpha = 0.24f),
                            if (isCyberpunk) cyber.surface2 else if (isNothing) nothing.surface2 else Color(0xFF171923),
                            if (isCyberpunk) cyber.canvas else if (isNothing) nothing.canvas else Color(0xFF05060A),
                          ),
                        ),
                      )
                      .border(2.dp, rimBrush, CircleShape)
                      .padding(2.dp)
                      .border(0.8.dp, Color.White.copy(alpha = 0.48f), CircleShape)
                      .padding(2.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  IslandArtwork(
                    url = mediaMetadata?.thumbnailUrl,
                    size = 32.dp,
                    cornerRadius = 50.dp,
                  )
                  // Convex lighting: a soft top reflection and lower hemisphere shade
                  // make the album artwork read as a glass-covered 3D lens.
                  Box(
                    modifier =
                      Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                          listOf(
                            Color.White.copy(alpha = 0.20f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.42f),
                          ),
                        ),
                      ),
                  )
                  Box(
                    modifier =
                      Modifier.align(Alignment.TopStart)
                        .padding(start = 7.dp, top = 5.dp)
                        .width(22.dp)
                        .height(11.dp)
                        .graphicsLayer { rotationZ = -28f }
                        .background(
                          Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.98f), Color.White.copy(alpha = 0.02f)),
                          ),
                          CircleShape,
                        ),
                  )
                  Box(
                    modifier =
                      Modifier.align(Alignment.BottomEnd)
                        .padding(end = 5.dp, bottom = 5.dp)
                        .size(9.dp)
                        .background(
                          Brush.radialGradient(
                            listOf(Color.Black.copy(alpha = 0.66f), Color.Transparent),
                          ),
                          CircleShape,
                        ),
                  )
                }
              }

              2 -> {
                Column(
                  modifier = Modifier.fillMaxSize(),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp),
                  ) {
                    IslandArtwork(
                      url = mediaMetadata?.thumbnailUrl,
                      size = 62.dp,
                      cornerRadius = 18.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = mediaMetadata?.title.orEmpty().ifBlank { stringResource(R.string.app_name) },
                        color = islandText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall.copy(
                          fontWeight = FontWeight.Bold,
                          fontSize = 14.sp,
                        ),
                      )
                      Spacer(Modifier.height(4.dp))
                      Text(
                        text = mediaMetadata?.artists?.joinToString { it.name }.orEmpty()
                          .ifBlank { stringResource(R.string.aura_live_island_now_playing) },
                        color = islandMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                      )
                    }
                  }

                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(58.dp)
                        .clip(controlBandShape)
                        .background(controlBandBrush)
                        .border(1.dp, controlBorder, controlBandShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                  ) {
                    IconButton(
                      onClick = { playerConnection.seekToPrevious() },
                      modifier =
                        Modifier.size(42.dp)
                          .clip(controlButtonShape)
                          .background(
                            when {
                              isCyberpunk -> cyber.surface1
                              isNothing -> nothing.surface1
                              else -> Color.White.copy(alpha = 0.09f)
                            },
                          )
                          .border(1.dp, controlBorder, controlButtonShape),
                    ) {
                      Icon(
                        painter = painterResource(R.drawable.skip_previous),
                        contentDescription = "Previous track",
                        tint = islandText.copy(alpha = 0.94f),
                        modifier = Modifier.size(21.dp),
                      )
                    }
                    IconButton(
                      onClick = { playerConnection.togglePlayPause() },
                      modifier =
                        Modifier.size(48.dp)
                          .clip(controlButtonShape)
                          .background(playButtonBrush)
                          .border(1.dp, playButtonBorder, controlButtonShape),
                    ) {
                      AnimatedContent(
                        targetState = isPlaying,
                        transitionSpec = {
                          (fadeIn(tween(145)) + scaleIn(initialScale = 0.82f, animationSpec = tween(165))) togetherWith
                            (fadeOut(tween(95)) + scaleOut(targetScale = 0.82f, animationSpec = tween(125)))
                        },
                        label = "auraIslandPlayPauseGlyph",
                      ) { playing ->
                        Icon(
                          painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                          contentDescription =
                            stringResource(if (playing) R.string.aura_live_island_pause else R.string.aura_live_island_play),
                          tint = playButtonContentColor,
                          modifier = Modifier.size(23.dp),
                        )
                      }
                    }
                    IconButton(
                      onClick = { playerConnection.seekToNext() },
                      modifier =
                        Modifier.size(42.dp)
                          .clip(controlButtonShape)
                          .background(
                            when {
                              isCyberpunk -> cyber.surface1
                              isNothing -> nothing.surface1
                              else -> Color.White.copy(alpha = 0.09f)
                            },
                          )
                          .border(1.dp, controlBorder, controlButtonShape),
                    ) {
                      Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = "Next track",
                        tint = islandText.copy(alpha = 0.94f),
                        modifier = Modifier.size(21.dp),
                      )
                    }
                  }
                }
              }

              1 -> {
                Row(
                  modifier = Modifier.fillMaxSize(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                  IslandArtwork(
                    url = mediaMetadata?.thumbnailUrl,
                    size = 36.dp,
                    cornerRadius = 11.dp,
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = mediaMetadata?.title.orEmpty().ifBlank { stringResource(R.string.app_name) },
                      color = islandText,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                      text = stringResource(R.string.aura_live_island_now_playing),
                      color = Color.White.copy(alpha = 0.62f),
                      maxLines = 1,
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                    )
                  }
                  AuraIslandWaveform(isPlaying = isPlaying, tint = islandAccent, animated = !lowEndPerformance && isPlaying)
                }
              }

              else -> {
                Row(
                  modifier = Modifier.fillMaxSize(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  IslandArtwork(
                    url = mediaMetadata?.thumbnailUrl,
                    size = 26.dp,
                    cornerRadius = 9.dp,
                  )
                  Spacer(Modifier.width(12.dp))
                  AuraIslandWaveform(isPlaying = isPlaying, tint = islandAccent, animated = !lowEndPerformance && isPlaying)
                }
              }
            }
          }

          // A fine reflective edge gives the pill a glass lens finish without a live blur pass.
          Box(
            modifier =
              Modifier.align(Alignment.TopCenter)
                .fillMaxWidth(0.72f)
                .height(1.dp)
                .background(
                  Brush.horizontalGradient(
                    listOf(Color.Transparent, islandText.copy(alpha = 0.56f), Color.Transparent),
                  ),
                ),
          )
        }
      }
    }
  }
}

@Composable
private fun IslandArtwork(
  url: String?,
  size: Dp,
  cornerRadius: Dp,
) {
  val artworkSurface =
    when {
      MaterialTheme.isCyberpunkTheme -> MaterialTheme.cyberpunk.surface2
      MaterialTheme.isNothingTheme -> MaterialTheme.nothing.surface2
      else -> Color.White.copy(alpha = 0.10f)
    }
  val artworkIcon =
    when {
      MaterialTheme.isCyberpunkTheme -> MaterialTheme.cyberpunk.accentCyan
      MaterialTheme.isNothingTheme -> MaterialTheme.nothing.textSecondary
      else -> Color.White.copy(alpha = 0.80f)
    }
  Box(
    modifier =
      Modifier.size(size)
        .clip(RoundedCornerShape(cornerRadius))
        .background(artworkSurface),
    contentAlignment = Alignment.Center,
  ) {
    if (!url.isNullOrBlank()) {
      AsyncImage(
        model = url,
        contentDescription = "Song artwork",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Icon(
        painter = painterResource(R.drawable.music_note),
        contentDescription = null,
        tint = artworkIcon,
        modifier = Modifier.size(size * 0.48f),
      )
    }
  }
}

@Composable
private fun AuraIslandWaveform(
  isPlaying: Boolean,
  tint: Color,
  animated: Boolean,
) {
  if (!animated) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      listOf(5.dp, 10.dp, 7.dp).forEach { barHeight ->
        Box(
          modifier =
            Modifier.width(3.dp)
              .height(barHeight)
              .clip(CircleShape)
              .background(tint.copy(alpha = if (isPlaying) 0.90f else 0.50f)),
        )
      }
    }
    return
  }

  val transition = rememberInfiniteTransition(label = "auraIslandWave")
  val first by
    transition.animateFloat(
      initialValue = 4f,
      targetValue = 12f,
      animationSpec = infiniteRepeatable(tween(430), repeatMode = RepeatMode.Reverse),
      label = "waveOne",
    )
  val second by
    transition.animateFloat(
      initialValue = 11f,
      targetValue = 5f,
      animationSpec = infiniteRepeatable(tween(510), repeatMode = RepeatMode.Reverse),
      label = "waveTwo",
    )
  val third by
    transition.animateFloat(
      initialValue = 6f,
      targetValue = 14f,
      animationSpec = infiniteRepeatable(tween(470), repeatMode = RepeatMode.Reverse),
      label = "waveThree",
    )

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    listOf(first, second, third).forEach { animatedHeight ->
      Box(
        modifier =
          Modifier.width(3.dp)
            .height(if (isPlaying) animatedHeight.dp else 4.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = if (isPlaying) 0.96f else 0.55f)),
      )
    }
  }
}
