package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.LockedAppEntity
import com.example.data.preferences.SecuritySettings
import com.example.security.BiometricHelper
import com.example.security.HapticHelper
import com.example.security.IntruderCameraHelper
import com.example.ui.components.AndroidPinKeypad
import com.example.ui.components.AppIconBadge
import com.example.ui.components.DemoBiometricDialog
import com.example.ui.components.FaceScanDialog
import com.example.ui.components.PinDotsRow
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.DeepNavy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LockScreen(
  settings: SecuritySettings,
  remainingAttempts: Int,
  lockoutSecondsLeft: Int,
  intruderAlertTriggered: Boolean,
  targetApp: LockedAppEntity? = null,
  onVerifyPin: suspend (String) -> Boolean,
  onVerifySecurityAnswer: suspend (String) -> Boolean,
  onResetPin: (String) -> Unit,
  onUnlockSuccess: () -> Unit,
  onWrongPin: (targetName: String, capturePhoto: suspend () -> String?) -> Unit,
  onDismissChallenge: (() -> Unit)? = null,
) {
  val strings = LocalStrings.current
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()

  var enteredPin by remember { mutableStateOf("") }
  var isError by remember { mutableStateOf(false) }
  var isSuccess by remember { mutableStateOf(false) }
  var shakeTrigger by remember { mutableIntStateOf(0) }
  var bioStatusError by remember { mutableStateOf<String?>(null) }

  var showDemoBioDialog by remember { mutableStateOf(false) }
  var showFaceScanDialog by remember { mutableStateOf(false) }
  var showForgotPinDialog by remember { mutableStateOf(false) }

  val targetDisplayName = targetApp?.appName ?: strings.appName
  val isLockedOut = lockoutSecondsLeft > 0

  fun triggerBiometric() {
    bioStatusError = null
    val activity = context as? FragmentActivity
    if (activity != null) {
      BiometricHelper.showBiometricPrompt(
        activity = activity,
        title = strings.biometricPromptTitle,
        subtitle = strings.biometricPromptSubtitle,
        negativeButtonText = strings.biometricCancel,
        onSuccess = {
          HapticHelper.vibrateSuccess(context)
          isSuccess = true
          scope.launch {
            delay(180L)
            onUnlockSuccess()
          }
        },
        onFailure = {
          HapticHelper.vibrateError(context)
          bioStatusError = strings.fingerprintMismatch
        },
        onFallbackToDemo = { showDemoBioDialog = true },
      )
    } else {
      showDemoBioDialog = true
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(DeepNavy.copy(alpha = 0.55f), MaterialTheme.colorScheme.background)
          )
        )
        .systemBarsPadding(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 460.dp)
          .fillMaxSize()
          .padding(horizontal = 24.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top bar / dismiss for mini app lock
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (onDismissChallenge != null) {
          IconButton(
            onClick = onDismissChallenge,
            modifier = Modifier.testTag("close_app_challenge_button"),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = strings.closeLabel)
          }
        } else {
          Spacer(modifier = Modifier.size(48.dp))
        }

        if (settings.faceUnlockEnabled) {
          OutlinedButton(
            onClick = { if (!isLockedOut) showFaceScanDialog = true },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.height(40.dp).testTag("face_scan_trigger_button"),
          ) {
            Icon(Icons.Rounded.Face, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Face Scan", style = MaterialTheme.typography.labelLarge)
          }
        } else {
          Spacer(modifier = Modifier.size(48.dp))
        }
      }

      // Avatar + Title + PIN Dots + Error/Intruder Banner
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
      ) {
        if (targetApp != null) {
          AppIconBadge(
            iconKey = targetApp.iconKey,
            contentDescription = targetApp.appName,
            size = 76.dp,
          )
        } else {
          Image(
            painter = painterResource(id = R.drawable.img_user_avatar),
            contentDescription = strings.appName,
            contentScale = ContentScale.Crop,
            modifier =
              Modifier.size(84.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text =
            if (targetApp != null) strings.appLockedPrompt(targetApp.appName)
            else strings.enterPinTitle,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedVisibility(visible = intruderAlertTriggered || isLockedOut) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.padding(bottom = 12.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text =
                    if (isLockedOut) strings.lockedOutCountdown(lockoutSecondsLeft)
                    else strings.intruderAlertBanner,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.error,
                )
                if (intruderAlertTriggered) {
                  Text(
                    text = strings.intruderAlertBanner,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
              }
            }
          }
        }

        val statusText =
          when {
            isLockedOut -> strings.lockedOutTitle
            bioStatusError != null -> bioStatusError!!
            isError && remainingAttempts in 1..2 -> strings.wrongPinRemaining(remainingAttempts)
            else -> null
          }

        if (statusText != null) {
          Text(
            text = statusText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(12.dp))
        } else {
          Spacer(modifier = Modifier.height(8.dp))
        }

        PinDotsRow(
          enteredLength = enteredPin.length,
          isError = isError || isLockedOut,
          isSuccess = isSuccess,
          shakeTrigger = shakeTrigger,
        )

        if (isLockedOut || remainingAttempts < 3) {
          Spacer(modifier = Modifier.height(10.dp))
          TextButton(
            onClick = { showForgotPinDialog = true },
            modifier = Modifier.testTag("forgot_pin_button"),
          ) {
            Text(strings.forgotPin, color = MaterialTheme.colorScheme.primary)
          }
        }
      }

      // Numeric Keypad
      AndroidPinKeypad(
        enabled = !isLockedOut && !isSuccess,
        showBiometricKey = settings.biometricEnabled,
        showFaceKey = !settings.biometricEnabled && settings.faceUnlockEnabled,
        onDigitClick = { digit ->
          if (enteredPin.length < 4 && !isLockedOut) {
            isError = false
            bioStatusError = null
            val next = enteredPin + digit
            enteredPin = next
            if (next.length == 4) {
              scope.launch {
                val valid = onVerifyPin(next)
                if (valid) {
                  HapticHelper.vibrateSuccess(context)
                  isSuccess = true
                  delay(180L)
                  onUnlockSuccess()
                } else {
                  HapticHelper.vibrateError(context)
                  isError = true
                  shakeTrigger++
                  enteredPin = ""
                  onWrongPin(targetDisplayName) {
                    IntruderCameraHelper.captureIntruderPhoto(context, lifecycleOwner)
                  }
                }
              }
            }
          }
        },
        onBackspaceClick = {
          if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
        },
        onBiometricClick = { triggerBiometric() },
        onFaceClick = { showFaceScanDialog = true },
      )
    }
  }

  if (showDemoBioDialog) {
    DemoBiometricDialog(
      onDismiss = { showDemoBioDialog = false },
      onSuccess = {
        showDemoBioDialog = false
        isSuccess = true
        scope.launch {
          delay(150L)
          onUnlockSuccess()
        }
      },
      onFail = { bioStatusError = strings.fingerprintMismatch },
    )
  }

  if (showFaceScanDialog) {
    FaceScanDialog(
      onDismiss = { showFaceScanDialog = false },
      onSuccess = {
        showFaceScanDialog = false
        isSuccess = true
        scope.launch {
          delay(150L)
          onUnlockSuccess()
        }
      },
    )
  }

  if (showForgotPinDialog) {
    ForgotPinDialog(
      question =
        strings.securityQuestions.getOrElse(settings.securityQuestionIndex) {
          strings.securityQuestions.first()
        },
      onVerifyAnswer = onVerifySecurityAnswer,
      onResetPin = { newPin ->
        onResetPin(newPin)
        showForgotPinDialog = false
        enteredPin = ""
        isError = false
      },
      onDismiss = { showForgotPinDialog = false },
    )
  }
}

@Composable
private fun ForgotPinDialog(
  question: String,
  onVerifyAnswer: suspend (String) -> Boolean,
  onResetPin: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val strings = LocalStrings.current
  val scope = rememberCoroutineScope()
  var answer by remember { mutableStateOf("") }
  var answerVerified by remember { mutableStateOf(false) }
  var wrongAnswer by remember { mutableStateOf(false) }
  var newPin by remember { mutableStateOf("") }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = if (answerVerified) strings.resetPinTitle else strings.forgotPinTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (!answerVerified) {
          Text(
            text = question,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(14.dp))
          OutlinedTextField(
            value = answer,
            onValueChange = {
              answer = it
              wrongAnswer = false
            },
            placeholder = { Text(strings.answerPlaceholder) },
            isError = wrongAnswer,
            supportingText =
              if (wrongAnswer) {
                { Text(strings.wrongAnswerError) }
              } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("forgot_pin_answer_input"),
            shape = RoundedCornerShape(14.dp),
          )
          Spacer(modifier = Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
              Text(strings.cancelLabel)
            }
            Button(
              onClick = {
                scope.launch {
                  if (onVerifyAnswer(answer)) {
                    answerVerified = true
                  } else {
                    wrongAnswer = true
                  }
                }
              },
              modifier = Modifier.weight(1f).testTag("forgot_pin_verify_button"),
            ) {
              Text(strings.verifyAnswerBtn)
            }
          }
        } else {
          Spacer(modifier = Modifier.height(6.dp))
          PinDotsRow(enteredLength = newPin.length)
          Spacer(modifier = Modifier.height(18.dp))
          AndroidPinKeypad(
            keySize = 62.dp,
            onDigitClick = { d ->
              if (newPin.length < 4) {
                val next = newPin + d
                newPin = next
                if (next.length == 4) {
                  onResetPin(next)
                }
              }
            },
            onBackspaceClick = { if (newPin.isNotEmpty()) newPin = newPin.dropLast(1) },
          )
        }
      }
    }
  }
}
