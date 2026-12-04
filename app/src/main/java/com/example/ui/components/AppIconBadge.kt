package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private data class AppVisualSpec(
  val icon: ImageVector,
  val startColor: Color,
  val endColor: Color,
)

private fun appVisualFor(iconKey: String): AppVisualSpec =
  when (iconKey) {
    "whatsapp" -> AppVisualSpec(Icons.AutoMirrored.Rounded.Chat, Color(0xFF25D366), Color(0xFF128C7E))
    "instagram" -> AppVisualSpec(Icons.Rounded.CameraAlt, Color(0xFFF58529), Color(0xFFDD2A7B))
    "facebook" -> AppVisualSpec(Icons.Rounded.Public, Color(0xFF1877F2), Color(0xFF0E53B3))
    "gallery" -> AppVisualSpec(Icons.Rounded.PhotoLibrary, Color(0xFFFF6D00), Color(0xFFE65100))
    "messages" -> AppVisualSpec(Icons.Rounded.Forum, Color(0xFF1A73E8), Color(0xFF0D47A1))
    "gmail" -> AppVisualSpec(Icons.Rounded.AlternateEmail, Color(0xFFEA4335), Color(0xFFB31412))
    "paytm" -> AppVisualSpec(Icons.Rounded.AccountBalanceWallet, Color(0xFF00BAF2), Color(0xFF002E6E))
    "phonepe" -> AppVisualSpec(Icons.Rounded.CurrencyRupee, Color(0xFF6739B7), Color(0xFF452189))
    "settings" -> AppVisualSpec(Icons.Rounded.Settings, Color(0xFF607D8B), Color(0xFF37474F))
    "chrome" -> AppVisualSpec(Icons.Rounded.Language, Color(0xFF4285F4), Color(0xFF34A853))
    "telegram" -> AppVisualSpec(Icons.AutoMirrored.Rounded.Send, Color(0xFF2AABEE), Color(0xFF229ED9))
    else -> AppVisualSpec(Icons.Rounded.Folder, Color(0xFF2962FF), Color(0xFF15389B))
  }

@Composable
fun AppIconBadge(
  iconKey: String,
  contentDescription: String?,
  size: Dp = 46.dp,
  modifier: Modifier = Modifier,
) {
  val spec = appVisualFor(iconKey)
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(14.dp))
        .background(Brush.linearGradient(listOf(spec.startColor, spec.endColor))),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = spec.icon,
      contentDescription = contentDescription,
      tint = Color.White,
      modifier = Modifier.size(size * 0.56f),
    )
  }
}
