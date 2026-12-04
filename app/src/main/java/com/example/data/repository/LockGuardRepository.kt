package com.example.data.repository

import com.example.data.local.IntruderLogDao
import com.example.data.local.IntruderLogEntity
import com.example.data.local.LockedAppDao
import com.example.data.local.LockedAppEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.SecurityPreferences
import com.example.data.preferences.SecuritySettings
import com.example.security.CryptoUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class LockGuardRepository(
  private val lockedAppDao: LockedAppDao,
  private val intruderLogDao: IntruderLogDao,
  private val securityPreferences: SecurityPreferences,
) {
  val appsFlow: Flow<List<LockedAppEntity>> = lockedAppDao.observeApps()
  val intruderLogsFlow: Flow<List<IntruderLogEntity>> = intruderLogDao.observeLogs()
  val settingsFlow: Flow<SecuritySettings> = securityPreferences.settingsFlow

  suspend fun seedDefaultAppsIfNeeded() {
    if (lockedAppDao.getAppCount() == 0) {
      val defaults =
        listOf(
          LockedAppEntity("com.whatsapp", "WhatsApp", "Social", true, "whatsapp", 1),
          LockedAppEntity("com.instagram.android", "Instagram", "Social", true, "instagram", 2),
          LockedAppEntity("com.facebook.katana", "Facebook", "Social", true, "facebook", 3),
          LockedAppEntity("com.android.gallery3d", "Gallery", "Media", true, "gallery", 4),
          LockedAppEntity(
            "com.google.android.apps.messaging",
            "Messages",
            "Social",
            true,
            "messages",
            5,
          ),
          LockedAppEntity("com.google.android.gm", "Gmail", "Social", true, "gmail", 6),
          LockedAppEntity("net.one97.paytm", "Paytm", "Finance", true, "paytm", 7),
          LockedAppEntity("com.phonepe.app", "PhonePe", "Finance", true, "phonepe", 8),
          LockedAppEntity("com.android.settings", "Settings", "System", false, "settings", 9),
          LockedAppEntity("com.android.chrome", "Chrome", "System", false, "chrome", 10),
          LockedAppEntity("org.telegram.messenger", "Telegram", "Social", false, "telegram", 11),
          LockedAppEntity(
            "com.google.android.apps.nbu.files",
            "Files",
            "System",
            false,
            "files",
            12,
          ),
        )
      lockedAppDao.insertAll(defaults)
    }
  }

  suspend fun toggleAppLock(packageName: String, isLocked: Boolean) {
    lockedAppDao.updateLockState(packageName, isLocked)
  }

  suspend fun completeOnboarding(
    pin: String,
    questionIndex: Int,
    answer: String,
    biometricEnabled: Boolean,
    usageAccessConfirmed: Boolean,
  ) {
    val salt = CryptoUtils.generateSalt()
    val pinHash = CryptoUtils.sha256(pin, salt)
    val normalizedAnswer = answer.trim().lowercase()
    val answerHash = CryptoUtils.sha256(normalizedAnswer, salt)
    securityPreferences.saveOnboardingCredentials(
      pinHash = pinHash,
      pinSalt = salt,
      questionIndex = questionIndex,
      answerHash = answerHash,
      biometricEnabled = biometricEnabled,
      usageAccessConfirmed = usageAccessConfirmed,
    )
  }

  suspend fun verifyPin(pin: String): Boolean {
    val settings = settingsFlow.first()
    return CryptoUtils.verifyHash(pin, settings.pinSalt, settings.pinHash)
  }

  suspend fun verifySecurityAnswer(answer: String): Boolean {
    val settings = settingsFlow.first()
    val normalized = answer.trim().lowercase()
    return CryptoUtils.verifyHash(normalized, settings.pinSalt, settings.securityAnswerHash)
  }

  suspend fun updatePin(newPin: String) {
    val salt = CryptoUtils.generateSalt()
    val newHash = CryptoUtils.sha256(newPin, salt)
    securityPreferences.updatePinHash(newHash, salt)
  }

  suspend fun changePin(oldPin: String, newPin: String): Boolean {
    if (!verifyPin(oldPin)) return false
    updatePin(newPin)
    return true
  }

  suspend fun recordIntruderAttempt(
    appName: String,
    photoPath: String?,
    attemptCount: Int,
    reason: String,
  ) {
    intruderLogDao.insertLog(
      IntruderLogEntity(
        appName = appName,
        timestamp = System.currentTimeMillis(),
        photoPath = photoPath,
        attemptCount = attemptCount,
        reason = reason,
      )
    )
  }

  suspend fun deleteIntruderLog(id: Int) = intruderLogDao.deleteLogById(id)

  suspend fun clearIntruderLogs() = intruderLogDao.clearAll()

  suspend fun setBiometricEnabled(enabled: Boolean) =
    securityPreferences.setBiometricEnabled(enabled)

  suspend fun setFaceUnlockEnabled(enabled: Boolean) =
    securityPreferences.setFaceUnlockEnabled(enabled)

  suspend fun setAutoLockSeconds(seconds: Int) = securityPreferences.setAutoLockSeconds(seconds)

  suspend fun setThemeMode(mode: AppThemeMode) = securityPreferences.setThemeMode(mode)

  suspend fun setLanguage(language: AppLanguage) = securityPreferences.setLanguage(language)

  suspend fun setCalculatorCoverEnabled(enabled: Boolean) =
    securityPreferences.setCalculatorCoverEnabled(enabled)

  suspend fun markUnlockedNow() = securityPreferences.setLastUnlockedAt(System.currentTimeMillis())

  suspend fun buildExportBackupJson(): String {
    val settings = settingsFlow.first()
    val apps = appsFlow.first()
    val lockedList = apps.filter { it.isLocked }.joinToString(",") { "\"${it.packageName}\"" }
    return """
      {
        "app": "LockGuard",
        "version": "1.0.0",
        "exportedAt": ${System.currentTimeMillis()},
        "biometricEnabled": ${settings.biometricEnabled},
        "faceUnlockEnabled": ${settings.faceUnlockEnabled},
        "autoLockSeconds": ${settings.autoLockSeconds},
        "themeMode": "${settings.themeMode.name}",
        "language": "${settings.language.name}",
        "calculatorCoverEnabled": ${settings.calculatorCoverEnabled},
        "lockedApps": [$lockedList]
      }
    """.trimIndent()
  }
}
