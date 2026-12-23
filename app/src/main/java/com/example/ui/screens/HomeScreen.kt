package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DataSourceBadge
import com.example.data.model.FeedStatus
import com.example.data.model.IntelligenceArticle
import com.example.data.model.NewsCategory
import com.example.data.model.PlanetEphemeris
import com.example.data.model.SpaceEventItem
import com.example.ui.components.ArticleCard
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.NovaPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatFullTimestamp
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaViolet
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    articles: List<IntelligenceArticle>,
    bookmarkIds: Set<String>,
    feedStatus: FeedStatus,
    spaceEvents: List<SpaceEventItem>,
    planets: List<PlanetEphemeris>,
    followedCategories: Set<NewsCategory>,
    onRefresh: () -> Unit,
    onBookmarkToggle: (IntelligenceArticle) -> Unit,
    onReadArticle: (IntelligenceArticle) -> Unit,
    onExplainAi: (IntelligenceArticle) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSpace: () -> Unit,
    onOpenDiscoverCategory: (NewsCategory) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val hour = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
    }
    val greeting = when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }
    val dateLine = remember(nowMillis) {
        SimpleDateFormat("EEE, MMM d • HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }

    val personalized = remember(articles, followedCategories) {
        val filtered = articles.filter { it.category in followedCategories }
        if (filtered.isNotEmpty()) filtered else articles
    }
    val bigDiscovery = remember(articles) {
        articles.firstOrNull { it.category == NewsCategory.SCIENCE || it.category == NewsCategory.SPACE }
            ?: articles.firstOrNull()
    }
    val breakingItems = remember(articles) {
        articles.filter { it.isBreaking }.ifEmpty { articles.take(3) }.take(4)
    }
    val top10 = remember(personalized) { personalized.take(10) }
    val scienceItems = remember(articles) { articles.filter { it.category == NewsCategory.SCIENCE }.take(4) }
    val aiItems = remember(articles) { articles.filter { it.category == NewsCategory.AI }.take(4) }
    val spaceItems = remember(articles) { articles.filter { it.category == NewsCategory.SPACE }.take(4) }
    val businessItems = remember(articles) {
        articles.filter { it.category == NewsCategory.BUSINESS || it.category == NewsCategory.FINANCE }.take(4)
    }
    val techItems = remember(articles) { articles.filter { it.category == NewsCategory.TECH }.take(4) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Command Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                NovaElectricBlue.copy(alpha = 0.16f),
                                NovaViolet.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "NOVA",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NovaCyan
                                )
                                NovaPillBadge(
                                    text = if (feedStatus.isRefreshing) "SYNCING" else "LIVE FEED",
                                    color = if (feedStatus.isRefreshing) NovaViolet else NovaEmerald
                                )
                            }
                            Text(
                                text = "$greeting • $dateLine",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenSearch,
                                modifier = Modifier.testTag("home_search_button")
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search NOVA", tint = MaterialTheme.colorScheme.onBackground)
                            }
                            IconButton(
                                onClick = onOpenBookmarks,
                                modifier = Modifier.testTag("home_bookmarks_button")
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = "Saved bookmarks", tint = MaterialTheme.colorScheme.onBackground)
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("home_settings_button")
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    }

                    // Daily Global Intelligence Summary Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, NovaCyan.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Public, contentDescription = null, tint = NovaCyan, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Daily Global Intelligence",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formatFullTimestamp(feedStatus.lastUpdatedMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    IconButton(
                                        onClick = onRefresh,
                                        enabled = !feedStatus.isRefreshing,
                                        modifier = Modifier.testTag("home_refresh_button")
                                    ) {
                                        if (feedStatus.isRefreshing) {
                                            CircularProgressIndicator(
                                                color = NovaCyan,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            Icon(Icons.Default.Refresh, contentDescription = "Refresh live feeds", tint = NovaCyan, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Your Daily Window to the Future. Tracking ${articles.size} live verified updates across science, space, AI, markets, startups & world affairs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                QuickStatPill("Live Items", "${articles.size}", NovaCyan, Modifier.weight(1f))
                                QuickStatPill("Space Events", "${spaceEvents.size}", NovaViolet, Modifier.weight(1f))
                                QuickStatPill("Planets", "${planets.size}", NovaEmerald, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Today's Big Discovery Hero Card
        if (bigDiscovery != null) {
            item {
                SectionHeader(
                    title = "Today's Big Discovery",
                    badgeText = bigDiscovery.category.shortLabel.uppercase(),
                    accentColor = NovaCyan
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onExplainAi(bigDiscovery) }
                        .testTag("big_discovery_card")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_cosmos),
                        contentDescription = "Today's big discovery background",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF050814).copy(alpha = 0.25f),
                                        Color(0xFF050814).copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            NovaPillBadge(text = bigDiscovery.sourceName, color = NovaCyan)
                            NovaPillBadge(text = DataSourceBadge.LIVE_API.label, color = NovaEmerald)
                        }
                        Text(
                            text = bigDiscovery.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = bigDiscovery.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD6E4FF),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NovaCyan, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Tap to Explain with NOVA AI",
                                style = MaterialTheme.typography.labelLarge,
                                color = NovaCyan
                            )
                        }
                    }
                }
            }
        }

        // Loading / Error feedback when empty
        if (articles.isEmpty()) {
            item {
                EmptyOrErrorCard(
                    title = if (feedStatus.isRefreshing) "Scanning Live Intelligence Feeds" else "Offline / No Cached News Yet",
                    message = feedStatus.errorMessage
                        ?: "Connecting to Spaceflight News, NASA RSS, ScienceDaily, arXiv, Hacker News, BBC & Economic Times...",
                    isLoading = feedStatus.isRefreshing,
                    onRetry = onRefresh
                )
            }
        }

        // What Is Happening in the World? (Breaking & World Strip)
        if (breakingItems.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "What Is Happening in the World?",
                    subtitle = "Breaking global & space dispatches",
                    badgeText = "BREAKING",
                    accentColor = NovaRose,
                    actionLabel = "All",
                    onActionClick = { onOpenDiscoverCategory(NewsCategory.POLITICS) }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(breakingItems, key = { "brk_${it.id}" }) { item ->
                        CompactHeadlineCard(
                            article = item,
                            accent = NovaRose,
                            onClick = { onExplainAi(item) }
                        )
                    }
                }
            }
        }

        // Today's Space Events Strip
        if (spaceEvents.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Today's Space Events",
                    subtitle = "Calculated astronomical calendar & eclipses",
                    accentColor = NovaCyan,
                    actionLabel = "Space Hub",
                    onActionClick = onOpenSpace
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(spaceEvents.take(5), key = { it.id }) { event ->
                        Surface(
                            modifier = Modifier
                                .width(230.dp)
                                .clickable(onClick = onOpenSpace),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, NovaCyan.copy(alpha = 0.28f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = NovaCyan, modifier = Modifier.size(14.dp))
                                    NovaPillBadge(text = event.badge.label, color = NovaViolet)
                                }
                                Text(event.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(event.dateLabel, style = MaterialTheme.typography.labelMedium, color = NovaCyan)
                                Text(event.visibility, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // Quick Category Discovery Chips
        item {
            SectionHeader(
                title = "Explore Intelligence Beats",
                accentColor = NovaElectricBlue
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(NewsCategory.entries) { cat ->
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onOpenDiscoverCategory(cat) },
                        shape = RoundedCornerShape(14.dp),
                        color = cat.accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, cat.accent.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(cat.accent))
                            Text(cat.label, style = MaterialTheme.typography.labelLarge, color = cat.accent)
                        }
                    }
                }
            }
        }

        // Category Spotlights: Science, AI, Space, Business, Tech
        if (scienceItems.isNotEmpty()) {
            item {
                SpotlightRow(
                    title = "Today's Scientific Discoveries",
                    items = scienceItems,
                    accent = NewsCategory.SCIENCE.accent,
                    onSeeAll = { onOpenDiscoverCategory(NewsCategory.SCIENCE) },
                    onItemClick = onExplainAi
                )
            }
        }
        if (aiItems.isNotEmpty()) {
            item {
                SpotlightRow(
                    title = "Latest AI Inventions",
                    items = aiItems,
                    accent = NewsCategory.AI.accent,
                    onSeeAll = { onOpenDiscoverCategory(NewsCategory.AI) },
                    onItemClick = onExplainAi
                )
            }
        }
        if (spaceItems.isNotEmpty()) {
            item {
                SpotlightRow(
                    title = "Space & Astronomy Updates",
                    items = spaceItems,
                    accent = NewsCategory.SPACE.accent,
                    onSeeAll = onOpenSpace,
                    onItemClick = onExplainAi
                )
            }
        }
        if (businessItems.isNotEmpty()) {
            item {
                SpotlightRow(
                    title = "Business & Economy Opportunities",
                    items = businessItems,
                    accent = NewsCategory.FINANCE.accent,
                    onSeeAll = { onOpenDiscoverCategory(NewsCategory.BUSINESS) },
                    onItemClick = onExplainAi
                )
            }
        }
        if (techItems.isNotEmpty()) {
            item {
                SpotlightRow(
                    title = "Trending Innovations & Tech",
                    items = techItems,
                    accent = NewsCategory.TECH.accent,
                    onSeeAll = { onOpenDiscoverCategory(NewsCategory.TECH) },
                    onItemClick = onExplainAi
                )
            }
        }

        // Top 10 Important Updates of the Day
        if (top10.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Top 10 Updates of the Day",
                    subtitle = "Personalized by your followed categories",
                    badgeText = "LIVE",
                    accentColor = NovaEmerald
                )
            }
            itemsIndexed(top10, key = { _, art -> "top10_${art.id}" }) { index, article ->
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                    ) {
                        Text(
                            text = String.format("%02d", index + 1),
                            style = MaterialTheme.typography.labelMedium,
                            color = NovaCyan
                        )
                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = NovaCyan, modifier = Modifier.size(13.dp))
                        Text(
                            text = article.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ArticleCard(
                        article = article,
                        isBookmarked = bookmarkIds.contains(article.id),
                        onBookmarkToggle = { onBookmarkToggle(article) },
                        onReadMore = { onReadArticle(article) },
                        onExplainAi = { onExplainAi(article) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickStatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun CompactHeadlineCard(
    article: IntelligenceArticle,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(245.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                NovaPillBadge(text = article.category.shortLabel.uppercase(), color = accent)
                Text(article.sourceName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
                Text("Explain with NOVA AI", style = MaterialTheme.typography.labelSmall, color = accent)
            }
        }
    }
}

@Composable
private fun SpotlightRow(
    title: String,
    items: List<IntelligenceArticle>,
    accent: Color,
    onSeeAll: () -> Unit,
    onItemClick: (IntelligenceArticle) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionHeader(title = title, accentColor = accent, actionLabel = "Explore", onActionClick = onSeeAll)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { "spot_${it.id}" }) { item ->
                CompactHeadlineCard(article = item, accent = accent, onClick = { onItemClick(item) })
            }
        }
    }
}
