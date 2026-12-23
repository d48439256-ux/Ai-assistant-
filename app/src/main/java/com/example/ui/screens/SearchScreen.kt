package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.IntelligenceArticle
import com.example.ui.SearchResults
import com.example.ui.components.ArticleCard
import com.example.ui.components.NovaPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaViolet

@Composable
fun SearchScreen(
    query: String,
    results: SearchResults,
    bookmarkIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onBookmarkToggle: (IntelligenceArticle) -> Unit,
    onReadArticle: (IntelligenceArticle) -> Unit,
    onExplainAi: (IntelligenceArticle) -> Unit,
    onOpenPlanet: (String) -> Unit,
    onOpenAgency: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val suggestions = listOf("ISRO", "Mars", "Quantum", "SpaceX", "AI", "India", "Saturn", "Solar", "NASA")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("search_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search news, missions, planets, startups...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NovaCyan) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .testTag("universal_search_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NovaCyan,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }

        if (query.isBlank()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Popular Intelligence Queries", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions) { chip ->
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onQueryChange(chip) },
                            shape = RoundedCornerShape(12.dp),
                            color = NovaCyan.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NovaCyan.copy(alpha = 0.35f))
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(chip, style = MaterialTheme.typography.labelLarge, color = NovaCyan)
                            }
                        }
                    }
                }
            }
        } else if (results.isEmpty) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("No matches for \"$query\"", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Text("Try searching broader topics like Space, AI, India, Mars, NASA, or Quantum.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (results.planets.isNotEmpty()) {
                    item { SectionHeader("Planets", accentColor = NovaCyan) }
                    items(results.planets, key = { "sp_${it.id}" }) { p ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clickable { onOpenPlanet(p.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(p.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${p.constellation} • ${p.visibilityStatus}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                NovaPillBadge("PLANET", NovaCyan)
                            }
                        }
                    }
                }

                if (results.agencies.isNotEmpty()) {
                    item { SectionHeader("Space Agencies", accentColor = NovaViolet) }
                    items(results.agencies, key = { "sa_${it.id}" }) { ag ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clickable { onOpenAgency(ag.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ag.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(ag.fullName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                NovaPillBadge("AGENCY", NovaViolet)
                            }
                        }
                    }
                }

                if (results.missions.isNotEmpty()) {
                    item { SectionHeader("Space Missions", accentColor = NovaEmerald) }
                    items(results.missions, key = { "sm_${it.id}" }) { m ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(m.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text("${m.agency} • ${m.netLabel}", style = MaterialTheme.typography.labelSmall, color = NovaCyan)
                            }
                        }
                    }
                }

                if (results.futureTech.isNotEmpty()) {
                    item { SectionHeader("Future Technology Watch", accentColor = NovaViolet) }
                    items(results.futureTech, key = { "ft_${it.id}" }) { ft ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(ft.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(ft.whatIsIt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (results.articles.isNotEmpty()) {
                    item { SectionHeader("Live Intelligence (${results.articles.size})", accentColor = NovaCyan) }
                    items(results.articles, key = { "sr_${it.id}" }) { art ->
                        ArticleCard(
                            article = art,
                            isBookmarked = bookmarkIds.contains(art.id),
                            onBookmarkToggle = { onBookmarkToggle(art) },
                            onReadMore = { onReadArticle(art) },
                            onExplainAi = { onExplainAi(art) },
                            modifier = Modifier.padding(horizontal = 16.dp),
                            compact = true
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}
