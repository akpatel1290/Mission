package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.localization.personalizedRunTargetKm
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
import com.example.data.model.UserProfile
import com.example.util.DateUtil
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MissionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    private fun <T> Flow<T>.logFirestoreErrors(
        userId: String,
        operation: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    // --- Real-time Streams ---
    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeMissions(userId: String): Flow<List<DailyMission>> = flow {
        val path = "users/$userId/missions"
        emitAll(
            db.collection("users").document(userId).collection("missions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DailyMission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.orderIndex }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeRuns(userId: String): Flow<List<RunSession>> = flow {
        val path = "users/$userId/runs"
        emitAll(
            db.collection("users").document(userId).collection("runs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RunSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
        val path = "users/$userId/quizAttempts"
        emitAll(
            db.collection("users").document(userId).collection("quizAttempts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeBookmarks(userId: String): Flow<List<QuestionBookmark>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuestionBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeAlarmLogs(userId: String): Flow<List<AlarmLog>> = flow {
        val path = "users/$userId/alarmLogs"
        emitAll(
            db.collection("users").document(userId).collection("alarmLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AlarmLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observePayments(userId: String): Flow<List<PaymentRecord>> = flow {
        val path = "users/$userId/payments"
        emitAll(
            db.collection("users").document(userId).collection("payments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observePricingConfig(userId: String): Flow<PricingConfig> = flow {
        val path = "config/pricing"
        emitAll(
            db.collection("config").document("pricing")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PricingConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: PricingConfig()
                    } else PricingConfig()
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeRecruitmentUpdates(userId: String): Flow<List<RecruitmentUpdate>> = flow {
        val path = "recruitmentUpdates"
        emitAll(
            db.collection("recruitmentUpdates")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RecruitmentUpdate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeQuestions(userId: String): Flow<List<QuizQuestionDoc>> = flow {
        val path = "questions"
        emitAll(
            db.collection("questions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizQuestionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeExerciseVideos(userId: String): Flow<List<ExerciseVideoDoc>> = flow {
        val path = "exerciseVideos"
        emitAll(
            db.collection("exerciseVideos")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ExerciseVideoDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    // --- Profile Mutations ---
    suspend fun saveInitialProfile(profile: UserProfile): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val safeName = profile.fullName.trim().ifBlank { "Candidate" }.take(100)
            val payload = hashMapOf<String, Any?>(
                "userId" to uid,
                "fullName" to safeName,
                "dob" to profile.dob.take(30),
                "age" to profile.age.coerceIn(12, 80),
                "state" to profile.state.take(60),
                "city" to profile.city.take(60),
                "language" to if (profile.language == "hi") "hi" else "en",
                "fitnessLevel" to profile.fitnessLevel,
                "runningAbility" to profile.runningAbility,
                "experienceYears" to profile.experienceYears.coerceIn(0, 50),
                "heightCm" to profile.heightCm.coerceIn(0.0, 280.0),
                "weightKg" to profile.weightKg.coerceIn(0.0, 300.0),
                "dailyHours" to profile.dailyHours.coerceIn(0.5, 12.0),
                "limitations" to profile.limitations.take(500),
                "career" to profile.career,
                "paramilitaryForce" to profile.paramilitaryForce.take(30),
                "policeState" to profile.policeState.take(60),
                "onboardingComplete" to true,
                "streakDays" to profile.streakDays.coerceAtLeast(1),
                "totalRuns" to profile.totalRuns.coerceAtLeast(0),
                "totalDistanceKm" to profile.totalDistanceKm.coerceAtLeast(0.0),
                "alarmHour" to profile.alarmHour.coerceIn(0, 23),
                "alarmMinute" to profile.alarmMinute.coerceIn(0, 59),
                "alarmEnabled" to profile.alarmEnabled,
                "alarmDaysCsv" to profile.alarmDaysCsv.take(40),
                "alarmTone" to profile.alarmTone.take(40),
                "snoozeMinutes" to profile.snoozeMinutes.coerceIn(1, 30),
                "notifyTraining" to profile.notifyTraining,
                "notifyRunning" to profile.notifyRunning,
                "notifyStudy" to profile.notifyStudy,
                "notifyRecovery" to profile.notifyRecovery,
                "notifyWeekly" to profile.notifyWeekly,
                "notifyRecruitment" to profile.notifyRecruitment,
                "notifySubscription" to profile.notifySubscription,
                "subscriptionTier" to "FREE",
                "subscriptionActive" to false,
                "subscriptionMode" to "FREE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            generateTodaysMissions(profile.copy(userId = uid))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Daily Missions ---
    suspend fun generateTodaysMissions(profile: UserProfile): Result<Unit> {
        var path = "users/missions"
        return try {
            val uid = requireUserId()
            val today = DateUtil.todayKey()
            val targetKm = personalizedRunTargetKm(profile)
            val col = db.collection("users").document(uid).collection("missions")
            path = col.path

            val tasks = listOf(
                Triple("WAKE", "05:00 AM", Pair("Wake Up & Hydrate (500 ml)", "सुबह उठें और पानी पिएं (500 ml)")),
                Triple("WARMUP", "05:15 AM", Pair("Dynamic Warm-Up & Mobility", "डायनामिक वार्म-अप और मोबिलिटी")),
                Triple("RUN", "05:30 AM", Pair("Running Mission — $targetKm KM", "रनिंग मिशन — $targetKm KM")),
                Triple("COOLDOWN", "06:00 AM", Pair("Cool-Down Walk & Stretching", "कूल-डाउन वॉक और स्ट्रेचिंग")),
                Triple("STRENGTH", "06:15 AM", Pair("Strength Conditioning Circuit", "स्ट्रेंथ कंडीशनिंग सर्किट")),
                Triple("STUDY", "06:30 PM", Pair("Evening Study & Daily Quiz", "शाम की पढ़ाई और डेली क्विज़"))
            )
            val durations = listOf(10, 15, 25, 10, 25, 45)
            val batch = db.batch()
            tasks.forEachIndexed { idx, (cat, timeLabel, titles) ->
                val docId = "m_${today.replace("-", "")}_$idx"
                val payload = mapOf(
                    "dateKey" to today,
                    "titleEn" to titles.first,
                    "titleHi" to titles.second,
                    "timeLabel" to timeLabel,
                    "category" to cat,
                    "durationMin" to durations[idx],
                    "completed" to false,
                    "orderIndex" to idx,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(col.document(docId), payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMissionCompleted(missionId: String, completed: Boolean): Result<Unit> {
        var path = "users/missions/$missionId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("missions").document(missionId)
            path = ref.path
            ref.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rescheduleMission(missionId: String, newTimeLabel: String): Result<Unit> {
        var path = "users/missions/$missionId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("missions").document(missionId)
            path = ref.path
            ref.update(
                mapOf(
                    "timeLabel" to newTimeLabel.take(30),
                    "rescheduledTo" to newTimeLabel.take(30),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Running Logs ---
    suspend fun saveRun(
        distanceMeters: Double,
        durationSeconds: Int,
        maxSpeedKmh: Double,
        calories: Int,
        manualEntry: Boolean,
        routePoints: List<String>,
        notes: String = ""
    ): Result<Unit> {
        var path = "users/runs"
        return try {
            val uid = requireUserId()
            val safeDist = distanceMeters.coerceIn(0.0, 200000.0)
            val safeDur = durationSeconds.coerceIn(1, 86400)
            val km = safeDist / 1000.0
            val paceSecPerKm = if (km > 0.01) (safeDur / km).toInt().coerceIn(0, 7200) else 0
            val ref = db.collection("users").document(uid).collection("runs").document("run_${UUID.randomUUID().toString().take(12)}")
            path = ref.path
            val payload = hashMapOf<String, Any>(
                "dateKey" to DateUtil.todayKey(),
                "distanceMeters" to safeDist,
                "durationSeconds" to safeDur,
                "avgPaceSecPerKm" to paceSecPerKm,
                "maxSpeedKmh" to maxSpeedKmh.coerceIn(0.0, 60.0),
                "calories" to calories.coerceIn(0, 15000),
                "manualEntry" to manualEntry,
                "routePoints" to routePoints.take(500),
                "notes" to notes.take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            // Update user aggregates atomically via increment
            db.collection("users").document(uid).update(
                mapOf(
                    "totalRuns" to FieldValue.increment(1L),
                    "totalDistanceKm" to FieldValue.increment(km),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Quiz Attempts & Bookmarks ---
    suspend fun saveQuizAttempt(
        subject: String,
        mode: String,
        totalQuestions: Int,
        correctAnswers: Int,
        durationSeconds: Int
    ): Result<Unit> {
        var path = "users/quizAttempts"
        return try {
            val uid = requireUserId()
            val safeTotal = totalQuestions.coerceIn(1, 200)
            val safeCorrect = correctAnswers.coerceIn(0, safeTotal)
            val scorePct = ((safeCorrect * 100.0) / safeTotal).toInt().coerceIn(0, 100)
            val ref = db.collection("users").document(uid).collection("quizAttempts")
                .document("qa_${UUID.randomUUID().toString().take(12)}")
            path = ref.path
            ref.set(
                mapOf(
                    "subject" to subject.take(50),
                    "mode" to if (mode == "MOCK") "MOCK" else "DAILY",
                    "totalQuestions" to safeTotal,
                    "correctAnswers" to safeCorrect,
                    "scorePercent" to scorePct,
                    "durationSeconds" to durationSeconds.coerceIn(0, 18000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(questionId: String, subject: String, currentlyBookmarked: Boolean): Result<Unit> {
        var path = "users/bookmarks/$questionId"
        return try {
            val uid = requireUserId()
            val safeId = questionId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val ref = db.collection("users").document(uid).collection("bookmarks").document(safeId)
            path = ref.path
            if (currentlyBookmarked) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "questionId" to safeId,
                        "subject" to subject.take(50),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Alarm Logs ---
    suspend fun logAlarmEvent(scheduledTime: String, action: String, language: String): Result<Unit> {
        var path = "users/alarmLogs"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("alarmLogs")
                .document("al_${UUID.randomUUID().toString().take(12)}")
            path = ref.path
            ref.set(
                mapOf(
                    "scheduledTime" to scheduledTime.take(30),
                    "action" to action,
                    "language" to if (language == "hi") "hi" else "en",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Sandbox Subscription Checkout ---
    suspend fun recordSandboxCheckout(planId: String, amountInr: Int): Result<Unit> {
        var path = "users/payments"
        return try {
            val uid = requireUserId()
            val gatewayRef = "SBX_RZP_${UUID.randomUUID().toString().take(10).uppercase()}"
            val ref = db.collection("users").document(uid).collection("payments")
                .document("pay_${UUID.randomUUID().toString().take(12)}")
            path = ref.path
            ref.set(
                mapOf(
                    "planId" to planId,
                    "amountInr" to amountInr.coerceIn(1, 50000),
                    "status" to "SANDBOX_COMPLETED",
                    "gatewayRef" to gatewayRef,
                    "mode" to "SANDBOX",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).update(
                mapOf(
                    "subscriptionTier" to planId,
                    "subscriptionActive" to true,
                    "subscriptionMode" to "SANDBOX",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelSubscription(latestPaymentId: String?): Result<Unit> {
        var path = "users/payments"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "subscriptionTier" to "FREE",
                    "subscriptionActive" to false,
                    "subscriptionMode" to "FREE",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!latestPaymentId.isNullOrBlank()) {
                val pRef = db.collection("users").document(uid).collection("payments").document(latestPaymentId)
                path = pRef.path
                pRef.update(
                    mapOf(
                        "status" to "CANCELLED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun requestRefund(paymentId: String): Result<Unit> {
        var path = "users/payments/$paymentId"
        return try {
            val uid = requireUserId()
            val pRef = db.collection("users").document(uid).collection("payments").document(paymentId)
            path = pRef.path
            pRef.update(
                mapOf(
                    "status" to "REFUND_REQUESTED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Mutations (Protected by Firestore rules isAdmin()) ---
    suspend fun updatePricingConfig(monthly: Int, sixMonth: Int, yearly: Int): Result<Unit> {
        val path = "config/pricing"
        return try {
            requireUserId()
            db.collection("config").document("pricing").set(
                mapOf(
                    "monthlyInr" to monthly.coerceIn(1, 10000),
                    "sixMonthInr" to sixMonth.coerceIn(1, 50000),
                    "yearlyInr" to yearly.coerceIn(1, 100000),
                    "sandboxMode" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun publishRecruitmentUpdate(
        force: String,
        titleEn: String,
        titleHi: String,
        eligibilityEn: String,
        eligibilityHi: String,
        sourceName: String,
        officialUrl: String,
        publishedDate: String,
        lastVerifiedDate: String
    ): Result<Unit> {
        val docId = "ru_${UUID.randomUUID().toString().take(12)}"
        val path = "recruitmentUpdates/$docId"
        return try {
            requireUserId()
            db.collection("recruitmentUpdates").document(docId).set(
                mapOf(
                    "force" to force.take(50),
                    "titleEn" to titleEn.take(160),
                    "titleHi" to titleHi.ifBlank { titleEn }.take(160),
                    "eligibilityEn" to eligibilityEn.take(500),
                    "eligibilityHi" to eligibilityHi.ifBlank { eligibilityEn }.take(500),
                    "sourceName" to sourceName.take(120),
                    "officialUrl" to officialUrl.take(300),
                    "publishedDate" to publishedDate.take(30),
                    "lastVerifiedDate" to lastVerifiedDate.take(30),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun uploadQuestion(
        subject: String,
        questionEn: String,
        questionHi: String,
        optionsEn: List<String>,
        optionsHi: List<String>,
        correctIndex: Int,
        explanationEn: String,
        explanationHi: String
    ): Result<Unit> {
        val docId = "q_${UUID.randomUUID().toString().take(12)}"
        val path = "questions/$docId"
        return try {
            requireUserId()
            require(optionsEn.size == 4 && optionsHi.size == 4) { "Provide 4 options in each language." }
            db.collection("questions").document(docId).set(
                mapOf(
                    "subject" to subject.take(50),
                    "questionEn" to questionEn.take(400),
                    "questionHi" to questionHi.ifBlank { questionEn }.take(400),
                    "optionsEn" to optionsEn,
                    "optionsHi" to optionsHi,
                    "correctIndex" to correctIndex.coerceIn(0, 3),
                    "explanationEn" to explanationEn.take(600),
                    "explanationHi" to explanationHi.ifBlank { explanationEn }.take(600),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveExerciseVideo(exerciseKey: String, videoUrl: String): Result<Unit> {
        val safeKey = exerciseKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(60)
        val path = "exerciseVideos/$safeKey"
        return try {
            requireUserId()
            db.collection("exerciseVideos").document(safeKey).set(
                mapOf(
                    "exerciseKey" to safeKey,
                    "videoUrl" to videoUrl.take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Account Deletion (Removes user docs + subcollections) ---
    suspend fun deleteAllUserData(): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val subs = listOf("missions", "runs", "quizAttempts", "bookmarks", "alarmLogs", "payments")
            for (sub in subs) {
                val docs = userRef.collection(sub).get().await()
                if (!docs.isEmpty) {
                    val batch = db.batch()
                    docs.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
