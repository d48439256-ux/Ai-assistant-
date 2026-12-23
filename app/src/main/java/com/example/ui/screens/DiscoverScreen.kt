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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curated.NovaReferenceContent
import com.example.data.model.CryptoQuote
import com.example.data.model.DataSourceBadge
import com.example.data.model.MacroIndicator
import com.example.data.model.NewsCategory
import com.example.data.model.IntelligenceArticle
import com.example.ui.components.ArticleCard
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.NovaPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaViolet
import java.text.NumberFormat
import java.util.Locale

private enum class DiscoverSection(val label: String) {
    ALL("All"),
    SCIENCE("Science"),
    AI_TECH("AI & Tech"),
    FINANCE("Finance"),
    POLITICS("Politics"),
    LEARNING("Daily Learn")
}

@Composable
fun DiscoverScreen(
    articles: List<IntelligenceArticle>,
    bookmarkIds: Set<String>,
    selectedCategory: NewsCategory?,
    cryptoQuotes: List<CryptoQuote>,
    macroIndicators: List<MacroIndicator>,
    isRefreshing: Boolean,
    onSelectCategory: (NewsCategory?) -> Unit,
    onRefresh: () -> Unit,
    onBookmarkToggle: (IntelligenceArticle) -> Unit,
    onReadArticle: (IntelligenceArticle) -> Unit,
    onExplainAi: (IntelligenceArticle) -> Unit,
    onOpenSearch: () -> Unit
) {
    var activeTab by remember(selectedCategory) {
        mutableStateOf(
            when (selectedCategory) {
                NewsCategory.SCIENCE -> DiscoverSection.SCIENCE
                NewsCategory.AI, NewsCategory.TECH -> DiscoverSection.AI_TECH
                NewsCategory.FINANCE -> DiscoverSection.FINANCE
                NewsCategory.POLITICS -> DiscoverSection.POLITICS
                else -> DiscoverSection.ALL
            }
        )
    }

    val context = LocalContext.current
    val filteredArticles = remember(articles, activeTab) {
        when (activeTab) {
            DiscoverSection.ALL -> articles
            DiscoverSection.SCIENCE -> articles.filter { it.category == NewsCategory.SCIENCE }
            DiscoverSection.AI_TECH -> articles.filter { it.category == NewsCategory.AI || it.category == NewsCategory.TECH }
            DiscoverSection.FINANCE -> articles.filter { it.category == NewsCategory.FINANCE }
            DiscoverSection.POLITICS -> articles.filter { it.category == NewsCategory.POLITICS }
            DiscoverSection.LEARNING -> emptyList()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Discover", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text("Science, AI, Finance, World Politics & Daily Learning", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("discover_search_button")) {
                    Icon(Icons.Default.Search, contentDescription = "Search all intelligence", tint = NovaCyan)
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(DiscoverSection.entries) { tab ->
                    val isSelected = activeTab == tab
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable {
                                activeTab = tab
                                onSelectCategory(
                                    when (tab) {
                                        DiscoverSection.SCIENCE -> NewsCategory.SCIENCE
                                        DiscoverSection.AI_TECH -> NewsCategory.AI
                                        DiscoverSection.FINANCE -> NewsCategory.FINANCE
                                        DiscoverSection.POLITICS -> NewsCategory.POLITICS
                                        else -> null
                                    }
                                )
                            }
                            .testTag("discover_tab_${tab.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) NovaElectricBlue else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) NovaCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Finance & Economy Live Telemetry (World Bank + CoinGecko + Simple Glossary)
        if (activeTab == DiscoverSection.FINANCE) {
            item {
                SectionHeader(
                    title = "Live Crypto Snapshot",
                    subtitle = "Source: CoinGecko Public API • Educational only",
                    badgeText = "LIVE",
                    accentColor = Color(0xFFF59E0B)
                )
                if (cryptoQuotes.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(cryptoQuotes, key = { it.id }) { q ->
                            val isPos = q.change24hPercent >= 0
                            val changeColor = if (isPos) NovaEmerald else NovaRose
                            Surface(
                                modifier = Modifier.width(168.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(q.symbol, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        NovaPillBadge(
                                            text = String.format(Locale.US, "%+.1f%%", q.change24hPercent),
                                            color = changeColor
                                        )
                                    }
                                    Text(
                                        text = "$${NumberFormat.getNumberInstance(Locale.US).format(q.priceUsd.toInt())}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = NovaCyan
                                    )
                                    Text(
                                        text = "₹${NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")).format(q.priceInr.toLong())}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (macroIndicators.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "World Bank Macro Indicators",
                        subtitle = "Official annual GDP growth & inflation (India, US, World)",
                        badgeText = "OFFICIAL",
                        accentColor = NovaElectricBlue
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        macroIndicators.take(6).forEach { m ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${m.countryName} • ${m.indicatorName}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text("${m.source} (${m.year})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = String.format(Locale.US, "%.2f%s", m.value, m.unit),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NovaEmerald
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Finance Terms Made Simple",
                    subtitle = "Educational glossary — not investment advice",
                    accentColor = Color(0xFFF59E0B)
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NovaReferenceContent.financialTerms.forEach { term ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(term.term, style = MaterialTheme.typography.titleSmall, color = Color(0xFFFBBF24))
                                Text(term.simpleExplanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                Text("Example: ${term.example}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // AI & Tech -> Future Technology Watch
        if (activeTab == DiscoverSection.AI_TECH) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_future_tech),
                        contentDescription = "Future Technology Watch banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(126.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF050814).copy(alpha = 0.9f), Color(0xFF050814).copy(alpha = 0.35f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        NovaPillBadge("FUTURE TECHNOLOGY WATCH", NovaViolet)
                        Text("Deep-dive emerging inventions", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("What • Who • How • Problem • Impact", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD6E4FF))
                    }
                }
            }
            items(NovaReferenceContent.futureTechBriefs, key = { it.id }) { tech ->
                Surface(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, NovaViolet.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            NovaPillBadge(tech.stage, NovaViolet)
                            NovaPillBadge(DataSourceBadge.VERIFIED_REF.label, NovaElectricBlue)
                        }
                        Text(tech.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        TechLine("1. What is it?", tech.whatIsIt)
                        TechLine("2. Who develops it?", tech.whoDevelopedIt)
                        TechLine("3. How it works?", tech.howItWorks)
                        TechLine("4. Problem solved?", tech.problemSolved)
                        TechLine("5. Future impact?", tech.futureImpact)
                        Text(
                            text = "Open Research Reference →",
                            style = MaterialTheme.typography.labelLarge,
                            color = NovaCyan,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { openExternalUrl(context, tech.referenceUrl) }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Politics Neutrality Notice
        if (activeTab == DiscoverSection.POLITICS) {
            item {
                Surface(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, NovaElectricBlue.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "Neutral Reporting Notice: World Politics aggregates international public feeds (BBC World, Economic Times) objectively without promoting any political party or ideology.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Science Hinglish Callout
        if (activeTab == DiscoverSection.SCIENCE) {
            item {
                Surface(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = NovaEmerald.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, NovaEmerald.copy(alpha = 0.35f))
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = NovaEmerald, modifier = Modifier.size(20.dp))
                        Text(
                            "Tap \"Explain AI\" on any science discovery to get a simple live Gemini Hinglish breakdown with real-world examples.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Learn Something New Every Day Deck
        if (activeTab == DiscoverSection.LEARNING) {
            item {
                SectionHeader(
                    title = "Learn Something New Every Day",
                    subtitle = "6 bite-sized beginner explainers across core domains",
                    badgeText = "DAILY DECK",
                    accentColor = NovaCyan
                )
            }
            items(NovaReferenceContent.dailyLearningDeck, key = { it.id }) { card ->
                Surface(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, card.category.accent.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = card.category.accent, modifier = Modifier.size(18.dp))
                            NovaPillBadge(card.topic.uppercase(), card.category.accent)
                        }
                        Text(card.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(card.simpleExplanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        TechLine("Why it matters", card.whyItMatters)
                        TechLine("Real-world example", card.realWorldExample)
                        TechLine("Interesting fact", card.funFact)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { openExternalUrl(context, card.furtherReadingUrl) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Further Reading", style = MaterialTheme.typography.labelLarge, color = NovaCyan)
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = NovaCyan, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        } else {
            if (filteredArticles.isEmpty()) {
                item {
                    EmptyOrErrorCard(
                        title = if (isRefreshing) "Loading ${activeTab.label}..." else "No articles yet in ${activeTab.label}",
                        message = "Tap retry to fetch the latest official feeds.",
                        isLoading = isRefreshing,
                        onRetry = onRefresh
                    )
                }
            } else {
                items(filteredArticles, key = { "disc_${it.id}" }) { art ->
                    ArticleCard(
                        article = art,
                        isBookmarked = bookmarkIds.contains(art.id),
                        onBookmarkToggle = { onBookmarkToggle(art) },
                        onReadMore = { onReadArticle(art) },
                        onExplainAi = { onExplainAi(art) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TechLine(label: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = NovaCyan)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
