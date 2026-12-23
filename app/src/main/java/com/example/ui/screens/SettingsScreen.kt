package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AiQuickAction
import com.example.data.model.FeedStatus
import com.example.data.model.NewsCategory
import com.example.data.model.UserSettings
import com.example.notifications.NovaNotificationScheduler
import com.example.ui.components.NovaPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaViolet

private data class CityPreset(val name: String, val lat: Double, val lon: Double)

private val CITY_PRESETS = listOf(
    CityPreset("New Delhi, IN", 28.6139, 77.2090),
    CityPreset("Mumbai, IN", 19.0760, 72.8777),
    CityPreset("Bengaluru, IN", 12.9716, 77.5946),
    CityPreset("Kolkata, IN", 22.5726, 88.3639),
    CityPreset("London, UK", 51.5072, -0.1276),
    CityPreset("New York, US", 40.7128, -74.0060),
    CityPreset("Tokyo, JP", 35.6762, 139.6503)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    feedStatus: FeedStatus,
    userEmail: String? = null,
    onSignOut: () -> Unit = {},
    onBack: () -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetAiStyle: (AiQuickAction) -> Unit,
    onToggleCategory: (NewsCategory) -> Unit,
    onNotificationToggle: (String, Boolean) -> Unit,
    onMorningHourChange: (Int) -> Unit,
    onEveningHourChange: (Int) -> Unit,
    onSelectCity: (String, Double, Double) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var notifFeedback by remember { mutableStateOf<String?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            NovaNotificationScheduler.showBriefingNotification(context, "test")
            notifFeedback = "Notifications enabled! Sent a sample briefing alert."
        } else {
            notifFeedback = "Notification permission denied. Enable it in Android Settings to receive daily briefings."
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("Settings & Briefings", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            }
        }

        // Appearance & AI Defaults
        item {
            SectionHeader("Experience", accentColor = NovaCyan)
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Deep Navy Dark Theme", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text("Recommended futuristic cockpit appearance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.darkTheme,
                        onCheckedChange = onSetDarkTheme,
                        colors = SwitchDefaults.colors(checkedThumbColor = NovaCyan)
                    )
                }
            }
        }

        // Personalized Followed Categories
        item {
            SectionHeader(
                title = "Followed Categories",
                subtitle = "Personalizes your Home Top 10 feed",
                accentColor = NovaElectricBlue
            )
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NewsCategory.entries.forEach { cat ->
                    val active = cat in settings.followedCategories
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onToggleCategory(cat) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) cat.accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, if (active) cat.accent else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            Text(cat.label, style = MaterialTheme.typography.labelLarge, color = if (active) cat.accent else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Default AI Style
        item {
            SectionHeader("Default NOVA AI Style", accentColor = NovaViolet)
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiQuickAction.entries.forEach { style ->
                    val active = settings.defaultAiStyle == style
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onSetAiStyle(style) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) NovaViolet.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, if (active) NovaViolet else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(style.label, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Observer Location for Planet Visibility
        item {
            SectionHeader("Sky Observer Location", subtitle = "Used for Planet Tracker visibility status", accentColor = NovaCyan)
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CITY_PRESETS.forEach { city ->
                    val active = settings.observerCity == city.name
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onSelectCity(city.name, city.lat, city.lon) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) NovaCyan.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, if (active) NovaCyan else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(city.name, style = MaterialTheme.typography.labelLarge, color = if (active) NovaCyan else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Daily Notifications
        item {
            SectionHeader("Daily Notifications", subtitle = "Scheduled locally on your Android device", accentColor = NovaEmerald)
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ToggleRow("Morning Intelligence Briefing (${settings.morningHour}:00)", settings.morningBriefingEnabled) {
                        onNotificationToggle("morning", it)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(6, 7, 8, 9).forEach { h ->
                            TimeChip("$h AM", settings.morningHour == h) { onMorningHourChange(h) }
                        }
                    }
                    ToggleRow("Breaking Updates Alerts", settings.breakingUpdatesEnabled) { onNotificationToggle("breaking", it) }
                    ToggleRow("Daily Space Events", settings.spaceEventsEnabled) { onNotificationToggle("space", it) }
                    ToggleRow("AI & Tech Discoveries", settings.aiTechEnabled) { onNotificationToggle("ai", it) }
                    ToggleRow("Startup Idea of the Day", settings.startupIdeaEnabled) { onNotificationToggle("startup", it) }
                    ToggleRow("Evening Daily Summary (${settings.eveningHour}:30)", settings.eveningSummaryEnabled) {
                        onNotificationToggle("evening", it)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(19, 20, 21, 22).forEach { h ->
                            TimeChip("${h - 12}:30 PM", settings.eveningHour == h) { onEveningHourChange(h) }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    NovaNotificationScheduler.showBriefingNotification(context, "test")
                                    notifFeedback = "Sample notification sent!"
                                } else {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                NovaNotificationScheduler.showBriefingNotification(context, "test")
                                notifFeedback = "Sample notification sent!"
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("test_notification_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NovaElectricBlue)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null)
                        Text("  Enable & Test Briefing Alert")
                    }
                    if (notifFeedback != null) {
                        Text(notifFeedback!!, style = MaterialTheme.typography.bodySmall, color = NovaCyan)
                    }
                }
            }
        }

        // Live API Source Health
        item {
            SectionHeader("Live Data Source Status", accentColor = NovaCyan)
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (feedStatus.sourceStatuses.isEmpty()) {
                        Text("Syncing public APIs...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        feedStatus.sourceStatuses.forEach { (source, state) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(source, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                NovaPillBadge(state, if (state.startsWith("Live")) NovaEmerald else Color(0xFFF59E0B))
                            }
                        }
                    }
                }
            }
        }

        // Storage & AI Status + Google Account
        item {
            SectionHeader("Account & Cloud Sync", accentColor = NovaEmerald)
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, NovaEmerald.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Live Gemini AI & Firestore Sync Active", style = MaterialTheme.typography.titleSmall, color = NovaEmerald)
                    Text(
                        text = if (!userEmail.isNullOrBlank()) "Signed in as $userEmail" else "Signed in with Google",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Bookmarks, reading history, and preferences sync securely to your private cloud space, while news articles stay cached locally for fast offline access.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    androidx.compose.material3.OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Sign Out")
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = NovaCyan)
        )
    }
}

@Composable
private fun TimeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.height(48.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NovaCyan.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, if (selected) NovaCyan else MaterialTheme.colorScheme.outline)
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) NovaCyan else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
