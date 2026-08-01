package com.example.data.database

import androidx.room.*
import com.example.data.model.GameScore
import com.example.data.model.PlayerProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    fun getPlayerProfile(): Flow<PlayerProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePlayer(player: PlayerProfile)

    @Query("SELECT * FROM game_scores ORDER BY timestamp DESC")
    fun getAllScores(): Flow<List<GameScore>>

    @Query("SELECT * FROM game_scores WHERE gameMode = :gameMode ORDER BY score DESC LIMIT 5")
    fun getTopScoresForMode(gameMode: String): Flow<List<GameScore>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertScore(score: GameScore)

    @Query("DELETE FROM game_scores")
    suspend fun clearAllScores()
}
