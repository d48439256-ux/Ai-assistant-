package com.example.data.ai

import com.example.data.model.AiQuickAction
import com.example.data.model.IntelligenceArticle
import kotlinx.coroutines.delay

/**
 * Unified AI interface so the app can later be connected to live Gemini via Firebase AI Logic
 * without changing any UI or ViewModel code.
 */
interface AiRepository {
    val isLiveGeminiConnected: Boolean
    suspend fun explainArticle(article: IntelligenceArticle, action: AiQuickAction): String
    suspend fun askQuestion(
        question: String,
        contextArticle: IntelligenceArticle? = null,
        style: AiQuickAction = AiQuickAction.HINGLISH
    ): String
}

/**
 * Transparent placeholder implementation used while Firebase AI Logic is disabled.
 * Clearly labels every output as a sample preview and never fabricates live sources or facts.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveGeminiConnected: Boolean = false

    override suspend fun explainArticle(
        article: IntelligenceArticle,
        action: AiQuickAction
    ): String {
        delay(450) // brief realistic transition without lag
        val topic = article.category.label
        val headline = article.title
        val summary = article.summary.ifBlank { "No extended excerpt was provided by the feed." }
        val source = "${article.sourceName} (${article.sourceUrl})"

        return when (action) {
            AiQuickAction.ELI10 -> buildString {
                appendLine("[Sample AI Preview — Enable Firebase for live Gemini]")
                appendLine()
                appendLine("Simple version for a 10-year-old:")
                appendLine("Think of \"$headline\" as a big upgrade in $topic. ${summary.take(180)}")
                appendLine()
                appendLine("Why kids should care: New discoveries in $topic often become everyday tools — like faster phones, smarter satellites, or cleaner energy — within a few years.")
                appendLine()
                appendLine("Source: $source")
            }

            AiQuickAction.HINGLISH -> buildString {
                appendLine("[Sample AI Preview — Live Gemini ke liye Firebase enable karein]")
                appendLine()
                appendLine("Seedhe shabdon mein samjho:")
                appendLine("\"$headline\" ek important $topic update hai.")
                appendLine()
                appendLine("Summary: $summary")
                appendLine()
                appendLine("Fayda / Matlab: Fact ye hai ki ye khabar $topic mein ongoing progress dikhati hai. Prediction ke liye official follow-up announcements ka wait karna zaroori hai.")
                appendLine()
                appendLine("Verified Source: $source")
            }

            AiQuickAction.DETAIL -> buildString {
                appendLine("[Sample AI Preview — Enable Firebase for live Gemini]")
                appendLine()
                appendLine("Structured Breakdown ($topic):")
                appendLine("• Verified Report: $headline")
                appendLine("• Feed Excerpt: $summary")
                appendLine("• Origin: ${article.sourceName}")
                appendLine("• Fact vs. Uncertainty: NOVA only reproduces the excerpt fetched from the source feed above. Deep technical citations, independent peer reviews, and real-time follow-ups require live Gemini analysis or reading the original article.")
                appendLine()
                appendLine("Original Link: $source")
            }

            AiQuickAction.WHY_MATTERS -> buildString {
                appendLine("[Sample AI Preview — Enable Firebase for live Gemini]")
                appendLine()
                appendLine("Why This Matters:")
                appendLine("Developments in $topic can influence research priorities, markets, policy, and daily technology. This specific report — \"$headline\" — was published by ${article.sourceName}.")
                appendLine()
                appendLine("Read the source report to verify exact timelines, budgets, or benchmark figures: $source")
            }

            AiQuickAction.HOW_WORKS -> buildString {
                appendLine("[Sample AI Preview — Enable Firebase for live Gemini]")
                appendLine()
                appendLine("How It Works (Framework):")
                appendLine("1. Trigger: ${headline.take(120)}")
                appendLine("2. Core Mechanism: Read the original technical note in the source excerpt — \"${summary.take(160)}\".")
                appendLine("3. Verification Step: Connect Firebase AI Logic in AI Studio to unlock step-by-step live Gemini diagrams and custom explanations for this exact article.")
                appendLine()
                appendLine("Source: $source")
            }

            AiQuickAction.WHAT_NEXT -> buildString {
                appendLine("[Sample AI Preview — Enable Firebase for live Gemini]")
                appendLine()
                appendLine("Fact vs. Possible Next Steps:")
                appendLine("• Fact (from feed): \"$headline\" reported by ${article.sourceName}.")
                appendLine("• Prediction (uncertain): Follow-up testing, official agency/company briefings, or market reactions typically appear over days to months.")
                appendLine("• Reminder: Treat forecasts as possibilities, never guaranteed outcomes. Source: $source")
            }
        }
    }

    override suspend fun askQuestion(
        question: String,
        contextArticle: IntelligenceArticle?,
        style: AiQuickAction
    ): String {
        delay(450)
        return buildString {
            appendLine("[Sample AI Preview — Live Gemini requires Firebase in AI Studio]")
            appendLine()
            appendLine("Your question: \"$question\"")
            if (contextArticle != null) {
                appendLine("Attached update: \"${contextArticle.title}\" (${contextArticle.sourceName})")
                appendLine()
                appendLine("What the live feed actually states:")
                appendLine(contextArticle.summary.ifBlank { "Open the source link for the full report." })
                appendLine()
                appendLine("Source: ${contextArticle.sourceUrl}")
            } else {
                appendLine()
                appendLine("NOVA cannot generate live Gemini answers while Firebase is declined. You can still browse real-time Space, Science, AI, Finance, World Politics, and Business feeds across the app, or tap \"Read More\" to view verified original sources.")
            }
            appendLine()
            appendLine("Selected mode: ${style.label}. Enable Firebase setup to switch this button to live Gemini responses.")
        }
    }
}
