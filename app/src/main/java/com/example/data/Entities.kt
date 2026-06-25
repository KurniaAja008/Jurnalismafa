package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class Article(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val summary: String,
    val content: String,
    val category: String, // "Student Life", "School Events", "Academics", "Sports", "Editorial"
    val authorName: String,
    val authorAvatarUrl: String,
    val featuredImageUrl: String,
    val timestamp: Long,
    val likes: Int = 0,
    val commentsCount: Int = 0,
    val isDraft: Boolean = false
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val articleId: Int,
    val authorName: String,
    val authorAvatarUrl: String,
    val content: String,
    val timestamp: Long
)

@Entity(tableName = "subscribers")
data class Subscriber(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val subscriptionDate: String, // e.g., "2026-06-25"
    val status: String // "Active", "Inactive", "Pending"
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val description: String,
    val timeAgo: String, // e.g., "2 mins ago"
    val category: String, // "story", "subscriber", "comment", "system"
    val timestamp: Long = System.currentTimeMillis()
)
