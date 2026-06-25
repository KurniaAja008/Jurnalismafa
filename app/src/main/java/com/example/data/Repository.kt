package com.example.data

import kotlinx.coroutines.flow.Flow

class ScholasticRepository(private val dao: ScholasticDao) {
    val publishedArticles: Flow<List<Article>> = dao.getPublishedArticles()
    val draftArticles: Flow<List<Article>> = dao.getDraftArticles()
    val allSubscribers: Flow<List<Subscriber>> = dao.getAllSubscribers()
    val recentActivityLogs: Flow<List<ActivityLog>> = dao.getRecentActivityLogs()

    fun getArticleById(id: Int): Flow<Article?> = dao.getArticleById(id)
    fun getArticlesByAuthor(authorName: String): Flow<List<Article>> = dao.getArticlesByAuthor(authorName)
    fun getCommentsForArticle(articleId: Int): Flow<List<Comment>> = dao.getCommentsForArticle(articleId)

    suspend fun insertArticle(article: Article): Long = dao.insertArticle(article)
    suspend fun updateArticle(article: Article) = dao.updateArticle(article)
    suspend fun incrementLikes(id: Int) = dao.incrementLikes(id)
    suspend fun insertComment(comment: Comment) {
        dao.insertComment(comment)
        dao.incrementCommentsCount(comment.articleId)
    }
    suspend fun insertSubscriber(subscriber: Subscriber) = dao.insertSubscriber(subscriber)
    suspend fun deleteSubscriber(subscriber: Subscriber) = dao.deleteSubscriber(subscriber)
    suspend fun insertActivityLog(log: ActivityLog) = dao.insertActivityLog(log)
}
