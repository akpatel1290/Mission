package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.DailyMission
import com.example.data.model.QuizAttempt
import com.example.data.model.RunSession
import com.example.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object PdfReportGenerator {

    fun sharePdfReport(
        context: Context,
        profile: UserProfile,
        runs: List<RunSession>,
        missions: List<DailyMission>,
        attempts: List<QuizAttempt>,
        isHindi: Boolean
    ): Result<Unit> {
        return try {
            val pdfDoc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            // Dark header band
            val headerPaint = Paint().apply { color = Color.parseColor("#0E151D") }
            canvas.drawRect(0f, 0f, 595f, 118f, headerPaint)

            val accentPaint = Paint().apply { color = Color.parseColor("#8BAE3B") }
            canvas.drawRect(0f, 114f, 595f, 118f, accentPaint)

            val titlePaint = Paint().apply {
                color = Color.parseColor("#D4AF37")
                textSize = 26f
                isFakeBoldText = true
                isAntiAlias = true
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#F0F4F8")
                textSize = 12f
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1A222C")
                textSize = 12.5f
                isAntiAlias = true
            }
            val headingPaint = Paint().apply {
                color = Color.parseColor("#4F6A1A")
                textSize = 15f
                isFakeBoldText = true
                isAntiAlias = true
            }
            val mutedPaint = Paint().apply {
                color = Color.parseColor("#5A6877")
                textSize = 10f
                isAntiAlias = true
            }

            canvas.drawText("MISSION — TRAINING PROGRESS REPORT", 36f, 50f, titlePaint)
            canvas.drawText("YOUR DREAM. YOUR DISCIPLINE. YOUR UNIFORM.", 36f, 74f, subPaint)
            canvas.drawText("Generated: ${DateUtil.formattedToday(false)}", 36f, 96f, subPaint)

            var y = 156f
            canvas.drawText(if (isHindi) "Candidate Summary / अभ्यर्थी विवरण" else "Candidate Summary", 36f, y, headingPaint)
            y += 22f
            canvas.drawText("Name: ${profile.fullName.ifBlank { "Candidate" }}  |  Age: ${profile.age}  |  State: ${profile.state.ifBlank { "-" }}", 36f, y, bodyPaint)
            y += 18f
            canvas.drawText("Target Career: ${profile.career}  |  Fitness: ${profile.fitnessLevel}  |  Streak: ${profile.streakDays} days", 36f, y, bodyPaint)
            y += 18f
            canvas.drawText("Total Runs: ${runs.size}  |  Total Distance: ${String.format(Locale.US, "%.2f", runs.sumOf { it.distanceMeters } / 1000.0)} km", 36f, y, bodyPaint)

            y += 34f
            canvas.drawText("Recent Running Log", 36f, y, headingPaint)
            y += 20f
            if (runs.isEmpty()) {
                canvas.drawText("No runs logged yet.", 36f, y, mutedPaint)
                y += 18f
            } else {
                runs.take(10).forEach { run ->
                    val km = String.format(Locale.US, "%.2f km", run.distanceMeters / 1000.0)
                    val tag = if (run.manualEntry) "Manual" else "GPS"
                    canvas.drawText("${run.dateKey}   $km   ${DateUtil.formatDuration(run.durationSeconds)}   Pace ${DateUtil.formatPace(run.avgPaceSecPerKm)}/km   ($tag)", 36f, y, bodyPaint)
                    y += 17f
                }
            }

            y += 24f
            canvas.drawText("Daily Mission Completion (Recent)", 36f, y, headingPaint)
            y += 20f
            val completedCount = missions.count { it.completed }
            canvas.drawText("Completed: $completedCount / ${missions.size} tasks", 36f, y, bodyPaint)
            y += 26f

            canvas.drawText("Written Exam Performance", 36f, y, headingPaint)
            y += 20f
            if (attempts.isEmpty()) {
                canvas.drawText("No quiz or mock test attempts yet.", 36f, y, mutedPaint)
                y += 18f
            } else {
                val avgScore = attempts.map { it.scorePercent }.average().toInt()
                canvas.drawText("Attempts: ${attempts.size}  |  Average Score: $avgScore%", 36f, y, bodyPaint)
                y += 18f
                attempts.take(8).forEach { att ->
                    canvas.drawText("${att.subject} (${att.mode}): ${att.correctAnswers}/${att.totalQuestions} (${att.scorePercent}%)", 36f, y, bodyPaint)
                    y += 17f
                }
            }

            // Mandatory non-official disclaimer
            val dividerPaint = Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 1f }
            canvas.drawLine(36f, 770f, 559f, 770f, dividerPaint)
            canvas.drawText(
                "DISCLAIMER: App-generated training summary only. This is NOT an official government, military,",
                36f, 790f, mutedPaint
            )
            canvas.drawText(
                "police, or recruitment certificate. Never guarantees selection in any examination or physical test.",
                36f, 804f, mutedPaint
            )

            pdfDoc.finishPage(page)

            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val outFile = File(dir, "mission_progress_report_${DateUtil.todayKey()}.pdf")
            FileOutputStream(outFile).use { pdfDoc.writeTo(it) }
            pdfDoc.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "MISSION Progress Report")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, if (isHindi) "PDF रिपोर्ट साझा करें" else "Share PDF Report"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareJsonExport(
        context: Context,
        profile: UserProfile,
        runs: List<RunSession>,
        missions: List<DailyMission>,
        attempts: List<QuizAttempt>
    ): Result<Unit> {
        return try {
            val root = JSONObject().apply {
                put("app", "MISSION")
                put("exportedAt", DateUtil.todayKey())
                put("profile", JSONObject().apply {
                    put("fullName", profile.fullName)
                    put("age", profile.age)
                    put("state", profile.state)
                    put("city", profile.city)
                    put("language", profile.language)
                    put("career", profile.career)
                    put("fitnessLevel", profile.fitnessLevel)
                    put("runningAbility", profile.runningAbility)
                    put("streakDays", profile.streakDays)
                    put("subscriptionTier", profile.subscriptionTier)
                })
                put("runs", JSONArray().apply {
                    runs.forEach { r ->
                        put(JSONObject().apply {
                            put("dateKey", r.dateKey)
                            put("distanceMeters", r.distanceMeters)
                            put("durationSeconds", r.durationSeconds)
                            put("calories", r.calories)
                            put("manualEntry", r.manualEntry)
                        })
                    }
                })
                put("missions", JSONArray().apply {
                    missions.forEach { m ->
                        put(JSONObject().apply {
                            put("dateKey", m.dateKey)
                            put("titleEn", m.titleEn)
                            put("completed", m.completed)
                        })
                    }
                })
                put("quizAttempts", JSONArray().apply {
                    attempts.forEach { a ->
                        put(JSONObject().apply {
                            put("subject", a.subject)
                            put("mode", a.mode)
                            put("scorePercent", a.scorePercent)
                        })
                    }
                })
            }

            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(dir, "mission_data_export_${DateUtil.todayKey()}.json")
            outFile.writeText(root.toString(2))

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Export Data (JSON)"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
