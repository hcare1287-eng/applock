package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.SecuritySettings
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  settings: SecuritySettings,
  onChangePin: suspend (oldPin: String, newPin: String) -> Boolean,
  onToggleBiometric: (Boolean) -> Unit,
  onToggleFaceUnlock: (Boolean) -> Unit,
  onAutoLockSelected: (Int) -> Unit,
  onThemeSelected: (AppThemeMode) -> Unit,
  onLanguageSelected: (AppLanguage) -> Unit,
  onToggleCalculatorCover: (Boolean) -> Unit,
  onBuildBackupJson: suspend () -> String,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var showChangePinDialog by remember { mutableStateOf(false) }
  var showPrivacyDialog by remember { mutableStateOf(false) }
  var exportedJson by remember { mutableStateOf<String?>(null) }
  var autoLockExpanded by remember { mutableStateOf(false) }

  val autoLockOptions =
    listOf(
      0 to strings.autoLockImmediate,
      60 to strings.autoLock1Min,
      300 to strings.autoLock5Min,
    )
  val currentAutoLockLabel =
    autoLockOptions.firstOrNull { it.first == settings.autoLockSeconds }?.second
      ?: strings.autoLockImmediate

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Text(
        text = strings.settingsTitle,
        style = MaterialTheme.typography.headlineMedium,
      )
    }

    // Security Section
    item {
      SectionHeader(strings.sectionSecurity)
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          SettingsClickableRow(
            icon = Icons.Rounded.LockReset,
            title = strings.changePinTitle,
            subtitle = strings.changePinSubtitle,
            testTag = "settings_change_pin_row",
            onClick = { showChangePinDialog = true },
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
          SettingsSwitchRow(
            icon = Icons.Rounded.Fingerprint,
            title = strings.fingerprintToggle,
            checked = settings.biometricEnabled,
            testTag = "settings_biometric_switch",
            onCheckedChange = onToggleBiometric,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
          SettingsSwitchRow(
            icon = Icons.Rounded.Face,
            title = strings.faceUnlockToggle,
            checked = settings.faceUnlockEnabled,
            testTag = "settings_face_switch",
            onCheckedChange = onToggleFaceUnlock,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = strings.autoLockLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            ExposedDropdownMenuBox(
              expanded = autoLockExpanded,
              onExpandedChange = { autoLockExpanded = it },
            ) {
              OutlinedTextField(
                value = currentAutoLockLabel,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                  ExposedDropdownMenuDefaults.TrailingIcon(expanded = autoLockExpanded)
                },
                modifier =
                  Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("settings_autolock_dropdown"),
                shape = RoundedCornerShape(14.dp),
              )
              ExposedDropdownMenu(
                expanded = autoLockExpanded,
                onDismissRequest = { autoLockExpanded = false },
              ) {
                autoLockOptions.forEach { (sec, label) ->
                  DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                      onAutoLockSelected(sec)
                      autoLockExpanded = false
                    },
                  )
                }
              }
            }
          }
        }
      }
    }

    // Appearance & Language Section
    item {
      SectionHeader(strings.sectionAppearance)
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Palette,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = strings.themeLabel, style = MaterialTheme.typography.titleMedium)
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              AppThemeMode.DARK to strings.themeDark,
              AppThemeMode.LIGHT to strings.themeLight,
              AppThemeMode.AMOLED to strings.themeAmoled,
            ).forEach { (mode, label) ->
              FilterChip(
                selected = settings.themeMode == mode,
                onClick = { onThemeSelected(mode) },
                label = { Text(label) },
                modifier = Modifier.testTag("theme_chip_${mode.name}"),
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Language,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = strings.languageLabel, style = MaterialTheme.typography.titleMedium)
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              AppLanguage.HINGLISH to "Hinglish",
              AppLanguage.ENGLISH to "English",
              AppLanguage.PUNJABI to "ਪੰਜਾਬੀ",
            ).forEach { (lang, label) ->
              FilterChip(
                selected = settings.language == lang,
                onClick = { onLanguageSelected(lang) },
                label = { Text(label) },
                modifier = Modifier.testTag("language_chip_${lang.name}"),
              )
            }
          }
        }
      }
    }

    // Stealth & Backup Section
    item {
      SectionHeader(strings.sectionStealthBackup)
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          SettingsSwitchRow(
            icon = Icons.Rounded.Calculate,
            title = strings.calculatorCoverTitle,
            subtitle = strings.calculatorCoverDesc,
            checked = settings.calculatorCoverEnabled,
            testTag = "settings_calculator_cover_switch",
            onCheckedChange = onToggleCalculatorCover,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
          SettingsClickableRow(
            icon = Icons.Rounded.Download,
            title = strings.exportSettingsTitle,
            subtitle = strings.exportSettingsDesc,
            testTag = "settings_export_row",
            onClick = {
              scope.launch { exportedJson = onBuildBackupJson() }
            },
          )
        }
      }
    }

    // Privacy & App Info Section
    item {
      SectionHeader(strings.sectionAbout)
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          SettingsClickableRow(
            icon = Icons.Rounded.PrivacyTip,
            title = strings.privacyPolicyTitle,
            subtitle = strings.privacyPolicyHighlight,
            testTag = "settings_privacy_row",
            onClick = { showPrivacyDialog = true },
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(11.dp))
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = strings.appInfoTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = strings.appVersionLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = strings.appPackageLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = strings.appDeveloperLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
              )
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }

  if (showChangePinDialog) {
    ChangePinDialog(
      onDismiss = { showChangePinDialog = false },
      onSubmit = onChangePin,
    )
  }

  if (showPrivacyDialog) {
    Dialog(onDismissRequest = { showPrivacyDialog = false }) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(22.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.PrivacyTip,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(strings.privacyPolicyTitle, style = MaterialTheme.typography.titleLarge)
          }
          Spacer(modifier = Modifier.height(14.dp))
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(14.dp),
          ) {
            Text(
              text = strings.privacyPolicyHighlight,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(14.dp),
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = strings.privacyPolicyBody,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(18.dp))
          Button(
            onClick = { showPrivacyDialog = false },
            modifier = Modifier.fillMaxWidth().testTag("privacy_dialog_close"),
          ) {
            Text(strings.closeLabel)
          }
        }
      }
    }
  }

  exportedJson?.let { json ->
    Dialog(onDismissRequest = { exportedJson = null }) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
          Text(strings.exportSettingsTitle, style = MaterialTheme.typography.titleLarge)
          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = json,
              style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
              modifier = Modifier.padding(12.dp),
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = {
                val clipboard =
                  context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("LockGuard Backup", json))
                exportedJson = null
              },
              modifier = Modifier.weight(1f),
            ) {
              Text("Copy")
            }
            Button(
              onClick = {
                val shareIntent =
                  Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_SUBJECT, "LockGuard Settings Backup")
                    putExtra(Intent.EXTRA_TEXT, json)
                  }
                context.startActivity(Intent.createChooser(shareIntent, strings.exportNowBtn))
                exportedJson = null
              },
              modifier = Modifier.weight(1f),
            ) {
              Text("Share")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SectionHeader(title: String) {
  Text(
    text = title.uppercase(),
    style = MaterialTheme.typography.labelSmall,
    color = MaterialTheme.colorScheme.primary,
    fontWeight = FontWeight.Bold,
    modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
  )
}

@Composable
private fun SettingsClickableRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp).testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(40.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun SettingsSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String? = null,
  checked: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onCheckedChange(!checked) }
        .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(40.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Spacer(modifier = Modifier.width(8.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun ChangePinDialog(
  onDismiss: () -> Unit,
  onSubmit: suspend (oldPin: String, newPin: String) -> Boolean,
) {
  val strings = LocalStrings.current
  val scope = rememberCoroutineScope()
  var oldPin by remember { mutableStateOf("") }
  var newPin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(strings.changePinTitle, style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
          value = oldPin,
          onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) oldPin = it },
          label = { Text(strings.oldPinLabel) },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("change_pin_old_input"),
          shape = RoundedCornerShape(14.dp),
        )
        OutlinedTextField(
          value = newPin,
          onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
          label = { Text(strings.newPinLabel) },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("change_pin_new_input"),
          shape = RoundedCornerShape(14.dp),
        )
        OutlinedTextField(
          value = confirmPin,
          onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) confirmPin = it },
          label = { Text(strings.confirmNewPinLabel) },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("change_pin_confirm_input"),
          shape = RoundedCornerShape(14.dp),
        )
        if (errorText != null) {
          Text(
            text = errorText!!,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
            Text(strings.cancelLabel)
          }
          Button(
            onClick = {
              when {
                oldPin.length != 4 || newPin.length != 4 -> errorText = strings.createPinSubtitle
                newPin != confirmPin -> errorText = strings.pinMismatch
                else -> {
                  scope.launch {
                    val ok = onSubmit(oldPin, newPin)
                    if (ok) {
                      onDismiss()
                    } else {
                      errorText = strings.oldPinWrong
                    }
                  }
                }
              }
            },
            modifier = Modifier.weight(1f).testTag("change_pin_save_button"),
          ) {
            Text(strings.savePinBtn)
          }
        }
      }
    }
  }
}
