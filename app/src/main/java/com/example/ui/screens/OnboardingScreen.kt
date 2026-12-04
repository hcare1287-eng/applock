package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.R
import com.example.security.BiometricAvailability
import com.example.security.BiometricHelper
import com.example.security.HapticHelper
import com.example.security.IntruderCameraHelper
import com.example.ui.components.AndroidPinKeypad
import com.example.ui.components.DemoBiometricDialog
import com.example.ui.components.PinDotsRow
import com.example.ui.i18n.LocalStrings

private enum class OnboardingStep {
  WELCOME,
  CREATE_PIN,
  CONFIRM_PIN,
  SECURITY_QUESTION,
  BIOMETRIC_SETUP,
  PERMISSIONS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
  onComplete: (
    pin: String,
    questionIndex: Int,
    answer: String,
    biometricEnabled: Boolean,
    usageAccessConfirmed: Boolean,
  ) -> Unit
) {
  val strings = LocalStrings.current
  val context = LocalContext.current

  var step by remember { mutableStateOf(OnboardingStep.WELCOME) }
  var createdPin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }
  var pinMismatchError by remember { mutableStateOf(false) }
  var shakeTrigger by remember { mutableIntStateOf(0) }

  var selectedQuestionIdx by remember { mutableIntStateOf(0) }
  var questionExpanded by remember { mutableStateOf(false) }
  var securityAnswer by remember { mutableStateOf("") }
  var answerError by remember { mutableStateOf(false) }

  var biometricEnabled by remember { mutableStateOf(true) }
  var biometricVerified by remember { mutableStateOf(false) }
  var showDemoBioDialog by remember { mutableStateOf(false) }

  var usageAccessOpened by remember { mutableStateOf(false) }
  var cameraGranted by remember {
    mutableStateOf(IntruderCameraHelper.hasCameraPermission(context))
  }

  val cameraPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      cameraGranted = granted
    }

  BackHandler(enabled = step != OnboardingStep.WELCOME) {
    step =
      when (step) {
        OnboardingStep.WELCOME -> OnboardingStep.WELCOME
        OnboardingStep.CREATE_PIN -> OnboardingStep.WELCOME
        OnboardingStep.CONFIRM_PIN -> {
          confirmPin = ""
          pinMismatchError = false
          OnboardingStep.CREATE_PIN
        }
        OnboardingStep.SECURITY_QUESTION -> OnboardingStep.CONFIRM_PIN
        OnboardingStep.BIOMETRIC_SETUP -> OnboardingStep.SECURITY_QUESTION
        OnboardingStep.PERMISSIONS -> OnboardingStep.BIOMETRIC_SETUP
      }
  }

  val stepProgress =
    when (step) {
      OnboardingStep.WELCOME -> 0.16f
      OnboardingStep.CREATE_PIN -> 0.33f
      OnboardingStep.CONFIRM_PIN -> 0.50f
      OnboardingStep.SECURITY_QUESTION -> 0.66f
      OnboardingStep.BIOMETRIC_SETUP -> 0.83f
      OnboardingStep.PERMISSIONS -> 1.0f
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .systemBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 560.dp).fillMaxSize().padding(horizontal = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (step != OnboardingStep.WELCOME) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = {
              step =
                when (step) {
                  OnboardingStep.CREATE_PIN -> OnboardingStep.WELCOME
                  OnboardingStep.CONFIRM_PIN -> {
                    confirmPin = ""
                    OnboardingStep.CREATE_PIN
                  }
                  OnboardingStep.SECURITY_QUESTION -> OnboardingStep.CONFIRM_PIN
                  OnboardingStep.BIOMETRIC_SETUP -> OnboardingStep.SECURITY_QUESTION
                  OnboardingStep.PERMISSIONS -> OnboardingStep.BIOMETRIC_SETUP
                  OnboardingStep.WELCOME -> OnboardingStep.WELCOME
                }
            },
            modifier = Modifier.testTag("onboarding_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
            )
          }
          LinearProgressIndicator(
            progress = { stepProgress },
            modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)),
          )
          Spacer(modifier = Modifier.width(12.dp))
        }
      }

      AnimatedContent(
        targetState = step,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        label = "onboarding_step",
      ) { currentStep ->
        when (currentStep) {
          OnboardingStep.WELCOME -> {
            Column(
              modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                  painter = painterResource(id = R.drawable.img_onboarding_shield),
                  contentDescription = strings.welcomeTitle,
                  contentScale = ContentScale.Crop,
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(210.dp)
                      .clip(RoundedCornerShape(24.dp))
                      .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        RoundedCornerShape(24.dp),
                      ),
                )
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                  text = strings.welcomeTitle,
                  style = MaterialTheme.typography.headlineLarge,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = strings.welcomeSubtitle,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(22.dp))

                FeatureHighlightRow(
                  icon = Icons.Rounded.Lock,
                  title = strings.featurePinTitle,
                  subtitle = strings.featurePinDesc,
                )
                Spacer(modifier = Modifier.height(12.dp))
                FeatureHighlightRow(
                  icon = Icons.Rounded.Fingerprint,
                  title = strings.featureBioTitle,
                  subtitle = strings.featureBioDesc,
                )
                Spacer(modifier = Modifier.height(12.dp))
                FeatureHighlightRow(
                  icon = Icons.Rounded.CameraAlt,
                  title = strings.featureIntruderTitle,
                  subtitle = strings.featureIntruderDesc,
                )
              }

              Spacer(modifier = Modifier.height(20.dp))
              Button(
                onClick = { step = OnboardingStep.CREATE_PIN },
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_start_button"),
                shape = RoundedCornerShape(16.dp),
              ) {
                Text(strings.startNow, style = MaterialTheme.typography.titleMedium)
              }
            }
          }

          OnboardingStep.CREATE_PIN -> {
            Column(
              modifier = Modifier.fillMaxSize().padding(vertical = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(12.dp))
                Icon(
                  imageVector = Icons.Rounded.Shield,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(48.dp),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                  text = strings.createPinTitle,
                  style = MaterialTheme.typography.headlineMedium,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = strings.createPinSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(28.dp))
                PinDotsRow(enteredLength = createdPin.length)
              }

              AndroidPinKeypad(
                onDigitClick = { digit ->
                  if (createdPin.length < 4) {
                    val next = createdPin + digit
                    createdPin = next
                    if (next.length == 4) {
                      confirmPin = ""
                      pinMismatchError = false
                      step = OnboardingStep.CONFIRM_PIN
                    }
                  }
                },
                onBackspaceClick = {
                  if (createdPin.isNotEmpty()) createdPin = createdPin.dropLast(1)
                },
              )
            }
          }

          OnboardingStep.CONFIRM_PIN -> {
            Column(
              modifier = Modifier.fillMaxSize().padding(vertical = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(12.dp))
                Icon(
                  imageVector = Icons.Rounded.Lock,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(48.dp),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                  text = strings.confirmPinTitle,
                  style = MaterialTheme.typography.headlineMedium,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = if (pinMismatchError) strings.pinMismatch else strings.confirmPinSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color =
                    if (pinMismatchError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(28.dp))
                PinDotsRow(
                  enteredLength = confirmPin.length,
                  isError = pinMismatchError,
                  shakeTrigger = shakeTrigger,
                )
              }

              AndroidPinKeypad(
                onDigitClick = { digit ->
                  if (confirmPin.length < 4) {
                    pinMismatchError = false
                    val next = confirmPin + digit
                    confirmPin = next
                    if (next.length == 4) {
                      if (next == createdPin) {
                        HapticHelper.vibrateSuccess(context)
                        step = OnboardingStep.SECURITY_QUESTION
                      } else {
                        HapticHelper.vibrateError(context)
                        pinMismatchError = true
                        shakeTrigger++
                        confirmPin = ""
                      }
                    }
                  }
                },
                onBackspaceClick = {
                  if (confirmPin.isNotEmpty()) confirmPin = confirmPin.dropLast(1)
                },
              )
            }
          }

          OnboardingStep.SECURITY_QUESTION -> {
            Column(
              modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(8.dp))
                Icon(
                  imageVector = Icons.Rounded.Security,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(44.dp),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                  text = strings.securityQuestionTitle,
                  style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = strings.securityQuestionSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(22.dp))

                ExposedDropdownMenuBox(
                  expanded = questionExpanded,
                  onExpandedChange = { questionExpanded = it },
                ) {
                  OutlinedTextField(
                    value = strings.securityQuestions[selectedQuestionIdx],
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                      ExposedDropdownMenuDefaults.TrailingIcon(expanded = questionExpanded)
                    },
                    modifier =
                      Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                        .testTag("security_question_dropdown"),
                    shape = RoundedCornerShape(16.dp),
                  )
                  ExposedDropdownMenu(
                    expanded = questionExpanded,
                    onDismissRequest = { questionExpanded = false },
                  ) {
                    strings.securityQuestions.forEachIndexed { idx, q ->
                      DropdownMenuItem(
                        text = { Text(q) },
                        onClick = {
                          selectedQuestionIdx = idx
                          questionExpanded = false
                        },
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                  value = securityAnswer,
                  onValueChange = {
                    securityAnswer = it
                    answerError = false
                  },
                  placeholder = { Text(strings.answerPlaceholder) },
                  isError = answerError,
                  supportingText =
                    if (answerError) {
                      { Text(strings.answerRequired) }
                    } else null,
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("security_answer_input"),
                  shape = RoundedCornerShape(16.dp),
                )
              }

              Spacer(modifier = Modifier.height(20.dp))
              Button(
                onClick = {
                  if (securityAnswer.trim().length < 2) {
                    answerError = true
                  } else {
                    step = OnboardingStep.BIOMETRIC_SETUP
                  }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("security_question_next"),
                shape = RoundedCornerShape(16.dp),
              ) {
                Text(strings.nextStep, style = MaterialTheme.typography.titleMedium)
              }
            }
          }

          OnboardingStep.BIOMETRIC_SETUP -> {
            val availability = remember { BiometricHelper.checkAvailability(context) }
            Column(
              modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                  modifier =
                    Modifier.size(96.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector =
                      if (biometricVerified) Icons.Rounded.CheckCircle
                      else Icons.Rounded.Fingerprint,
                    contentDescription = null,
                    tint =
                      if (biometricVerified) MaterialTheme.colorScheme.secondary
                      else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(54.dp),
                  )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                  text = strings.biometricSetupTitle,
                  style = MaterialTheme.typography.headlineMedium,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = strings.biometricSetupSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))

                Card(
                  modifier = Modifier.fillMaxWidth(),
                  colors =
                    CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  shape = RoundedCornerShape(18.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = strings.biometricToggleLabel,
                        style = MaterialTheme.typography.titleMedium,
                      )
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text =
                          if (biometricVerified) strings.biometricSuccess
                          else if (availability == BiometricAvailability.HARDWARE_READY)
                            strings.biometricHardwareReady
                          else strings.biometricDemoNotice,
                        style = MaterialTheme.typography.bodyMedium,
                        color =
                          if (biometricVerified) MaterialTheme.colorScheme.secondary
                          else MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Switch(
                      checked = biometricEnabled,
                      onCheckedChange = { biometricEnabled = it },
                      modifier = Modifier.testTag("onboarding_biometric_switch"),
                    )
                  }
                }

                Spacer(modifier = Modifier.height(16.dp))
                if (biometricEnabled) {
                  OutlinedButton(
                    onClick = {
                      val activity = context as? FragmentActivity
                      if (activity != null) {
                        BiometricHelper.showBiometricPrompt(
                          activity = activity,
                          title = strings.biometricPromptTitle,
                          subtitle = strings.biometricPromptSubtitle,
                          negativeButtonText = strings.biometricCancel,
                          onSuccess = {
                            biometricVerified = true
                            HapticHelper.vibrateSuccess(context)
                          },
                          onFailure = { HapticHelper.vibrateError(context) },
                          onFallbackToDemo = { showDemoBioDialog = true },
                        )
                      } else {
                        showDemoBioDialog = true
                      }
                    },
                    modifier =
                      Modifier.fillMaxWidth().height(50.dp).testTag("onboarding_enable_bio_btn"),
                    shape = RoundedCornerShape(14.dp),
                  ) {
                    Icon(Icons.Rounded.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.enableBiometricBtn)
                  }
                }
              }

              Spacer(modifier = Modifier.height(20.dp))
              Button(
                onClick = { step = OnboardingStep.PERMISSIONS },
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_bio_next"),
                shape = RoundedCornerShape(16.dp),
              ) {
                Text(strings.nextStep, style = MaterialTheme.typography.titleMedium)
              }
            }
          }

          OnboardingStep.PERMISSIONS -> {
            Column(
              modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = strings.usagePermissionTitle,
                  style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = strings.usagePermissionSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(18.dp))

                Card(
                  modifier = Modifier.fillMaxWidth(),
                  colors =
                    CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  shape = RoundedCornerShape(18.dp),
                ) {
                  Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Text(strings.usageStep1, style = MaterialTheme.typography.bodyLarge)
                    Text(strings.usageStep2, style = MaterialTheme.typography.bodyLarge)
                    Text(strings.usageStep3, style = MaterialTheme.typography.bodyLarge)
                  }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                  onClick = {
                    usageAccessOpened = true
                    runCatching {
                      context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    }
                  },
                  modifier =
                    Modifier.fillMaxWidth().height(50.dp).testTag("open_usage_settings_button"),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Icon(Icons.Rounded.Security, contentDescription = null)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.openUsageSettings)
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                  onClick = {
                    if (!cameraGranted) {
                      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                  },
                  modifier =
                    Modifier.fillMaxWidth().height(50.dp).testTag("onboarding_camera_perm_button"),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Icon(
                    imageVector =
                      if (cameraGranted) Icons.Rounded.CheckCircle else Icons.Rounded.PhotoCamera,
                    contentDescription = null,
                    tint =
                      if (cameraGranted) MaterialTheme.colorScheme.secondary
                      else MaterialTheme.colorScheme.primary,
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    if (cameraGranted) strings.cameraPermissionGranted
                    else strings.cameraPermissionBtn
                  )
                }
              }

              Spacer(modifier = Modifier.height(20.dp))
              Button(
                onClick = {
                  onComplete(
                    createdPin,
                    selectedQuestionIdx,
                    securityAnswer,
                    biometricEnabled,
                    usageAccessOpened,
                  )
                },
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_finish_button"),
                shape = RoundedCornerShape(16.dp),
              ) {
                Text(strings.finishSetup, style = MaterialTheme.typography.titleMedium)
              }
            }
          }
        }
      }
    }
  }

  if (showDemoBioDialog) {
    DemoBiometricDialog(
      onDismiss = { showDemoBioDialog = false },
      onSuccess = {
        biometricVerified = true
        showDemoBioDialog = false
      },
      onFail = {},
    )
  }
}

@Composable
private fun FeatureHighlightRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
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
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
