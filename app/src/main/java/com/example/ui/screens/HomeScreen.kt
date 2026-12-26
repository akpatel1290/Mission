package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.localization.careerLabel
import com.example.data.localization.dailyMotivation
import com.example.data.localization.personalizedRunTargetKm
import com.example.data.localization.stringsFor
import com.example.data.model.DailyMission
import com.example.data.model.RunSession
import com.example.data.model.UserProfile
import com.example.ui.components.AiCoachQuickChip
import com.example.ui.components.CompletionRing
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniTile
import com.example.ui.components.TacticalCard
import com.example.ui.components.WeeklyDistanceBarChart
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavySurfaceHigh
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SteelMuted
import com.example.ui.theme.TacticalTeal
import com.example.util.DateUtil
import java.util.Locale

@Composable
fun HomeScreen(
    profile: UserProfile?,
    missions: List<DailyMission>,
    runs: List<RunSession>,
    language: String,
    onStartMission: () -> Unit,
    onToggleMission: (String, Boolean) -> Unit,
    onRescheduleMission: (String, String) -> Unit,
    onGeneratePlan: () -> Unit,
    onOpenAlarm: () -> Unit,
    onOpenAiCoach: () -> Unit,
    onOpenStudy: () -> Unit
) {
    val s = stringsFor(language)
    val today = DateUtil.todayKey()
    val todayMissions = remember(missions, today) { missions.filter { it.dateKey == today } }
    val completionPct = if (todayMissions.isEmpty()) 0f else todayMissions.count { it.completed }.toFloat() / todayMissions.size

    val targetKm = remember(profile) { personalizedRunTargetKm(profile) }
    val completedKm = remember(runs, today) {
        runs.filter { it.dateKey == today }.sumOf { it.distanceMeters } / 1000.0
    }
    val remainingKm = (targetKm - completedKm).coerceAtLeast(0.0)

    val weeklyData = remember(runs, language) {
        (6 downTo 0).map { daysAgo ->
            val key = DateUtil.dayKeyDaysAgo(daysAgo)
            val label = DateUtil.shortWeekdayLabel(daysAgo, s.isHindi)
            val km = runs.filter { it.dateKey == key }.sumOf { it.distanceMeters } / 1000.0
            label to km
        }
    }

    var rescheduleTarget by remember { mutableStateOf<DailyMission?>(null) }
    var rescheduleText by remember { mutableStateOf("") }

    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_banner) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateUtil.formattedToday(s.isHindi),
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent
                    )
                    Text(
                        text = "${s.welcomeBack}, ${profile?.fullName?.substringBefore(" ")?.ifBlank { "Cadet" } ?: "Cadet"}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = careerLabel(profile?.career ?: "ARMY", s.isHindi) +
                            (profile?.paramilitaryForce?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = OlivePrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                AiCoachQuickChip(
                    label = s.aiTrainerChip,
                    onClick = onOpenAiCoach,
                    modifier = Modifier.testTag("home_ai_coach_chip")
                )
            }
        }

        // Hero Banner Card with Completion Ring & Primary CTA
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_hero_banner,
                        contentDescription = "Morning training track",
                        placeholder = previewHero,
                        error = previewHero,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(214.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(214.dp)
                            .background(
                                Brush.verticalGradient(
                                    0.0f to ObsidianBlack.copy(alpha = 0.55f),
                                    0.55f to ObsidianBlack.copy(alpha = 0.85f),
                                    1.0f to ObsidianBlack.copy(alpha = 0.96f)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = ObsidianBlack.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, OlivePrimary.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${profile?.streakDays ?: 0} ${s.daysLabel} ${s.streakLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldAccent
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = dailyMotivation(s.isHindi),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            CompletionRing(progress = completionPct, size = 78.dp)
                        }
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = onStartMission,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OlivePrimary,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("start_todays_mission_btn")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = s.startTodaysMission,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Alarm Status & Study Target Mini Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TacticalCard(
                    onClick = onOpenAlarm,
                    modifier = Modifier.weight(1f).testTag("home_alarm_card"),
                    borderColor = if (profile?.alarmEnabled == true) OlivePrimary.copy(alpha = 0.6f) else NavyBorder
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(OlivePrimary.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, tint = OlivePrimary, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(s.alarmStatusLabel, style = MaterialTheme.typography.labelSmall, color = SteelMuted)
                            Text(
                                text = if (profile?.alarmEnabled == true) {
                                    DateUtil.formatTime12h(profile.alarmHour, profile.alarmMinute)
                                } else s.alarmOff,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                TacticalCard(
                    onClick = onOpenStudy,
                    modifier = Modifier.weight(1f),
                    borderColor = GoldAccent.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(GoldAccent.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(s.studyTargets, style = MaterialTheme.typography.labelSmall, color = SteelMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = s.tabQuiz,
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Running Mission Progress Card
        item {
            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = s.runningMissionTitle, accentColor = OlivePrimary)
                    LinearProgressIndicator(
                        progress = { (completedKm / targetKm.coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = OlivePrimary,
                        trackColor = NavySurfaceHigh
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniTile(s.targetLabel, String.format(Locale.US, "%.1f KM", targetKm), GoldAccent, Modifier.weight(1f))
                        StatMiniTile(s.completedLabel, String.format(Locale.US, "%.2f KM", completedKm), OlivePrimary, Modifier.weight(1f))
                        StatMiniTile(s.remainingLabel, String.format(Locale.US, "%.2f KM", remainingKm), TacticalTeal, Modifier.weight(1f))
                    }
                }
            }
        }

        // Daily Mission Schedule
        item {
            SectionHeader(title = s.dailySchedule, accentColor = GoldAccent)
        }

        if (todayMissions.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.TaskAlt,
                    title = s.noMissionsEmpty,
                    actionLabel = s.generateDailyPlan,
                    onAction = onGeneratePlan
                )
            }
        } else {
            items(todayMissions, key = { it.id }) { mission ->
                MissionTaskRow(
                    mission = mission,
                    isHindi = s.isHindi,
                    rescheduleLabel = s.reschedule,
                    onToggle = { onToggleMission(mission.id, !mission.completed) },
                    onReschedule = {
                        rescheduleTarget = mission
                        rescheduleText = mission.timeLabel
                    }
                )
            }
        }

        // Weekly Progress Chart
        item {
            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = s.weeklyProgress, accentColor = OlivePrimary)
                    WeeklyDistanceBarChart(dayValues = weeklyData)
                }
            }
        }
    }

    rescheduleTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { rescheduleTarget = null },
            containerColor = NavySurfaceElevated,
            title = { Text(s.reschedule) },
            text = {
                OutlinedTextField(
                    value = rescheduleText,
                    onValueChange = { rescheduleText = it },
                    singleLine = true,
                    label = { Text(if (s.isHindi) "नया समय (जैसे 06:30 AM)" else "New Time (e.g. 06:30 AM)") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (rescheduleText.isNotBlank()) {
                            onRescheduleMission(target.id, rescheduleText.trim())
                        }
                        rescheduleTarget = null
                    }
                ) { Text(s.save, color = OlivePrimary) }
            },
            dismissButton = {
                TextButton(onClick = { rescheduleTarget = null }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun MissionTaskRow(
    mission: DailyMission,
    isHindi: Boolean,
    rescheduleLabel: String,
    onToggle: () -> Unit,
    onReschedule: () -> Unit
) {
    val catIcon = when (mission.category) {
        "WAKE" -> Icons.Rounded.Alarm
        "RUN" -> Icons.AutoMirrored.Rounded.DirectionsRun
        "STUDY" -> Icons.Rounded.MenuBook
        else -> Icons.Rounded.SelfImprovement
    }
    TacticalCard(
        onClick = onToggle,
        borderColor = if (mission.completed) OlivePrimary.copy(alpha = 0.6f) else NavyBorder,
        backgroundColor = if (mission.completed) OlivePrimary.copy(alpha = 0.1f) else NavySurfaceElevated
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (mission.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (mission.completed) OlivePrimary else SteelMuted,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) mission.titleHi else mission.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (mission.completed) SteelMuted else MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(catIcon, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(13.dp))
                    Text(
                        text = "${mission.timeLabel} • ${mission.durationMin} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteelMuted
                    )
                }
            }
            IconButton(onClick = onReschedule) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = rescheduleLabel,
                    tint = SteelMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
