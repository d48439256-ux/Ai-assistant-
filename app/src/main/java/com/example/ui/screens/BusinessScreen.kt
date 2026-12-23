package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curated.NovaReferenceContent
import com.example.data.model.DataSourceBadge
import com.example.data.model.IntelligenceArticle
import com.example.data.model.NewsCategory
import com.example.data.model.StartupIdea
import com.example.ui.components.ArticleCard
import com.example.ui.components.DataBadgeChip
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.NovaPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaViolet

@Composable
fun BusinessScreen(
    articles: List<IntelligenceArticle>,
    bookmarkIds: Set<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onBookmarkToggle: (IntelligenceArticle) -> Unit,
    onReadArticle: (IntelligenceArticle) -> Unit,
    onExplainAi: (IntelligenceArticle) -> Unit
) {
    var lowBudgetOnly by remember { mutableStateOf(false) }
    val ideaOfDay = remember { NovaReferenceContent.startupIdeaOfTheDay() }
    val ideaList = remember(lowBudgetOnly) {
        if (lowBudgetOnly) NovaReferenceContent.startupIdeas.filter { it.isLowBudget }
        else NovaReferenceContent.startupIdeas
    }
    val bizArticles = remember(articles) {
        articles.filter { it.category == NewsCategory.BUSINESS || it.category == NewsCategory.FINANCE }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("Business & Startups", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                Text("Indian & global startup ecosystem, funding & AI idea blueprints", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Startup Idea of the Day
        item {
            SectionHeader(
                title = "Startup Idea of the Day",
                subtitle = "Clearly labeled AI-generated business concept template",
                badgeText = "SAMPLE AI",
                accentColor = Color(0xFFF59E0B)
            )
            StartupIdeaCard(idea = ideaOfDay, highlighted = true)
        }

        // Filter toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChipButton(
                    label = "All Opportunities",
                    selected = !lowBudgetOnly,
                    onClick = { lowBudgetOnly = false },
                    modifier = Modifier.weight(1f).testTag("biz_filter_all")
                )
                FilterChipButton(
                    label = "Low-Budget Ideas",
                    selected = lowBudgetOnly,
                    onClick = { lowBudgetOnly = true },
                    modifier = Modifier.weight(1f).testTag("biz_filter_low_budget")
                )
            }
        }

        items(ideaList, key = { "idea_${it.id}" }) { idea ->
            if (idea.id != ideaOfDay.id || lowBudgetOnly) {
                StartupIdeaCard(idea = idea, highlighted = false)
            }
        }

        // Live Funding & Startup Ecosystem News
        item {
            SectionHeader(
                title = "Live Startup & Market News",
                subtitle = "Verified RSS from TechCrunch, BBC Business & Economic Times",
                badgeText = "LIVE",
                accentColor = NovaEmerald
            )
        }

        if (bizArticles.isEmpty()) {
            item {
                EmptyOrErrorCard(
                    title = if (isRefreshing) "Loading Startup & Economy Feeds..." else "No business feeds cached yet",
                    message = "Tap retry to pull live updates from TechCrunch Startups & Economic Times.",
                    isLoading = isRefreshing,
                    onRetry = onRefresh
                )
            }
        } else {
            items(bizArticles, key = { "biz_${it.id}" }) { art ->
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

@Composable
private fun FilterChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(48.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) NovaElectricBlue else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, if (selected) NovaCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StartupIdeaCard(idea: StartupIdea, highlighted: Boolean) {
    var expanded by remember { mutableStateOf(highlighted) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (highlighted) Color(0xFFF59E0B).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (highlighted) Icons.Default.Lightbulb else Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(18.dp)
                    )
                    NovaPillBadge(idea.sector, NovaCyan)
                }
                DataBadgeChip(DataSourceBadge.SAMPLE_AI)
            }
            Text(idea.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
            Text(idea.concept, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NovaPillBadge(idea.startingBudget, NovaEmerald)
                if (idea.isLowBudget) NovaPillBadge("LOW BUDGET", NovaViolet)
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(2.dp))
                IdeaSection("Problem Solved", idea.problemSolved)
                IdeaSection("Target Customers", idea.targetCustomers)
                IdeaSection("Required Skills", idea.requiredSkills.joinToString(" • "))
                IdeaSection("Budget Assumptions", idea.budgetAssumptions)
                IdeaSection("How to Validate", idea.validationPlan)
                IdeaSection("MVP Plan", idea.mvpPlan)
                IdeaSection("Revenue Models", idea.revenueModels.joinToString(" • "))
                IdeaSection("Challenges & Risks", idea.challengesAndRisks.joinToString(" • "))
                IdeaSection("Scaling Strategy", idea.scalingStrategy)
                Text(
                    "Disclaimer: AI-generated concept template — independently validate market demand, regulations, and costs.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text("Tap to view full 10-point blueprint →", style = MaterialTheme.typography.labelLarge, color = NovaCyan)
            }
        }
    }
}

@Composable
private fun IdeaSection(label: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = NovaCyan)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
