package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.DataSourceBadge
import com.example.data.model.IntelligenceArticle
import com.example.data.model.NewsCategory
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_articles")
data class CachedArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val category: String,
    val sourceName: String,
    val sourceUrl: String,
    val publishedAtMillis: Long,
    val imageUrl: String?,
    val agencyTag: String?,
    val badge: String,
    val isBreaking: Boolean,
    val cachedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val category: String,
    val sourceName: String,
    val sourceUrl: String,
    val publishedAtMillis: Long,
    val imageUrl: String?,
    val agencyTag: String?,
    val badge: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "read_history")
data class ReadHistoryEntity(
    @PrimaryKey val articleId: String,
    val title: String,
    val category: String,
    val sourceName: String,
    val sourceUrl: String,
    val readAtMillis: Long = System.currentTimeMillis()
)

fun IntelligenceArticle.toCachedEntity(): CachedArticleEntity = CachedArticleEntity(
    id = id,
    title = title,
    summary = summary,
    category = category.name,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    publishedAtMillis = publishedAtMillis,
    imageUrl = imageUrl,
    agencyTag = agencyTag,
    badge = badge.name,
    isBreaking = isBreaking
)

fun CachedArticleEntity.toDomain(markCached: Boolean = false): IntelligenceArticle = IntelligenceArticle(
    id = id,
    title = title,
    summary = summary,
    category = runCatching { NewsCategory.valueOf(category) }.getOrDefault(NewsCategory.TECH),
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    publishedAtMillis = publishedAtMillis,
    imageUrl = imageUrl,
    agencyTag = agencyTag,
    badge = if (markCached) DataSourceBadge.CACHED else runCatching { DataSourceBadge.valueOf(badge) }.getOrDefault(DataSourceBadge.LIVE_API),
    isBreaking = isBreaking
)

fun IntelligenceArticle.toBookmarkEntity(): BookmarkEntity = BookmarkEntity(
    id = id,
    title = title,
    summary = summary,
    category = category.name,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    publishedAtMillis = publishedAtMillis,
    imageUrl = imageUrl,
    agencyTag = agencyTag,
    badge = badge.name
)

fun BookmarkEntity.toDomain(): IntelligenceArticle = IntelligenceArticle(
    id = id,
    title = title,
    summary = summary,
    category = runCatching { NewsCategory.valueOf(category) }.getOrDefault(NewsCategory.TECH),
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    publishedAtMillis = publishedAtMillis,
    imageUrl = imageUrl,
    agencyTag = agencyTag,
    badge = DataSourceBadge.CACHED,
    isBreaking = false
)

@Dao
interface NovaArticleDao {
    @Query("SELECT * FROM cached_articles ORDER BY publishedAtMillis DESC")
    fun observeAllCached(): Flow<List<CachedArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArticles(items: List<CachedArticleEntity>)

    @Query("DELETE FROM cached_articles WHERE cachedAtMillis < :cutoffMillis")
    suspend fun pruneOlderThan(cutoffMillis: Long)

    @Query("SELECT * FROM bookmarks ORDER BY savedAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    @Query("SELECT * FROM read_history ORDER BY readAtMillis DESC LIMIT 50")
    fun observeReadHistory(): Flow<List<ReadHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadHistory(entry: ReadHistoryEntity)

    @Query("DELETE FROM read_history")
    suspend fun clearReadHistory()
}

@Database(
    entities = [CachedArticleEntity::class, BookmarkEntity::class, ReadHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NovaDatabase : RoomDatabase() {
    abstract fun articleDao(): NovaArticleDao

    companion object {
        @Volatile
        private var INSTANCE: NovaDatabase? = null

        fun getInstance(context: Context): NovaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NovaDatabase::class.java,
                    "nova_intelligence.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
