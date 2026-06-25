package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ScholasticDao {
    // Articles
    @Query("SELECT * FROM articles WHERE isDraft = 0 ORDER BY timestamp DESC")
    fun getPublishedArticles(): Flow<List<Article>>

    @Query("SELECT * FROM articles WHERE isDraft = 1 ORDER BY timestamp DESC")
    fun getDraftArticles(): Flow<List<Article>>

    @Query("SELECT * FROM articles WHERE id = :id")
    fun getArticleById(id: Int): Flow<Article?>

    @Query("SELECT * FROM articles WHERE authorName = :authorName ORDER BY timestamp DESC")
    fun getArticlesByAuthor(authorName: String): Flow<List<Article>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: Article): Long

    @Update
    suspend fun updateArticle(article: Article)

    @Query("UPDATE articles SET likes = likes + 1 WHERE id = :id")
    suspend fun incrementLikes(id: Int)

    @Query("UPDATE articles SET commentsCount = commentsCount + 1 WHERE id = :id")
    suspend fun incrementCommentsCount(id: Int)

    // Comments
    @Query("SELECT * FROM comments WHERE articleId = :articleId ORDER BY timestamp ASC")
    fun getCommentsForArticle(articleId: Int): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    // Subscribers
    @Query("SELECT * FROM subscribers ORDER BY id DESC")
    fun getAllSubscribers(): Flow<List<Subscriber>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriber(subscriber: Subscriber)

    @Delete
    suspend fun deleteSubscriber(subscriber: Subscriber)

    // Activity Logs
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 20")
    fun getRecentActivityLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLog)
}
