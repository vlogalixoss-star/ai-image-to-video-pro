package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.domain.model.AppLanguage
import com.example.domain.model.CameraMovement
import com.example.domain.model.ScenePromptSegment
import com.example.domain.model.VideoStyle
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

private const val TAG = "ScenarioAiService"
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
    "deadline exceeded",
)

class ScenarioAiService {

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel by lazy {
        createTextModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createTextModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val scenesSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "scenes" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "sceneIndex" to Schema.integer(description = "1-based index of the scene"),
                            "durationSeconds" to Schema.integer(description = "Duration of this clip in seconds"),
                            "prompt" to Schema.string(description = "Detailed visual and motion prompt for this scene"),
                            "continuityNotes" to Schema.string(description = "Character appearance, wardrobe, and lighting continuity notes")
                        )
                    ),
                    description = "Sequential list of video scenes that together tell the full scenario"
                )
            )
        )
    }

    private fun createScenesModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = scenesSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryScenesModel by lazy {
        createScenesModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackScenesModel by lazy {
        createScenesModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateScenarioFromImage(
        bitmap: Bitmap,
        language: AppLanguage
    ): String {
        val langInstruction = when (language) {
            AppLanguage.AR -> "Write the response strictly in natural, cinematic Arabic."
            AppLanguage.FR -> "Write the response strictly in natural, cinematic French."
            AppLanguage.EN -> "Write the response strictly in natural, cinematic English."
        }
        val promptContent = content {
            image(bitmap)
            text(
                """
                You are a professional AI film director for Image-to-Video generation.
                Analyze the uploaded image carefully (subjects, objects, setting, lighting, mood) and write a vivid, cohesive video scenario describing what happens next as the still image comes to life.
                Include natural character/object motion, realistic camera movement, atmospheric lighting, and background dynamics.
                Keep it concise (2 to 4 sentences), ready to paste directly into an Image-to-Video prompt box.
                $langInstruction
                Return only the scenario text with no titles, labels, or markdown formatting.
                """.trimIndent()
            )
        }

        val result = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }
        if (result.isBlank()) {
            throw IllegalStateException("AI returned an empty scenario.")
        }
        return result
    }

    suspend fun enhanceScenario(
        currentScenario: String,
        motionCue: String,
        cameraCue: String,
        lightingCue: String,
        backgroundCue: String,
        language: AppLanguage
    ): String {
        val langInstruction = when (language) {
            AppLanguage.AR -> "Write the enhanced scenario strictly in natural, cinematic Arabic."
            AppLanguage.FR -> "Write the enhanced scenario strictly in natural, cinematic French."
            AppLanguage.EN -> "Write the enhanced scenario strictly in natural, cinematic English."
        }
        val cuesSummary = buildString {
            if (motionCue.isNotBlank()) append("\n- Motion cue: $motionCue")
            if (cameraCue.isNotBlank()) append("\n- Camera cue: $cameraCue")
            if (lightingCue.isNotBlank()) append("\n- Lighting cue: $lightingCue")
            if (backgroundCue.isNotBlank()) append("\n- Background cue: $backgroundCue")
        }
        val prompt = """
            You are an expert AI video director. Enhance and polish the following Image-to-Video scenario so it produces smooth, realistic, cinematic motion while preserving the user's original intent.
            Draft scenario: "$currentScenario"
            $cuesSummary
            $langInstruction
            Return only the enhanced scenario paragraph (2 to 4 sentences), with no markdown or preamble.
        """.trimIndent()

        val result = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }
        if (result.isBlank()) {
            throw IllegalStateException("AI returned an empty enhanced scenario.")
        }
        return result
    }

    suspend fun splitScenarioIntoScenes(
        scenarioText: String,
        negativePrompt: String,
        totalDurationSeconds: Int,
        maxClipSeconds: Int,
        style: VideoStyle,
        cameraMovement: CameraMovement
    ): List<ScenePromptSegment> {
        val sceneCount = ((totalDurationSeconds + maxClipSeconds - 1) / maxClipSeconds).coerceAtLeast(1)
        if (sceneCount == 1) {
            return listOf(
                ScenePromptSegment(
                    sceneIndex = 1,
                    durationSeconds = totalDurationSeconds,
                    prompt = scenarioText,
                    continuityNotes = "Single continuous shot (${style.id}, ${cameraMovement.id})."
                )
            )
        }

        val baseClip = totalDurationSeconds / sceneCount
        val remainder = totalDurationSeconds % sceneCount
        val targetDurations = List(sceneCount) { idx ->
            baseClip + if (idx < remainder) 1 else 0
        }

        val prompt = """
            Split this Image-to-Video scenario into exactly $sceneCount sequential continuous scenes so they can be generated as separate video clips and stitched seamlessly.
            Total duration: $totalDurationSeconds seconds.
            Scene durations (in order): ${targetDurations.joinToString(", ")} seconds.
            Visual style: ${style.id}. Camera movement: ${cameraMovement.id}.
            Negative constraints: ${negativePrompt.ifBlank { "none" }}.
            Main scenario: "$scenarioText"
            
            Ensure strict visual continuity across scenes: keep the exact same characters, clothing, vehicle/object colors, lighting, and environment from scene to scene, describing smooth progression from the end of one clip into the start of the next.
        """.trimIndent()

        val jsonString = runWithFallback(primaryScenesModel, fallbackScenesModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned empty scene breakdown.")
        }

        val root = JSONObject(jsonString)
        val scenesArray = root.getJSONArray("scenes")
        val segments = mutableListOf<ScenePromptSegment>()
        for (i in 0 until scenesArray.length()) {
            val obj = scenesArray.getJSONObject(i)
            val fallbackDuration = targetDurations.getOrElse(i) { baseClip }
            segments.add(
                ScenePromptSegment(
                    sceneIndex = obj.optInt("sceneIndex", i + 1),
                    durationSeconds = obj.optInt("durationSeconds", fallbackDuration).coerceIn(1, maxClipSeconds),
                    prompt = obj.getString("prompt"),
                    continuityNotes = obj.optString("continuityNotes", "")
                )
            )
        }
        return segments
    }
}
