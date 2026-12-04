package com.example

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.i18n.LocalStrings
import com.example.ui.screens.CalculatorCoverScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.MainVaultScaffold
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VaultTab
import com.example.ui.theme.LockGuardTheme
import com.example.ui.viewmodel.LockGuardViewModel

class MainActivity : FragmentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      val viewModel: LockGuardViewModel = viewModel()
      val settings by viewModel.settings.collectAsStateWithLifecycle()
      val allApps by viewModel.apps.collectAsStateWithLifecycle()
      val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
      val intruderLogs by viewModel.intruderLogs.collectAsStateWithLifecycle()
      val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
      val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

      val isSplashFinished by viewModel.isSplashFinished.collectAsStateWithLifecycle()
      val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
      val remainingAttempts by viewModel.remainingAttempts.collectAsStateWithLifecycle()
      val lockoutSecondsLeft by viewModel.lockoutSecondsLeft.collectAsStateWithLifecycle()
      val intruderAlertTriggered by viewModel.intruderAlertTriggered.collectAsStateWithLifecycle()
      val activeAppChallenge by viewModel.activeAppChallenge.collectAsStateWithLifecycle()
      val lastUnlockedAppSuccess by viewModel.lastUnlockedAppSuccess.collectAsStateWithLifecycle()

      val lifecycleOwner = LocalLifecycleOwner.current
      DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
          when (event) {
            Lifecycle.Event.ON_STOP -> viewModel.onAppBackgrounded()
            Lifecycle.Event.ON_START -> viewModel.onAppResumed()
            else -> Unit
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      LockGuardTheme(themeMode = settings.themeMode, language = settings.language) {
        val strings = LocalStrings.current
        var activeTab by rememberSaveable { mutableStateOf(VaultTab.APPS) }
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(lastUnlockedAppSuccess) {
          val appName = lastUnlockedAppSuccess
          if (appName != null) {
            snackbarHostState.showSnackbar("$appName — ${strings.unlockedLabel}")
            viewModel.clearAppUnlockedToast()
          }
        }

        val currentStage =
          when {
            !isSplashFinished -> "splash"
            !settings.onboardingCompleted -> "onboarding"
            !isVaultUnlocked && settings.calculatorCoverEnabled -> "calculator_cover"
            !isVaultUnlocked -> "lock_screen"
            else -> "vault"
          }

        Crossfade(targetState = currentStage, label = "root_stage") { stage ->
          when (stage) {
            "splash" -> {
              SplashScreen(onFinished = { viewModel.finishSplash() })
            }
            "onboarding" -> {
              OnboardingScreen(
                onComplete = { pin, qIdx, answer, bioEnabled, usageConfirmed ->
                  viewModel.completeOnboarding(
                    pin = pin,
                    questionIndex = qIdx,
                    answer = answer,
                    biometricEnabled = bioEnabled,
                    usageAccessConfirmed = usageConfirmed,
                  )
                }
              )
            }
            "calculator_cover" -> {
              CalculatorCoverScreen(
                onVerifyPin = { pin -> viewModel.verifyPin(pin) },
                onUnlockSuccess = { viewModel.onUnlockSuccess() },
              )
            }
            "lock_screen" -> {
              LockScreen(
                settings = settings,
                remainingAttempts = remainingAttempts,
                lockoutSecondsLeft = lockoutSecondsLeft,
                intruderAlertTriggered = intruderAlertTriggered,
                onVerifyPin = { pin -> viewModel.verifyPin(pin) },
                onVerifySecurityAnswer = { ans -> viewModel.verifySecurityAnswer(ans) },
                onResetPin = { newPin -> viewModel.resetPinAfterRecovery(newPin) },
                onUnlockSuccess = { viewModel.onUnlockSuccess() },
                onWrongPin = { name, capture -> viewModel.onWrongPinAttempt(name, capture) },
              )
            }
            else -> {
              BackHandler(enabled = activeAppChallenge != null || activeTab != VaultTab.APPS) {
                if (activeAppChallenge != null) {
                  viewModel.closeAppChallenge()
                } else {
                  activeTab = VaultTab.APPS
                }
              }

              Box(modifier = Modifier.fillMaxSize()) {
                MainVaultScaffold(
                  activeTab = activeTab,
                  onSelectTab = { activeTab = it },
                  settings = settings,
                  allApps = allApps,
                  filteredApps = filteredApps,
                  intruderLogs = intruderLogs,
                  searchQuery = searchQuery,
                  selectedCategory = selectedCategory,
                  snackbarHostState = snackbarHostState,
                  onSearchQueryChange = viewModel::updateSearchQuery,
                  onCategorySelected = viewModel::updateSelectedCategory,
                  onToggleAppLock = viewModel::toggleAppLock,
                  onAppClick = viewModel::openAppChallenge,
                  onLockVaultNow = viewModel::lockVaultNow,
                  onDeleteIntruderLog = viewModel::deleteIntruderLog,
                  onClearIntruderLogs = viewModel::clearIntruderLogs,
                  onChangePin = viewModel::changePin,
                  onToggleBiometric = viewModel::setBiometricEnabled,
                  onToggleFaceUnlock = viewModel::setFaceUnlockEnabled,
                  onAutoLockSelected = viewModel::setAutoLockSeconds,
                  onThemeSelected = viewModel::setThemeMode,
                  onLanguageSelected = viewModel::setLanguage,
                  onToggleCalculatorCover = viewModel::setCalculatorCoverEnabled,
                  onBuildBackupJson = viewModel::buildExportBackupJson,
                )

                val challengedApp = activeAppChallenge
                if (challengedApp != null) {
                  LockScreen(
                    settings = settings,
                    remainingAttempts = remainingAttempts,
                    lockoutSecondsLeft = lockoutSecondsLeft,
                    intruderAlertTriggered = intruderAlertTriggered,
                    targetApp = challengedApp,
                    onVerifyPin = { pin -> viewModel.verifyPin(pin) },
                    onVerifySecurityAnswer = { ans -> viewModel.verifySecurityAnswer(ans) },
                    onResetPin = { newPin -> viewModel.resetPinAfterRecovery(newPin) },
                    onUnlockSuccess = { viewModel.completeAppChallenge(challengedApp.appName) },
                    onWrongPin = { name, capture -> viewModel.onWrongPinAttempt(name, capture) },
                    onDismissChallenge = { viewModel.closeAppChallenge() },
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
