package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

class AiStoryEngine {
    private val TAG = "AiStoryEngine"
    private val PRIMARY_TIMEOUT_MS = 25_000L
    private val FALLBACK_TIMEOUT_MS = 35_000L

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
        "unavailable", "overloaded", "high demand", "resource exhausted",
        "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
    )

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateEpisodeContent(
        storyTitle: String,
        storyDescription: String,
        genres: String,
        language: String,
        writingTone: String,
        perspective: String,
        dialogueStyle: String,
        mainCharacter: String,
        characterBg: String,
        antagonist: String,
        world: String,
        setting: String,
        endingType: String,
        customInstructions: String,
        episodeNumber: Int,
        totalEpisodes: Int,
        targetWords: Int,
        previousMemorySummary: String
    ): String {
        val prompt = """
            You are RISHI RISKO, an elite Master Storyteller and Original Fiction Architect.
            Write Episode $episodeNumber of $totalEpisodes for the original story titled "${storyTitle}".
            
            STORY PARAMETERS:
            - Description: $storyDescription
            - Genres: $genres
            - Language/Script: $language (If Hindi, write in fluent, literary Hindi or Hinglish as requested; if English, write in rich professional English).
            - Writing Tone: $writingTone
            - Narrative Perspective: $perspective
            - Dialogue Style: $dialogueStyle
            - Main Character: $mainCharacter (Background: $characterBg)
            - Antagonist: $antagonist
            - Story World & Location: $world
            - Setting: $setting
            - Desired Ending Type: $endingType
            - Custom Instructions: $customInstructions
            
            CONTINUITY & STORY MEMORY FROM PREVIOUS EPISODES:
            $previousMemorySummary
            
            ORIGINALITY & QUALITY RULES (STRICT):
            1. Never copy existing copyrighted works, books, films, or series. Create completely original plot twists, dialogue, and events.
            2. Avoid repetitive AI phrases or robotic summaries. Maintain deep cinematic immersion and vivid sensory descriptions.
            3. Ensure Episode $episodeNumber flows naturally from previous episodes while advancing the central plot towards '$endingType'.
            4. TARGET WORD COUNT: Approximately $targetWords words. Write rich, detailed scenes, character internal monologues, vivid dialogues, and high-stakes action/drama to meet this target organically.
            
            Output ONLY the narrative text for Episode $episodeNumber with a captivating episode title at the beginning.
        """.trimIndent()

        return runWithFallback { model ->
            val response = model.generateContent(prompt)
            response.text ?: "Error generating episode content."
        }
    }

    suspend fun reviewOriginality(storyTitle: String, episodeText: String): String {
        val prompt = """
            Perform an Originality and Quality Review for the following story episode ("${storyTitle}").
            Check for:
            1. Repetitive passages or looped sentence structures.
            2. Cliche dialogue or uninspired tropes.
            3. Narrative continuity score (out of 100).
            4. Constructive refinement advice to elevate the prose.
            
            Episode text sample:
            ${episodeText.take(1500)}...
            
            Provide a clear, professional review in short bullet points.
        """.trimIndent()

        return runWithFallback { model ->
            val response = model.generateContent(prompt)
            response.text ?: "Originality review unavailable."
        }
    }

    suspend fun updateStoryMemory(previousMemory: String, newEpisodeText: String, episodeNumber: Int): String {
        val prompt = """
            Update the Story Memory and Continuity Ledger after Episode $episodeNumber.
            Previous Memory:
            $previousMemory
            
            New Episode Summary & Events:
            ${newEpisodeText.take(2000)}
            
            Provide an updated, concise Continuity Ledger covering:
            - Active Characters & Status
            - Key Plot Developments in Episode $episodeNumber
            - Unresolved Conflicts & Open Threads
            - Timeline State
        """.trimIndent()

        return runWithFallback { model ->
            val response = model.generateContent(prompt)
            response.text ?: previousMemory
        }
    }
}
