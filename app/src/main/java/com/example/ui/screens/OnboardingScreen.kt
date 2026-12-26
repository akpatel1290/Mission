package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.localization.INDIAN_STATES
import com.example.data.localization.stringsFor
import com.example.data.model.UserProfile
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    language: String,
    isBusy: Boolean,
    onComplete: (UserProfile) -> Unit
) {
    val s = stringsFor(language)
    var step by remember { mutableIntStateOf(0) }

    var fullName by remember { mutableStateOf(initialName) }
    var dob by remember { mutableStateOf("2004-01-15") }
    var ageText by remember { mutableStateOf("22") }
    var state by remember { mutableStateOf("Uttar Pradesh") }
    var stateExpanded by remember { mutableStateOf(false) }
    var city by remember { mutableStateOf("") }

    var fitnessLevel by remember { mutableStateOf("BEGINNER") }
    var runningAbility by remember { mutableStateOf("KM_1_TO_2") }
    var expText by remember { mutableStateOf("0") }
    var heightText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }

    var dailyHoursText by remember { mutableStateOf("2") }
    var limitations by remember { mutableStateOf("") }

    var career by remember { mutableStateOf("ARMY") }
    var paraForce by remember { mutableStateOf("CRPF") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = OlivePrimary,
        unfocusedBorderColor = NavyBorder,
        focusedLabelColor = OlivePrimary,
        cursorColor = OlivePrimary,
        focusedContainerColor = NavySurfaceElevated,
        unfocusedContainerColor = NavySurfaceElevated
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (step > 0) {
                    IconButton(onClick = { step-- }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.back,
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.onboardingTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${step + 1} / 4 — " + when (step) {
                            0 -> s.stepBasic
                            1 -> s.stepFitness
                            2 -> s.stepGoals
                            else -> s.stepCareer
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (step + 1) / 4f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = OlivePrimary,
                trackColor = NavySurfaceElevated
            )
            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        when (currentStep) {
                            0 -> {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text(s.fullName) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = dob,
                                        onValueChange = { dob = it },
                                        label = { Text(s.dobLabel) },
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    OutlinedTextField(
                                        value = ageText,
                                        onValueChange = { ageText = it.filter(Char::isDigit).take(2) },
                                        label = { Text(s.ageLabel) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier.weight(0.7f)
                                    )
                                }
                                ExposedDropdownMenuBox(
                                    expanded = stateExpanded,
                                    onExpandedChange = { stateExpanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = state,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text(s.stateLabel) },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = stateExpanded,
                                        onDismissRequest = { stateExpanded = false }
                                    ) {
                                        INDIAN_STATES.forEach { st ->
                                            DropdownMenuItem(
                                                text = { Text(st) },
                                                onClick = {
                                                    state = st
                                                    stateExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = city,
                                    onValueChange = { city = it },
                                    label = { Text(s.cityLabel) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            1 -> {
                                Text(s.fitnessLevelLabel, style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "BEGINNER" to s.beginner,
                                        "INTERMEDIATE" to s.intermediate,
                                        "ADVANCED" to s.advanced
                                    ).forEach { (code, label) ->
                                        FilterChip(
                                            selected = fitnessLevel == code,
                                            onClick = { fitnessLevel = code },
                                            label = { Text(label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = OlivePrimary,
                                                selectedLabelColor = ObsidianBlack
                                            )
                                        )
                                    }
                                }

                                Text(s.runningAbilityLabel, style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "UNDER_1KM" to "< 1 KM",
                                        "KM_1_TO_2" to "1–2 KM",
                                        "KM_2_TO_5" to "2–5 KM",
                                        "OVER_5KM" to "5+ KM"
                                    ).forEach { (code, label) ->
                                        FilterChip(
                                            selected = runningAbility == code,
                                            onClick = { runningAbility = code },
                                            label = { Text(label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = OlivePrimary,
                                                selectedLabelColor = ObsidianBlack
                                            )
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = expText,
                                    onValueChange = { expText = it.filter(Char::isDigit).take(2) },
                                    label = { Text(s.experienceLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = heightText,
                                        onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                                        label = { Text(s.heightOptional) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = weightText,
                                        onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                                        label = { Text(s.weightOptional) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            2 -> {
                                OutlinedTextField(
                                    value = dailyHoursText,
                                    onValueChange = { dailyHoursText = it.filter { c -> c.isDigit() || c == '.' }.take(4) },
                                    label = { Text(s.dailyHoursLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = limitations,
                                    onValueChange = { limitations = it.take(300) },
                                    label = { Text(s.limitationsLabel) },
                                    minLines = 3,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Surface(
                                    color = NavySurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, NavyBorder)
                                ) {
                                    Text(
                                        text = s.programDisclaimer,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            3 -> {
                                Text(s.selectDreamCareer, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                CareerSelectionCard(
                                    title = s.careerArmy,
                                    subtitle = s.careerArmySub,
                                    imageRes = R.drawable.img_career_army,
                                    selected = career == "ARMY",
                                    onClick = { career = "ARMY" }
                                )
                                CareerSelectionCard(
                                    title = s.careerPolice,
                                    subtitle = s.careerPoliceSub,
                                    imageRes = R.drawable.img_career_police,
                                    selected = career == "POLICE",
                                    onClick = { career = "POLICE" }
                                )
                                CareerSelectionCard(
                                    title = s.careerCommando,
                                    subtitle = s.careerCommandoSub,
                                    imageRes = R.drawable.img_career_commando,
                                    selected = career == "COMMANDO",
                                    onClick = { career = "COMMANDO" }
                                )
                                CareerSelectionCard(
                                    title = s.careerParamilitary,
                                    subtitle = s.careerParamilitarySub,
                                    imageRes = R.drawable.img_career_paramilitary,
                                    selected = career == "PARAMILITARY",
                                    onClick = { career = "PARAMILITARY" }
                                )
                                if (career == "PARAMILITARY") {
                                    Text(s.selectForceLabel, style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("CRPF", "BSF", "CISF", "ITBP", "SSB").forEach { code ->
                                            FilterChip(
                                                selected = paraForce == code,
                                                onClick = { paraForce = code },
                                                label = { Text(code) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = GoldAccent,
                                                    selectedLabelColor = ObsidianBlack
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Text(s.back, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
                Button(
                    onClick = {
                        if (step < 3) {
                            step++
                        } else {
                            onComplete(
                                UserProfile(
                                    fullName = fullName.ifBlank { initialName.ifBlank { "Candidate" } },
                                    dob = dob,
                                    age = ageText.toIntOrNull()?.coerceIn(14, 70) ?: 22,
                                    state = state,
                                    city = city,
                                    language = language,
                                    fitnessLevel = fitnessLevel,
                                    runningAbility = runningAbility,
                                    experienceYears = expText.toIntOrNull() ?: 0,
                                    heightCm = heightText.toDoubleOrNull() ?: 0.0,
                                    weightKg = weightText.toDoubleOrNull() ?: 0.0,
                                    dailyHours = dailyHoursText.toDoubleOrNull()?.coerceIn(0.5, 10.0) ?: 2.0,
                                    limitations = limitations,
                                    career = career,
                                    paramilitaryForce = if (career == "PARAMILITARY") paraForce else "",
                                    policeState = if (career == "POLICE") state else "",
                                    onboardingComplete = true,
                                    streakDays = 1
                                )
                            )
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag(if (step < 3) "onboarding_next_btn" else "onboarding_launch_btn")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = ObsidianBlack, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                    } else {
                        Text(if (step < 3) s.nextStep else s.completeSetup, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CareerSelectionCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val preview = if (LocalInspectionMode.current) painterResource(imageRes) else null
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) GoldAccent else NavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                    .background(
                        Brush.horizontalGradient(
                            0.0f to ObsidianBlack.copy(alpha = 0.92f),
                            0.7f to ObsidianBlack.copy(alpha = 0.6f),
                            1.0f to Color.Transparent
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (selected) GoldAccent else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                if (selected) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}
