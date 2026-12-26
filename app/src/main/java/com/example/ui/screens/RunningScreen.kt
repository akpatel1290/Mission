package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.localization.personalizedRunTargetKm
import com.example.data.localization.stringsFor
import com.example.data.model.RunSession
import com.example.data.model.UserProfile
import com.example.location.RunTrackerManager
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GpsRouteCanvas
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniTile
import com.example.ui.components.TacticalCard
import com.example.ui.components.WeeklyDistanceBarChart
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SteelMuted
import com.example.ui.theme.TacticalTeal
import com.example.util.DateUtil
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun RunningScreen(
    profile: UserProfile?,
    runs: List<RunSession>,
    language: String,
    onSaveRun: (Double, Int, Double, Int, Boolean, List<String>, String) -> Unit
) {
    val s = stringsFor(language)
    val context = LocalContext.current
    val tracker = remember(context) { RunTrackerManager(context) }
    val live by tracker.state.collectAsStateWithLifecycle()

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        hasLocationPermission = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LaunchedEffect(live.active, live.paused) {
        while (live.active && !live.paused) {
            delay(1000L)
            tracker.tickSecond()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (tracker.state.value.active) tracker.finish()
        }
    }

    var showManualDialog by remember { mutableStateOf(false) }

    val targetKm = remember(profile) { personalizedRunTargetKm(profile) }
    val longestRunKm = remember(runs) { (runs.maxOfOrNull { it.distanceMeters } ?: 0.0) / 1000.0 }
    val bestPace = remember(runs) { runs.filter { it.avgPaceSecPerKm > 0 }.minOfOrNull { it.avgPaceSecPerKm } ?: 0 }
    val totalKm = remember(runs) { runs.sumOf { it.distanceMeters } / 1000.0 }
    val weeklyData = remember(runs, language) {
        (6 downTo 0).map { daysAgo ->
            val key = DateUtil.dayKeyDaysAgo(daysAgo)
            DateUtil.shortWeekdayLabel(daysAgo, s.isHindi) to
                (runs.filter { it.dateKey == key }.sumOf { it.distanceMeters } / 1000.0)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.runningTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = { showManualDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("manual_run_entry_btn")
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.manualEntryBtn, color = GoldAccent)
                }
            }
        }

        // GPS Permission notice
        if (!hasLocationPermission) {
            item {
                TacticalCard(borderColor = AlertAmber.copy(alpha = 0.6f)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(s.gpsPermissionNeeded, style = MaterialTheme.typography.bodySmall, color = AlertAmber)
                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AlertAmber, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.grantPermission)
                        }
                    }
                }
            }
        }

        // Live GPS Tracker Card
        item {
            TacticalCard(borderColor = if (live.active) OlivePrimary else NavyBorder) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (live.active) (if (live.paused) s.pause else "LIVE GPS") else s.gpsReady,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (live.active && !live.paused) OlivePrimary else GoldAccent
                        )
                        Text(
                            text = "${s.targetLabel}: ${String.format(Locale.US, "%.1f KM", targetKm)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelMuted
                        )
                    }

                    GpsRouteCanvas(points = live.routePoints)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatMiniTile(
                            s.distanceLabel,
                            String.format(Locale.US, "%.2f KM", live.distanceMeters / 1000.0),
                            OlivePrimary,
                            Modifier.weight(1f)
                        )
                        StatMiniTile(
                            s.durationLabel,
                            DateUtil.formatDuration(live.durationSeconds),
                            GoldAccent,
                            Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatMiniTile(s.avgPaceLabel, "${DateUtil.formatPace(live.avgPaceSecPerKm)} /km", TacticalTeal, Modifier.weight(1f))
                        StatMiniTile(s.speedLabel, String.format(Locale.US, "%.1f km/h", live.currentSpeedKmh), OlivePrimary, Modifier.weight(1f))
                        StatMiniTile(s.caloriesLabel, "${live.calories}", GoldAccent, Modifier.weight(1f))
                    }

                    if (!live.active) {
                        Button(
                            onClick = {
                                if (!hasLocationPermission) {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                } else {
                                    tracker.start(profile?.weightKg ?: 65.0)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("start_gps_run_btn")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(s.start, style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { if (live.paused) tracker.resume() else tracker.pause() },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBlack),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(52.dp)
                            ) {
                                Icon(if (live.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (live.paused) s.resume else s.pause)
                            }
                            Button(
                                onClick = {
                                    val finished = tracker.finish()
                                    if (finished.durationSeconds >= 5 || finished.distanceMeters >= 10) {
                                        onSaveRun(
                                            finished.distanceMeters,
                                            finished.durationSeconds.coerceAtLeast(1),
                                            finished.maxSpeedKmh,
                                            finished.calories,
                                            false,
                                            tracker.formatRoutePoints(finished.routePoints),
                                            "GPS tracked"
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SignalRed, contentColor = MaterialTheme.colorScheme.onError),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(52.dp)
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(s.finish)
                            }
                        }
                    }
                }
            }
        }

        // Personal Records
        item {
            SectionHeader(title = s.personalRecordsTitle, accentColor = GoldAccent)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMiniTile(s.longestRun, String.format(Locale.US, "%.2f km", longestRunKm), GoldAccent, Modifier.weight(1f))
                StatMiniTile(s.fastestPace, "${DateUtil.formatPace(bestPace)}/km", OlivePrimary, Modifier.weight(1f))
                StatMiniTile(s.totalDistance, String.format(Locale.US, "%.1f km", totalKm), TacticalTeal, Modifier.weight(1f))
            }
        }

        // Weekly chart
        item {
            TacticalCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = s.weeklyStatsTitle, accentColor = OlivePrimary)
                    WeeklyDistanceBarChart(dayValues = weeklyData)
                }
            }
        }

        // Run History
        item {
            SectionHeader(title = s.runHistoryTitle, accentColor = GoldAccent)
        }

        if (runs.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                    title = s.noRunsYet,
                    actionLabel = s.manualEntryBtn,
                    onAction = { showManualDialog = true }
                )
            }
        } else {
            items(runs, key = { it.id }) { run ->
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = String.format(Locale.US, "%.2f KM", run.distanceMeters / 1000.0),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OlivePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = if (run.manualEntry) AlertAmber.copy(alpha = 0.16f) else TacticalTeal.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (run.manualEntry) s.manuallyEnteredBadge else "GPS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (run.manualEntry) AlertAmber else TacticalTeal,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${run.dateKey} • ${DateUtil.formatDuration(run.durationSeconds)} • ${DateUtil.formatPace(run.avgPaceSecPerKm)}/km",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelMuted
                            )
                        }
                        Text(
                            text = "${run.calories} kcal",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent
                        )
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        var distKmText by remember { mutableStateOf("2.0") }
        var minsText by remember { mutableStateOf("12") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            containerColor = NavySurfaceElevated,
            title = { Text(s.manualEntryTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        s.manuallyEnteredBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = AlertAmber
                    )
                    OutlinedTextField(
                        value = distKmText,
                        onValueChange = { distKmText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        label = { Text("${s.distanceLabel} (KM)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = minsText,
                        onValueChange = { minsText = it.filter(Char::isDigit).take(3) },
                        label = { Text("${s.durationLabel} (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(200) },
                        label = { Text(if (s.isHindi) "नोट्स (वैकल्पिक)" else "Notes (Optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val km = distKmText.toDoubleOrNull()?.coerceIn(0.1, 100.0) ?: 0.0
                        val durSec = (minsText.toIntOrNull()?.coerceIn(1, 600) ?: 0) * 60
                        val weight = profile?.weightKg?.takeIf { it > 25.0 } ?: 65.0
                        if (km > 0 && durSec > 0) {
                            onSaveRun(
                                km * 1000.0,
                                durSec,
                                (km / (durSec / 3600.0)).coerceIn(0.0, 40.0),
                                (km * weight * 1.036).toInt(),
                                true,
                                emptyList(),
                                notes
                            )
                        }
                        showManualDialog = false
                    }
                ) { Text(s.save, color = OlivePrimary) }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text(s.cancel) }
            }
        )
    }
}
