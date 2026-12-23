package com.example.data.firebase

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.ReadHistoryEntity
import com.example.data.model.AiQuickAction
import com.example.data.model.DataSourceBadge
import com.example.data.model.IntelligenceArticle
import com.example.data.model.NewsCategory
import com.example.data.model.UserSettings
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = FirebaseAuth.getInstance().currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class FirestoreBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val summary: String = "",
    val category: String = NewsCategory.TECH.name,
    val sourceName: String = "",
    val sourceUrl: String = "",
    val publishedAtMillis: Long = 0L,
    val imageUrl: String? = null,
    val agencyTag: String? = null,
    val badge: String = DataSourceBadge.LIVE_API.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun FirestoreBookmark.toDomain(): IntelligenceArticle = IntelligenceArticle(
    id = id,
    title = title,
    summary = summary,
    category = enumValues<NewsCategory>().firstOrNull { it.name == category } ?: NewsCategory.TECH,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    publishedAtMillis = publishedAtMillis,
    imageUrl = imageUrl,
    agencyTag = agencyTag,
    badge = enumValues<DataSourceBadge>().firstOrNull { it.name == badge } ?: DataSourceBadge.LIVE_API,
    isBreaking = false
)

@Keep
@IgnoreExtraProperties
data class FirestoreHistory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = NewsCategory.TECH.name,
    val sourceName: String = "",
    val sourceUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun FirestoreHistory.toEntity(): ReadHistoryEntity = ReadHistoryEntity(
    articleId = id,
    title = title,
    category = category,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    readAtMillis = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
)

class NovaFirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun safeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "item_${System.currentTimeMillis()}" }
    }

    fun observeBookmarks(): Flow<List<IntelligenceArticle>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreBookmark::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveBookmark(article: IntelligenceArticle): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks"
        return try {
            val uid = requireUserId()
            val docId = safeDocId(article.id)
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to article.title.take(300).ifBlank { "Untitled" },
                "summary" to article.summary.take(1200),
                "category" to article.category.name,
                "sourceName" to article.sourceName.take(120).ifBlank { "Unknown Source" },
                "sourceUrl" to article.sourceUrl.take(1000).ifBlank { "https://example.com" },
                "publishedAtMillis" to article.publishedAtMillis.coerceAtLeast(0L),
                "imageUrl" to article.imageUrl?.take(1000),
                "agencyTag" to article.agencyTag?.take(60),
                "badge" to article.badge.name.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeBookmark(articleId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$articleId"
        return try {
            val uid = requireUserId()
            val docId = safeDocId(articleId)
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeHistory(): Flow<List<ReadHistoryEntity>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/history"
        emitAll(
            db.collection("users").document(uid).collection("history")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreHistory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                        .map { it.toEntity() }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordRead(article: IntelligenceArticle): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/history"
        return try {
            val uid = requireUserId()
            val docId = safeDocId(article.id)
            val docRef = db.collection("users").document(uid).collection("history").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to article.title.take(300).ifBlank { "Untitled" },
                        "category" to article.category.name,
                        "sourceName" to article.sourceName.take(120).ifBlank { "Source" },
                        "sourceUrl" to article.sourceUrl.take(1000).ifBlank { "https://example.com" },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to article.title.take(300).ifBlank { "Untitled" },
                        "category" to article.category.name,
                        "sourceName" to article.sourceName.take(120).ifBlank { "Source" },
                        "sourceUrl" to article.sourceUrl.take(1000).ifBlank { "https://example.com" },
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearHistory(): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid/history"
        return try {
            val col = db.collection("users").document(uid).collection("history")
            val docs = col.get().await()
            val batch = db.batch()
            docs.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun syncPreferences(settings: UserSettings): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/preferences/settings"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("preferences").document("settings")
            docPath = docRef.path
            val baseFields = mapOf(
                "darkTheme" to settings.darkTheme,
                "defaultAiStyle" to settings.defaultAiStyle.name,
                "followedCategories" to settings.followedCategories.map { it.name }.take(8).ifEmpty { listOf(NewsCategory.TECH.name) },
                "observerCity" to settings.observerCity.take(80).ifBlank { "New Delhi, IN" },
                "observerLat" to settings.observerLat.coerceIn(-90.0, 90.0),
                "observerLon" to settings.observerLon.coerceIn(-180.0, 180.0),
                "morningBriefingEnabled" to settings.morningBriefingEnabled,
                "eveningSummaryEnabled" to settings.eveningSummaryEnabled,
                "morningHour" to settings.morningHour.coerceIn(0, 23),
                "eveningHour" to settings.eveningHour.coerceIn(0, 23),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(baseFields).await()
            } else {
                docRef.set(
                    baseFields + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
