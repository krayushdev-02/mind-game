package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1, // We only have one active local kid player profile for simplicity
    val name: String,
    val grade: Int, // 1, 2, 3, 4, or 5
    val xp: Int = 0,
    val level: Int = 1
)

@Entity(tableName = "game_scores")
data class GameScore(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameMode: String, // "PATTERN", "LOGIC", "PAIR"
    val score: Int,
    val grade: Int,
    val levelReached: Int,
    val timestamp: Long = System.currentTimeMillis()
)
