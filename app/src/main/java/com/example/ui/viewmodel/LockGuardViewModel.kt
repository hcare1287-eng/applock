package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.IntruderLogEntity
import com.example.data.local.LockGuardDatabase
import com.example.data.local.LockedAppEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.SecurityPreferences
import com.example.data.preferences.SecuritySettings
import com.example.data.repository.LockGuardRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LockGuardViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: LockGuardRepository by lazy {
    val db = LockGuardDatabase.getInstance(application)
    val prefs = SecurityPreferences(application)
    LockGuardRepository(db.lockedAppDao(), db.intruderLogDao(), prefs)
  }

  val settings: StateFlow<SecuritySettings> =
    repository.settingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = SecuritySettings(),
    )

  val apps: StateFlow<List<LockedAppEntity>> =
    repository.appsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val intruderLogs: StateFlow<List<IntruderLogEntity>> =
    repository.intruderLogsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedCategory = MutableStateFlow("ALL")
  val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

  val filteredApps: StateFlow<List<LockedAppEntity>> =
    combine(apps, _searchQuery, _selectedCategory) { allApps, query, category ->
        allApps.filter { app ->
          val matchesQuery =
            query.isBlank() ||
              app.appName.contains(query.trim(), ignoreCase = true) ||
              app.category.contains(query.trim(), ignoreCase = true)
          val matchesCat = category == "ALL" || app.category.equals(category, ignoreCase = true)
          matchesQuery && matchesCat
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  private val _isSplashFinished = MutableStateFlow(false)
  val isSplashFinished: StateFlow<Boolean> = _isSplashFinished.asStateFlow()

  private val _isVaultUnlocked = MutableStateFlow(false)
  val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

  private val _remainingAttempts = MutableStateFlow(3)
  val remainingAttempts: StateFlow<Int> = _remainingAttempts.asStateFlow()

  private val _lockoutSecondsLeft = MutableStateFlow(0)
  val lockoutSecondsLeft: StateFlow<Int> = _lockoutSecondsLeft.asStateFlow()

  private val _intruderAlertTriggered = MutableStateFlow(false)
  val intruderAlertTriggered: StateFlow<Boolean> = _intruderAlertTriggered.asStateFlow()

  private val _activeAppChallenge = MutableStateFlow<LockedAppEntity?>(null)
  val activeAppChallenge: StateFlow<LockedAppEntity?> = _activeAppChallenge.asStateFlow()

  private val _lastUnlockedAppSuccess = MutableStateFlow<String?>(null)
  val lastUnlockedAppSuccess: StateFlow<String?> = _lastUnlockedAppSuccess.asStateFlow()

  private var backgroundedAtMs: Long = 0L
  private var lockoutJob: Job? = null

  init {
    viewModelScope.launch { repository.seedDefaultAppsIfNeeded() }
  }

  fun finishSplash() {
    _isSplashFinished.value = true
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun updateSelectedCategory(category: String) {
    _selectedCategory.value = category
  }

  fun completeOnboarding(
    pin: String,
    questionIndex: Int,
    answer: String,
    biometricEnabled: Boolean,
    usageAccessConfirmed: Boolean,
  ) {
    viewModelScope.launch {
      repository.completeOnboarding(
        pin = pin,
        questionIndex = questionIndex,
        answer = answer,
        biometricEnabled = biometricEnabled,
        usageAccessConfirmed = usageAccessConfirmed,
      )
      _isVaultUnlocked.value = true
      _remainingAttempts.value = 3
    }
  }

  suspend fun verifyPin(pin: String): Boolean = repository.verifyPin(pin)

  suspend fun verifySecurityAnswer(answer: String): Boolean = repository.verifySecurityAnswer(answer)

  fun onUnlockSuccess() {
    _remainingAttempts.value = 3
    _lockoutSecondsLeft.value = 0
    _intruderAlertTriggered.value = false
    lockoutJob?.cancel()
    _isVaultUnlocked.value = true
    viewModelScope.launch { repository.markUnlockedNow() }
  }

  fun onWrongPinAttempt(
    targetAppName: String,
    capturePhoto: suspend () -> String?,
  ) {
    val nextRemaining = (_remainingAttempts.value - 1).coerceAtLeast(0)
    _remainingAttempts.value = nextRemaining
    if (nextRemaining == 0) {
      _intruderAlertTriggered.value = true
      startLockoutCountdown()
      viewModelScope.launch {
        val photoPath = capturePhoto()
        repository.recordIntruderAttempt(
          appName = targetAppName,
          photoPath = photoPath,
          attemptCount = 3,
          reason = "3x Wrong PIN",
        )
      }
    }
  }

  private fun startLockoutCountdown() {
    lockoutJob?.cancel()
    lockoutJob =
      viewModelScope.launch {
        for (sec in 30 downTo 1) {
          _lockoutSecondsLeft.value = sec
          delay(1000L)
        }
        _lockoutSecondsLeft.value = 0
        _remainingAttempts.value = 3
        _intruderAlertTriggered.value = false
      }
  }

  fun dismissIntruderAlertBanner() {
    _intruderAlertTriggered.value = false
  }

  fun resetPinAfterRecovery(newPin: String) {
    viewModelScope.launch {
      repository.updatePin(newPin)
      _remainingAttempts.value = 3
      _lockoutSecondsLeft.value = 0
      _intruderAlertTriggered.value = false
      lockoutJob?.cancel()
    }
  }

  suspend fun changePin(oldPin: String, newPin: String): Boolean {
    return repository.changePin(oldPin, newPin)
  }

  fun toggleAppLock(packageName: String, isLocked: Boolean) {
    viewModelScope.launch { repository.toggleAppLock(packageName, isLocked) }
  }

  fun openAppChallenge(app: LockedAppEntity) {
    if (app.isLocked) {
      _activeAppChallenge.value = app
    } else {
      _lastUnlockedAppSuccess.value = app.appName
    }
  }

  fun closeAppChallenge() {
    _activeAppChallenge.value = null
  }

  fun completeAppChallenge(appName: String) {
    _activeAppChallenge.value = null
    _lastUnlockedAppSuccess.value = appName
  }

  fun clearAppUnlockedToast() {
    _lastUnlockedAppSuccess.value = null
  }

  fun lockVaultNow() {
    _activeAppChallenge.value = null
    _isVaultUnlocked.value = false
  }

  fun onAppBackgrounded() {
    backgroundedAtMs = System.currentTimeMillis()
  }

  fun onAppResumed() {
    val currentSettings = settings.value
    if (!currentSettings.onboardingCompleted) return
    if (backgroundedAtMs == 0L) return
    val elapsedSeconds = (System.currentTimeMillis() - backgroundedAtMs) / 1000L
    if (_isVaultUnlocked.value && elapsedSeconds >= currentSettings.autoLockSeconds) {
      _isVaultUnlocked.value = false
      _activeAppChallenge.value = null
    }
    backgroundedAtMs = 0L
  }

  fun deleteIntruderLog(id: Int) {
    viewModelScope.launch { repository.deleteIntruderLog(id) }
  }

  fun clearIntruderLogs() {
    viewModelScope.launch { repository.clearIntruderLogs() }
  }

  fun setBiometricEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setBiometricEnabled(enabled) }
  }

  fun setFaceUnlockEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setFaceUnlockEnabled(enabled) }
  }

  fun setAutoLockSeconds(seconds: Int) {
    viewModelScope.launch { repository.setAutoLockSeconds(seconds) }
  }

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { repository.setLanguage(language) }
  }

  fun setCalculatorCoverEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setCalculatorCoverEnabled(enabled) }
  }

  suspend fun buildExportBackupJson(): String = repository.buildExportBackupJson()
}
