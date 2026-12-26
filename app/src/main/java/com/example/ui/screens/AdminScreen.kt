package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.localization.stringsFor
import com.example.data.model.PricingConfig
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SteelMuted
import com.example.util.DateUtil
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun AdminScreen(
    pricing: PricingConfig,
    language: String,
    onUpdatePricing: (Int, Int, Int) -> Unit,
    onPublishRecruitment: (String, String, String, String, String, String, String, String, String) -> Unit,
    onUploadQuestion: (String, String, String, List<String>, List<String>, Int, String, String) -> Unit,
    onSaveExerciseVideo: (String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val s = stringsFor(language)
    val user = Firebase.auth.currentUser
    val isVerifiedAdmin = user?.email == "ak933557m@gmail.com" && user.isEmailVerified

    var monthly by remember(pricing) { mutableStateOf(pricing.monthlyInr.toString()) }
    var sixMonth by remember(pricing) { mutableStateOf(pricing.sixMonthInr.toString()) }
    var yearly by remember(pricing) { mutableStateOf(pricing.yearlyInr.toString()) }

    var rForce by remember { mutableStateOf("ARMY") }
    var rTitleEn by remember { mutableStateOf("") }
    var rTitleHi by remember { mutableStateOf("") }
    var rSource by remember { mutableStateOf("joinindianarmy.nic.in") }
    var rUrl by remember { mutableStateOf("https://joinindianarmy.nic.in") }
    var rElig by remember { mutableStateOf("") }

    var qSubject by remember { mutableStateOf("GK") }
    var qEn by remember { mutableStateOf("") }
    var qHi by remember { mutableStateOf("") }
    var qOpt1 by remember { mutableStateOf("") }
    var qOpt2 by remember { mutableStateOf("") }
    var qOpt3 by remember { mutableStateOf("") }
    var qOpt4 by remember { mutableStateOf("") }
    var qCorrectIdx by remember { mutableStateOf("0") }
    var qExp by remember { mutableStateOf("") }

    var exKey by remember { mutableStateOf("pushups") }
    var exUrl by remember { mutableStateOf("https://") }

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
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back) }
            Column {
                Text(s.adminPanelTitle, style = MaterialTheme.typography.headlineMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
                Text(s.adminSubtitle, style = MaterialTheme.typography.labelSmall, color = SteelMuted)
            }
        }

        if (!isVerifiedAdmin) {
            TacticalCard(modifier = Modifier.padding(16.dp), borderColor = SignalRed) {
                Text(s.adminAccessDenied, color = SignalRed, modifier = Modifier.padding(18.dp))
            }
            return@Column
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                TacticalCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = s.updatePricingBtn, accentColor = GoldAccent)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(monthly, { monthly = it.filter(Char::isDigit) }, label = { Text("1M ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(sixMonth, { sixMonth = it.filter(Char::isDigit) }, label = { Text("6M ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(yearly, { yearly = it.filter(Char::isDigit) }, label = { Text("1Y ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                        Button(
                            onClick = { onUpdatePricing(monthly.toIntOrNull() ?: 99, sixMonth.toIntOrNull() ?: 399, yearly.toIntOrNull() ?: 699) },
                            colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text(s.updatePricingBtn) }
                    }
                }
            }

            item {
                TacticalCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = s.addRecruitmentBtn, accentColor = OlivePrimary)
                        OutlinedTextField(rForce, { rForce = it }, label = { Text("Force (ARMY/POLICE/CRPF...)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(rTitleEn, { rTitleEn = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(rTitleHi, { rTitleHi = it }, label = { Text("Title (Hindi)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(rElig, { rElig = it }, label = { Text("Eligibility summary") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(rSource, { rSource = it }, label = { Text("Source Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(rUrl, { rUrl = it }, label = { Text("Official URL") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                if (rTitleEn.isNotBlank() && rUrl.startsWith("https://")) {
                                    val today = DateUtil.todayKey()
                                    onPublishRecruitment(rForce, rTitleEn, rTitleHi, rElig, rElig, rSource, rUrl, today, today)
                                    rTitleEn = ""; rTitleHi = ""; rElig = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text(s.addRecruitmentBtn) }
                    }
                }
            }

            item {
                TacticalCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = s.addQuestionBtn, accentColor = GoldAccent)
                        OutlinedTextField(qSubject, { qSubject = it.uppercase() }, label = { Text("Subject (GK/CA/MATH...)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qEn, { qEn = it }, label = { Text("Question (English)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qHi, { qHi = it }, label = { Text("Question (Hindi)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qOpt1, { qOpt1 = it }, label = { Text("Option A") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qOpt2, { qOpt2 = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qOpt3, { qOpt3 = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qOpt4, { qOpt4 = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qCorrectIdx, { qCorrectIdx = it.filter(Char::isDigit).take(1) }, label = { Text("Correct Index (0-3)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(qExp, { qExp = it }, label = { Text("Explanation") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                if (qEn.isNotBlank() && qOpt1.isNotBlank() && qOpt2.isNotBlank() && qOpt3.isNotBlank() && qOpt4.isNotBlank()) {
                                    val opts = listOf(qOpt1, qOpt2, qOpt3, qOpt4)
                                    onUploadQuestion(qSubject, qEn, qHi, opts, opts, qCorrectIdx.toIntOrNull()?.coerceIn(0, 3) ?: 0, qExp, qExp)
                                    qEn = ""; qHi = ""; qOpt1 = ""; qOpt2 = ""; qOpt3 = ""; qOpt4 = ""; qExp = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBlack),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text(s.addQuestionBtn) }
                    }
                }
            }

            item {
                TacticalCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = s.saveExerciseVideoBtn, accentColor = OlivePrimary)
                        OutlinedTextField(exKey, { exKey = it }, label = { Text("Exercise key (running/pushups/plank...)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(exUrl, { exUrl = it }, label = { Text("Video URL (https://...)") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                if (exKey.isNotBlank() && exUrl.startsWith("https://")) {
                                    onSaveExerciseVideo(exKey.trim(), exUrl.trim())
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text(s.saveExerciseVideoBtn) }
                    }
                }
            }
        }
    }
}
