package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LockedAppEntity
import com.example.ui.components.AppIconBadge
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LockedRed
import com.example.ui.theme.UnlockedGreen

@Composable
fun HomeAppsScreen(
  allApps: List<LockedAppEntity>,
  filteredApps: List<LockedAppEntity>,
  searchQuery: String,
  selectedCategory: String,
  showSearchBar: Boolean,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelected: (String) -> Unit,
  onToggleAppLock: (String, Boolean) -> Unit,
  onAppClick: (LockedAppEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val lockedCount = allApps.count { it.isLocked }
  val unlockedCount = allApps.count { !it.isLocked }

  val categories =
    listOf(
      "ALL" to strings.categoryAll,
      "Social" to strings.categorySocial,
      "Finance" to strings.categoryFinance,
      "System" to strings.categorySystem,
      "Media" to strings.categoryMedia,
    )

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      AnimatedVisibility(visible = showSearchBar) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = onSearchQueryChange,
          placeholder = { Text(strings.searchAppsPlaceholder) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchQueryChange("") }) {
                Icon(Icons.Rounded.Close, contentDescription = strings.closeLabel)
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("app_search_input"),
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        StatSummaryCard(
          countText = strings.appsLockedCount(lockedCount),
          accentColor = LockedRed,
          icon = Icons.Rounded.Lock,
          modifier = Modifier.weight(1f).testTag("stats_locked_card"),
        )
        StatSummaryCard(
          countText = strings.appsUnlockedCount(unlockedCount),
          accentColor = UnlockedGreen,
          icon = Icons.Rounded.LockOpen,
          modifier = Modifier.weight(1f).testTag("stats_unlocked_card"),
        )
      }
    }

    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 4.dp),
      ) {
        items(categories) { (key, label) ->
          FilterChip(
            selected = selectedCategory == key,
            onClick = { onCategorySelected(key) },
            label = { Text(label) },
            modifier = Modifier.testTag("category_chip_$key"),
          )
        }
      }
    }

    if (filteredApps.isEmpty()) {
      item {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(54.dp),
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = strings.noAppsFound,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else {
      items(filteredApps, key = { it.packageName }) { app ->
        AppLockRowCard(
          app = app,
          onToggle = { locked -> onToggleAppLock(app.packageName, locked) },
          onClick = { onAppClick(app) },
        )
      }
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun StatSummaryCard(
  countText: String,
  accentColor: Color,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier =
      modifier.border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(18.dp)),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(accentColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = countText,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
private fun AppLockRowCard(
  app: LockedAppEntity,
  onToggle: (Boolean) -> Unit,
  onClick: () -> Unit,
) {
  val strings = LocalStrings.current
  val statusColor = if (app.isLocked) LockedRed else UnlockedGreen

  Card(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("app_row_${app.iconKey}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AppIconBadge(
        iconKey = app.iconKey,
        contentDescription = app.appName,
        size = 46.dp,
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = app.appName,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = if (app.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
            contentDescription = if (app.isLocked) strings.lockedLabel else strings.unlockedLabel,
            tint = statusColor,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text =
              "${app.category} • ${if (app.isLocked) strings.lockedLabel else strings.unlockedLabel}",
            style = MaterialTheme.typography.bodyMedium,
            color = statusColor,
            fontWeight = FontWeight.Medium,
          )
        }
      }

      Switch(
        checked = app.isLocked,
        onCheckedChange = onToggle,
        colors =
          SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = LockedRed,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = UnlockedGreen.copy(alpha = 0.55f),
            uncheckedBorderColor = Color.Transparent,
          ),
        modifier = Modifier.testTag("app_switch_${app.iconKey}"),
      )
    }
  }
}
