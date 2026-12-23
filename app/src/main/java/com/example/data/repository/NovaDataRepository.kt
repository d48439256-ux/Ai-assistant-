package com.example.data.repository

import com.example.data.astronomy.AstronomyEngine
import com.example.data.curated.NovaReferenceContent
import com.example.data.local.NovaArticleDao
import com.example.data.local.ReadHistoryEntity
import com.example.data.local.toBookmarkEntity
import com.example.data.local.toCachedEntity
import com.example.data.local.toDomain
import com.example.data.model.CryptoQuote
import com.example.data.model.FeedStatus
import com.example.data.model.IntelligenceArticle
import com.example.data.model.MacroIndicator
import com.example.data.model.NewsCategory
import com.example.data.model.PlanetEphemeris
import com.example.data.model.SpaceEventItem
import com.example.data.model.SpaceMission
import com.example.data.remote.NovaNetworkClient
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class NovaDataRepository(
    private val dao: NovaArticleDao,
    private val network: NovaNetworkClient = NovaNetworkClient()
) {
    private val _feedStatus = MutableStateFlow(FeedStatus())
    val feedStatus: StateFlow<FeedStatus> = _feedStatus.asStateFlow()

    private val _missions = MutableStateFlow<List<SpaceMission>>(emptyList())
    val missions: StateFlow<List<SpaceMission>> = _missions.asStateFlow()

    private val _agencyFeed = MutableStateFlow<Map<String, List<IntelligenceArticle>>>(emptyMap())
    val agencyFeed: StateFlow<Map<String, List<IntelligenceArticle>>> = _agencyFeed.asStateFlow()

    private val _cryptoQuotes = MutableStateFlow<List<CryptoQuote>>(emptyList())
    val cryptoQuotes: StateFlow<List<CryptoQuote>> = _cryptoQuotes.asStateFlow()

    private val _macroIndicators = MutableStateFlow<List<MacroIndicator>>(emptyList())
    val macroIndicators: StateFlow<List<MacroIndicator>> = _macroIndicators.asStateFlow()

    private val _nasaGallery = MutableStateFlow<List<String>>(emptyList())
    val nasaGallery: StateFlow<List<String>> = _nasaGallery.asStateFlow()

    val cachedArticles: Flow<List<IntelligenceArticle>> =
        dao.observeAllCached().map { list -> list.map { it.toDomain() } }

    val bookmarks: Flow<List<IntelligenceArticle>> =
        dao.observeBookmarks().map { list -> list.map { it.toDomain() } }

    val bookmarkIds: Flow<Set<String>> =
        dao.observeBookmarks().map { list -> list.map { it.id }.toSet() }

    val readHistory: Flow<List<ReadHistoryEntity>> = dao.observeReadHistory()

    fun computePlanets(observerCity: String, observerLat: Double): List<PlanetEphemeris> =
        AstronomyEngine.computeAllPlanets(
            nowMillis = System.currentTimeMillis(),
            observerCity = observerCity,
            observerLat = observerLat
        )

    fun upcomingSpaceEvents(): List<SpaceEventItem> =
        AstronomyEngine.getUpcomingSpaceEvents(System.currentTimeMillis())

    suspend fun refreshAll() = coroutineScope {
        _feedStatus.value = _feedStatus.value.copy(isRefreshing = true, errorMessage = null)
        val statuses = mutableMapOf<String, String>()
        val collected = mutableListOf<IntelligenceArticle>()

        val spaceJob = async {
            runCatching { network.fetchSpaceflightNews(limit = 18) }
                .onSuccess { statuses["Spaceflight News"] = "Live (${it.size})" }
                .onFailure { statuses["Spaceflight News"] = "Offline / Retry" }
                .getOrDefault(emptyList())
        }
        val nasaRssJob = async {
            runCatching {
                network.fetchRssCategory(
                    feedUrl = "https://www.nasa.gov/news-release/feed/",
                    sourceName = "NASA Official",
                    category = NewsCategory.SPACE,
                    limit = 6,
                    markFirstBreaking = true
                )
            }.onSuccess { statuses["NASA RSS"] = "Live (${it.size})" }
                .onFailure { statuses["NASA RSS"] = "Unavailable" }
                .getOrDefault(emptyList())
        }
        val scienceJob = async {
            runCatching {
                network.fetchRssCategory(
                    feedUrl = "https://www.sciencedaily.com/rss/top/science.xml",
                    sourceName = "ScienceDaily",
                    category = NewsCategory.SCIENCE,
                    limit = 8
                )
            }.onSuccess { statuses["ScienceDaily"] = "Live (${it.size})" }
                .onFailure { statuses["ScienceDaily"] = "Unavailable" }
                .getOrDefault(emptyList())
        }
        val arxivJob = async {
            runCatching { network.fetchArxivPapers(maxResults = 8) }
                .onSuccess { statuses["arXiv Papers"] = "Live (${it.size})" }
                .onFailure { statuses["arXiv Papers"] = "Unavailable" }
                .getOrDefault(emptyList())
        }
        val hnJob = async {
            runCatching { network.fetchHackerNewsTop(count = 10) }
                .onSuccess { statuses["Hacker News"] = "Live (${it.size})" }
                .onFailure { statuses["Hacker News"] = "Unavailable" }
                .getOrDefault(emptyList())
        }
        val aiRssJob = async {
            runCatching {
                network.fetchRssCategory(
                    feedUrl = "https://techcrunch.com/category/artificial-intelligence/feed/",
                    sourceName = "TechCrunch AI",
                    category = NewsCategory.AI,
                    limit = 6
                )
            }.onSuccess { statuses["TechCrunch AI"] = "Live (${it.size})" }
                .onFailure { statuses["TechCrunch AI"] = "Unavailable" }
                .getOrDefault(emptyList())
        }
        val startupRssJob = async {
            runCatching {
                network.fetchRssCategory(
                    feedUrl = "https://techcrunch.com/category/startups/feed/",
                    sourceName = "TechCrunch Startups",
                    category = NewsCategory.BUSINESS,
                    limit = 6
                )
            }.onSuccess { statuses["Startups RSS"] = "Live (${it.size})" }
                .onFailure { statuses["Startups RSS"] = "Unavailable" }
                .getOrDefault(emptyList())
        }
        val financeRssJob = async {
            runCatching {
                network.fetchRssCategory(
                    feedUrl = "https://feeds.bbci.co.uk/news/business/rss.xml",
                    sourceName = "BBC Business",
                    category = NewsCategory.FINANCE,
                    limit = 8
                )
            }.onSuccess { statuses["BBC Business"] = "Live (${it.size})" }
                .onFailure { statuses["BBC Business"] = "Unavailable" }
                .getOrDefault(emptyList())
        }
        val indiaEconJob = async {
            runCatching {
                network.fetchRssCategory(
                    feedUrl = "https://economictimes.indiatimes.com/news/economy/rssfeeds/1373380680.cms",
                    sourceName = "Economic Times India",
                    category = NewsCategory.FINANCE,
                    limit = 6
                )
            }.onSuccess { statuses["India Economy"] = "Live (${it.size})" }
                .onFailure { statuses["India Economy"] = "Unavailable" }
                .getOrDefault(emptyList())
        }
        val politicsJob = async {
            runCatching {
                network.fetchRssCategory(
                    feedUrl = "https://feeds.bbci.co.uk/news/world/rss.xml",
                    sourceName = "BBC World",
                    category = NewsCategory.POLITICS,
                    limit = 8,
                    markFirstBreaking = true
                )
            }.onSuccess { statuses["BBC World"] = "Live (${it.size})" }
                .onFailure { statuses["BBC World"] = "Unavailable" }
                .getOrDefault(emptyList())
        }
        val launchesJob = async {
            runCatching { network.fetchUpcomingLaunches(limit = 12) }
                .onSuccess {
                    _missions.value = it
                    statuses["Launch Library 2"] = "Live (${it.size})"
                }
                .onFailure { statuses["Launch Library 2"] = "Unavailable" }
        }
        val cryptoJob = async {
            runCatching { network.fetchCryptoQuotes() }
                .onSuccess {
                    _cryptoQuotes.value = it
                    statuses["CoinGecko"] = "Live (${it.size})"
                }
                .onFailure { statuses["CoinGecko"] = "Unavailable" }
        }
        val macroJob = async {
            runCatching { network.fetchWorldBankMacro() }
                .onSuccess {
                    _macroIndicators.value = it
                    statuses["World Bank"] = "Live (${it.size})"
                }
                .onFailure { statuses["World Bank"] = "Unavailable" }
        }
        val nasaImgJob = async {
            runCatching { network.fetchNasaImages("space telescope nebula") }
                .onSuccess { _nasaGallery.value = it }
        }

        collected.addAll(spaceJob.await())
        collected.addAll(nasaRssJob.await())
        collected.addAll(scienceJob.await())
        collected.addAll(arxivJob.await())
        collected.addAll(hnJob.await())
        collected.addAll(aiRssJob.await())
        collected.addAll(startupRssJob.await())
        collected.addAll(financeRssJob.await())
        collected.addAll(indiaEconJob.await())
        collected.addAll(politicsJob.await())
        launchesJob.await()
        cryptoJob.await()
        macroJob.await()
        nasaImgJob.await()

        val unique = collected.distinctBy { it.id }
        if (unique.isNotEmpty()) {
            dao.upsertArticles(unique.map { it.toCachedEntity() })
            // Retain last 7 days of cached articles for offline use
            dao.pruneOlderThan(System.currentTimeMillis() - 7 * 86_400_000L)
            _feedStatus.value = FeedStatus(
                isRefreshing = false,
                lastUpdatedMillis = System.currentTimeMillis(),
                errorMessage = null,
                sourceStatuses = statuses
            )
        } else {
            _feedStatus.value = FeedStatus(
                isRefreshing = false,
                lastUpdatedMillis = _feedStatus.value.lastUpdatedMillis,
                errorMessage = "Could not reach live feeds. Showing offline cached intelligence if available.",
                sourceStatuses = statuses
            )
        }
    }

    suspend fun loadAgencyUpdates(agencyId: String, keyword: String) {
        val updates = runCatching {
            network.fetchSpaceflightNews(limit = 8, search = keyword)
        }.getOrDefault(emptyList())
        if (updates.isNotEmpty()) {
            _agencyFeed.value = _agencyFeed.value.toMutableMap().apply {
                put(agencyId, updates)
            }
        }
    }

    suspend fun toggleBookmark(article: IntelligenceArticle, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(article.id)
        } else {
            dao.insertBookmark(article.toBookmarkEntity())
        }
    }

    suspend fun recordRead(article: IntelligenceArticle) {
        dao.insertReadHistory(
            ReadHistoryEntity(
                articleId = article.id,
                title = article.title,
                category = article.category.name,
                sourceName = article.sourceName,
                sourceUrl = article.sourceUrl
            )
        )
    }

    suspend fun clearReadHistory() = dao.clearReadHistory()

    fun getAgencyProfiles() = NovaReferenceContent.spaceAgencies
}
