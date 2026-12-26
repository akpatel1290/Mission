package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val dob: String = "",
    val age: Int = 20,
    val state: String = "",
    val city: String = "",
    val language: String = "en",
    val fitnessLevel: String = "BEGINNER",
    val runningAbility: String = "KM_1_TO_2",
    val experienceYears: Int = 0,
    val heightCm: Double = 0.0,
    val weightKg: Double = 0.0,
    val dailyHours: Double = 2.0,
    val limitations: String = "",
    val career: String = "ARMY",
    val paramilitaryForce: String = "",
    val policeState: String = "",
    val onboardingComplete: Boolean = false,
    val streakDays: Int = 0,
    val totalRuns: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val alarmHour: Int = 5,
    val alarmMinute: Int = 0,
    val alarmEnabled: Boolean = true,
    val alarmDaysCsv: String = "1,2,3,4,5,6,7",
    val alarmTone: String = "DEFAULT",
    val snoozeMinutes: Int = 5,
    val notifyTraining: Boolean = true,
    val notifyRunning: Boolean = true,
    val notifyStudy: Boolean = true,
    val notifyRecovery: Boolean = true,
    val notifyWeekly: Boolean = true,
    val notifyRecruitment: Boolean = true,
    val notifySubscription: Boolean = true,
    val subscriptionTier: String = "FREE",
    val subscriptionActive: Boolean = false,
    val subscriptionMode: String = "FREE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyMission(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val timeLabel: String = "",
    val category: String = "RUN",
    val durationMin: Int = 30,
    val completed: Boolean = false,
    val rescheduledTo: String = "",
    val orderIndex: Int = 0,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RunSession(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val distanceMeters: Double = 0.0,
    val durationSeconds: Int = 0,
    val avgPaceSecPerKm: Int = 0,
    val maxSpeedKmh: Double = 0.0,
    val calories: Int = 0,
    val manualEntry: Boolean = false,
    val routePoints: List<String> = emptyList(),
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val subject: String = "",
    val mode: String = "DAILY",
    val totalQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val scorePercent: Int = 0,
    val durationSeconds: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionBookmark(
    @DocumentId val id: String = "",
    val questionId: String = "",
    val subject: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AlarmLog(
    @DocumentId val id: String = "",
    val scheduledTime: String = "",
    val action: String = "TRIGGERED",
    val language: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val planId: String = "PRO_MONTHLY",
    val amountInr: Int = 99,
    val status: String = "SANDBOX_COMPLETED",
    val gatewayRef: String = "",
    val mode: String = "SANDBOX",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PricingConfig(
    @DocumentId val id: String = "",
    val monthlyInr: Int = 99,
    val sixMonthInr: Int = 399,
    val yearlyInr: Int = 699,
    val sandboxMode: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RecruitmentUpdate(
    @DocumentId val id: String = "",
    val force: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val eligibilityEn: String = "",
    val eligibilityHi: String = "",
    val sourceName: String = "",
    val officialUrl: String = "",
    val publishedDate: String = "",
    val lastVerifiedDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestionDoc(
    @DocumentId val id: String = "",
    val subject: String = "",
    val questionEn: String = "",
    val questionHi: String = "",
    val optionsEn: List<String> = emptyList(),
    val optionsHi: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanationEn: String = "",
    val explanationHi: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExerciseVideoDoc(
    @DocumentId val id: String = "",
    val exerciseKey: String = "",
    val videoUrl: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Non-Firestore domain models for UI catalogs
data class ExerciseItem(
    val key: String,
    val nameEn: String,
    val nameHi: String,
    val categoryEn: String,
    val categoryHi: String,
    val targetRepsEn: String,
    val targetRepsHi: String,
    val restEn: String,
    val restHi: String,
    val stepsEn: List<String>,
    val stepsHi: List<String>,
    val postureEn: String,
    val postureHi: String,
    val mistakesEn: List<String>,
    val mistakesHi: List<String>,
    val beginnerVarEn: String,
    val beginnerVarHi: String,
    val advancedVarEn: String,
    val advancedVarHi: String,
    val safetyEn: String,
    val safetyHi: String,
    val defaultTimerSec: Int = 60
)

data class TrainingMonth(
    val monthNumber: Int,
    val titleEn: String,
    val titleHi: String,
    val phaseEn: String,
    val phaseHi: String,
    val focusEn: List<String>,
    val focusHi: List<String>,
    val runMultiplier: Double,
    val restDaysPerWeek: Int,
    val recoveryNoteEn: String,
    val recoveryNoteHi: String
)

data class ParamilitaryForceInfo(
    val code: String,
    val nameEn: String,
    val nameHi: String,
    val roleEn: String,
    val roleHi: String,
    val prepFocusEn: String,
    val prepFocusHi: String,
    val officialUrl: String
)

data class OfficialPortal(
    val force: String,
    val nameEn: String,
    val nameHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val url: String
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
