package com.example.data.remote

import android.util.Xml
import com.example.data.model.CryptoQuote
import com.example.data.model.DataSourceBadge
import com.example.data.model.IntelligenceArticle
import com.example.data.model.MacroIndicator
import com.example.data.model.NewsCategory
import com.example.data.model.SpaceMission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/**
 * Fetches live, real data from official public keyless APIs and RSS feeds.
 * Zero hardcoded fake news; gracefully handles network errors per source.
 */
class NovaNetworkClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("User-Agent", "NOVA-Android-Intelligence/1.0")
                .build()
            chain.proceed(req)
        }
        .build()

    private fun getBody(url: String): String {
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            return resp.body?.string().orEmpty()
        }
    }

    suspend fun fetchSpaceflightNews(limit: Int = 20, search: String? = null): List<IntelligenceArticle> =
        withContext(Dispatchers.IO) {
            val query = if (!search.isNullOrBlank()) {
                "&search=${URLEncoder.encode(search, "UTF-8")}"
            } else ""
            val body = getBody("https://api.spaceflightnewsapi.net/v4/articles/?limit=$limit$query")
            val json = JSONObject(body)
            val results = json.optJSONArray("results") ?: return@withContext emptyList()
            buildList {
                for (i in 0 until results.length()) {
                    val item = results.getJSONObject(i)
                    val title = item.optString("title").trim()
                    val url = item.optString("url").trim()
                    if (title.isBlank() || url.isBlank()) continue
                    val summary = item.optString("summary").cleanHtml().take(360)
                    val source = item.optString("news_site").ifBlank { "Spaceflight News" }
                    val published = parseIsoMillis(item.optString("published_at"))
                    val img = item.optString("image_url").takeIf { it.startsWith("https://") }
                    val agencyTag = detectAgencyTag("$title $summary") ?: search
                    add(
                        IntelligenceArticle(
                            id = "sf_${item.optInt("id", abs(url.hashCode()))}",
                            title = title,
                            summary = summary,
                            category = NewsCategory.SPACE,
                            sourceName = source,
                            sourceUrl = url,
                            publishedAtMillis = published,
                            imageUrl = img,
                            agencyTag = agencyTag,
                            badge = DataSourceBadge.LIVE_API,
                            isBreaking = i < 2 && search == null
                        )
                    )
                }
            }
        }

    suspend fun fetchUpcomingLaunches(limit: Int = 12): List<SpaceMission> =
        withContext(Dispatchers.IO) {
            val body = getBody("https://ll.thespacedevs.com/2.2.0/launch/upcoming/?limit=$limit&mode=normal")
            val json = JSONObject(body)
            val results = json.optJSONArray("results") ?: return@withContext emptyList()
            buildList {
                for (i in 0 until results.length()) {
                    val item = results.getJSONObject(i)
                    val name = item.optString("name").trim()
                    if (name.isBlank()) continue
                    val lsp = item.optJSONObject("launch_service_provider")
                    val agency = lsp?.optString("name").orEmpty().ifBlank { "Unknown Agency" }
                    val statusObj = item.optJSONObject("status")
                    val status = statusObj?.optString("abbrev").orEmpty().ifBlank { "TBD" }
                    val netRaw = item.optString("net")
                    val netMillis = parseIsoMillis(netRaw).takeIf { it > 0L }
                    val pad = item.optJSONObject("pad")
                    val padName = pad?.optString("name").orEmpty().ifBlank { "Launch site TBD" }
                    val mission = item.optJSONObject("mission")
                    val missionDesc = mission?.optString("description").orEmpty()
                        .ifBlank { "Upcoming launch tracked by The Space Devs Launch Library 2." }
                    val missionType = mission?.optString("type").orEmpty().ifBlank { "Orbital Mission" }
                    val rocket = item.optJSONObject("rocket")?.optJSONObject("configuration")
                    val vehicle = rocket?.optString("full_name").orEmpty().ifBlank { "Launch Vehicle" }
                    val image = item.optString("image").takeIf { it.startsWith("https://") }
                    val url = item.optString("url").takeIf { it.startsWith("https://") }
                    add(
                        SpaceMission(
                            id = item.optString("id", "launch_$i"),
                            name = name,
                            agency = agency,
                            vehicle = vehicle,
                            launchPad = padName,
                            netTimestampMillis = netMillis,
                            netLabel = netRaw.replace("T", " ").replace("Z", " UTC").take(19),
                            status = status,
                            missionType = missionType,
                            description = missionDesc,
                            imageUrl = image,
                            infoUrl = url,
                            isConfirmed = status in setOf("Go", "TBC", "Success", "In Flight")
                        )
                    )
                }
            }
        }

    suspend fun fetchNasaImages(query: String = "deep space nebula galaxy"): List<String> =
        withContext(Dispatchers.IO) {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val body = getBody("https://images-api.nasa.gov/search?q=$encoded&media_type=image&page_size=6")
            val items = JSONObject(body).optJSONObject("collection")?.optJSONArray("items")
                ?: return@withContext emptyList()
            buildList {
                for (i in 0 until items.length()) {
                    val links = items.getJSONObject(i).optJSONArray("links") ?: continue
                    if (links.length() > 0) {
                        val href = links.getJSONObject(0).optString("href")
                        if (href.startsWith("https://")) add(href)
                    }
                }
            }
        }

    suspend fun fetchArxivPapers(maxResults: Int = 10): List<IntelligenceArticle> =
        withContext(Dispatchers.IO) {
            val url = "https://export.arxiv.org/api/query?search_query=cat:cs.AI+OR+cat:quant-ph+OR+cat:astro-ph.EP&sortBy=submittedDate&sortOrder=descending&max_results=$maxResults"
            val xml = getBody(url)
            parseAtomFeed(xml)
        }

    suspend fun fetchHackerNewsTop(count: Int = 10): List<IntelligenceArticle> =
        withContext(Dispatchers.IO) {
            val idsArray = JSONArray(getBody("https://hacker-news.firebaseio.com/v0/topstories.json"))
            val ids = (0 until minOf(count, idsArray.length())).map { idsArray.getLong(it) }
            coroutineScope {
                ids.map { id ->
                    async {
                        runCatching {
                            val item = JSONObject(getBody("https://hacker-news.firebaseio.com/v0/item/$id.json"))
                            val title = item.optString("title").trim()
                            val url = item.optString("url").ifBlank { "https://news.ycombinator.com/item?id=$id" }
                            if (title.isBlank()) return@runCatching null
                            val score = item.optInt("score", 0)
                            val comments = item.optInt("descendants", 0)
                            val timeSec = item.optLong("time", System.currentTimeMillis() / 1000L)
                            val lower = title.lowercase()
                            val category = when {
                                lower.contains("ai") || lower.contains("llm") || lower.contains("model") || lower.contains("neural") || lower.contains("gpt") || lower.contains("gemini") -> NewsCategory.AI
                                lower.contains("startup") || lower.contains("funding") || lower.contains("seed") || lower.contains("vc") || lower.contains("ipo") -> NewsCategory.BUSINESS
                                else -> NewsCategory.TECH
                            }
                            IntelligenceArticle(
                                id = "hn_$id",
                                title = title,
                                summary = "Trending in global engineering & startup circles • $score points • $comments discussions.",
                                category = category,
                                sourceName = "Hacker News",
                                sourceUrl = url,
                                publishedAtMillis = timeSec * 1000L,
                                badge = DataSourceBadge.LIVE_API
                            )
                        }.getOrNull()
                    }
                }.awaitAll().filterNotNull()
            }
        }

    suspend fun fetchRssCategory(
        feedUrl: String,
        sourceName: String,
        category: NewsCategory,
        limit: Int = 8,
        markFirstBreaking: Boolean = false
    ): List<IntelligenceArticle> = withContext(Dispatchers.IO) {
        val xml = getBody(feedUrl)
        parseRssFeed(xml, sourceName, category, limit, markFirstBreaking)
    }

    suspend fun fetchCryptoQuotes(): List<CryptoQuote> = withContext(Dispatchers.IO) {
        val url = "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,ethereum,solana&vs_currencies=usd,inr&include_24hr_change=true"
        val json = JSONObject(getBody(url))
        val now = System.currentTimeMillis()
        val defs = listOf(
            Triple("bitcoin", "BTC", "Bitcoin"),
            Triple("ethereum", "ETH", "Ethereum"),
            Triple("solana", "SOL", "Solana")
        )
        defs.mapNotNull { (id, symbol, name) ->
            val obj = json.optJSONObject(id) ?: return@mapNotNull null
            CryptoQuote(
                id = id,
                symbol = symbol,
                name = name,
                priceUsd = obj.optDouble("usd", 0.0),
                priceInr = obj.optDouble("inr", 0.0),
                change24hPercent = obj.optDouble("usd_24h_change", 0.0),
                updatedAtMillis = now
            )
        }
    }

    suspend fun fetchWorldBankMacro(): List<MacroIndicator> = withContext(Dispatchers.IO) {
        val result = mutableListOf<MacroIndicator>()
        val queries = listOf(
            Triple("NY.GDP.MKTP.KD.ZG", "GDP Growth (annual)", "%"),
            Triple("FP.CPI.TOTL.ZG", "Inflation (CPI annual)", "%")
        )
        for ((indicator, label, unit) in queries) {
            runCatching {
                val body = getBody("https://api.worldbank.org/v2/country/IND;USA;WLD/indicator/$indicator?format=json&per_page=15")
                val root = JSONArray(body)
                if (root.length() < 2) return@runCatching
                val rows = root.getJSONArray(1)
                val seenCountries = mutableSetOf<String>()
                for (i in 0 until rows.length()) {
                    val row = rows.getJSONObject(i)
                    if (row.isNull("value")) continue
                    val countryIso = row.optString("countryiso3code")
                    if (countryIso in seenCountries) continue
                    seenCountries.add(countryIso)
                    val countryName = row.optJSONObject("country")?.optString("value").orEmpty()
                    result.add(
                        MacroIndicator(
                            countryCode = countryIso,
                            countryName = countryName,
                            indicatorName = label,
                            value = row.optDouble("value"),
                            unit = unit,
                            year = row.optString("date"),
                            source = "World Bank Open Data"
                        )
                    )
                }
            }
        }
        result
    }

    private fun parseRssFeed(
        xml: String,
        sourceName: String,
        category: NewsCategory,
        limit: Int,
        markFirstBreaking: Boolean
    ): List<IntelligenceArticle> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        val items = mutableListOf<IntelligenceArticle>()
        var inItem = false
        var title = ""
        var desc = ""
        var link = ""
        var pubDate = ""
        var imageUrl: String? = null
        var event = parser.eventType

        while (event != XmlPullParser.END_DOCUMENT && items.size < limit) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name?.lowercase().orEmpty()
                    if (tag == "item") {
                        inItem = true
                        title = ""; desc = ""; link = ""; pubDate = ""; imageUrl = null
                    } else if (inItem) {
                        when (tag) {
                            "title" -> title = parser.nextTextSafe()
                            "description" -> desc = parser.nextTextSafe()
                            "link" -> link = parser.nextTextSafe()
                            "pubdate" -> pubDate = parser.nextTextSafe()
                            "media:thumbnail", "media:content", "enclosure" -> {
                                val u = parser.getAttributeValue(null, "url")
                                if (!u.isNullOrBlank() && u.startsWith("https://") && imageUrl == null) {
                                    imageUrl = u
                                }
                            }
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    if (parser.name?.equals("item", ignoreCase = true) == true && inItem) {
                        inItem = false
                        val cleanTitle = title.cleanHtml().trim()
                        val cleanUrl = link.trim()
                        if (cleanTitle.isNotBlank() && cleanUrl.startsWith("http")) {
                            items.add(
                                IntelligenceArticle(
                                    id = "rss_${sourceName.lowercase().replace(" ", "_")}_${abs(cleanUrl.hashCode())}",
                                    title = cleanTitle,
                                    summary = desc.cleanHtml().trim().take(320),
                                    category = category,
                                    sourceName = sourceName,
                                    sourceUrl = cleanUrl,
                                    publishedAtMillis = parseRssDateMillis(pubDate),
                                    imageUrl = imageUrl,
                                    agencyTag = detectAgencyTag("$cleanTitle $desc"),
                                    badge = DataSourceBadge.RSS_FEED,
                                    isBreaking = markFirstBreaking && items.isEmpty()
                                )
                            )
                        }
                    }
                }
            }
            event = parser.next()
        }
        return items
    }

    private fun parseAtomFeed(xml: String): List<IntelligenceArticle> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        val items = mutableListOf<IntelligenceArticle>()
        var inEntry = false
        var title = ""
        var summary = ""
        var link = ""
        var updated = ""
        var catTerm = ""
        var event = parser.eventType

        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name?.lowercase().orEmpty()
                    if (tag == "entry") {
                        inEntry = true
                        title = ""; summary = ""; link = ""; updated = ""; catTerm = ""
                    } else if (inEntry) {
                        when (tag) {
                            "title" -> title = parser.nextTextSafe()
                            "summary" -> summary = parser.nextTextSafe()
                            "id" -> if (link.isBlank()) link = parser.nextTextSafe()
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href")
                                if (!href.isNullOrBlank()) link = href
                            }
                            "updated", "published" -> if (updated.isBlank()) updated = parser.nextTextSafe()
                            "category" -> if (catTerm.isBlank()) catTerm = parser.getAttributeValue(null, "term").orEmpty()
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name?.equals("entry", ignoreCase = true) == true && inEntry) {
                        inEntry = false
                        val cleanTitle = title.replace(Regex("\\s+"), " ").trim()
                        if (cleanTitle.isNotBlank() && link.startsWith("http")) {
                            val cat = when {
                                catTerm.contains("cs.AI") || catTerm.contains("cs.LG") -> NewsCategory.AI
                                catTerm.contains("astro") -> NewsCategory.SPACE
                                else -> NewsCategory.SCIENCE
                            }
                            items.add(
                                IntelligenceArticle(
                                    id = "arxiv_${abs(link.hashCode())}",
                                    title = cleanTitle,
                                    summary = summary.replace(Regex("\\s+"), " ").trim().take(320),
                                    category = cat,
                                    sourceName = "arXiv ($catTerm)",
                                    sourceUrl = link.trim(),
                                    publishedAtMillis = parseIsoMillis(updated),
                                    badge = DataSourceBadge.LIVE_API
                                )
                            )
                        }
                    }
                }
            }
            event = parser.next()
        }
        return items
    }

    private fun XmlPullParser.nextTextSafe(): String =
        runCatching { nextText() }.getOrDefault("")

    private fun String.cleanHtml(): String =
        replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun detectAgencyTag(text: String): String? {
        val lower = text.lowercase()
        return when {
            "isro" in lower || "chandrayaan" in lower || "gaganyaan" in lower -> "ISRO"
            "spacex" in lower || "starship" in lower || "falcon 9" in lower -> "SpaceX"
            "nasa" in lower || "artemis" in lower || "jwst" in lower -> "NASA"
            "esa" in lower || "ariane" in lower -> "ESA"
            "jaxa" in lower -> "JAXA"
            "cnsa" in lower || "tiangong" in lower -> "CNSA"
            "roscosmos" in lower || "soyuz" in lower -> "Roscosmos"
            "blue origin" in lower || "new glenn" in lower -> "Blue Origin"
            else -> null
        }
    }

    private fun parseIsoMillis(raw: String): Long {
        if (raw.isBlank()) return System.currentTimeMillis()
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (fmt in formats) {
            val parsed = runCatching {
                SimpleDateFormat(fmt, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(raw.trim())?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return System.currentTimeMillis()
    }

    private fun parseRssDateMillis(raw: String): Long {
        if (raw.isBlank()) return System.currentTimeMillis()
        val formats = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss z",
            "dd MMM yyyy HH:mm:ss Z"
        )
        for (fmt in formats) {
            val parsed = runCatching {
                SimpleDateFormat(fmt, Locale.US).parse(raw.trim())?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return System.currentTimeMillis()
    }
}
