package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.content.AcademyCatalog
import com.example.data.localization.stringsFor
import com.example.data.model.QuestionBookmark
import com.example.data.model.QuizAttempt
import com.example.data.model.QuizQuestionDoc
import com.example.data.model.RecruitmentUpdate
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniTile
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SteelMuted
import com.example.util.DateUtil
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyScreen(
    remoteQuestions: List<QuizQuestionDoc>,
    attempts: List<QuizAttempt>,
    bookmarks: List<QuestionBookmark>,
    recruitmentUpdates: List<RecruitmentUpdate>,
    language: String,
    onSaveQuizAttempt: (String, String, Int, Int, Int) -> Unit,
    onToggleBookmark: (String, String, Boolean) -> Unit
) {
    val s = stringsFor(language)
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedSubject by remember { mutableStateOf("ALL") }

    val allQuestions = remember(remoteQuestions) {
        AcademyCatalog.defaultQuestions + remoteQuestions
    }
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.questionId }.toSet() }

    // Active quiz session state
    var quizActive by remember { mutableStateOf(false) }
    var quizMode by remember { mutableStateOf("DAILY") }
    var quizQuestions by remember { mutableStateOf<List<QuizQuestionDoc>>(emptyList()) }
    var qIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var correctCount by remember { mutableIntStateOf(0) }
    var timerSec by remember { mutableIntStateOf(600) }
    var startedAtSec by remember { mutableIntStateOf(600) }
    var quizSummary by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    LaunchedEffect(quizActive, quizMode, timerSec) {
        if (quizActive && quizMode == "MOCK" && timerSec > 0) {
            delay(1000L)
            timerSec--
        } else if (quizActive && quizMode == "MOCK" && timerSec == 0) {
            quizActive = false
            quizSummary = correctCount to quizQuestions.size
            onSaveQuizAttempt("MOCK", "MOCK", quizQuestions.size, correctCount, startedAtSec)
        }
    }

    fun startQuiz(mode: String) {
        val pool = if (mode == "MOCK" || selectedSubject == "ALL") {
            allQuestions.shuffled()
        } else {
            allQuestions.filter { it.subject == selectedSubject }.shuffled().ifEmpty { allQuestions.shuffled() }
        }
        val count = if (mode == "MOCK") minOf(10, pool.size) else minOf(5, pool.size)
        quizQuestions = pool.take(count)
        quizMode = mode
        qIndex = 0
        selectedOption = -1
        correctCount = 0
        startedAtSec = if (mode == "MOCK") 600 else 300
        timerSec = startedAtSec
        quizSummary = null
        quizActive = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Text(
            text = s.studyTitle,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(s.tabQuiz, s.tabMockTest, s.tabBookmarks, s.tabRecruitment).forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedTab == idx && !quizActive,
                    onClick = {
                        quizActive = false
                        quizSummary = null
                        selectedTab = idx
                    },
                    label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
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

        if (quizActive && quizQuestions.isNotEmpty()) {
            val q = quizQuestions[qIndex]
            val opts = if (s.isHindi) q.optionsHi else q.optionsEn
            val isSaved = q.id in bookmarkedIds

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${s.questionLabel} ${qIndex + 1} / ${quizQuestions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (quizMode == "MOCK") {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = OlivePrimary, modifier = Modifier.size(18.dp))
                                Text(DateUtil.formatDuration(timerSec), color = OlivePrimary, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { onToggleBookmark(q.id, q.subject, isSaved) }) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = GoldAccent
                                )
                            }
                        }
                    }
                }
                item {
                    TacticalCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = if (s.isHindi) q.questionHi else q.questionEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.SemiBold
                            )
                            opts.forEachIndexed { idx, optText ->
                                val answered = selectedOption >= 0
                                val isChosen = selectedOption == idx
                                val isRight = idx == q.correctIndex
                                val bg = when {
                                    answered && isRight -> OlivePrimary.copy(alpha = 0.25f)
                                    answered && isChosen && !isRight -> SignalRed.copy(alpha = 0.25f)
                                    else -> NavySurface
                                }
                                val border = when {
                                    answered && isRight -> OlivePrimary
                                    answered && isChosen && !isRight -> SignalRed
                                    else -> NavyBorder
                                }
                                Surface(
                                    onClick = {
                                        if (!answered) {
                                            selectedOption = idx
                                            if (idx == q.correctIndex) correctCount++
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(1.5.dp, border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${('A' + idx)}. $optText",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            if (selectedOption >= 0) {
                                Surface(color = GoldAccent.copy(alpha = 0.12f), shape = RoundedCornerShape(10.dp)) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(s.explanationLabel, style = MaterialTheme.typography.labelMedium, color = GoldAccent)
                                        Text(
                                            text = if (s.isHindi) q.explanationHi else q.explanationEn,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (qIndex < quizQuestions.lastIndex) {
                                            qIndex++
                                            selectedOption = -1
                                        } else {
                                            quizActive = false
                                            val elapsed = (startedAtSec - timerSec).coerceAtLeast(5)
                                            quizSummary = correctCount to quizQuestions.size
                                            onSaveQuizAttempt(
                                                if (quizMode == "MOCK") "MOCK" else selectedSubject,
                                                quizMode,
                                                quizQuestions.size,
                                                correctCount,
                                                elapsed
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text(
                                        if (qIndex < quizQuestions.lastIndex) s.nextQuestion else s.submitTest,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
            return@Column
        }

        // Quiz Result Summary
        quizSummary?.let { (correct, total) ->
            val pct = if (total > 0) (correct * 100) / total else 0
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TacticalCard(borderColor = OlivePrimary) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = OlivePrimary, modifier = Modifier.size(46.dp))
                        Text("${s.scoreLabel}: $correct / $total", style = MaterialTheme.typography.headlineMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
                        Text("${s.accuracyLabel}: $pct%", style = MaterialTheme.typography.titleMedium, color = OlivePrimary)
                        Button(
                            onClick = { quizSummary = null },
                            colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack)
                        ) { Text(s.done) }
                    }
                }
            }
        }

        when (selectedTab) {
            0, 1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TacticalCard(borderColor = if (selectedTab == 1) GoldAccent.copy(alpha = 0.6f) else OlivePrimary.copy(alpha = 0.6f)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = if (selectedTab == 1) s.startMockTest else s.startDailyQuiz,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                if (selectedTab == 0) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("ALL" to (if (s.isHindi) "सभी" else "All")).plus(
                                            AcademyCatalog.subjects.map { it.first to (if (s.isHindi) it.second.second else it.second.first) }
                                        ).forEach { (code, label) ->
                                            FilterChip(
                                                selected = selectedSubject == code,
                                                onClick = { selectedSubject = code },
                                                label = { Text(label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = GoldAccent,
                                                    selectedLabelColor = ObsidianBlack
                                                )
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = { startQuiz(if (selectedTab == 1) "MOCK" else "DAILY") },
                                    colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Icon(Icons.Rounded.Quiz, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (selectedTab == 1) s.startMockTest else s.startDailyQuiz, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    if (attempts.isNotEmpty()) {
                        item {
                            val avg = attempts.map { it.scorePercent }.average().toInt()
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatMiniTile(if (s.isHindi) "कुल टेस्ट" else "Attempts", "${attempts.size}", GoldAccent, Modifier.weight(1f))
                                StatMiniTile(s.accuracyLabel, "$avg%", OlivePrimary, Modifier.weight(1f))
                            }
                        }
                        item { SectionHeader(title = s.recentAttempts, accentColor = GoldAccent) }
                        items(attempts.take(10), key = { it.id }) { att ->
                            TacticalCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${att.subject} • ${att.mode}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${att.correctAnswers}/${att.totalQuestions} • ${DateUtil.formatDuration(att.durationSeconds)}", style = MaterialTheme.typography.bodySmall, color = SteelMuted)
                                    }
                                    Text("${att.scorePercent}%", style = MaterialTheme.typography.titleLarge, color = OlivePrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                val savedQuestions = allQuestions.filter { it.id in bookmarkedIds }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (savedQuestions.isEmpty()) {
                        item {
                            EmptyStatePanel(icon = Icons.Rounded.BookmarkBorder, title = s.noBookmarksYet)
                        }
                    } else {
                        items(savedQuestions, key = { it.id }) { q ->
                            TacticalCard {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(q.subject, style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                                        IconButton(onClick = { onToggleBookmark(q.id, q.subject, true) }) {
                                            Icon(Icons.Rounded.Bookmark, contentDescription = "Remove bookmark", tint = GoldAccent)
                                        }
                                    }
                                    Text(if (s.isHindi) q.questionHi else q.questionEn, style = MaterialTheme.typography.titleSmall)
                                    Text(if (s.isHindi) q.explanationHi else q.explanationEn, style = MaterialTheme.typography.bodySmall, color = OlivePrimary)
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TacticalCard(borderColor = AlertAmber.copy(alpha = 0.5f), backgroundColor = NavySurface) {
                            Text(
                                text = s.recruitmentDisclaimer,
                                style = MaterialTheme.typography.bodySmall,
                                color = AlertAmber,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    if (recruitmentUpdates.isNotEmpty()) {
                        item { SectionHeader(title = s.recruitmentHeader, accentColor = OlivePrimary) }
                        items(recruitmentUpdates, key = { it.id }) { upd ->
                            TacticalCard(borderColor = OlivePrimary.copy(alpha = 0.5f)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = OlivePrimary, modifier = Modifier.size(16.dp))
                                        Text(upd.force, style = MaterialTheme.typography.labelMedium, color = OlivePrimary)
                                    }
                                    Text(if (s.isHindi) upd.titleHi else upd.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    val elig = if (s.isHindi) upd.eligibilityHi else upd.eligibilityEn
                                    if (elig.isNotBlank()) Text(elig, style = MaterialTheme.typography.bodySmall, color = SteelMuted)
                                    Text(
                                        "${s.sourceLabel}: ${upd.sourceName}\n${s.publishedLabel}: ${upd.publishedDate} • ${s.verifiedLabel}: ${upd.lastVerifiedDate}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldAccent
                                    )
                                    OutlinedButton(
                                        onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upd.officialUrl))) } },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.openOfficialPortal)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        SectionHeader(title = if (s.isHindi) "सत्यापित आधिकारिक वेबसाइटें" else "Verified Official Portals", accentColor = GoldAccent)
                    }
                    items(AcademyCatalog.officialPortals, key = { it.url }) { portal ->
                        TacticalCard {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Public, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                    Text(if (s.isHindi) portal.nameHi else portal.nameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Text(if (s.isHindi) portal.descriptionHi else portal.descriptionEn, style = MaterialTheme.typography.bodySmall, color = SteelMuted)
                                OutlinedButton(
                                    onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portal.url))) } },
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
                }
            }
        }
    }
}
