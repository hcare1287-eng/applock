package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.HapticHelper
import kotlin.math.roundToInt

@Composable
fun PinDotsRow(
  enteredLength: Int,
  totalDigits: Int = 4,
  isError: Boolean = false,
  isSuccess: Boolean = false,
  shakeTrigger: Int = 0,
  modifier: Modifier = Modifier,
) {
  val shakeOffset = remember { Animatable(0f) }

  LaunchedEffect(shakeTrigger) {
    if (shakeTrigger > 0) {
      val sequence = listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f)
      sequence.forEach { target ->
        shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 45))
      }
    }
  }

  Row(
    modifier = modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
    horizontalArrangement = Arrangement.spacedBy(18.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    repeat(totalDigits) { index ->
      val filled = index < enteredLength
      val scale by
        animateFloatAsState(
          targetValue = if (filled) 1.25f else 1f,
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
          label = "pin_dot_scale_$index",
        )
      val fillColor by
        animateColorAsState(
          targetValue =
            when {
              isError -> MaterialTheme.colorScheme.error
              isSuccess -> MaterialTheme.colorScheme.secondary
              filled -> MaterialTheme.colorScheme.primary
              else -> Color.Transparent
            },
          label = "pin_dot_color_$index",
        )
      val borderColor by
        animateColorAsState(
          targetValue =
            when {
              isError -> MaterialTheme.colorScheme.error
              isSuccess -> MaterialTheme.colorScheme.secondary
              filled -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            },
          label = "pin_dot_border_$index",
        )

      Box(
        modifier =
          Modifier.size(18.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(fillColor)
            .border(width = 2.dp, color = borderColor, shape = CircleShape)
      )
    }
  }
}

@Composable
fun AndroidPinKeypad(
  enabled: Boolean = true,
  showBiometricKey: Boolean = false,
  showFaceKey: Boolean = false,
  keySize: Dp = 74.dp,
  onDigitClick: (String) -> Unit,
  onBackspaceClick: () -> Unit,
  onBiometricClick: () -> Unit = {},
  onFaceClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
  val subLetters =
    mapOf(
      "1" to "",
      "2" to "ABC",
      "3" to "DEF",
      "4" to "GHI",
      "5" to "JKL",
      "6" to "MNO",
      "7" to "PQRS",
      "8" to "TUV",
      "9" to "WXYZ",
      "0" to "+",
    )

  Column(
    modifier = modifier.widthIn(max = 310.dp).fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    rows.forEach { rowDigits ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        rowDigits.forEach { digit ->
          KeypadDigitButton(
            digit = digit,
            subLabel = subLetters[digit].orEmpty(),
            size = keySize,
            enabled = enabled,
            onClick = {
              HapticHelper.vibrateTap(context)
              onDigitClick(digit)
            },
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Bottom-left action slot (Fingerprint or Face or Spacer)
      if (showBiometricKey) {
        KeypadActionButton(
          size = keySize,
          enabled = enabled,
          testTag = "keypad_biometric_button",
          contentDescription = "Fingerprint Unlock",
          tint = MaterialTheme.colorScheme.primary,
          onClick = {
            HapticHelper.vibrateTap(context)
            onBiometricClick()
          },
        ) {
          Icon(
            imageVector = Icons.Rounded.Fingerprint,
            contentDescription = null,
            modifier = Modifier.size(30.dp),
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      } else if (showFaceKey) {
        KeypadActionButton(
          size = keySize,
          enabled = enabled,
          testTag = "keypad_face_button",
          contentDescription = "Face Unlock",
          tint = MaterialTheme.colorScheme.primary,
          onClick = {
            HapticHelper.vibrateTap(context)
            onFaceClick()
          },
        ) {
          Icon(
            imageVector = Icons.Rounded.Face,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      } else {
        Spacer(modifier = Modifier.size(keySize))
      }

      KeypadDigitButton(
        digit = "0",
        subLabel = "+",
        size = keySize,
        enabled = enabled,
        onClick = {
          HapticHelper.vibrateTap(context)
          onDigitClick("0")
        },
      )

      KeypadActionButton(
        size = keySize,
        enabled = enabled,
        testTag = "keypad_backspace_button",
        contentDescription = "Backspace",
        tint = MaterialTheme.colorScheme.onSurface,
        onClick = {
          HapticHelper.vibrateTap(context)
          onBackspaceClick()
        },
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Backspace,
          contentDescription = null,
          modifier = Modifier.size(24.dp),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun KeypadDigitButton(
  digit: String,
  subLabel: String,
  size: Dp,
  enabled: Boolean,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.91f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh),
      label = "digit_scale_$digit",
    )

  Box(
    modifier =
      Modifier.size(size)
        .scale(scale)
        .clip(CircleShape)
        .background(
          if (isPressed && enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
          shape = CircleShape,
        )
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = ripple(bounded = true),
          onClick = onClick,
        )
        .testTag("keypad_digit_$digit"),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = digit,
        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
        fontWeight = FontWeight.SemiBold,
        color =
          if (enabled) MaterialTheme.colorScheme.onSurface
          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
      )
      if (subLabel.isNotEmpty()) {
        Text(
          text = subLabel,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
      }
    }
  }
}

@Composable
private fun KeypadActionButton(
  size: Dp,
  enabled: Boolean,
  testTag: String,
  contentDescription: String,
  tint: Color,
  onClick: () -> Unit,
  content: @Composable () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.90f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh),
      label = "action_scale_$testTag",
    )

  Box(
    modifier =
      Modifier.size(size)
        .scale(scale)
        .clip(CircleShape)
        .background(tint.copy(alpha = if (isPressed && enabled) 0.16f else 0.08f))
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = ripple(bounded = true),
          onClickLabel = contentDescription,
          onClick = onClick,
        )
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}
