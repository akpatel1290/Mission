package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.AcademyCatalog
import com.example.data.localization.personalizedRunTargetKm
import com.example.data.localization.stringsFor
import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseVideoDoc
import com.example.data.model.UserProfile
import com.example.ui.components.AiCoachQuickChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SteelMuted
import com.example.util.DateUtil
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TrainingScreen(
    profile: UserProfile?,
    exerciseVideos: List<ExerciseVideoDoc>,
    language: String,
    onOpenAiCoach: () -> Unit
) {
    val s = stringsFor(language)
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedExercise by remember { mutableStateOf<ExerciseItem?>(null) }

    val baseRunKm = remember(profile) { personalizedRunTargetKm(profile) }
    val videoMap = remember(exerciseVideos) { exerciseVideos.associate { it.exerciseKey to it.videoUrl } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = s.trainingTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            AiCoachQuickChip(label = s.aiTrainerChip, onClick = onOpenAiCoach)
        }

        // Sub-navigation chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(s.tabProgram180, s.tabExercises, s.tabCareers).forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OlivePrimary,
                        selectedLabelColor = ObsidianBlack,
                        containerColor = NavySurfaceElevated
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TacticalCard(borderColor = AlertAmber.copy(alpha = 0.5f), backgroundColor = NavySurface) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AlertAmber, modifier = Modifier.size(20.dp))
                                Text(s.programDisclaimer, style = MaterialTheme.typography.bodySmall, color = SteelMuted)
                            }
                        }
                    }

                    items(AcademyCatalog.program180Days, key = { it.monthNumber }) { month ->
                        val monthTargetKm = kotlin.math.round(baseRunKm * month.runMultiplier * 10.0) / 10.0
                        TacticalCard(borderColor = if (month.monthNumber == 1) OlivePrimary.copy(alpha = 0.7f) else NavyBorder) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = GoldAccent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${s.monthLabel} ${month.monthNumber} • ${if (s.isHindi) month.phaseHi else month.phaseEn}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", monthTargetKm)} KM",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OlivePrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (s.isHindi) month.titleHi else month.titleEn,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                                (if (s.isHindi) month.focusHi else month.focusEn).forEach { point ->
                                    Text("• $point", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(color = NavySurface, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "${s.restDaysLabel}: ${month.restDaysPerWeek}  •  ${if (s.isHindi) month.recoveryNoteHi else month.recoveryNoteEn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OlivePrimary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(AcademyCatalog.exercises, key = { it.key }) { ex ->
                        val hasVideo = !videoMap[ex.key].isNullOrBlank()
                        TacticalCard(onClick = { selectedExercise = ex }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    color = OlivePrimary.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = OlivePrimary)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (s.isHindi) ex.nameHi else ex.nameEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${if (s.isHindi) ex.categoryHi else ex.categoryEn} • ${if (s.isHindi) ex.targetRepsHi else ex.targetRepsEn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SteelMuted
                                    )
                                    if (hasVideo) {
                                        Text(
                                            text = if (s.isHindi) "वीडियो डेमो उपलब्ध" else "Video Demo Available",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldAccent
                                        )
                                    }
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = GoldAccent)
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        CareerBannerModule(
                            title = s.careerArmy,
                            imageRes = R.drawable.img_career_army,
                            bullets = if (s.isHindi) listOf(
                                "शारीरिक: सहनशक्ति दौड़ (1.6 KM), पुल-अप्स, बैलेंस और ताकत।",
                                "लिखित (CEE): गणित, सामान्य ज्ञान, सामान्य विज्ञान और तर्कशक्ति।",
                                "स्रोत: joinindianarmy.nic.in पर आधिकारिक रैली और पात्रता जांचें।"
                            ) else listOf(
                                "Physical: 1.6 KM endurance run, pull-ups, balance & core conditioning.",
                                "Written (CEE): Mathematics, General Knowledge, General Science & Reasoning.",
                                "Verify official rally standards & dates on joinindianarmy.nic.in."
                            )
                        )
                    }
                    item {
                        CareerBannerModule(
                            title = s.careerPolice,
                            imageRes = R.drawable.img_career_police,
                            bullets = if (s.isHindi) listOf(
                                "राज्यवार भर्ती बोर्ड के अनुसार PET मानक अलग-अलग होते हैं।",
                                "शारीरिक: रनिंग, लंबी कूद, ऊंची कूद और बॉडीवेट स्ट्रेंथ।",
                                "लिखित: सामान्य ज्ञान, हिंदी/अंग्रेज़ी, गणित और तर्कशक्ति मॉक टेस्ट।"
                            ) else listOf(
                                "State-wise PET standards vary across UP, Bihar, Rajasthan, MP, MH & more.",
                                "Physical: Timed running, long jump technique, high jump agility & strength.",
                                "Written: State-specific syllabus, GK, Reasoning, Maths & Language."
                            )
                        )
                    }
                    item {
                        CareerBannerModule(
                            title = s.careerCommando,
                            imageRes = R.drawable.img_career_commando,
                            bullets = listOf(s.commandoSafetyNotice)
                        )
                    }
                    item {
                        SectionHeader(title = s.careerParamilitary, accentColor = GoldAccent)
                    }
                    items(AcademyCatalog.paramilitaryForces, key = { it.code }) { force ->
                        TacticalCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (s.isHindi) force.nameHi else force.nameEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(if (s.isHindi) force.roleHi else force.roleEn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                                Text(if (s.isHindi) force.prepFocusHi else force.prepFocusEn, style = MaterialTheme.typography.bodySmall, color = SteelMuted)
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(force.officialUrl)))
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, NavyBorder)
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = OlivePrimary)
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.openOfficialPortal, color = OlivePrimary)
                                }
                            }
                        }
                    }
                    item {
                        Text(s.officialStandardsNote, style = MaterialTheme.typography.bodySmall, color = SteelMuted)
                    }
                }
            }
        }
    }

    selectedExercise?.let { ex ->
        ExerciseDetailDialog(
            exercise = ex,
            videoUrl = videoMap[ex.key],
            isHindi = s.isHindi,
            onDismiss = { selectedExercise = null }
        )
    }
}

@Composable
private fun CareerBannerModule(
    title: String,
    imageRes: Int,
    bullets: List<String>
) {
    val preview = if (LocalInspectionMode.current) painterResource(imageRes) else null
    TacticalCard {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(124.dp)) {
                AsyncImage(
                    model = imageRes,
                    contentDescription = title,
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.9f))))
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
                )
            }
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                bullets.forEach { b ->
                    Text("• $b", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ExerciseDetailDialog(
    exercise: ExerciseItem,
    videoUrl: String?,
    isHindi: Boolean,
    onDismiss: () -> Unit
) {
    val s = stringsFor(if (isHindi) "hi" else "en")
    val context = LocalContext.current
    var timerRunning by remember { mutableStateOf(false) }
    var remainingSec by remember(exercise) { mutableIntStateOf(exercise.defaultTimerSec) }

    LaunchedEffect(timerRunning, remainingSec) {
        if (timerRunning && remainingSec > 0) {
            delay(1000L)
            remainingSec--
        } else if (remainingSec == 0) {
            timerRunning = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurfaceElevated,
        title = {
            Text(
                text = if (isHindi) exercise.nameHi else exercise.nameEn,
                style = MaterialTheme.typography.headlineMedium,
                color = GoldAccent,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(color = NavySurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = OlivePrimary)
                            Text(DateUtil.formatDuration(remainingSec), style = MaterialTheme.typography.headlineMedium, color = OlivePrimary)
                        }
                        Button(
                            onClick = {
                                if (remainingSec == 0) remainingSec = exercise.defaultTimerSec
                                timerRunning = !timerRunning
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (timerRunning) s.pause else s.start)
                        }
                    }
                }

                if (!videoUrl.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl))) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = GoldAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(s.watchDemoBtn, color = GoldAccent)
                    }
                }

                Text(
                    "${if (isHindi) exercise.targetRepsHi else exercise.targetRepsEn} • ${if (isHindi) exercise.restHi else exercise.restEn}",
                    style = MaterialTheme.typography.labelMedium,
                    color = OlivePrimary
                )

                Text(s.stepsLabel, style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                (if (isHindi) exercise.stepsHi else exercise.stepsEn).forEachIndexed { idx, step ->
                    Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                }

                Text(s.postureLabel, style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                Text(if (isHindi) exercise.postureHi else exercise.postureEn, style = MaterialTheme.typography.bodySmall)

                Text(s.mistakesLabel, style = MaterialTheme.typography.titleSmall, color = AlertAmber)
                (if (isHindi) exercise.mistakesHi else exercise.mistakesEn).forEach { m ->
                    Text("• $m", style = MaterialTheme.typography.bodySmall)
                }

                Text("${s.beginnerVarLabel}: ${if (isHindi) exercise.beginnerVarHi else exercise.beginnerVarEn}", style = MaterialTheme.typography.bodySmall)
                Text("${s.advancedVarLabel}: ${if (isHindi) exercise.advancedVarHi else exercise.advancedVarEn}", style = MaterialTheme.typography.bodySmall)

                Surface(color = AlertAmber.copy(alpha = 0.12f), shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "${s.safetyLabel}: ${if (isHindi) exercise.safetyHi else exercise.safetyEn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AlertAmber,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.close, color = OlivePrimary) }
        }
    )
}
