package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AlarmLog
import com.example.data.model.DailyMission
import com.example.data.model.ExerciseVideoDoc
import com.example.data.model.PaymentRecord
import com.example.data.model.PricingConfig
import com.example.data.model.QuestionBookmark
import com.example.data.model.QuizAttempt
import com.example.data.model.QuizQuestionDoc
import com.example.data.model.RecruitmentUpdate
import com.example.data.model.RunSession
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.MissionRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MissionViewModel(
    private val repository: MissionRepository,
    val currentUserId: String
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private fun <T> Flow<T>.toUiStateFlow(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w("MissionVM", "Stream error in $tag", root)
                emit(UiState.Error(root.message ?: "Failed to load $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiStateFlow("profile")

    val missionsState: StateFlow<UiState<List<DailyMission>>> =
        repository.observeMissions(currentUserId).toUiStateFlow("missions")

    val runsState: StateFlow<UiState<List<RunSession>>> =
        repository.observeRuns(currentUserId).toUiStateFlow("runs")

    val quizAttemptsState: StateFlow<UiState<List<QuizAttempt>>> =
        repository.observeQuizAttempts(currentUserId).toUiStateFlow("quizAttempts")

    val bookmarksState: StateFlow<UiState<List<QuestionBookmark>>> =
        repository.observeBookmarks(currentUserId).toUiStateFlow("bookmarks")

    val alarmLogsState: StateFlow<UiState<List<AlarmLog>>> =
        repository.observeAlarmLogs(currentUserId).toUiStateFlow("alarmLogs")

    val paymentsState: StateFlow<UiState<List<PaymentRecord>>> =
        repository.observePayments(currentUserId).toUiStateFlow("payments")

    val pricingState: StateFlow<UiState<PricingConfig>> =
        repository.observePricingConfig(currentUserId).toUiStateFlow("pricing")

    val recruitmentState: StateFlow<UiState<List<RecruitmentUpdate>>> =
        repository.observeRecruitmentUpdates(currentUserId).toUiStateFlow("recruitment")

    val questionsState: StateFlow<UiState<List<QuizQuestionDoc>>> =
        repository.observeQuestions(currentUserId).toUiStateFlow("questions")

    val exerciseVideosState: StateFlow<UiState<List<ExerciseVideoDoc>>> =
        repository.observeExerciseVideos(currentUserId).toUiStateFlow("exerciseVideos")

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun saveInitialProfile(profile: UserProfile, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveInitialProfile(profile)
            _isBusy.value = false
            res.onSuccess { onSuccess() }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to save profile" }
        }
    }

    fun updateProfile(fields: Map<String, Any>, successMsg: String? = null) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateProfileFields(fields)
            _isBusy.value = false
            res.onSuccess { if (successMsg != null) _toastMessage.value = successMsg }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun generateTodaysMissions(profile: UserProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.generateTodaysMissions(profile)
            _isBusy.value = false
            res.onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to create daily plan" }
        }
    }

    fun toggleMission(missionId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleMissionCompleted(missionId, completed)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update task" }
        }
    }

    fun rescheduleMission(missionId: String, newTimeLabel: String) {
        viewModelScope.launch {
            repository.rescheduleMission(missionId, newTimeLabel)
                .onSuccess { _toastMessage.value = "Updated: $newTimeLabel" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to reschedule" }
        }
    }

    fun saveRun(
        distanceMeters: Double,
        durationSeconds: Int,
        maxSpeedKmh: Double,
        calories: Int,
        manualEntry: Boolean,
        routePoints: List<String>,
        notes: String = "",
        successMsg: String = "Run saved"
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveRun(
                distanceMeters, durationSeconds, maxSpeedKmh, calories, manualEntry, routePoints, notes
            )
            _isBusy.value = false
            res.onSuccess { _toastMessage.value = successMsg }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to save run" }
        }
    }

    fun saveQuizAttempt(subject: String, mode: String, total: Int, correct: Int, durationSeconds: Int) {
        viewModelScope.launch {
            repository.saveQuizAttempt(subject, mode, total, correct, durationSeconds)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to save score" }
        }
    }

    fun toggleBookmark(questionId: String, subject: String, currentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(questionId, subject, currentlySaved)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update bookmark" }
        }
    }

    fun logAlarmEvent(scheduledTime: String, action: String, language: String) {
        viewModelScope.launch {
            repository.logAlarmEvent(scheduledTime, action, language)
        }
    }

    fun checkoutSandbox(planId: String, amountInr: Int, msg: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.recordSandboxCheckout(planId, amountInr)
            _isBusy.value = false
            res.onSuccess { _toastMessage.value = msg }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Checkout failed" }
        }
    }

    fun cancelSubscription(paymentId: String?, msg: String) {
        viewModelScope.launch {
            repository.cancelSubscription(paymentId)
                .onSuccess { _toastMessage.value = msg }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Cancel failed" }
        }
    }

    fun requestRefund(paymentId: String, msg: String) {
        viewModelScope.launch {
            repository.requestRefund(paymentId)
                .onSuccess { _toastMessage.value = msg }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Refund request failed" }
        }
    }

    fun adminUpdatePricing(monthly: Int, sixMonth: Int, yearly: Int) {
        viewModelScope.launch {
            repository.updatePricingConfig(monthly, sixMonth, yearly)
                .onSuccess { _toastMessage.value = "Pricing updated." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Pricing update failed" }
        }
    }

    fun adminPublishRecruitment(
        force: String,
        titleEn: String,
        titleHi: String,
        eligibilityEn: String,
        eligibilityHi: String,
        sourceName: String,
        officialUrl: String,
        publishedDate: String,
        lastVerifiedDate: String
    ) {
        viewModelScope.launch {
            repository.publishRecruitmentUpdate(
                force, titleEn, titleHi, eligibilityEn, eligibilityHi, sourceName, officialUrl, publishedDate, lastVerifiedDate
            )
                .onSuccess { _toastMessage.value = "Recruitment update published." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Publish failed" }
        }
    }

    fun adminUploadQuestion(
        subject: String,
        questionEn: String,
        questionHi: String,
        optionsEn: List<String>,
        optionsHi: List<String>,
        correctIndex: Int,
        explanationEn: String,
        explanationHi: String
    ) {
        viewModelScope.launch {
            repository.uploadQuestion(
                subject, questionEn, questionHi, optionsEn, optionsHi, correctIndex, explanationEn, explanationHi
            )
                .onSuccess { _toastMessage.value = "Question uploaded." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Upload failed" }
        }
    }

    fun adminSaveExerciseVideo(exerciseKey: String, videoUrl: String) {
        viewModelScope.launch {
            repository.saveExerciseVideo(exerciseKey, videoUrl)
                .onSuccess { _toastMessage.value = "Exercise video URL saved." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Save failed" }
        }
    }

    fun deleteAccount(onComplete: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteAllUserData()
            _isBusy.value = false
            res.onSuccess { onComplete() }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Account deletion failed" }
        }
    }
}
