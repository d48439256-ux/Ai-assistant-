package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ReadHistoryEntity
import com.example.data.model.IntelligenceArticle
import com.example.ui.components.ArticleCard
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaElectricBlue

@Composable
fun BookmarksScreen(
    bookmarks: List<IntelligenceArticle>,
    history: List<ReadHistoryEntity>,
    onBack: () -> Unit,
    onBookmarkToggle: (IntelligenceArticle) -> Unit,
    onReadArticle: (IntelligenceArticle) -> Unit,
    onExplainAi: (IntelligenceArticle) -> Unit,
    onClearHistory: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showHistory by remember { mutableStateOf(false) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("bookmarks_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Saved & History", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
            if (showHistory && history.isNotEmpty()) {
                TextButton(onClick = onClearHistory) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = NovaCyan)
                    Text("Clear", color = NovaCyan)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f).height(48.dp).clickable { showHistory = false },
                shape = RoundedCornerShape(14.dp),
                color = if (!showHistory) NovaElectricBlue else MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = if (!showHistory) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("  Saved (${bookmarks.size})", style = MaterialTheme.typography.labelLarge, color = if (!showHistory) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(
                modifier = Modifier.weight(1f).height(48.dp).clickable { showHistory = true },
                shape = RoundedCornerShape(14.dp),
                color = if (showHistory) NovaElectricBlue else MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.History, contentDescription = null, tint = if (showHistory) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("  Read (${history.size})", style = MaterialTheme.typography.labelLarge, color = if (showHistory) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!showHistory) {
                if (bookmarks.isEmpty()) {
                    item {
                        EmptyOrErrorCard(
                            title = "No saved articles yet",
                            message = "Tap the bookmark icon on any story to store it locally for offline reading."
                        )
                    }
                } else {
                    items(bookmarks, key = { "bm_${it.id}" }) { art ->
                        ArticleCard(
                            article = art,
                            isBookmarked = true,
                            onBookmarkToggle = { onBookmarkToggle(art) },
                            onReadMore = { onReadArticle(art) },
                            onExplainAi = { onExplainAi(art) },
                            compact = true
                        )
                    }
                }
            } else {
                if (history.isEmpty()) {
                    item {
                        EmptyOrErrorCard(
                            title = "No reading history yet",
                            message = "Articles opened with \"Read More\" will appear here."
                        )
                    }
                } else {
                    items(history, key = { "hist_${it.articleId}" }) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openExternalUrl(context, item.sourceUrl) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    "${item.sourceName} • Read ${formatRelativeTime(item.readAtMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaCyan
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
