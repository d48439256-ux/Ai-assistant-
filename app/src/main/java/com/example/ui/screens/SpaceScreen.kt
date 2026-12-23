package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.astronomy.AstronomyEngine
import com.example.data.model.DataSourceBadge
import com.example.data.model.IntelligenceArticle
import com.example.data.model.NewsCategory
import com.example.data.model.PlanetEphemeris
import com.example.data.model.SpaceAgencyProfile
import com.example.data.model.SpaceEventItem
import com.example.data.model.SpaceMission
import com.example.ui.components.ArticleCard
import com.example.ui.components.DataBadgeChip
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.NovaPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaViolet
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class SpaceSubTab(val label: String) {
    MISSIONS("Missions"),
    PLANETS("Planets"),
    AGENCIES("Agencies"),
    CALENDAR("Calendar")
}

@Composable
fun SpaceScreen(
    missions: List<SpaceMission>,
    planets: List<PlanetEphemeris>,
    agencies: List<SpaceAgencyProfile>,
    selectedAgencyId: String?,
    agencyFeed: Map<String, List<IntelligenceArticle>>,
    spaceEvents: List<SpaceEventItem>,
    spaceArticles: List<IntelligenceArticle>,
    nasaGallery: List<String>,
    bookmarkIds: Set<String>,
    observerCity: String,
    isRefreshing: Boolean,
    selectedPlanetId: String?,
    onSelectPlanet: (String?) -> Unit,
    onSelectAgency: (String) -> Unit,
    onRefresh: () -> Unit,
    onBookmarkToggle: (IntelligenceArticle) -> Unit,
    onReadArticle: (IntelligenceArticle) -> Unit,
    onExplainAi: (IntelligenceArticle) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(SpaceSubTab.MISSIONS) }

    val selectedPlanet = remember(selectedPlanetId, planets) {
        planets.firstOrNull { it.id == selectedPlanetId }
    }

    if (selectedPlanet != null) {
        PlanetDetailScreen(
            planet = selectedPlanet,
            observerCity = observerCity,
            onBack = { onSelectPlanet(null) }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Space Hub Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_space_hub),
                    contentDescription = "Space and Astronomy Hub banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF050814).copy(alpha = 0.2f), Color(0xFF050814).copy(alpha = 0.94f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NovaPillBadge("SPACE & ASTRONOMY", NovaCyan)
                        NovaPillBadge("JPL EPHEMERIS", NovaViolet)
                    }
                    Text("Orbital Intelligence", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text(
                        "Observer: $observerCity • Live launches + calculated sky tracker",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD6E4FF)
                    )
                }
            }
        }

        // Sub-tab selector
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SpaceSubTab.entries) { tab ->
                    val selected = tab == activeTab
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { activeTab = tab }
                            .testTag("space_tab_${tab.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) NovaCyan.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (selected) NovaCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) NovaCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            SpaceSubTab.MISSIONS -> {
                item {
                    SectionHeader(
                        title = "Upcoming Launches",
                        subtitle = "Source: The Space Devs Launch Library 2",
                        badgeText = "LIVE",
                        accentColor = NovaCyan
                    )
                }
                if (missions.isEmpty()) {
                    item {
                        EmptyOrErrorCard(
                            title = if (isRefreshing) "Syncing Launch Manifest..." else "Launch data temporarily unavailable",
                            message = "Tap retry to query Launch Library 2 for confirmed upcoming missions.",
                            isLoading = isRefreshing,
                            onRetry = onRefresh
                        )
                    }
                } else {
                    items(missions, key = { it.id }) { mission ->
                        MissionCard(
                            mission = mission,
                            onOpen = { mission.infoUrl?.let { openExternalUrl(context, it) } }
                        )
                    }
                }

                if (nasaGallery.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "NASA Deep Space Gallery",
                            subtitle = "Live from images-api.nasa.gov",
                            accentColor = NovaViolet
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(nasaGallery) { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = "NASA deep space image",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 180.dp, height = 112.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                        }
                    }
                }

                if (spaceArticles.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Latest Space Dispatches",
                            badgeText = "LIVE",
                            accentColor = NewsCategory.SPACE.accent
                        )
                    }
                    items(spaceArticles.take(8), key = { "sp_art_${it.id}" }) { art ->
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

            SpaceSubTab.PLANETS -> {
                item {
                    SectionHeader(
                        title = "Solar System Radar",
                        subtitle = "Live calculated heliocentric positions (JPL J2000)",
                        badgeText = "CALCULATED",
                        accentColor = NovaCyan
                    )
                    SolarSystemRadar(planets = planets)
                }
                item {
                    Surface(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = NovaViolet.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, NovaViolet.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "Note: Positions, illumination, magnitudes, and oppositions are mathematically calculated on-device from JPL orbital elements. Tap any world for its full sky tracker page.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                items(planets, key = { it.id }) { planet ->
                    PlanetRowCard(planet = planet, onClick = { onSelectPlanet(planet.id) })
                }
            }

            SpaceSubTab.AGENCIES -> {
                val activeAgency = agencies.firstOrNull { it.id == selectedAgencyId } ?: agencies.first()
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(agencies, key = { it.id }) { agency ->
                            val isSel = agency.id == activeAgency.id
                            Surface(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable { onSelectAgency(agency.id) }
                                    .testTag("agency_chip_${agency.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) NovaElectricBlue else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, if (isSel) NovaCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        agency.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    AgencyDashboardCard(
                        agency = activeAgency,
                        onOpenOfficial = { openExternalUrl(context, activeAgency.officialUrl) }
                    )
                }
                val filteredNews = agencyFeed[activeAgency.id].orEmpty().ifEmpty {
                    spaceArticles.filter {
                        it.agencyTag.equals(activeAgency.name, ignoreCase = true) ||
                            it.title.contains(activeAgency.queryKeyword, ignoreCase = true)
                    }
                }
                if (filteredNews.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "${activeAgency.name} Latest Updates",
                            badgeText = "LIVE",
                            accentColor = NovaCyan
                        )
                    }
                    items(filteredNews.take(6), key = { "ag_${activeAgency.id}_${it.id}" }) { art ->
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
            }

            SpaceSubTab.CALENDAR -> {
                item {
                    SectionHeader(
                        title = "Space Events Calendar",
                        subtitle = "Meteor showers, eclipses & seasonal alignments",
                        badgeText = "PREDICTED",
                        accentColor = NovaViolet
                    )
                }
                items(spaceEvents, key = { it.id }) { event ->
                    Surface(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = NovaCyan, modifier = Modifier.size(16.dp))
                                    Text(event.dateLabel, style = MaterialTheme.typography.labelMedium, color = NovaCyan)
                                }
                                DataBadgeChip(event.badge)
                            }
                            Text(event.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(event.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            NovaPillBadge(event.visibility, NovaEmerald)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionCard(mission: SpaceMission, onOpen: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(enabled = mission.infoUrl != null, onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, NovaCyan.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NovaPillBadge(mission.agency.take(24), NovaCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NovaPillBadge(
                        text = if (mission.isConfirmed) mission.status.uppercase() else "PROPOSED / TBD",
                        color = if (mission.isConfirmed) NovaEmerald else Color(0xFFF59E0B)
                    )
                    DataBadgeChip(DataSourceBadge.LIVE_API)
                }
            }
            Text(mission.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(mission.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = NovaViolet, modifier = Modifier.size(14.dp))
                    Text(mission.vehicle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(mission.netLabel, style = MaterialTheme.typography.labelSmall, color = NovaCyan)
            }
        }
    }
}

@Composable
private fun SolarSystemRadar(planets: List<PlanetEphemeris>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(220.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF040712),
        border = BorderStroke(1.dp, NovaCyan.copy(alpha = 0.25f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = minOf(cx, cy) - 10f

            // Sun glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFF59E0B), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = 28f
                ),
                radius = 28f,
                center = Offset(cx, cy)
            )
            drawCircle(color = Color(0xFFFDE047), radius = 8f, center = Offset(cx, cy))

            val ordered = planets.filter { it.id != "earth" }
            val radii = listOf(0.18f, 0.27f, 0.42f, 0.56f, 0.69f, 0.80f, 0.90f, 0.98f)
            ordered.forEachIndexed { idx, p ->
                val ringR = maxR * (radii.getOrElse(idx) { 0.95f })
                drawCircle(
                    color = Color(0xFF223159).copy(alpha = 0.65f),
                    radius = ringR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5f)
                )
                val angle = p.eclipticLongitudeDeg * PI / 180.0
                val px = cx + (ringR * cos(angle)).toFloat()
                val py = cy - (ringR * sin(angle)).toFloat()
                val dotR = when (p.id) {
                    "jupiter" -> 11f
                    "saturn" -> 9f
                    "venus", "mars", "uranus", "neptune" -> 6.5f
                    else -> 4.5f
                }
                drawCircle(
                    color = Color(p.colorHex).copy(alpha = 0.28f),
                    radius = dotR * 2f,
                    center = Offset(px, py)
                )
                drawCircle(color = Color(p.colorHex), radius = dotR, center = Offset(px, py))
                if (p.id == "saturn") {
                    drawCircle(
                        color = Color(p.colorHex).copy(alpha = 0.7f),
                        radius = dotR + 4f,
                        center = Offset(px, py),
                        style = Stroke(width = 1.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanetRowCard(planet: PlanetEphemeris, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick)
            .testTag("planet_card_${planet.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, Color(planet.colorHex).copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.65f), Color(planet.colorHex), Color(0xFF0A0F1E))
                        )
                    )
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(planet.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    if (planet.isRetrograde) NovaPillBadge("RETROGRADE", NovaRose)
                    if (planet.isDwarfPlanet) NovaPillBadge("DWARF", NovaViolet)
                }
                Text(
                    text = if (planet.id == "earth") planet.subtitle else "In ${planet.constellation} • ${planet.illuminationPercent}% lit • Mag ${String.format(Locale.US, "%.1f", planet.apparentMagnitude)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(planet.visibilityStatus, style = MaterialTheme.typography.labelSmall, color = NovaCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (planet.id == "earth") "0.00 AU" else String.format(Locale.US, "%.2f AU", planet.distanceFromEarthAu),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text("Details →", style = MaterialTheme.typography.labelSmall, color = Color(planet.colorHex))
            }
        }
    }
}

@Composable
private fun PlanetDetailScreen(
    planet: PlanetEphemeris,
    observerCity: String,
    onBack: () -> Unit
) {
    androidx.activity.compose.BackHandler(onBack = onBack)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("planet_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to planets", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text(planet.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.weight(1f))
                DataBadgeChip(DataSourceBadge.CALCULATED)
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, Color(planet.colorHex).copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color.White.copy(alpha = 0.8f), Color(planet.colorHex), Color(0xFF070B18))
                                )
                            )
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(planet.subtitle, style = MaterialTheme.typography.titleMedium, color = Color(planet.colorHex))
                        Text("Constellation: ${planet.constellation}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Sky View ($observerCity): ${planet.skyDirection}", style = MaterialTheme.typography.bodySmall, color = NovaCyan)
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricPair("Distance from Earth", if (planet.id == "earth") "0 km (Reference)" else String.format(Locale.US, "%.3f AU (%.1fM km)", planet.distanceFromEarthAu, planet.distanceFromEarthMillionKm))
                MetricPair("Distance from Sun", String.format(Locale.US, "%.3f AU", planet.distanceFromSunAu))
                MetricPair("Right Ascension (RA)", AstronomyEngine.formatRightAscension(planet.rightAscensionHours))
                MetricPair("Declination (Dec)", AstronomyEngine.formatDeclination(planet.declinationDegrees))
                MetricPair("Illumination / Phase", "${planet.illuminationPercent}% illuminated")
                MetricPair("Apparent Magnitude", String.format(Locale.US, "%.2f", planet.apparentMagnitude))
                MetricPair("Solar Elongation", String.format(Locale.US, "%.1f°", planet.elongationDeg))
                MetricPair("Retrograde Status", planet.retrogradeWindow)
                MetricPair("Next Opposition / Elong.", planet.nextOppositionOrGreatestElong)
                MetricPair("Next Conjunction", planet.nextConjunction)
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Scientific Highlights", style = MaterialTheme.typography.titleSmall, color = NovaCyan)
                    planet.highlights.forEach {
                        Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricPair(label: String, value: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(8.dp))
            Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun AgencyDashboardCard(agency: SpaceAgencyProfile, onOpenOfficial: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, NovaCyan.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(agency.name, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = NovaCyan)
                    Text("${agency.fullName} • Est. ${agency.founded}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                DataBadgeChip(DataSourceBadge.VERIFIED_REF)
            }
            AgencyBulletSection("Current Projects", agency.activeProjects, NovaEmerald)
            AgencyBulletSection("Testing Technologies", agency.testingTech, NovaViolet)
            AgencyBulletSection("Upcoming Missions", agency.upcomingMissions, NovaCyan)
            AgencyBulletSection("Recent Discoveries", agency.recentDiscoveries, NovaElectricBlue)
            AgencyBulletSection("Future Goals", agency.futureGoals, Color(0xFFF59E0B))

            // Behind the Mission Explainer Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NovaViolet.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, NovaViolet.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = NovaViolet, modifier = Modifier.size(16.dp))
                        Text("Behind the Mission: ${agency.behindTheMissionTitle}", style = MaterialTheme.typography.titleSmall, color = Color.White)
                    }
                    agency.behindTheMissionSteps.forEach { step ->
                        Text(step, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE0D4FF))
                    }
                }
            }

            Text(agency.verificationNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedButton(
                onClick = onOpenOfficial,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Visit Official ${agency.name} Portal")
            }
        }
    }
}

@Composable
private fun AgencyBulletSection(title: String, items: List<String>, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = color)
        items.forEach {
            Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
