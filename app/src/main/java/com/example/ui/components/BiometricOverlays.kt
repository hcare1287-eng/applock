package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.security.HapticHelper
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.delay

@Composable
fun DemoBiometricDialog(
  onDismiss: () -> Unit,
  onSuccess: () -> Unit,
  onFail: () -> Unit,
) {
  val strings = LocalStrings.current
  val context = LocalContext.current
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val infinite = rememberInfiniteTransition(label = "bio_pulse")
  val pulseScale by
    infinite.animateFloat(
      initialValue = 0.94f,
      targetValue = 1.10f,
      animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
      label = "bio_scale",
    )

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier.size(88.dp)
              .scale(pulseScale)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
              .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Fingerprint,
            contentDescription = strings.demoBioTitle,
            tint =
              if (errorMsg != null) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = strings.demoBioTitle,
          style = MaterialTheme.typography.titleLarge,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = errorMsg ?: strings.demoBioHint,
          style = MaterialTheme.typography.bodyMedium,
          color =
            if (errorMsg != null) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(20.dp))
        Button(
          onClick = {
            HapticHelper.vibrateSuccess(context)
            onSuccess()
          },
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("demo_biometric_match_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(strings.simulateMatch)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              HapticHelper.vibrateError(context)
              errorMsg = strings.fingerprintMismatch
              onFail()
            },
            modifier = Modifier.weight(1f).height(48.dp).testTag("demo_biometric_fail_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
          ) {
            Text(strings.simulateFail, maxLines = 1)
          }
          TextButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f).height(48.dp).testTag("demo_biometric_cancel_button"),
          ) {
            Text(strings.biometricCancel, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
fun FaceScanDialog(
  onDismiss: () -> Unit,
  onSuccess: () -> Unit,
) {
  val strings = LocalStrings.current
  val context = LocalContext.current
  var matched by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    delay(1550L)
    matched = true
    HapticHelper.vibrateSuccess(context)
    delay(550L)
    onSuccess()
  }

  val infinite = rememberInfiniteTransition(label = "face_scan")
  val scanProgress by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Reverse),
      label = "scan_line",
    )

  val primaryColor = MaterialTheme.colorScheme.primary
  val successColor = MaterialTheme.colorScheme.secondary

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = strings.faceScanTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(18.dp))

        Box(
          modifier =
            Modifier.size(168.dp)
              .clip(CircleShape)
              .background(Color(0xFF0A1128))
              .border(
                width = 3.dp,
                color = if (matched) successColor else primaryColor,
                shape = CircleShape,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (matched) Icons.Rounded.CheckCircle else Icons.Rounded.Face,
            contentDescription = strings.faceScanTitle,
            tint = if (matched) successColor else primaryColor.copy(alpha = 0.9f),
            modifier = Modifier.size(82.dp),
          )

          androidx.compose.animation.AnimatedVisibility(visible = !matched) {
            Canvas(modifier = Modifier.size(168.dp)) {
              val y = size.height * (0.15f + 0.70f * scanProgress)
              drawLine(
                brush =
                  Brush.horizontalGradient(
                    listOf(Color.Transparent, primaryColor, Color(0xFF00E5FF), Color.Transparent)
                  ),
                start = Offset(12f, y),
                end = Offset(size.width - 12f, y),
                strokeWidth = 6f,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
          text = if (matched) strings.faceScanSuccess else strings.faceScanHint,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.Medium,
          color = if (matched) successColor else MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(14.dp))
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.width(140.dp).height(48.dp).testTag("face_scan_cancel_button"),
        ) {
          Text(strings.cancelLabel)
        }
      }
    }
  }
}
