package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lockGuardDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "lockguard_preferences")

enum class AppThemeMode {
  DARK,
  LIGHT,
  AMOLED,
}

enum class AppLanguage {
  HINGLISH,
  ENGLISH,
  PUNJABI,
}

data class SecuritySettings(
  val pinHash: String = "",
  val pinSalt: String = "",
  val securityQuestionIndex: Int = 0,
  val securityAnswerHash: String = "",
  val onboardingCompleted: Boolean = false,
  val biometricEnabled: Boolean = true,
  val faceUnlockEnabled: Boolean = true,
  val autoLockSeconds: Int = 0,
  val themeMode: AppThemeMode = AppThemeMode.DARK,
  val language: AppLanguage = AppLanguage.HINGLISH,
  val calculatorCoverEnabled: Boolean = false,
  val usageAccessConfirmed: Boolean = false,
  val lastUnlockedAt: Long = 0L,
)

class SecurityPreferences(private val context: Context) {

  private object Keys {
    val PIN_HASH = stringPreferencesKey("pin_hash")
    val PIN_SALT = stringPreferencesKey("pin_salt")
    val SECURITY_QUESTION_INDEX = intPreferencesKey("security_question_index")
    val SECURITY_ANSWER_HASH = stringPreferencesKey("security_answer_hash")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    val FACE_UNLOCK_ENABLED = booleanPreferencesKey("face_unlock_enabled")
    val AUTO_LOCK_SECONDS = intPreferencesKey("auto_lock_seconds")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LANGUAGE = stringPreferencesKey("language")
    val CALCULATOR_COVER_ENABLED = booleanPreferencesKey("calculator_cover_enabled")
    val USAGE_ACCESS_CONFIRMED = booleanPreferencesKey("usage_access_confirmed")
    val LAST_UNLOCKED_AT = longPreferencesKey("last_unlocked_at")
  }

  val settingsFlow: Flow<SecuritySettings> =
    context.lockGuardDataStore.data.map { prefs ->
      SecuritySettings(
        pinHash = prefs[Keys.PIN_HASH] ?: "",
        pinSalt = prefs[Keys.PIN_SALT] ?: "",
        securityQuestionIndex = prefs[Keys.SECURITY_QUESTION_INDEX] ?: 0,
        securityAnswerHash = prefs[Keys.SECURITY_ANSWER_HASH] ?: "",
        onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
        faceUnlockEnabled = prefs[Keys.FACE_UNLOCK_ENABLED] ?: true,
        autoLockSeconds = prefs[Keys.AUTO_LOCK_SECONDS] ?: 0,
        themeMode =
          runCatching { AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: AppThemeMode.DARK.name) }
            .getOrDefault(AppThemeMode.DARK),
        language =
          runCatching { AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: AppLanguage.HINGLISH.name) }
            .getOrDefault(AppLanguage.HINGLISH),
        calculatorCoverEnabled = prefs[Keys.CALCULATOR_COVER_ENABLED] ?: false,
        usageAccessConfirmed = prefs[Keys.USAGE_ACCESS_CONFIRMED] ?: false,
        lastUnlockedAt = prefs[Keys.LAST_UNLOCKED_AT] ?: 0L,
      )
    }

  suspend fun saveOnboardingCredentials(
    pinHash: String,
    pinSalt: String,
    questionIndex: Int,
    answerHash: String,
    biometricEnabled: Boolean,
    usageAccessConfirmed: Boolean,
  ) {
    context.lockGuardDataStore.edit { prefs ->
      prefs[Keys.PIN_HASH] = pinHash
      prefs[Keys.PIN_SALT] = pinSalt
      prefs[Keys.SECURITY_QUESTION_INDEX] = questionIndex
      prefs[Keys.SECURITY_ANSWER_HASH] = answerHash
      prefs[Keys.BIOMETRIC_ENABLED] = biometricEnabled
      prefs[Keys.USAGE_ACCESS_CONFIRMED] = usageAccessConfirmed
      prefs[Keys.ONBOARDING_COMPLETED] = true
      prefs[Keys.LAST_UNLOCKED_AT] = System.currentTimeMillis()
    }
  }

  suspend fun updatePinHash(pinHash: String, pinSalt: String) {
    context.lockGuardDataStore.edit { prefs ->
      prefs[Keys.PIN_HASH] = pinHash
      prefs[Keys.PIN_SALT] = pinSalt
    }
  }

  suspend fun setBiometricEnabled(enabled: Boolean) {
    context.lockGuardDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
  }

  suspend fun setFaceUnlockEnabled(enabled: Boolean) {
    context.lockGuardDataStore.edit { it[Keys.FACE_UNLOCK_ENABLED] = enabled }
  }

  suspend fun setAutoLockSeconds(seconds: Int) {
    context.lockGuardDataStore.edit { it[Keys.AUTO_LOCK_SECONDS] = seconds }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.lockGuardDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.lockGuardDataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun setCalculatorCoverEnabled(enabled: Boolean) {
    context.lockGuardDataStore.edit { it[Keys.CALCULATOR_COVER_ENABLED] = enabled }
  }

  suspend fun setLastUnlockedAt(timestamp: Long) {
    context.lockGuardDataStore.edit { it[Keys.LAST_UNLOCKED_AT] = timestamp }
  }
}
