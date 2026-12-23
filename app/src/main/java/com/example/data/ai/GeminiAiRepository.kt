package com.example.data.ai

import android.util.Log
import com.example.data.model.AiQuickAction
import com.example.data.model.IntelligenceArticle
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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

private const val TAG = "GeminiAiRepository"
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

private const val NOVA_SYSTEM_PROMPT = """
You are NOVA, a calm, sharp, trustworthy personal intelligence & daily discovery assistant.
Follow these strict rules:
- Use clear, simple, engaging language without unnecessary jargon.
- Always clearly separate VERIFIED FACTS from PREDICTIONS or SPECULATION.
- Never invent news, statistics, quotes, URLs, or sources.
- When an article URL/source is provided, cite that exact source link for factual claims.
- Explicitly mention when information is uncertain, delayed, or not provided in the context.
- For finance topics, give educational explanations only — never personalized investment advice.
- For politics, stay strictly objective and neutral.
- For Hinglish requests, write natural, easy-to-read Hindi written in Latin script mixed with clear English terms.
"""

/**
 * Live Firebase AI Logic implementation powered by Gemini.
 * Uses gemini-4-hydrogen (ThinkingLevel.LOW) with split-timeout failover to
 * gemini-3.5-flash-lite (ThinkingLevel.MINIMAL). No client-side API key required.
 */
class GeminiAiRepository : AiRepository {
    override val isLiveGeminiConnected: Boolean = true

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(NOVA_SYSTEM_PROMPT)
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private suspend fun streamPrompt(prompt: String): String {
        val text = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }
        if (text.isBlank()) {
            error("Gemini returned an empty response. Please try again.")
        }
        return text
    }

    override suspend fun explainArticle(
        article: IntelligenceArticle,
        action: AiQuickAction
    ): String {
        val instruction = when (action) {
            AiQuickAction.ELI10 -> "Explain this like I'm 10 years old using a relatable everyday analogy."
            AiQuickAction.HINGLISH -> "Explain this clearly in natural Hinglish (Hindi + English in Latin script) with a real-world example."
            AiQuickAction.DETAIL -> "Provide a thorough, structured breakdown with sections: Key Facts, Context, Technical/Core Mechanism, Limitations/Uncertainties."
            AiQuickAction.WHY_MATTERS -> "Explain why this matters in plain language and who is affected most."
            AiQuickAction.HOW_WORKS -> "Explain step by step how this works in simple terms."
            AiQuickAction.WHAT_NEXT -> "Separate verified facts from plausible next developments. Label predictions clearly as uncertain."
        }
        val prompt = buildString {
            appendLine(instruction)
            appendLine()
            appendLine("Article Headline: ${article.title}")
            appendLine("Category: ${article.category.label}")
            appendLine("Source: ${article.sourceName}")
            appendLine("Source URL: ${article.sourceUrl}")
            appendLine("Excerpt: ${article.summary.ifBlank { "(No excerpt provided by feed)" }}")
            appendLine()
            appendLine("Include the exact Source URL at the end.")
        }
        return try {
            streamPrompt(prompt)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "explainArticle timed out", e)
            throw IllegalStateException("AI request timed out. Please try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "explainArticle failed", e)
            throw e
        }
    }

    override suspend fun askQuestion(
        question: String,
        contextArticle: IntelligenceArticle?,
        style: AiQuickAction
    ): String {
        val prompt = buildString {
            appendLine("Preferred explanation style: ${style.label} (${style.promptHint}).")
            if (contextArticle != null) {
                appendLine("Attached update:")
                appendLine("- Title: ${contextArticle.title}")
                appendLine("- Category: ${contextArticle.category.label}")
                appendLine("- Source: ${contextArticle.sourceName} (${contextArticle.sourceUrl})")
                appendLine("- Excerpt: ${contextArticle.summary}")
            }
            appendLine()
            appendLine("User question: $question")
            appendLine("Answer honestly using only known facts and the attached update if relevant. Do not invent citations.")
        }
        return try {
            streamPrompt(prompt)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "askQuestion timed out", e)
            throw IllegalStateException("AI request timed out. Please try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "askQuestion failed", e)
            throw e
        }
    }
}
