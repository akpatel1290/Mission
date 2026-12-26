package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.localization.stringsFor
import com.example.data.model.RunSession
import com.example.data.model.UserProfile
import com.example.ui.components.ErrorBanner
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SteelMuted
import com.example.viewmodel.AiTrainerViewModel

@Composable
fun AiTrainerScreen(
    aiViewModel: AiTrainerViewModel,
    profile: UserProfile?,
    runs: List<RunSession>,
    language: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val s = stringsFor(language)
    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val isLoading by aiViewModel.isLoading.collectAsStateWithLifecycle()
    val error by aiViewModel.error.collectAsStateWithLifecycle()

    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = if (s.isHindi) listOf(
        "आज मैं केवल 1 KM दौड़ पाया।",
        "1.6 KM की गति कैसे बढ़ाएं?",
        "पुश-अप्स की सही तकनीक बताएं",
        "रिकवरी और हाइड्रेशन टिप्स"
    ) else listOf(
        "I could only run 1 KM today.",
        "How can I improve my 1.6 KM pace?",
        "Help with push-up form",
        "Recovery and hydration tips"
    )

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Header
        Surface(color = NavySurface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                }
                Box(
                    modifier = Modifier.size(38.dp).background(GoldAccent.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.aiTrainerTitle, style = MaterialTheme.typography.titleMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
                    Text(
                        if (s.isHindi) "व्यक्तिगत फिटनेस और परीक्षा कोच" else "Personalized Fitness & Exam Coach",
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelMuted
                    )
                }
            }
        }

        // Medical disclaimer
        Surface(color = NavySurfaceElevated, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = s.aiMedicalDisclaimer,
                style = MaterialTheme.typography.labelSmall,
                color = SteelMuted,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (error != null) {
            ErrorBanner(
                message = error!!,
                retryLabel = s.close,
                onRetry = { aiViewModel.clearError() },
                modifier = Modifier.padding(12.dp)
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = NavySurfaceElevated,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (s.isHindi) "जय हिंद! मैं आपका MISSION AI पर्सनल ट्रेनर हूँ।" else "Welcome! I am your MISSION AI Personal Trainer.",
                                style = MaterialTheme.typography.titleMedium,
                                color = OlivePrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (s.isHindi)
                                    "मैं आपकी रनिंग हिस्ट्री, करियर लक्ष्य और फिटनेस स्तर के आधार पर सुरक्षित प्रशिक्षण सलाह देता हूँ।"
                                else
                                    "I tailor safe training, recovery, pacing, and study guidance using your career goal and logged runs.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isUser) OlivePrimary else NavySurfaceElevated,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isUser) 16.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 16.dp
                        ),
                        border = if (msg.isUser) null else BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier.fillMaxWidth(0.86f)
                    ) {
                        if (msg.isStreaming && msg.text.isEmpty()) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(color = GoldAccent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                Text(s.aiThinking, style = MaterialTheme.typography.bodySmall, color = GoldAccent)
                            }
                        } else {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) ObsidianBlack else MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick prompts
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    onClick = { aiViewModel.sendMessage(prompt, profile, runs, language) },
                    shape = RoundedCornerShape(50),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavySurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(s.aiTrainerPlaceholder, style = MaterialTheme.typography.bodySmall) },
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OlivePrimary,
                    unfocusedBorderColor = NavyBorder,
                    focusedContainerColor = NavySurfaceElevated,
                    unfocusedContainerColor = NavySurfaceElevated
                ),
                modifier = Modifier.weight(1f).testTag("ai_chat_input")
            )
            Surface(
                onClick = {
                    val toSend = input.trim()
                    if (toSend.isNotEmpty() && !isLoading) {
                        input = ""
                        aiViewModel.sendMessage(toSend, profile, runs, language)
                    }
                },
                shape = CircleShape,
                color = if (isLoading) NavyBorder else OlivePrimary,
                modifier = Modifier.size(48.dp).testTag("ai_chat_send_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = s.aiSend, tint = ObsidianBlack)
                }
            }
        }
    }
}
