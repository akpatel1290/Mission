package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SteelMuted

@Composable
fun DemoModeScreen() {
    val tabs = listOf("Home", "Training", "Running", "Study", "Profile")
    var selectedTab by remember { mutableIntStateOf(0) }
    var taskCompleted by remember { mutableStateOf(false) }
    var runStarted by remember { mutableStateOf(false) }
    var selectedAnswer by remember { mutableIntStateOf(-1) }

    Scaffold(
        containerColor = ObsidianBlack,
        bottomBar = {
            NavigationBar(containerColor = NavySurface) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Text(tab.take(1), color = if (selectedTab == index) OlivePrimary else SteelMuted) },
                        label = { Text(tab) }
                    )
                }
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("MISSION", color = GoldAccent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                "OFFLINE TEST PREVIEW  ·  Firebase features are disabled",
                color = SteelMuted,
                fontSize = 12.sp
            )

            when (selectedTab) {
                0 -> {
                    Text("Ready for your mission?", color = OffWhite, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    PreviewCard("DAY 1  ·  FOUNDATION", "Build strength, stamina, and discipline one day at a time.")
                    PreviewCard("TODAY'S TRAINING", "Easy run  ·  2 km\nPush-ups  ·  3 sets of 10\nCool-down stretch  ·  5 min")
                    Button(
                        onClick = { taskCompleted = !taskCompleted },
                        colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (taskCompleted) "MARKED COMPLETE" else "MARK TRAINING COMPLETE")
                    }
                }
                1 -> {
                    Text("Training plan", color = OffWhite, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    PreviewCard("WARM-UP", "Light jog 5 min  ·  Dynamic stretches")
                    PreviewCard("STRENGTH", "Push-ups 3 × 10\nSquats 3 × 15\nPlank 3 × 30 sec")
                    PreviewCard("RECOVERY", "Walk 5 min, hydrate, and stretch.")
                }
                2 -> {
                    Text("Running", color = OffWhite, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    PreviewCard("GPS TRACKING", "Live GPS tracking is unavailable in offline demo mode.")
                    Button(
                        onClick = { runStarted = !runStarted },
                        colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (runStarted) "END TEST RUN" else "START TEST RUN")
                    }
                    if (runStarted) PreviewCard("TEST RUN", "Demo run started. No route or distance is being recorded.")
                }
                3 -> {
                    Text("Study practice", color = OffWhite, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    PreviewCard("GENERAL KNOWLEDGE  ·  SAMPLE", "Which planet is known as the Red Planet?")
                    listOf("Earth", "Mars", "Venus", "Jupiter").forEachIndexed { index, answer ->
                        Button(
                            onClick = { selectedAnswer = index },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedAnswer == index) OlivePrimary else NavySurface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(answer)
                        }
                    }
                    if (selectedAnswer >= 0) {
                        Text(
                            if (selectedAnswer == 1) "Correct!" else "Try again in the full study module.",
                            color = if (selectedAnswer == 1) OlivePrimary else GoldAccent
                        )
                    }
                }
                else -> {
                    Text("Candidate profile", color = OffWhite, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    PreviewCard("DEMO PROFILE", "Name  ·  Test Candidate\nCareer goal  ·  Indian Army\nProgram  ·  180 days")
                    PreviewCard("ACCOUNT", "Sign-in, saved progress, and cloud sync need Firebase configuration.")
                }
            }
        }
    }
}

@Composable
private fun PreviewCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = GoldAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(body, color = OffWhite, fontSize = 16.sp, lineHeight = 23.sp)
        }
    }
}
