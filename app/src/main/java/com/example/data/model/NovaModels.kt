package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CatAI
import com.example.ui.theme.CatBreaking
import com.example.ui.theme.CatBusiness
import com.example.ui.theme.CatFinance
import com.example.ui.theme.CatPolitics
import com.example.ui.theme.CatScience
import com.example.ui.theme.CatSpace
import com.example.ui.theme.CatTech

enum class NewsCategory(
    val label: String,
    val shortLabel: String,
    val accent: Color
) {
    BREAKING("Breaking", "Breaking", CatBreaking),
    SCIENCE("Science", "Science", CatScience),
    AI("AI & ML", "AI", CatAI),
    SPACE("Space", "Space", CatSpace),
    FINANCE("Finance", "Finance", CatFinance),
    BUSINESS("Business", "Business", CatBusiness),
    POLITICS("World Politics", "Politics", CatPolitics),
    TECH("Technology", "Tech", CatTech)
}

enum class DataSourceBadge(val label: String) {
    LIVE_API("LIVE"),
    RSS_FEED("RSS LIVE"),
    CALCULATED("CALCULATED"),
    PREDICTED("PREDICTED"),
    VERIFIED_REF("VERIFIED GUIDE"),
    SAMPLE_AI("SAMPLE AI"),
    CACHED("OFFLINE CACHE")
}

data class IntelligenceArticle(
    val id: String,
    val title: String,
    val summary: String,
    val category: NewsCategory,
    val sourceName: String,
    val sourceUrl: String,
    val publishedAtMillis: Long,
    val imageUrl: String? = null,
    val agencyTag: String? = null,
    val badge: DataSourceBadge = DataSourceBadge.LIVE_API,
    val isBreaking: Boolean = false
)

data class SpaceMission(
    val id: String,
    val name: String,
    val agency: String,
    val vehicle: String,
    val launchPad: String,
    val netTimestampMillis: Long?,
    val netLabel: String,
    val status: String,
    val missionType: String,
    val description: String,
    val imageUrl: String? = null,
    val infoUrl: String? = null,
    val isConfirmed: Boolean = true
)

data class SpaceAgencyProfile(
    val id: String,
    val name: String,
    val fullName: String,
    val country: String,
    val founded: String,
    val officialUrl: String,
    val queryKeyword: String,
    val activeProjects: List<String>,
    val testingTech: List<String>,
    val upcomingMissions: List<String>,
    val recentDiscoveries: List<String>,
    val futureGoals: List<String>,
    val behindTheMissionTitle: String,
    val behindTheMissionSteps: List<String>,
    val verificationNote: String
)

data class PlanetEphemeris(
    val id: String,
    val name: String,
    val subtitle: String,
    val colorHex: Long,
    val radiusKm: Double,
    val distanceFromEarthAu: Double,
    val distanceFromEarthMillionKm: Double,
    val distanceFromSunAu: Double,
    val rightAscensionHours: Double,
    val declinationDegrees: Double,
    val eclipticLongitudeDeg: Double,
    val elongationDeg: Double,
    val illuminationPercent: Int,
    val apparentMagnitude: Double,
    val constellation: String,
    val isRetrograde: Boolean,
    val visibilityStatus: String,
    val skyDirection: String,
    val nextOppositionOrGreatestElong: String,
    val nextConjunction: String,
    val retrogradeWindow: String,
    val highlights: List<String>,
    val isDwarfPlanet: Boolean = false,
    val computedAtMillis: Long = System.currentTimeMillis()
)

data class SpaceEventItem(
    val id: String,
    val title: String,
    val category: String,
    val dateLabel: String,
    val sortTimestampMillis: Long,
    val description: String,
    val visibility: String,
    val badge: DataSourceBadge
)

data class CryptoQuote(
    val id: String,
    val symbol: String,
    val name: String,
    val priceUsd: Double,
    val priceInr: Double,
    val change24hPercent: Double,
    val updatedAtMillis: Long
)

data class MacroIndicator(
    val countryCode: String,
    val countryName: String,
    val indicatorName: String,
    val value: Double,
    val unit: String,
    val year: String,
    val source: String
)

data class FinancialTerm(
    val term: String,
    val simpleExplanation: String,
    val example: String
)

data class DailyLearningItem(
    val id: String,
    val topic: String,
    val category: NewsCategory,
    val title: String,
    val simpleExplanation: String,
    val whyItMatters: String,
    val realWorldExample: String,
    val funFact: String,
    val furtherReadingUrl: String
)

data class StartupIdea(
    val id: String,
    val title: String,
    val sector: String,
    val isLowBudget: Boolean,
    val isAiGeneratedIdea: Boolean = true,
    val concept: String,
    val problemSolved: String,
    val targetCustomers: String,
    val requiredSkills: List<String>,
    val startingBudget: String,
    val budgetAssumptions: String,
    val validationPlan: String,
    val mvpPlan: String,
    val revenueModels: List<String>,
    val challengesAndRisks: List<String>,
    val scalingStrategy: String
)

data class FutureTechBrief(
    val id: String,
    val title: String,
    val stage: String,
    val whatIsIt: String,
    val whoDevelopedIt: String,
    val howItWorks: String,
    val problemSolved: String,
    val futureImpact: String,
    val referenceUrl: String
)

enum class AiQuickAction(val label: String, val promptHint: String) {
    ELI10("Explain Like I'm 10", "Simple kid-friendly analogy"),
    HINGLISH("Explain in Hinglish", "Conversational Hindi + English"),
    DETAIL("Explain in Detail", "Deep structured breakdown"),
    WHY_MATTERS("Why Is This Important?", "Real-world stakes & impact"),
    HOW_WORKS("How Does It Work?", "Step-by-step mechanics"),
    WHAT_NEXT("What Could Happen Next?", "Facts separated from predictions")
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val sourceUrl: String? = null,
    val sourceLabel: String? = null,
    val actionLabel: String? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class UserSettings(
    val darkTheme: Boolean = true,
    val defaultAiStyle: AiQuickAction = AiQuickAction.HINGLISH,
    val followedCategories: Set<NewsCategory> = NewsCategory.entries.toSet(),
    val morningBriefingEnabled: Boolean = true,
    val morningHour: Int = 8,
    val morningMinute: Int = 0,
    val breakingUpdatesEnabled: Boolean = true,
    val spaceEventsEnabled: Boolean = true,
    val aiTechEnabled: Boolean = true,
    val startupIdeaEnabled: Boolean = false,
    val eveningSummaryEnabled: Boolean = true,
    val eveningHour: Int = 20,
    val eveningMinute: Int = 30,
    val observerCity: String = "New Delhi, IN",
    val observerLat: Double = 28.6139,
    val observerLon: Double = 77.2090
)

data class FeedStatus(
    val isRefreshing: Boolean = false,
    val lastUpdatedMillis: Long? = null,
    val errorMessage: String? = null,
    val sourceStatuses: Map<String, String> = emptyMap()
)
