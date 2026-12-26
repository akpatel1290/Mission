package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.localization.careerLabel
import com.example.data.localization.stringsFor
import com.example.data.model.DailyMission
import com.example.data.model.QuizAttempt
import com.example.data.model.RunSession
import com.example.data.model.UserProfile
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SteelMuted
import com.example.util.PdfReportGenerator
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    runs: List<RunSession>,
    missions: List<DailyMission>,
    attempts: List<QuizAttempt>,
    language: String,
    onSwitchLanguage: (String) -> Unit,
    onUpdateNotification: (String, Boolean) -> Unit,
    onOpenAlarm: () -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val s = stringsFor(language)
    val context = LocalContext.current
    val authUser = Firebase.auth.currentUser
    val isAdmin = authUser?.email == "ak933557m@gmail.com" && authUser.isEmailVerified

    var localAvatarUri by remember { mutableStateOf<Uri?>(null) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) localAvatarUri = uri
    }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    val totalKm = remember(runs) { runs.sumOf { it.distanceMeters } / 1000.0 }
    val badges = buildList {
        if (runs.isNotEmpty()) add(if (s.isHindi) "पहली दौड़" else "First Run")
        if ((profile?.streakDays ?: 0) >= 3) add(if (s.isHindi) "3-दिन अनुशासन" else "3-Day Streak")
        if (totalKm >= 5.0) add(if (s.isHindi) "5 KM क्लब" else "5 KM Club")
        if (attempts.isNotEmpty()) add(if (s.isHindi) "परीक्षा योद्धा" else "Quiz Scholar")
        if (missions.count { it.completed } >= 3) add(if (s.isHindi) "मिशन सक्रिय" else "Mission Ready")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = s.profileTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
        }

        // Candidate identity card with zero-permission Photo Picker
        item {
            TacticalCard(borderColor = GoldAccent.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = CircleShape,
                        color = NavySurface,
                        modifier = Modifier
                            .size(66.dp)
                            .border(2.dp, GoldAccent, CircleShape)
                    ) {
                        val model: Any? = localAvatarUri ?: authUser?.photoUrl
                        if (model != null) {
                            AsyncImage(
                                model = model,
                                contentDescription = "Profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (profile?.fullName?.firstOrNull() ?: authUser?.displayName?.firstOrNull() ?: 'M').uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.fullName?.ifBlank { authUser?.displayName ?: "Candidate" } ?: "Candidate",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${careerLabel(profile?.career ?: "ARMY", s.isHindi)} • ${profile?.state.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OlivePrimary
                        )
                        Text(
                            text = authUser?.email.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelMuted
                        )
                    }
                }
            }
        }

        // Achievement Badges
        item {
            TacticalCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = s.badgesTitle, accentColor = GoldAccent)
                    if (badges.isEmpty()) {
                        Text(
                            if (s.isHindi) "पहली दौड़, मिशन या क्विज़ पूरा करके बैज अनलॉक करें।" else "Complete your first run, mission, or quiz to unlock badges.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelMuted
                        )
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            badges.forEach { badge ->
                                Surface(
                                    color = GoldAccent.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                                        Text(badge, style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Settings Menu Rows
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.Language,
                title = s.languageSetting,
                subtitle = if (s.isHindi) "हिंदी (English में बदलें)" else "English (Switch to हिंदी)",
                onClick = { onSwitchLanguage(if (s.isHindi) "en" else "hi") }
            )
        }
        item {
            ProfileMenuRow(Icons.Rounded.Alarm, s.alarmSetting, null, onOpenAlarm)
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.WorkspacePremium,
                title = s.subscriptionSetting,
                subtitle = profile?.subscriptionTier ?: "FREE",
                onClick = onOpenSubscription
            )
        }
        item {
            ProfileMenuRow(Icons.Rounded.Notifications, s.notificationsSetting, null) { showNotificationsDialog = true }
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.PictureAsPdf,
                title = s.exportPdfReport,
                subtitle = s.pdfDisclaimer
            ) {
                profile?.let {
                    PdfReportGenerator.sharePdfReport(context, it, runs, missions, attempts, s.isHindi)
                }
            }
        }
        item {
            ProfileMenuRow(Icons.Rounded.DataObject, s.exportJsonData, null) {
                profile?.let {
                    PdfReportGenerator.shareJsonExport(context, it, runs, missions, attempts)
                }
            }
        }
        item {
            ProfileMenuRow(Icons.Rounded.Policy, s.privacyTermsTitle, null) { showPrivacyDialog = true }
        }
        if (isAdmin) {
            item {
                ProfileMenuRow(Icons.Rounded.AdminPanelSettings, s.adminPanelTitle, "Verified Admin", onOpenAdmin)
            }
        }
        item {
            ProfileMenuRow(Icons.AutoMirrored.Rounded.Logout, s.signOut, null, onSignOut)
        }
        item {
            TacticalCard(
                onClick = { showDeleteDialog = true },
                borderColor = SignalRed.copy(alpha = 0.5f),
                modifier = Modifier.testTag("delete_account_btn")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = SignalRed)
                    Text(s.deleteAccount, color = SignalRed, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = NavySurfaceElevated,
            title = { Text(s.deleteAccount, color = SignalRed) },
            text = { Text(s.deleteAccountConfirm) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDeleteAccount()
                }) { Text(s.delete, color = SignalRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(s.cancel) }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = NavySurfaceElevated,
            title = { Text(s.privacyTermsTitle, color = GoldAccent) },
            text = {
                Text(
                    if (s.isHindi)
                        "MISSION केवल आवश्यक प्रशिक्षण डेटा (नाम, लक्ष्य करियर, दौड़ लॉग और क्विज़ स्कोर) आपके निजी खाते में सुरक्षित रखता है। आपका डेटा किसी तृतीय पक्ष को नहीं बेचा जाता। यह ऐप सरकारी या भर्ती प्रमाण पत्र जारी नहीं करता।"
                    else
                        "MISSION stores only essential training data (profile, career goal, runs, missions, and quiz scores) isolated to your private account. We do not sell personal data. Reports are training summaries only, never official government certificates."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text(s.close, color = OlivePrimary) }
            }
        )
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            containerColor = NavySurfaceElevated,
            title = { Text(s.notificationsSetting, color = GoldAccent) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple("notifyTraining", if (s.isHindi) "ट्रेनिंग रिमाइंडर" else "Training Reminders", profile?.notifyTraining ?: true),
                        Triple("notifyRunning", if (s.isHindi) "रनिंग रिमाइंडर" else "Running Reminders", profile?.notifyRunning ?: true),
                        Triple("notifyStudy", if (s.isHindi) "पढ़ाई रिमाइंडर" else "Study Reminders", profile?.notifyStudy ?: true),
                        Triple("notifyRecovery", if (s.isHindi) "रिकवरी रिमाइंडर" else "Recovery Reminders", profile?.notifyRecovery ?: true),
                        Triple("notifyRecruitment", if (s.isHindi) "भर्ती अपडेट्स" else "Recruitment Updates", profile?.notifyRecruitment ?: true)
                    ).forEach { (field, label, checked) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = checked,
                                onCheckedChange = { onUpdateNotification(field, it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = OlivePrimary)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) { Text(s.done, color = OlivePrimary) }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit
) {
    TacticalCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(38.dp).background(OlivePrimary.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = OlivePrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SteelMuted)
                }
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = SteelMuted)
        }
    }
}
