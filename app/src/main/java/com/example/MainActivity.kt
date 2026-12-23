package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.firebase.signOutFromNova
import com.example.firebase.configureAppCheck
import com.example.ui.NovaViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.BusinessScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NovaAiScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpaceScreen
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
    DISCOVER("Discover", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_tab_discover"),
    SPACE("Space", Icons.Filled.RocketLaunch, Icons.Outlined.RocketLaunch, "nav_tab_space"),
    BUSINESS("Business", Icons.Filled.BusinessCenter, Icons.Outlined.BusinessCenter, "nav_tab_business"),
    NOVA_AI("NOVA AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tab_nova_ai")
}

private enum class OverlayRoute {
    NONE, SEARCH, BOOKMARKS, SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // REQUIRED: Configure App Check with launch intent before setContent, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    currentUser = auth.currentUser
                }
                Firebase.auth.addAuthStateListener(listener)
                onDispose { Firebase.auth.removeAuthStateListener(listener) }
            }

            if (currentUser == null) {
                NovaTheme(darkTheme = true) {
                    AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
                }
            } else {
                val uid = currentUser!!.uid
                val email = currentUser!!.email
                val app = application as NovaApplication
                key(uid) {
                    val viewModel: NovaViewModel = viewModel(
                        key = uid,
                        factory = NovaViewModel.factory(app = app, userId = uid)
                    )
                    val settings by viewModel.settings.collectAsStateWithLifecycle()
                    NovaTheme(darkTheme = settings.darkTheme) {
                        NovaAppRoot(viewModel = viewModel, userEmail = email)
                    }
                }
            }
        }
    }
}

@Composable
private fun NovaAppRoot(
    viewModel: NovaViewModel,
    userEmail: String?
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val articles by viewModel.articles.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarkIds by viewModel.bookmarkIds.collectAsStateWithLifecycle()
    val readHistory by viewModel.readHistory.collectAsStateWithLifecycle()
    val feedStatus by viewModel.feedStatus.collectAsStateWithLifecycle()
    val missions by viewModel.missions.collectAsStateWithLifecycle()
    val agencyFeed by viewModel.agencyFeed.collectAsStateWithLifecycle()
    val cryptoQuotes by viewModel.cryptoQuotes.collectAsStateWithLifecycle()
    val macroIndicators by viewModel.macroIndicators.collectAsStateWithLifecycle()
    val nasaGallery by viewModel.nasaGallery.collectAsStateWithLifecycle()
    val planets by viewModel.planets.collectAsStateWithLifecycle()
    val selectedDiscoverCat by viewModel.selectedDiscoverCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiContextArticle by viewModel.aiContextArticle.collectAsStateWithLifecycle()
    val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()
    val selectedPlanetId by viewModel.selectedPlanetId.collectAsStateWithLifecycle()
    val selectedAgencyId by viewModel.selectedAgencyId.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var overlay by rememberSaveable { mutableStateOf(OverlayRoute.NONE) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val openAiForArticle = { art: com.example.data.model.IntelligenceArticle ->
        viewModel.attachArticleToAi(art)
        overlay = OverlayRoute.NONE
        currentTab = MainTab.NOVA_AI
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (overlay != OverlayRoute.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                when (overlay) {
                    OverlayRoute.SEARCH -> SearchScreen(
                        query = searchQuery,
                        results = viewModel.searchAll(searchQuery),
                        bookmarkIds = bookmarkIds,
                        onQueryChange = viewModel::updateSearchQuery,
                        onBack = { overlay = OverlayRoute.NONE },
                        onBookmarkToggle = viewModel::toggleBookmark,
                        onReadArticle = viewModel::recordArticleRead,
                        onExplainAi = openAiForArticle,
                        onOpenPlanet = { planetId ->
                            viewModel.selectPlanet(planetId)
                            overlay = OverlayRoute.NONE
                            currentTab = MainTab.SPACE
                        },
                        onOpenAgency = { agencyId ->
                            viewModel.selectAgency(agencyId)
                            overlay = OverlayRoute.NONE
                            currentTab = MainTab.SPACE
                        }
                    )

                    OverlayRoute.BOOKMARKS -> BookmarksScreen(
                        bookmarks = bookmarks,
                        history = readHistory,
                        onBack = { overlay = OverlayRoute.NONE },
                        onBookmarkToggle = viewModel::toggleBookmark,
                        onReadArticle = viewModel::recordArticleRead,
                        onExplainAi = openAiForArticle,
                        onClearHistory = viewModel::clearReadHistory
                    )

                    OverlayRoute.SETTINGS -> SettingsScreen(
                        settings = settings,
                        feedStatus = feedStatus,
                        userEmail = userEmail,
                        onSignOut = {
                            signOutFromNova(credentialManager = credentialManager, scope = scope)
                        },
                        onBack = { overlay = OverlayRoute.NONE },
                        onSetDarkTheme = viewModel::setDarkTheme,
                        onSetAiStyle = viewModel::setDefaultAiStyle,
                        onToggleCategory = viewModel::toggleFollowedCategory,
                        onNotificationToggle = { key, enabled ->
                            viewModel.setNotificationToggle(context = context, key = key, enabled = enabled)
                        },
                        onMorningHourChange = { h ->
                            viewModel.setMorningTime(context = context, hour = h, minute = 0)
                        },
                        onEveningHourChange = { h ->
                            viewModel.setEveningTime(context = context, hour = h, minute = 30)
                        },
                        onSelectCity = viewModel::setObserverLocation
                    )

                    OverlayRoute.NONE -> Unit
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NovaCyan,
                                        selectedTextColor = NovaCyan,
                                        indicatorColor = NovaCyan.copy(alpha = 0.14f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = Color.White
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = NovaCyan,
                                        selectedTextColor = NovaCyan,
                                        indicatorColor = NovaCyan.copy(alpha = 0.14f)
                                    )
                                )
                            }
                        }
                    }

                    Crossfade(
                        targetState = currentTab,
                        modifier = Modifier.weight(1f),
                        label = "nova_tab_transition"
                    ) { tab ->
                        when (tab) {
                            MainTab.HOME -> HomeScreen(
                                articles = articles,
                                bookmarkIds = bookmarkIds,
                                feedStatus = feedStatus,
                                spaceEvents = viewModel.spaceEvents,
                                planets = planets,
                                followedCategories = settings.followedCategories,
                                onRefresh = viewModel::refreshAll,
                                onBookmarkToggle = viewModel::toggleBookmark,
                                onReadArticle = viewModel::recordArticleRead,
                                onExplainAi = openAiForArticle,
                                onOpenSearch = { overlay = OverlayRoute.SEARCH },
                                onOpenBookmarks = { overlay = OverlayRoute.BOOKMARKS },
                                onOpenSettings = { overlay = OverlayRoute.SETTINGS },
                                onOpenSpace = { currentTab = MainTab.SPACE },
                                onOpenDiscoverCategory = { cat ->
                                    viewModel.selectDiscoverCategory(cat)
                                    currentTab = MainTab.DISCOVER
                                }
                            )

                            MainTab.DISCOVER -> DiscoverScreen(
                                articles = articles,
                                bookmarkIds = bookmarkIds,
                                selectedCategory = selectedDiscoverCat,
                                cryptoQuotes = cryptoQuotes,
                                macroIndicators = macroIndicators,
                                isRefreshing = feedStatus.isRefreshing,
                                onSelectCategory = viewModel::selectDiscoverCategory,
                                onRefresh = viewModel::refreshAll,
                                onBookmarkToggle = viewModel::toggleBookmark,
                                onReadArticle = viewModel::recordArticleRead,
                                onExplainAi = openAiForArticle,
                                onOpenSearch = { overlay = OverlayRoute.SEARCH }
                            )

                            MainTab.SPACE -> SpaceScreen(
                                missions = missions,
                                planets = planets,
                                agencies = viewModel.agencies,
                                selectedAgencyId = selectedAgencyId,
                                agencyFeed = agencyFeed,
                                spaceEvents = viewModel.spaceEvents,
                                spaceArticles = articles.filter { it.category == com.example.data.model.NewsCategory.SPACE },
                                nasaGallery = nasaGallery,
                                bookmarkIds = bookmarkIds,
                                observerCity = settings.observerCity,
                                isRefreshing = feedStatus.isRefreshing,
                                selectedPlanetId = selectedPlanetId,
                                onSelectPlanet = viewModel::selectPlanet,
                                onSelectAgency = viewModel::selectAgency,
                                onRefresh = viewModel::refreshAll,
                                onBookmarkToggle = viewModel::toggleBookmark,
                                onReadArticle = viewModel::recordArticleRead,
                                onExplainAi = openAiForArticle
                            )

                            MainTab.BUSINESS -> BusinessScreen(
                                articles = articles,
                                bookmarkIds = bookmarkIds,
                                isRefreshing = feedStatus.isRefreshing,
                                onRefresh = viewModel::refreshAll,
                                onBookmarkToggle = viewModel::toggleBookmark,
                                onReadArticle = viewModel::recordArticleRead,
                                onExplainAi = openAiForArticle
                            )

                            MainTab.NOVA_AI -> NovaAiScreen(
                                messages = aiMessages,
                                contextArticle = aiContextArticle,
                                isThinking = isAiThinking,
                                isLiveGeminiConnected = viewModel.isLiveGeminiConnected,
                                onQuickAction = { viewModel.runAiQuickAction(it) },
                                onSendQuestion = { viewModel.sendAiQuestion(it) },
                                onClearContext = viewModel::clearAiContext
                            )
                        }
                    }
                }
            }
        }
    }
}
