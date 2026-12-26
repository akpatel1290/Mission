package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.alarm.AlarmScheduler
import com.example.data.localization.stringsFor
import com.example.data.model.AlarmLog
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SteelMuted
import com.example.util.DateUtil
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlarmScreen(
    profile: UserProfile?,
    alarmLogs: List<AlarmLog>,
    language: String,
    onSaveAlarm: (Int, Int, Boolean, String, String, Int) -> Unit,
    onLogEvent: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val s = stringsFor(language)
    val context = LocalContext.current

    var hour by remember(profile) { mutableIntStateOf(profile?.alarmHour ?: 5) }
    var minute by remember(profile) { mutableIntStateOf(profile?.alarmMinute ?: 0) }
    var enabled by remember(profile) { mutableStateOf(profile?.alarmEnabled ?: true) }
    var tone by remember(profile) { mutableStateOf(profile?.alarmTone ?: "DEFAULT") }
    var snooze by remember(profile) { mutableIntStateOf(profile?.snoozeMinutes ?: 5) }
    var selectedDays by remember(profile) {
        mutableStateOf(
            (profile?.alarmDaysCsv ?: "1,2,3,4,5,6,7")
                .split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
        )
    }

    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifGranted = granted
    }

    val exactAllowed = AlarmScheduler.canScheduleExact(context)

    val ttsHolder = remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val tts = TextToSpeech(context) {}
        ttsHolder.value = tts
        onDispose { tts.shutdown() }
    }

    val dayLabels = if (s.isHindi) {
        listOf(1 to "सो", 2 to "मं", 3 to "बु", 4 to "गु", 5 to "शु", 6 to "श", 7 to "र")
    } else {
        listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
            }
            Text(s.alarmTitle, style = MaterialTheme.typography.headlineMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Time & Toggle Card
            item {
                TacticalCard(borderColor = if (enabled) OlivePrimary else NavySurface) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(s.alarmTimeLabel, style = MaterialTheme.typography.labelSmall, color = SteelMuted)
                                Text(
                                    DateUtil.formatTime12h(hour, minute),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = OlivePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { enabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = OlivePrimary)
                            )
                        }

                        // Hour & Minute steppers with 48.dp targets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(onClick = { hour = (hour + 23) % 24 }, modifier = Modifier.weight(1f)) { Text("-1 Hr") }
                            OutlinedButton(onClick = { hour = (hour + 1) % 24 }, modifier = Modifier.weight(1f)) { Text("+1 Hr") }
                            OutlinedButton(onClick = { minute = (minute + 55) % 60 }, modifier = Modifier.weight(1f)) { Text("-5 Min") }
                            OutlinedButton(onClick = { minute = (minute + 5) % 60 }, modifier = Modifier.weight(1f)) { Text("+5 Min") }
                        }

                        Text(s.alarmRepeatDays, style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            dayLabels.forEach { (iso, lbl) ->
                                val active = iso in selectedDays
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        selectedDays = if (active && selectedDays.size > 1) selectedDays - iso else selectedDays + iso
                                    },
                                    label = { Text(lbl) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OlivePrimary,
                                        selectedLabelColor = ObsidianBlack
                                    )
                                )
                            }
                        }

                        Text(s.alarmToneLabel, style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("DEFAULT" to "Alarm", "GENTLE" to "Gentle").forEach { (code, lbl) ->
                                FilterChip(
                                    selected = tone == code,
                                    onClick = { tone = code },
                                    label = { Text(lbl) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldAccent,
                                        selectedLabelColor = ObsidianBlack
                                    )
                                )
                            }
                        }

                        Text(s.alarmSnoozeLabel, style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 10, 15).forEach { m ->
                                FilterChip(
                                    selected = snooze == m,
                                    onClick = { snooze = m },
                                    label = { Text("$m min") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OlivePrimary,
                                        selectedLabelColor = ObsidianBlack
                                    )
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val tts = ttsHolder.value
                                tts?.language = if (s.isHindi) Locale("hi", "IN") else Locale("en", "IN")
                                tts?.speak(s.alarmVoiceMessage, TextToSpeech.QUEUE_FLUSH, null, "preview_utt")
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(s.testVoiceBtn, color = GoldAccent)
                        }

                        Button(
                            onClick = {
                                val csv = selectedDays.sorted().joinToString(",")
                                AlarmScheduler.scheduleDailyAlarm(context, hour, minute, enabled, language, snooze, tone, csv)
                                onSaveAlarm(hour, minute, enabled, csv, tone, snooze)
                                onLogEvent(DateUtil.formatTime12h(hour, minute), if (enabled) "TRIGGERED" else "DISMISSED", language)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text(s.saveAlarmBtn, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Permissions & Battery Notice
            item {
                TacticalCard(borderColor = AlertAmber.copy(alpha = 0.5f)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(s.permissionNotifications, style = MaterialTheme.typography.bodySmall, color = AlertAmber)
                                OutlinedButton(onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                    Text(s.grantPermission)
                                }
                            }
                        }
                        if (!exactAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(s.permissionExactAlarm, style = MaterialTheme.typography.bodySmall, color = AlertAmber)
                                OutlinedButton(onClick = {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)) }
                                }) {
                                    Text(s.grantPermission)
                                }
                            }
                        }
                        Text(s.batteryNote, style = MaterialTheme.typography.bodySmall, color = SteelMuted)
                    }
                }
            }

            item { SectionHeader(title = s.alarmHistoryTitle, accentColor = GoldAccent) }
            if (alarmLogs.isEmpty()) {
                item { EmptyStatePanel(icon = Icons.Rounded.Alarm, title = s.alarmLogEmpty) }
            } else {
                items(alarmLogs.take(15), key = { it.id }) { log ->
                    TacticalCard {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(log.scheduledTime, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${log.action} • ${log.language.uppercase()}", style = MaterialTheme.typography.labelSmall, color = OlivePrimary)
                        }
                    }
                }
            }
        }
    }
}
