package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NoPhotography
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.local.IntruderLogEntity
import com.example.security.IntruderCameraHelper
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LockedRed
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IntruderLogScreen(
  logs: List<IntruderLogEntity>,
  onDeleteLog: (Int) -> Unit,
  onClearAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val context = LocalContext.current
  var hasCameraPerm by remember {
    mutableStateOf(IntruderCameraHelper.hasCameraPermission(context))
  }
  var inspectedLog by remember { mutableStateOf<IntruderLogEntity?>(null) }

  val cameraPermLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasCameraPerm = granted
    }

  val formatter = remember { SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.intruderLogTitle,
          style = MaterialTheme.typography.headlineMedium,
        )
        if (logs.isNotEmpty()) {
          TextButton(
            onClick = onClearAll,
            modifier = Modifier.testTag("clear_intruder_logs_button"),
          ) {
            Text(strings.clearAllLogs, color = LockedRed)
          }
        }
      }
    }

    if (!hasCameraPerm) {
      item {
        Card(
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(18.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(44.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.intruderCameraEnableTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = strings.intruderCameraEnableDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(8.dp))
              OutlinedButton(
                onClick = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.height(40.dp).testTag("intruder_enable_camera_button"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Text(strings.cameraPermissionBtn)
              }
            }
          }
        }
      }
    }

    if (logs.isEmpty()) {
      item {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp, horizontal = 24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier =
              Modifier.size(84.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(44.dp),
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = strings.intruderEmptyTitle,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = strings.intruderEmptyDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    } else {
      items(logs, key = { it.id }) { log ->
        val hasPhotoFile = !log.photoPath.isNullOrBlank() && File(log.photoPath).exists()
        Card(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .clickable { inspectedLog = log }
              .testTag("intruder_log_card_${log.id}"),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(18.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (hasPhotoFile) {
              AsyncImage(
                model = File(log.photoPath!!),
                contentDescription = log.appName,
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier.size(62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, LockedRed, RoundedCornerShape(14.dp)),
              )
            } else {
              Box(
                modifier =
                  Modifier.size(62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LockedRed.copy(alpha = 0.16f))
                    .border(1.5.dp, LockedRed.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.PersonOff,
                  contentDescription = log.appName,
                  tint = LockedRed,
                  modifier = Modifier.size(30.dp),
                )
              }
            }

            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = LockedRed,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = log.appName,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
              Spacer(modifier = Modifier.height(3.dp))
              Text(
                text = strings.attemptsLabel(log.attemptCount),
                style = MaterialTheme.typography.labelLarge,
                color = LockedRed,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = formatter.format(Date(log.timestamp)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            IconButton(
              onClick = { onDeleteLog(log.id) },
              modifier = Modifier.testTag("delete_intruder_log_${log.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete log",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }

  inspectedLog?.let { log ->
    val hasPhotoFile = !log.photoPath.isNullOrBlank() && File(log.photoPath).exists()
    Dialog(onDismissRequest = { inspectedLog = null }) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          if (hasPhotoFile) {
            AsyncImage(
              model = File(log.photoPath!!),
              contentDescription = log.appName,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(18.dp)),
            )
          } else {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(180.dp)
                  .clip(RoundedCornerShape(18.dp))
                  .background(LockedRed.copy(alpha = 0.12f)),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  imageVector = Icons.Rounded.NoPhotography,
                  contentDescription = null,
                  tint = LockedRed,
                  modifier = Modifier.size(48.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = log.reason,
                  style = MaterialTheme.typography.bodyMedium,
                  color = LockedRed,
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
          Text(text = log.appName, style = MaterialTheme.typography.titleLarge)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = formatter.format(Date(log.timestamp)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(onClick = { inspectedLog = null }, modifier = Modifier.fillMaxWidth()) {
            Text(strings.closeLabel)
          }
        }
      }
    }
  }
}
