package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val optionsString: String, // Comma or detail separated: Option A|Option B|Option C|Option D
    val correctOptionIndex: Int,
    val explanation: String,
    val subject: String,
    val company: String = "", // empty if generic
    val difficulty: String // Easy, Medium, Hard
) {
    fun getOptionsList(): List<String> {
        return optionsString.split("|")
    }
}

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val id: Int = 1,
    val streak: Int = 0,
    val lastActiveDate: Long = 0,
    val streakFreezeCount: Int = 2,
    val xp: Int = 0,
    val level: Int = 1,
    val hearts: Int = 3,
    val name: String = "SDE Aspirant",
    val email: String = "aspirant@example.com",
    val avatar: String = "avatar_leo"
) {
    fun getLevelTitle(): String {
        return when {
            level >= 15 -> "Tech Architect"
            level >= 10 -> "Senior Engineer"
            level >= 5 -> "Software Engineer II"
            level >= 3 -> "Junior Developer"
            else -> "Intern Aspirant"
        }
    }
    
    fun getXpProgress(): Float {
        val xpForNextLevel = level * 200
        val xpCurrentLevel = xp % xpForNextLevel
        return xpCurrentLevel.toFloat() / xpForNextLevel.toFloat()
    }
}

@Entity(tableName = "attempts")
data class Attempt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val subject: String,
    val company: String = "",
    val totalQuestions: Int,
    val correctQuestions: Int,
    val xpEarned: Int,
    val difficulty: String
)

@Entity(tableName = "badges")
data class Badge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val iconName: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionType: String, // "coaching" or "mock"
    val timestamp: Long = System.currentTimeMillis(),
    val isUser: Boolean,
    val content: String
)
