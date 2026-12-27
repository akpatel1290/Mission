package com.example

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.performSignOut
import com.example.data.local.LanguagePreferences
import com.example.data.localization.stringsFor
import com.example.data.model.PricingConfig
import com.example.data.model.UiState
import com.example.data.repository.MissionRepository
import com.example.ui.components.ErrorBanner
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AiTrainerScreen
import com.example.ui.screens.AlarmScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RunningScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.screens.DemoModeScreen
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MissionTheme
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SteelMuted
import com.example.util.configureAppCheck
import com.example.viewmodel.AiTrainerViewModel
import com.example.viewmodel.MissionViewModel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class MainTab { HOME, TRAINING, RUNNING, STUDY, PROFILE }
private enum class OverlayScreen { NONE, AI_TRAINER, ALARM, SUBSCRIPTION, ADMIN }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (BuildConfig.DEMO_MODE) {
            enableEdgeToEdge()
            setContent {
                MissionTheme {
                    DemoModeScreen()
                }
            }
            return
        }

        // STEP 1: Configure Firebase App Check with launch intent BEFORE setContent or any Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val langPrefs = remember(context) { LanguagePreferences(context) }
            val language by langPrefs.selectedLanguage.collectAsStateWithLifecycle(initialValue = "en")
            val hasChosenLang by langPrefs.hasChosenLanguage.collectAsStateWithLifecycle(initialValue = null)

            val firebaseError = remember(context) { checkFirebaseReady(context) }
            var openOfflinePreview by remember { mutableStateOf(false) }

            MissionTheme(isHindi = language == "hi") {
                if (firebaseError != null) {
                    if (openOfflinePreview) {
                        DemoModeScreen()
                    } else {
                        StartupErrorScreen(
                            errorDetail = firebaseError,
                            language = language,
                            onOpenOfflinePreview = { openOfflinePreview = true }
                        )
                    }
                    return@MissionTheme
                }

                var currentUser by remember {
                    mutableStateOf(
                        try {
                            Firebase.auth.currentUser
                        } catch (e: Exception) {
                            Log.e("MainActivity", "Failed to read currentUser", e)
                            null
                        }
                    )
                }
                DisposableEffect(Unit) {
                    val listener = FirebaseAuth.AuthStateListener { auth ->
                        currentUser = auth.currentUser
                    }
                    val authInstance = try {
                        Firebase.auth.also { it.addAuthStateListener(listener) }
                    } catch (e: Exception) {
                        Log.e("MainActivity", "Failed to attach AuthStateListener", e)
                        null
                    }
                    onDispose { authInstance?.removeAuthStateListener(listener) }
                }

                val activeUser = currentUser
                when {
                    hasChosenLang == null -> {
                        Box(
                            modifier = Modifier.fillMaxSize().background(ObsidianBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = OlivePrimary)
                        }
                    }
                    hasChosenLang == false -> {
                        LanguageSelectionScreen(
                            initialLanguage = language,
                            onLanguageConfirmed = { chosen ->
                                scope.launch { langPrefs.setLanguage(chosen) }
                            }
                        )
                    }
                    activeUser == null -> {
                        AuthScreen(
                            language = language,
                            onSwitchLanguage = {
                                scope.launch { langPrefs.setLanguage(if (language == "hi") "en" else "hi") }
                            },
                            onAuthSuccess = {
                                currentUser = try {
                                    Firebase.auth.currentUser
                                } catch (e: Exception) {
                                    Log.e("MainActivity", "Failed to read currentUser after sign-in", e)
                                    null
                                }
                            }
                        )
                    }
                    else -> {
                        val uid = activeUser.uid
                        val displayName = activeUser.displayName.orEmpty()
                        key(uid) {
                            MissionAuthenticatedApp(
                                currentUserId = uid,
                                initialDisplayName = displayName,
                                language = language,
                                onChangeLanguageLocal = { newLang ->
                                    scope.launch { langPrefs.setLanguage(newLang) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun checkFirebaseReady(context: Context): String? {
    return try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        if (FirebaseApp.getApps(context).isEmpty()) {
            "Firebase is not configured in this APK (google-services.json missing or invalid)."
        } else {
            // Verify Firebase Auth initializes cleanly without throwing
            Firebase.auth
            null
        }
    } catch (e: Exception) {
        Log.e("MainActivity", "Firebase startup check failed", e)
        e.localizedMessage ?: e.javaClass.simpleName
    }
}

@Composable
private fun StartupErrorScreen(
    errorDetail: String,
    language: String,
    onOpenOfflinePreview: () -> Unit
) {
    val isHindi = language == "hi"
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isHindi) "सेटअप आवश्यक" else "Firebase Setup Required",
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = errorDetail,
                color = SteelMuted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onOpenOfflinePreview,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OlivePrimary,
                    contentColor = ObsidianBlack
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isHindi) "ऑफ़लाइन प्रीव्यू खोलें" else "Open Offline Preview")
            }
        }
    }
}

@Composable
private fun MissionAuthenticatedApp(
    currentUserId: String,
    initialDisplayName: String,
    language: String,
    onChangeLanguageLocal: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val vm: MissionViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                MissionViewModel(MissionRepository(db), currentUserId)
            }
        }
    )
    val aiVm: AiTrainerViewModel = viewModel(key = "ai_$currentUserId")

    val profileUi by vm.profileState.collectAsStateWithLifecycle()
    val missionsUi by vm.missionsState.collectAsStateWithLifecycle()
    val runsUi by vm.runsState.collectAsStateWithLifecycle()
    val attemptsUi by vm.quizAttemptsState.collectAsStateWithLifecycle()
    val bookmarksUi by vm.bookmarksState.collectAsStateWithLifecycle()
    val alarmLogsUi by vm.alarmLogsState.collectAsStateWithLifecycle()
    val paymentsUi by vm.paymentsState.collectAsStateWithLifecycle()
    val pricingUi by vm.pricingState.collectAsStateWithLifecycle()
    val recruitmentUi by vm.recruitmentState.collectAsStateWithLifecycle()
    val questionsUi by vm.questionsState.collectAsStateWithLifecycle()
    val exerciseVideosUi by vm.exerciseVideosState.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearToast()
        }
    }

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var overlay by remember { mutableStateOf(OverlayScreen.NONE) }

    when (val state = profileUi) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize().background(ObsidianBlack),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = OlivePrimary)
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize().background(ObsidianBlack).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ErrorBanner(
                    message = state.message,
                    retryLabel = stringsFor(language).signOut,
                    onRetry = { performSignOut(context, scope) }
                )
            }
        }

        is UiState.Success -> {
            val profile = state.data
            if (profile == null || !profile.onboardingComplete) {
                OnboardingScreen(
                    initialName = initialDisplayName,
                    language = language,
                    isBusy = isBusy,
                    onComplete = { newProfile ->
                        vm.saveInitialProfile(newProfile)
                    }
                )
                return
            }

            // Sync persisted profile language preference cleanly
            val activeLang = profile.language.ifBlank { language }
            LaunchedEffect(activeLang) {
                if (activeLang != language) onChangeLanguageLocal(activeLang)
            }
            val s = stringsFor(activeLang)
            val missions = (missionsUi as? UiState.Success)?.data.orEmpty()
            val runs = (runsUi as? UiState.Success)?.data.orEmpty()
            val attempts = (attemptsUi as? UiState.Success)?.data.orEmpty()
            val bookmarks = (bookmarksUi as? UiState.Success)?.data.orEmpty()
            val alarmLogs = (alarmLogsUi as? UiState.Success)?.data.orEmpty()
            val payments = (paymentsUi as? UiState.Success)?.data.orEmpty()
            val pricing = (pricingUi as? UiState.Success)?.data ?: PricingConfig()
            val recruitment = (recruitmentUi as? UiState.Success)?.data.orEmpty()
            val remoteQuestions = (questionsUi as? UiState.Success)?.data.orEmpty()
            val exerciseVideos = (exerciseVideosUi as? UiState.Success)?.data.orEmpty()

            // Full-screen secondary overlays with built-in BackHandler
            when (overlay) {
                OverlayScreen.AI_TRAINER -> {
                    AiTrainerScreen(
                        aiViewModel = aiVm,
                        profile = profile,
                        runs = runs,
                        language = activeLang,
                        onBack = { overlay = OverlayScreen.NONE }
                    )
                    return
                }
                OverlayScreen.ALARM -> {
                    AlarmScreen(
                        profile = profile,
                        alarmLogs = alarmLogs,
                        language = activeLang,
                        onSaveAlarm = { h, m, en, csv, tone, snz ->
                            vm.updateProfile(
                                mapOf(
                                    "alarmHour" to h,
                                    "alarmMinute" to m,
                                    "alarmEnabled" to en,
                                    "alarmDaysCsv" to csv,
                                    "alarmTone" to tone,
                                    "snoozeMinutes" to snz
                                ),
                                successMsg = if (activeLang == "hi") "अलार्म सहेजा गया!" else "Alarm scheduled!"
                            )
                        },
                        onLogEvent = { sched, action, lang -> vm.logAlarmEvent(sched, action, lang) },
                        onBack = { overlay = OverlayScreen.NONE }
                    )
                    return
                }
                OverlayScreen.SUBSCRIPTION -> {
                    SubscriptionScreen(
                        profile = profile,
                        pricing = pricing,
                        payments = payments,
                        language = activeLang,
                        onSandboxCheckout = { planId, amt ->
                            vm.checkoutSandbox(
                                planId,
                                amt,
                                if (activeLang == "hi") "सैंडबॉक्स टेस्ट ऑर्डर पूर्ण (कोई वास्तविक शुल्क नहीं)।" else "Sandbox test order recorded (no real money charged)."
                            )
                        },
                        onCancelSubscription = { pId ->
                            vm.cancelSubscription(pId, if (activeLang == "hi") "प्लान रद्द किया गया।" else "Subscription cancelled.")
                        },
                        onRequestRefund = { pId ->
                            vm.requestRefund(pId, if (activeLang == "hi") "रिफंड अनुरोध दर्ज हुआ।" else "Refund request logged.")
                        },
                        onBack = { overlay = OverlayScreen.NONE }
                    )
                    return
                }
                OverlayScreen.ADMIN -> {
                    AdminScreen(
                        pricing = pricing,
                        language = activeLang,
                        onUpdatePricing = { m, sm, y -> vm.adminUpdatePricing(m, sm, y) },
                        onPublishRecruitment = { force, tEn, tHi, eEn, eHi, src, url, pub, ver ->
                            vm.adminPublishRecruitment(force, tEn, tHi, eEn, eHi, src, url, pub, ver)
                        },
                        onUploadQuestion = { sub, qEn, qHi, oEn, oHi, idx, expEn, expHi ->
                            vm.adminUploadQuestion(sub, qEn, qHi, oEn, oHi, idx, expEn, expHi)
                        },
                        onSaveExerciseVideo = { key, url -> vm.adminSaveExerciseVideo(key, url) },
                        onBack = { overlay = OverlayScreen.NONE }
                    )
                    return
                }
                OverlayScreen.NONE -> Unit
            }

            val navItems = listOf(
                Triple(MainTab.HOME, s.navHome, Icons.Rounded.Home),
                Triple(MainTab.TRAINING, s.navTraining, Icons.Rounded.FitnessCenter),
                Triple(MainTab.RUNNING, s.navRunning, Icons.AutoMirrored.Rounded.DirectionsRun),
                Triple(MainTab.STUDY, s.navStudy, Icons.Rounded.MenuBook),
                Triple(MainTab.PROFILE, s.navProfile, Icons.Rounded.Person)
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = ObsidianBlack,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(containerColor = NavySurface) {
                                navItems.forEach { (tab, label, icon) ->
                                    NavigationBarItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ObsidianBlack,
                                            selectedTextColor = GoldAccent,
                                            indicatorColor = OlivePrimary,
                                            unselectedIconColor = SteelMuted,
                                            unselectedTextColor = SteelMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(containerColor = NavySurface) {
                                navItems.forEach { (tab, label, icon) ->
                                    NavigationRailItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label, maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = ObsidianBlack,
                                            selectedTextColor = GoldAccent,
                                            indicatorColor = OlivePrimary,
                                            unselectedIconColor = SteelMuted,
                                            unselectedTextColor = SteelMuted
                                        )
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (currentTab) {
                                MainTab.HOME -> HomeScreen(
                                    profile = profile,
                                    missions = missions,
                                    runs = runs,
                                    language = activeLang,
                                    onStartMission = { currentTab = MainTab.RUNNING },
                                    onToggleMission = { id, done -> vm.toggleMission(id, done) },
                                    onRescheduleMission = { id, label -> vm.rescheduleMission(id, label) },
                                    onGeneratePlan = { vm.generateTodaysMissions(profile) },
                                    onOpenAlarm = { overlay = OverlayScreen.ALARM },
                                    onOpenAiCoach = { overlay = OverlayScreen.AI_TRAINER },
                                    onOpenStudy = { currentTab = MainTab.STUDY }
                                )
                                MainTab.TRAINING -> TrainingScreen(
                                    profile = profile,
                                    exerciseVideos = exerciseVideos,
                                    language = activeLang,
                                    onOpenAiCoach = { overlay = OverlayScreen.AI_TRAINER }
                                )
                                MainTab.RUNNING -> RunningScreen(
                                    profile = profile,
                                    runs = runs,
                                    language = activeLang,
                                    onSaveRun = { dist, dur, maxSpd, cals, manual, pts, notes ->
                                        vm.saveRun(dist, dur, maxSpd, cals, manual, pts, notes, s.runSavedMsg)
                                    }
                                )
                                MainTab.STUDY -> StudyScreen(
                                    remoteQuestions = remoteQuestions,
                                    attempts = attempts,
                                    bookmarks = bookmarks,
                                    recruitmentUpdates = recruitment,
                                    language = activeLang,
                                    onSaveQuizAttempt = { sub, mode, tot, cor, dur ->
                                        vm.saveQuizAttempt(sub, mode, tot, cor, dur)
                                    },
                                    onToggleBookmark = { qId, sub, saved ->
                                        vm.toggleBookmark(qId, sub, saved)
                                    }
                                )
                                MainTab.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    runs = runs,
                                    missions = missions,
                                    attempts = attempts,
                                    language = activeLang,
                                    onSwitchLanguage = { newLang ->
                                        onChangeLanguageLocal(newLang)
                                        vm.updateProfile(mapOf("language" to newLang))
                                    },
                                    onUpdateNotification = { field, checked ->
                                        vm.updateProfile(mapOf(field to checked))
                                    },
                                    onOpenAlarm = { overlay = OverlayScreen.ALARM },
                                    onOpenSubscription = { overlay = OverlayScreen.SUBSCRIPTION },
                                    onOpenAdmin = { overlay = OverlayScreen.ADMIN },
                                    onSignOut = { performSignOut(context, scope) },
                                    onDeleteAccount = {
                                        vm.deleteAccount {
                                            performSignOut(context, scope)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
