package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.IntruderLogEntity
import com.example.data.local.LockedAppEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.SecuritySettings
import com.example.ui.i18n.LocalStrings

enum class VaultTab {
  APPS,
  INTRUDERS,
  SETTINGS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainVaultScaffold(
  activeTab: VaultTab,
  onSelectTab: (VaultTab) -> Unit,
  settings: SecuritySettings,
  allApps: List<LockedAppEntity>,
  filteredApps: List<LockedAppEntity>,
  intruderLogs: List<IntruderLogEntity>,
  searchQuery: String,
  selectedCategory: String,
  snackbarHostState: SnackbarHostState,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelected: (String) -> Unit,
  onToggleAppLock: (String, Boolean) -> Unit,
  onAppClick: (LockedAppEntity) -> Unit,
  onLockVaultNow: () -> Unit,
  onDeleteIntruderLog: (Int) -> Unit,
  onClearIntruderLogs: () -> Unit,
  onChangePin: suspend (String, String) -> Boolean,
  onToggleBiometric: (Boolean) -> Unit,
  onToggleFaceUnlock: (Boolean) -> Unit,
  onAutoLockSelected: (Int) -> Unit,
  onThemeSelected: (AppThemeMode) -> Unit,
  onLanguageSelected: (AppLanguage) -> Unit,
  onToggleCalculatorCover: (Boolean) -> Unit,
  onBuildBackupJson: suspend () -> String,
) {
  val strings = LocalStrings.current
  var showSearchBar by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
          ),
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(MaterialTheme.colorScheme.primary),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = strings.appName,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
          }
        },
        actions = {
          if (activeTab == VaultTab.APPS) {
            IconButton(
              onClick = { showSearchBar = !showSearchBar },
              modifier = Modifier.testTag("topbar_search_button"),
            ) {
              Icon(Icons.Rounded.Search, contentDescription = strings.searchAppsPlaceholder)
            }
          }
          IconButton(
            onClick = onLockVaultNow,
            modifier = Modifier.testTag("topbar_lock_now_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = strings.lockVaultNow,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          if (activeTab != VaultTab.SETTINGS) {
            IconButton(
              onClick = { onSelectTab(VaultTab.SETTINGS) },
              modifier = Modifier.testTag("topbar_settings_button"),
            ) {
              Icon(Icons.Rounded.Settings, contentDescription = strings.navSettings)
            }
          }
        },
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets.navigationBars,
      ) {
        NavigationBarItem(
          selected = activeTab == VaultTab.APPS,
          onClick = { onSelectTab(VaultTab.APPS) },
          icon = {
            Icon(
              imageVector =
                if (activeTab == VaultTab.APPS) Icons.Rounded.Apps else Icons.Outlined.Apps,
              contentDescription = strings.navApps,
            )
          },
          label = { Text(strings.navApps) },
          modifier = Modifier.testTag("bottom_nav_apps"),
        )
        NavigationBarItem(
          selected = activeTab == VaultTab.INTRUDERS,
          onClick = { onSelectTab(VaultTab.INTRUDERS) },
          icon = {
            BadgedBox(
              badge = {
                if (intruderLogs.isNotEmpty()) {
                  Badge { Text(intruderLogs.size.coerceAtMost(99).toString()) }
                }
              }
            ) {
              Icon(
                imageVector =
                  if (activeTab == VaultTab.INTRUDERS) Icons.Rounded.CameraAlt
                  else Icons.Outlined.CameraAlt,
                contentDescription = strings.navIntruders,
              )
            }
          },
          label = { Text(strings.navIntruders) },
          modifier = Modifier.testTag("bottom_nav_intruders"),
        )
        NavigationBarItem(
          selected = activeTab == VaultTab.SETTINGS,
          onClick = { onSelectTab(VaultTab.SETTINGS) },
          icon = {
            Icon(
              imageVector =
                if (activeTab == VaultTab.SETTINGS) Icons.Rounded.Settings
                else Icons.Outlined.Settings,
              contentDescription = strings.navSettings,
            )
          },
          label = { Text(strings.navSettings) },
          modifier = Modifier.testTag("bottom_nav_settings"),
        )
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        when (activeTab) {
          VaultTab.APPS -> {
            HomeAppsScreen(
              allApps = allApps,
              filteredApps = filteredApps,
              searchQuery = searchQuery,
              selectedCategory = selectedCategory,
              showSearchBar = showSearchBar,
              onSearchQueryChange = onSearchQueryChange,
              onCategorySelected = onCategorySelected,
              onToggleAppLock = onToggleAppLock,
              onAppClick = onAppClick,
            )
          }
          VaultTab.INTRUDERS -> {
            IntruderLogScreen(
              logs = intruderLogs,
              onDeleteLog = onDeleteIntruderLog,
              onClearAll = onClearIntruderLogs,
            )
          }
          VaultTab.SETTINGS -> {
            SettingsScreen(
              settings = settings,
              onChangePin = onChangePin,
              onToggleBiometric = onToggleBiometric,
              onToggleFaceUnlock = onToggleFaceUnlock,
              onAutoLockSelected = onAutoLockSelected,
              onThemeSelected = onThemeSelected,
              onLanguageSelected = onLanguageSelected,
              onToggleCalculatorCover = onToggleCalculatorCover,
              onBuildBackupJson = onBuildBackupJson,
            )
          }
        }
      }
    }
  }
}
