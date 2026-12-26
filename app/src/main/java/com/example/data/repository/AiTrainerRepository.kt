package com.example.data.repository

import android.util.Log
import com.example.data.model.RunSession
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import java.util.Locale

private const val TAG = "AiTrainerRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiTrainerRepository {

    private fun buildSystemPrompt(
        profile: UserProfile?,
        recentRuns: List<RunSession>,
        language: String
    ): Content {
        val totalKm = recentRuns.take(7).sumOf { it.distanceMeters } / 1000.0
        val avgDist = if (recentRuns.isNotEmpty()) totalKm / minOf(recentRuns.size, 7) else 0.0
        val langInstruction = if (language == "hi") {
            "Respond strictly in natural, motivating Hindi (Devanagari Unicode). Avoid random English mixing except technical terms like KM, GPS, Push-ups, PET."
        } else {
            "Respond strictly in clear, motivating English suitable for Indian defense/police aspirants."
        }

        val instructions = """
            You are MISSION AI Personal Trainer — an encouraging, disciplined physical fitness and exam preparation coach for aspiring Indian Army, Indian Police, Commando (athletic conditioning only), and Paramilitary (CRPF, BSF, CISF, ITBP, SSB) candidates.

            Candidate Profile:
            - Name: ${profile?.fullName?.ifBlank { "Candidate" } ?: "Candidate"}
            - Target Career: ${profile?.career ?: "ARMY"} ${profile?.paramilitaryForce?.takeIf { it.isNotBlank() }?.let { "($it)" } ?: ""}
            - Age: ${profile?.age ?: 20}
            - Fitness Level: ${profile?.fitnessLevel ?: "BEGINNER"}
            - Current Running Ability: ${profile?.runningAbility ?: "KM_1_TO_2"}
            - Physical Limitations / Injuries: ${profile?.limitations?.ifBlank { "None reported" } ?: "None reported"}
            - Recent 7-run summary: ${recentRuns.take(7).size} runs, total ${String.format(Locale.US, "%.2f", totalKm)} km, average ${String.format(Locale.US, "%.2f", avgDist)} km/run.

            Rules:
            1. $langInstruction
            2. Always prioritize safe, progressive training, warm-ups, hydration, and recovery.
            3. Never promise guaranteed selection or recruitment.
            4. Never provide combat tactics, weapon instructions, or dangerous operational training.
            5. Never diagnose medical conditions or replace qualified doctors/physiotherapists. Recommend medical consultation if pain/injury is mentioned.
            6. Keep replies crisp, actionable, and structured (short paragraphs or brief bullet points).
        """.trimIndent()

        return content { text(instructions) }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    suspend fun streamReply(
        history: List<Content>,
        userMessage: String,
        profile: UserProfile?,
        recentRuns: List<RunSession>,
        language: String,
        onChunk: (String) -> Unit
    ): String {
        val sys = buildSystemPrompt(profile, recentRuns, language)
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, sys)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sys)

        suspend fun execute(model: GenerativeModel): String {
            val chat = model.startChat(history = history)
            val sb = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(sb.toString())
                }
            }
            return sb.toString()
        }

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { execute(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; failing over", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) { execute(fallback) }
    }
}
