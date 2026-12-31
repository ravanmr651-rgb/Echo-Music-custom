package echo.music.iad1tya.ui.component

import android.annotation.SuppressLint
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.screens.OptionStats
import echo.music.iad1tya.ui.theme.CyberpunkTextStyles
import echo.music.iad1tya.ui.theme.NothingRed
import echo.music.iad1tya.ui.theme.cyberpunk
import echo.music.iad1tya.ui.theme.isCyberpunkTheme
import echo.music.iad1tya.ui.theme.NothingTextStyles
import echo.music.iad1tya.ui.theme.isNothingTheme
import echo.music.iad1tya.ui.theme.nothing

@Composable
fun <E> ChipsRow(
  chips: List<Pair<E, String>>,
  currentValue: E,
  onValueUpdate: (E) -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
  leading: (@Composable () -> Unit)? = null,
) {
  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing
  val isCyberpunk = MaterialTheme.isCyberpunkTheme
  val cyber = MaterialTheme.cyberpunk
  Row(
    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    modifier =
      modifier
        .fillMaxWidth()
        .padding(top = 8.dp, bottom = 4.dp)
        .horizontalScroll(rememberScrollState())
        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)),
  ) {
    Spacer(Modifier.width(12.dp))

    if (leading != null) {
      leading()
      Spacer(Modifier.width(8.dp))
    }

    chips.forEach { (value, label) ->
      val isSelected = currentValue == value

      val cornerRadius by
        animateDpAsState(
          targetValue = if (isNothing) 999.dp else if (isCyberpunk) 6.dp else 12.dp,
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
          label = "corner_radius",
        )

      FilterChip(
        label = {
          Text(
            text = if (isNothing || isCyberpunk) label.uppercase() else label,
            style =
              when {
                isCyberpunk -> CyberpunkTextStyles.monoBadge.copy(fontSize = 11.sp)
                isNothing -> NothingTextStyles.monoBadge.copy(fontSize = 11.sp)
                else -> MaterialTheme.typography.labelLarge
              },
          )
        },
        selected = isSelected,
        colors =
          when {
            isNothing ->
              FilterChipDefaults.filterChipColors(
                containerColor = tokens.surface1,
                labelColor = tokens.textSecondary,
                selectedContainerColor = tokens.textPrimary,
                selectedLabelColor = tokens.canvas,
                selectedLeadingIconColor = NothingRed,
              )
            isCyberpunk ->
              FilterChipDefaults.filterChipColors(
                containerColor = cyber.surface1,
                labelColor = cyber.textSecondary,
                selectedContainerColor = cyber.surface2,
                selectedLabelColor = cyber.accentCyan,
                selectedLeadingIconColor = cyber.accentMagenta,
                iconColor = cyber.textSecondary,
              )
            else ->
              FilterChipDefaults.filterChipColors(
                containerColor = containerColor,
                selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                selectedLabelColor = MaterialTheme.colorScheme.surface,
                selectedLeadingIconColor = MaterialTheme.colorScheme.surface,
              )
          },
        onClick = { onValueUpdate(value) },
        leadingIcon =
          if (isSelected) {
            if (isNothing) {
              {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(NothingRed))
              }
            } else {
              {
                Icon(
                  imageVector = Icons.Filled.Done,
                  contentDescription = null,
                  tint = if (isCyberpunk) cyber.accentCyan else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
              }
            }
          } else {
            null
          },
        shape =
          when {
            isNothing -> CircleShape
            isCyberpunk -> cyber.pillShape
            else -> RoundedCornerShape(cornerRadius)
          },
        border =
          when {
            isNothing -> BorderStroke(1.dp, if (isSelected) tokens.textPrimary else tokens.border)
            isCyberpunk -> BorderStroke(1.dp, if (isSelected) cyber.accentCyan else cyber.border)
            else -> null
          },
        modifier =
          Modifier
            .then(
              if (isCyberpunk) {
                Modifier.cyberpunkNeonBorder(cyber.pillShape, highlighted = isSelected)
              } else {
                Modifier
              },
            )
            .animateContentSize(
            animationSpec =
              spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
              ),
          ),
      )

      Spacer(Modifier.width(8.dp))
    }
  }
}

@SuppressLint("UnusedContentLambdaTargetStateParameter")
@Composable
fun <Int> ChoiceChipsRow(
  chips: List<Pair<Int, String>>,
  options: List<Pair<OptionStats, String>>,
  selectedOption: OptionStats,
  onSelectionChange: (OptionStats) -> Unit,
  currentValue: Int,
  onValueUpdate: (Int) -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
) {
  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing
  val isCyberpunk = MaterialTheme.isCyberpunkTheme
  val cyber = MaterialTheme.cyberpunk
  var menuExpanded by remember { mutableStateOf(false) }

  var expandIconDegree by remember { mutableFloatStateOf(0f) }
  val rotationAnimation by
    animateFloatAsState(
      targetValue = expandIconDegree,
      animationSpec = tween(durationMillis = 400),
      label = "rotation",
    )

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)),
    ) {
      Spacer(Modifier.width(12.dp))
      Box(contentAlignment = Alignment.Center) {
        FilterChip(
          selected = false,
          modifier = Modifier.padding(horizontal = 4.dp),
          onClick = {
            menuExpanded = !menuExpanded
            expandIconDegree -= 180
          },
          label = {
            val selectedLabel =
              when (selectedOption) {
                OptionStats.WEEKS -> stringResource(id = R.string.weeks)
                OptionStats.MONTHS -> stringResource(id = R.string.months)
                OptionStats.YEARS -> stringResource(id = R.string.years)
                OptionStats.CONTINUOUS -> stringResource(id = R.string.continuous)
              }
            Text(
              text = if (isNothing || isCyberpunk) selectedLabel.uppercase() else selectedLabel,
              style =
                when {
                  isCyberpunk -> CyberpunkTextStyles.monoBadge
                  isNothing -> NothingTextStyles.monoBadge
                  else -> MaterialTheme.typography.labelLarge
                },
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Tune,
              contentDescription = null,
              tint = if (isCyberpunk) cyber.accentCyan else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(FilterChipDefaults.IconSize),
            )
          },
          trailingIcon = {
            Icon(
              painter = painterResource(R.drawable.expand_more),
              contentDescription = null,
              tint = if (isCyberpunk) cyber.accentCyan else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.graphicsLayer(rotationZ = rotationAnimation),
            )
          },
          shape =
            when {
              isNothing -> CircleShape
              isCyberpunk -> cyber.pillShape
              else -> RoundedCornerShape(16.dp)
            },
          border =
            when {
              isNothing -> BorderStroke(1.dp, tokens.border)
              isCyberpunk -> BorderStroke(1.dp, cyber.border)
              else -> null
            },
          colors =
            when {
              isNothing ->
                FilterChipDefaults.filterChipColors(
                  containerColor = tokens.surface1,
                  selectedContainerColor = tokens.textPrimary,
                  labelColor = tokens.textPrimary,
                  selectedLabelColor = tokens.canvas,
                  iconColor = tokens.textSecondary,
                )
              isCyberpunk ->
                FilterChipDefaults.filterChipColors(
                  containerColor = cyber.surface1,
                  selectedContainerColor = cyber.surface2,
                  labelColor = cyber.textSecondary,
                  selectedLabelColor = cyber.accentCyan,
                  iconColor = cyber.accentCyan,
                )
              else ->
                FilterChipDefaults.filterChipColors(
                  containerColor = containerColor,
                  selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                  labelColor = MaterialTheme.colorScheme.onSurface,
                  selectedLabelColor = MaterialTheme.colorScheme.surface,
                  iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
          modifier =
            Modifier
              .then(
                if (isCyberpunk) {
                  Modifier.cyberpunkNeonBorder(cyber.pillShape, highlighted = false)
                } else {
                  Modifier
                },
              ),
        )

        DropdownMenu(
          expanded = menuExpanded,
          onDismissRequest = {
            menuExpanded = false
            expandIconDegree += 180
          },
        ) {
          options.forEach { option ->
            DropdownMenuItem(
              text = { Text(text = option.second) },
              onClick = {
                onSelectionChange(option.first)
                expandIconDegree += 180
                menuExpanded = false
              },
            )
          }
        }
      }

      Box(
        Modifier.height(FilterChipDefaults.Height)
          .padding(horizontal = 4.dp)
          .align(Alignment.CenterVertically),
      ) {
        VerticalDivider()
      }

      chips.forEach { (value, label) ->
        val isSelected = currentValue == value

        val cornerRadius by
          animateDpAsState(
            targetValue = if (isNothing) 999.dp else if (isCyberpunk) 6.dp else 12.dp,
            animationSpec =
              spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
              ),
            label = "corner_radius",
          )

        FilterChip(
          label = {
            Text(
              text = if (isNothing || isCyberpunk) label.uppercase() else label,
              style =
                when {
                  isCyberpunk -> CyberpunkTextStyles.monoBadge
                  isNothing -> NothingTextStyles.monoBadge
                  else -> MaterialTheme.typography.labelLarge
                },
            )
          },
          selected = isSelected,
          colors =
            when {
              isNothing ->
                FilterChipDefaults.filterChipColors(
                  containerColor = tokens.surface1,
                  selectedContainerColor = tokens.textPrimary,
                  labelColor = tokens.textSecondary,
                  selectedLabelColor = tokens.canvas,
                  selectedLeadingIconColor = tokens.canvas,
                )
              isCyberpunk ->
                FilterChipDefaults.filterChipColors(
                  containerColor = cyber.surface1,
                  selectedContainerColor = cyber.surface2,
                  labelColor = cyber.textSecondary,
                  selectedLabelColor = cyber.accentCyan,
                  selectedLeadingIconColor = cyber.accentCyan,
                )
              else ->
                FilterChipDefaults.filterChipColors(
                  containerColor = containerColor,
                  selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                  labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  selectedLabelColor = MaterialTheme.colorScheme.surface,
                  selectedLeadingIconColor = MaterialTheme.colorScheme.surface,
                )
            },
          onClick = { onValueUpdate(value) },
          leadingIcon =
            if (isSelected) {
              {
                if (isNothing) {
                  Box(
                    modifier = Modifier.size(6.dp).clip(CircleShape).background(NothingRed),
                  )
                } else {
                  Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = null,
                    tint = if (isCyberpunk) cyber.accentCyan else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                  )
                }
              }
            } else {
              null
            },
          shape =
            when {
              isNothing -> CircleShape
              isCyberpunk -> cyber.pillShape
              else -> RoundedCornerShape(cornerRadius)
            },
          border =
            when {
              isNothing -> BorderStroke(1.dp, if (isSelected) tokens.textPrimary else tokens.border)
              isCyberpunk -> BorderStroke(1.dp, if (isSelected) cyber.accentCyan else cyber.border)
              else -> null
            },
          modifier =
            Modifier.padding(horizontal = 4.dp)
              .then(
                if (isCyberpunk) {
                  Modifier.cyberpunkNeonBorder(cyber.pillShape, highlighted = isSelected)
                } else {
                  Modifier
                },
              )
              .animateContentSize(
                animationSpec =
                  spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                  ),
              ),
        )
      }
    }
  }
}
