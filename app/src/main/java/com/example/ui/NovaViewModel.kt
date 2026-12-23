package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.NovaApplication
import com.example.data.curated.NovaReferenceContent
import com.example.data.local.ReadHistoryEntity
import com.example.data.model.AiChatMessage
import com.example.data.model.AiQuickAction
import com.example.data.model.CryptoQuote
import com.example.data.model.FeedStatus
import com.example.data.model.IntelligenceArticle
import com.example.data.model.MacroIndicator
import com.example.data.model.NewsCategory
import com.example.data.model.PlanetEphemeris
import com.example.data.model.SpaceAgencyProfile
import com.example.data.model.SpaceEventItem
import com.example.data.model.SpaceMission
import com.example.data.model.UserSettings
import com.example.notifications.NovaNotificationScheduler
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class NovaViewModel(
    private val app: NovaApplication,
    val currentUserId: String
) : ViewModel() {

    private val dataRepo = app.dataRepository
    private val prefsRepo = app.preferencesRepository
    private val aiRepo = app.aiRepository
    private val firestoreRepo = app.firestoreRepository

    private val _cloudSyncError = MutableStateFlow<String?>(null)
    val cloudSyncError: StateFlow<String?> = _cloudSyncError.asStateFlow()

    val settings: StateFlow<UserSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val articles: StateFlow<List<IntelligenceArticle>> = dataRepo.cachedArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<IntelligenceArticle>> =
        firestoreRepo.observeBookmarks()
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                _cloudSyncError.value = (fsError ?: error).localizedMessage ?: "Bookmark sync error"
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkIds: StateFlow<Set<String>> =
        bookmarks.combine(MutableStateFlow(Unit)) { list, _ -> list.map { it.id }.toSet() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val readHistory: StateFlow<List<ReadHistoryEntity>> =
        firestoreRepo.observeHistory()
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                _cloudSyncError.value = (fsError ?: error).localizedMessage ?: "History sync error"
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feedStatus: StateFlow<FeedStatus> = dataRepo.feedStatus
    val missions: StateFlow<List<SpaceMission>> = dataRepo.missions
    val agencyFeed: StateFlow<Map<String, List<IntelligenceArticle>>> = dataRepo.agencyFeed
    val cryptoQuotes: StateFlow<List<CryptoQuote>> = dataRepo.cryptoQuotes
    val macroIndicators: StateFlow<List<MacroIndicator>> = dataRepo.macroIndicators
    val nasaGallery: StateFlow<List<String>> = dataRepo.nasaGallery

    val isLiveGeminiConnected: Boolean = aiRepo.isLiveGeminiConnected

    val planets: StateFlow<List<PlanetEphemeris>> = settings
        .combine(feedStatus) { s, _ ->
            dataRepo.computePlanets(s.observerCity, s.observerLat)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            dataRepo.computePlanets("New Delhi, IN", 28.6139)
        )

    val spaceEvents: List<SpaceEventItem> = dataRepo.upcomingSpaceEvents()
    val agencies: List<SpaceAgencyProfile> = dataRepo.getAgencyProfiles()

    private val _selectedDiscoverCategory = MutableStateFlow<NewsCategory?>(null)
    val selectedDiscoverCategory: StateFlow<NewsCategory?> = _selectedDiscoverCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(
        listOf(
            AiChatMessage(
                id = "welcome",
                isUser = false,
                text = "Welcome to NOVA AI — powered by live Gemini via Firebase AI Logic.\n\nTap \"Explain AI\" on any live story, choose a quick mode below (including Hinglish & ELI10), or ask any question about science, space, finance, startups, or world affairs.",
                actionLabel = "Gemini Live"
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiContextArticle = MutableStateFlow<IntelligenceArticle?>(null)
    val aiContextArticle: StateFlow<IntelligenceArticle?> = _aiContextArticle.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _selectedPlanetId = MutableStateFlow<String?>(null)
    val selectedPlanetId: StateFlow<String?> = _selectedPlanetId.asStateFlow()

    private val _selectedAgencyId = MutableStateFlow<String?>("nasa")
    val selectedAgencyId: StateFlow<String?> = _selectedAgencyId.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            dataRepo.refreshAll()
        }
    }

    fun selectDiscoverCategory(category: NewsCategory?) {
        _selectedDiscoverCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleBookmark(article: IntelligenceArticle) {
        val isSaved = bookmarkIds.value.contains(article.id)
        viewModelScope.launch {
            // Mirror locally in Room for instant offline cache + sync to Firestore
            dataRepo.toggleBookmark(article, isSaved)
            val res = if (isSaved) {
                firestoreRepo.removeBookmark(article.id)
            } else {
                firestoreRepo.saveBookmark(article)
            }
            res.onFailure { e ->
                _cloudSyncError.value = e.localizedMessage ?: "Failed to sync bookmark"
            }
        }
    }

    fun recordArticleRead(article: IntelligenceArticle) {
        viewModelScope.launch {
            dataRepo.recordRead(article)
            firestoreRepo.recordRead(article).onFailure { e ->
                _cloudSyncError.value = e.localizedMessage ?: "Failed to sync reading history"
            }
        }
    }

    fun clearReadHistory() {
        viewModelScope.launch {
            dataRepo.clearReadHistory()
            firestoreRepo.clearHistory().onFailure { e ->
                _cloudSyncError.value = e.localizedMessage ?: "Failed to clear cloud history"
            }
        }
    }

    fun selectPlanet(planetId: String?) {
        _selectedPlanetId.value = planetId
    }

    fun selectAgency(agencyId: String) {
        _selectedAgencyId.value = agencyId
        val agency = agencies.firstOrNull { it.id == agencyId } ?: return
        if (agencyFeed.value[agencyId].isNullOrEmpty()) {
            viewModelScope.launch {
                dataRepo.loadAgencyUpdates(agencyId, agency.queryKeyword)
            }
        }
    }

    fun attachArticleToAi(article: IntelligenceArticle, autoAction: AiQuickAction? = null) {
        _aiContextArticle.value = article
        val chosen = autoAction ?: settings.value.defaultAiStyle
        runAiQuickAction(chosen, article)
    }

    fun clearAiContext() {
        _aiContextArticle.value = null
    }

    fun runAiQuickAction(action: AiQuickAction, articleOverride: IntelligenceArticle? = null) {
        val target = articleOverride ?: _aiContextArticle.value
        val userText = if (target != null) {
            "${action.label}: ${target.title}"
        } else {
            "${action.label} — Daily Global Summary"
        }
        appendUserMessage(userText, action.label)
        viewModelScope.launch {
            _isAiThinking.value = true
            try {
                val reply = if (target != null) {
                    aiRepo.explainArticle(target, action)
                } else {
                    val top = articles.value.take(5).joinToString("\n") { "- ${it.title} (${it.sourceName}: ${it.sourceUrl})" }
                    aiRepo.askQuestion(
                        question = "Give a crisp ${action.label} briefing on today's top updates:\n${top.ifBlank { "No live headlines loaded yet." }}",
                        style = action
                    )
                }
                _aiMessages.value = _aiMessages.value + AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply,
                    sourceUrl = target?.sourceUrl,
                    sourceLabel = target?.sourceName,
                    actionLabel = "${action.label} • Gemini"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiMessages.value = _aiMessages.value + AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = "Error calling Gemini: ${e.localizedMessage ?: "Unknown AI error. Please retry."}",
                    actionLabel = "Error"
                )
            } finally {
                _isAiThinking.value = false
            }
        }
    }

    fun sendAiQuestion(question: String, style: AiQuickAction? = null) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return
        val chosenStyle = style ?: settings.value.defaultAiStyle
        val contextArt = _aiContextArticle.value
        appendUserMessage(trimmed, null)
        viewModelScope.launch {
            _isAiThinking.value = true
            try {
                val reply = aiRepo.askQuestion(trimmed, contextArt, chosenStyle)
                _aiMessages.value = _aiMessages.value + AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply,
                    sourceUrl = contextArt?.sourceUrl,
                    sourceLabel = contextArt?.sourceName,
                    actionLabel = "Gemini • ${chosenStyle.label}"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiMessages.value = _aiMessages.value + AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = "Error calling Gemini: ${e.localizedMessage ?: "Unknown AI error. Please retry."}",
                    actionLabel = "Error"
                )
            } finally {
                _isAiThinking.value = false
            }
        }
    }

    private fun appendUserMessage(text: String, actionLabel: String?) {
        _aiMessages.value = _aiMessages.value + AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = text,
            actionLabel = actionLabel
        )
    }

    private fun syncPrefsToCloud(updated: UserSettings) {
        viewModelScope.launch {
            firestoreRepo.syncPreferences(updated).onFailure { e ->
                _cloudSyncError.value = e.localizedMessage ?: "Failed to sync preferences"
            }
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDarkTheme(enabled)
            syncPrefsToCloud(settings.value.copy(darkTheme = enabled))
        }
    }

    fun setDefaultAiStyle(style: AiQuickAction) {
        viewModelScope.launch {
            prefsRepo.setDefaultAiStyle(style)
            syncPrefsToCloud(settings.value.copy(defaultAiStyle = style))
        }
    }

    fun toggleFollowedCategory(category: NewsCategory) {
        viewModelScope.launch {
            prefsRepo.toggleCategory(category)
            val current = settings.value.followedCategories.toMutableSet()
            if (current.contains(category) && current.size > 1) current.remove(category) else current.add(category)
            syncPrefsToCloud(settings.value.copy(followedCategories = current))
        }
    }

    fun setNotificationToggle(context: Context, key: String, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setNotificationToggle(key, enabled)
            val updated = settings.value.copy(
                morningBriefingEnabled = if (key == "morning") enabled else settings.value.morningBriefingEnabled,
                eveningSummaryEnabled = if (key == "evening") enabled else settings.value.eveningSummaryEnabled
            )
            NovaNotificationScheduler.syncSchedules(context, updated)
            syncPrefsToCloud(updated)
        }
    }

    fun setMorningTime(context: Context, hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.setMorningTime(hour, minute)
            val updated = settings.value.copy(morningHour = hour, morningMinute = minute)
            NovaNotificationScheduler.syncSchedules(context, updated)
            syncPrefsToCloud(updated)
        }
    }

    fun setEveningTime(context: Context, hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.setEveningTime(hour, minute)
            val updated = settings.value.copy(eveningHour = hour, eveningMinute = minute)
            NovaNotificationScheduler.syncSchedules(context, updated)
            syncPrefsToCloud(updated)
        }
    }

    fun setObserverLocation(city: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            prefsRepo.setObserverLocation(city, lat, lon)
            syncPrefsToCloud(settings.value.copy(observerCity = city, observerLat = lat, observerLon = lon))
        }
    }

    fun searchAll(query: String): SearchResults {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return SearchResults()
        return SearchResults(
            articles = articles.value.filter {
                it.title.lowercase().contains(q) ||
                    it.summary.lowercase().contains(q) ||
                    it.sourceName.lowercase().contains(q) ||
                    it.category.label.lowercase().contains(q) ||
                    (it.agencyTag?.lowercase()?.contains(q) == true)
            },
            missions = missions.value.filter {
                it.name.lowercase().contains(q) ||
                    it.agency.lowercase().contains(q) ||
                    it.vehicle.lowercase().contains(q)
            },
            planets = planets.value.filter {
                it.name.lowercase().contains(q) || it.constellation.lowercase().contains(q)
            },
            agencies = agencies.filter {
                it.name.lowercase().contains(q) || it.fullName.lowercase().contains(q)
            },
            ideas = NovaReferenceContent.startupIdeas.filter {
                it.title.lowercase().contains(q) || it.sector.lowercase().contains(q)
            },
            futureTech = NovaReferenceContent.futureTechBriefs.filter {
                it.title.lowercase().contains(q) || it.whatIsIt.lowercase().contains(q)
            }
        )
    }

    companion object {
        fun factory(app: NovaApplication, userId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NovaViewModel(app = app, currentUserId = userId)
            }
        }
    }
}

data class SearchResults(
    val articles: List<IntelligenceArticle> = emptyList(),
    val missions: List<SpaceMission> = emptyList(),
    val planets: List<PlanetEphemeris> = emptyList(),
    val agencies: List<SpaceAgencyProfile> = emptyList(),
    val ideas: List<com.example.data.model.StartupIdea> = emptyList(),
    val futureTech: List<com.example.data.model.FutureTechBrief> = emptyList()
) {
    val isEmpty: Boolean
        get() = articles.isEmpty() && missions.isEmpty() && planets.isEmpty() &&
            agencies.isEmpty() && ideas.isEmpty() && futureTech.isEmpty()
}
