package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.health.HealthConnectAvailability
import com.example.data.health.HealthConnectStatus
import com.example.data.model.WeightUnit
import com.example.ui.components.SectionHeader
import com.example.ui.components.VRfitBrandLogo
import com.example.ui.components.VRfitCard
import com.example.ui.theme.VRfitThemeMode
import com.example.ui.viewmodel.VRfitDataState

@Composable
fun SettingsScreen(
    dataState: VRfitDataState,
    healthStatus: HealthConnectStatus,
    onSelectTheme: (VRfitThemeMode) -> Unit,
    onSelectWeightUnit: (WeightUnit) -> Unit,
    onSetDefaultRestSeconds: (Int) -> Unit,
    onSetTimerSound: (Boolean) -> Unit,
    onSetTimerHaptics: (Boolean) -> Unit,
    onSetHealthConnectAutoExport: (Boolean) -> Unit,
    onRequestHealthPermissions: () -> Unit,
    onRefreshHealthConnect: () -> Unit,
    onInstallHealthConnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = dataState.settings
    val primary = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Live Dynamic 5-Theme Engine
        item(key = "appearance_section") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Appearance",
                    subtitle = "Live 5-theme engine persisted offline via DataStore",
                    trailing = {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = primary
                        )
                    }
                )

                VRfitThemeMode.entries.forEach { mode ->
                    ThemePreviewOptionCard(
                        mode = mode,
                        selected = settings.themeMode == mode,
                        onClick = { onSelectTheme(mode) }
                    )
                }
            }
        }

        // 2. Units & Timer Controls
        item(key = "units_timers_section") {
            VRfitCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "UNITS & TIMER PREFERENCES",
                        style = MaterialTheme.typography.labelMedium,
                        color = primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Weight Unit", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Applies across sets, PRs, charts & body log",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WeightUnit.entries.forEach { unit ->
                                FilterChip(
                                    selected = settings.weightUnit == unit,
                                    onClick = { onSelectWeightUnit(unit) },
                                    label = { Text(unit.symbol.uppercase()) },
                                    modifier = Modifier.testTag("unit_toggle_${unit.name.lowercase()}")
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Auto-Rest Timer Duration (${settings.defaultRestSeconds}s)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(45, 60, 90, 120, 180).forEach { sec ->
                                FilterChip(
                                    selected = settings.defaultRestSeconds == sec,
                                    onClick = { onSetDefaultRestSeconds(sec) },
                                    label = { Text("${sec}s", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rest_preset_$sec")
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = primary)
                            Column {
                                Text("Timer Audio Chime", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Audible beep on rest finish & phase switch",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.timerSoundEnabled,
                            onCheckedChange = onSetTimerSound,
                            modifier = Modifier.testTag("timer_sound_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Vibration, contentDescription = null, tint = primary)
                            Column {
                                Text("Haptic Vibration", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Tactile pulse for timers & PR celebrations",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.timerHapticsEnabled,
                            onCheckedChange = onSetTimerHaptics,
                            modifier = Modifier.testTag("timer_haptics_switch")
                        )
                    }
                }
            }
        }

        // 3. Google Health Connect Integration Panel
        item(key = "health_connect_section") {
            val availabilityLabel = when (healthStatus.availability) {
                HealthConnectAvailability.AVAILABLE -> "Health Connect Ready"
                HealthConnectAvailability.UPDATE_REQUIRED -> "Update Required"
                HealthConnectAvailability.UNAVAILABLE -> "Not Installed / Unsupported"
            }

            VRfitCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_health_connect_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HealthAndSafety,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Column {
                                Text("Google Health Connect", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "$availabilityLabel • ${healthStatus.grantedPermissions.size}/7 permissions",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (healthStatus.allRequiredGranted) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Connected",
                                tint = primary
                            )
                        }
                    }

                    Text(
                        text = "• Write: Completed VRfit strength workouts, estimated calories burned & bodyweight logs.\n• Read: Daily step count, sleep duration & resting heart rate for recovery context on Progress.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Export Workouts & Weight", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Automatically push completed sessions & weigh-ins",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.healthConnectAutoExport,
                            onCheckedChange = onSetHealthConnectAutoExport,
                            modifier = Modifier.testTag("hc_auto_export_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (healthStatus.availability == HealthConnectAvailability.UPDATE_REQUIRED) {
                            Button(
                                onClick = onInstallHealthConnect,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("install_hc_btn")
                            ) {
                                Text("Update Health Connect")
                            }
                        } else {
                            Button(
                                onClick = onRequestHealthPermissions,
                                enabled = healthStatus.availability == HealthConnectAvailability.AVAILABLE,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("grant_hc_permissions_btn")
                            ) {
                                Text(
                                    if (healthStatus.grantedPermissions.isEmpty()) "Connect Permissions"
                                    else "Manage Permissions"
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onRefreshHealthConnect,
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("settings_sync_hc_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync")
                        }
                    }
                }
            }
        }

        // 4. Local-First Room Database & VRfit Branding Card
        item(key = "about_local_db") {
            val context = LocalContext.current
            VRfitCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VRfitBrandLogo()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "100% LOCAL-FIRST",
                                style = MaterialTheme.typography.labelSmall,
                                color = primary
                            )
                        }
                    }
                    Text(
                        text = "Room Database Storage: ${dataState.exercises.size} exercises • ${dataState.routines.size} routines • ${dataState.sessions.size} workouts • ${dataState.sets.size} sets logged • ${dataState.bodyMetrics.size} body logs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Package: ${context.packageName} • Zero cloud accounts or mandatory sign-in.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "settings_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ThemePreviewOptionCard(
    mode: VRfitThemeMode,
    selected: Boolean,
    onClick: () -> Unit
) {
    val swatchShape = if (mode == VRfitThemeMode.CYBERPUNK) CutCornerShape(4.dp) else RoundedCornerShape(10.dp)
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("theme_option_${mode.id}"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live miniature palette preview tile
            Surface(
                modifier = Modifier.size(width = 62.dp, height = 44.dp),
                shape = swatchShape,
                color = mode.previewBg,
                border = BorderStroke(1.dp, mode.previewPrimary.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(swatchShape)
                            .background(mode.previewSurface)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(mode.previewPrimary)
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(mode.previewSecondary)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mode.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (selected) {
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected theme",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Transparent)
                )
            }
        }
    }
}
