package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.UnlockedGreen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
  val strings = LocalStrings.current
  val scaleAnim = remember { Animatable(0.6f) }
  val alphaAnim = remember { Animatable(0f) }

  val pulse = rememberInfiniteTransition(label = "splash_ring")
  val ringScale by
    pulse.animateFloat(
      initialValue = 1f,
      targetValue = 1.18f,
      animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
      label = "ring_scale",
    )

  LaunchedEffect(Unit) {
    scaleAnim.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
    alphaAnim.animateTo(1f, animationSpec = tween(450))
    delay(1100L)
    onFinished()
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(DeepNavy, MaterialTheme.colorScheme.background)
          )
        )
        .systemBarsPadding(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(24.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Box(
          modifier =
            Modifier.size(144.dp)
              .scale(ringScale)
              .clip(CircleShape)
              .background(ElectricBlue.copy(alpha = 0.14f))
              .border(1.5.dp, ElectricBlue.copy(alpha = 0.35f), CircleShape)
        )
        Box(
          modifier =
            Modifier.size(104.dp)
              .scale(scaleAnim.value)
              .clip(RoundedCornerShape(28.dp))
              .background(
                Brush.linearGradient(listOf(ElectricBlue, Color(0xFF15389B)))
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = strings.appName,
            tint = Color.White.copy(alpha = 0.25f),
            modifier = Modifier.size(72.dp),
          )
          Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(40.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(26.dp))
      Text(
        text = strings.appName,
        style = MaterialTheme.typography.displayLarge,
        color = Color.White,
        modifier = Modifier.alpha(alphaAnim.value),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = strings.tagline,
        style = MaterialTheme.typography.bodyLarge,
        color = UnlockedGreen,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.alpha(alphaAnim.value),
      )
    }
  }
}
