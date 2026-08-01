package com.example.data.repository

import com.example.data.database.GameDao
import com.example.data.model.GameScore
import com.example.data.model.PlayerProfile
import kotlinx.coroutines.flow.Flow

class GameRepository(private val gameDao: GameDao) {
    val playerProfile: Flow<PlayerProfile?> = gameDao.getPlayerProfile()
    val allScores: Flow<List<GameScore>> = gameDao.getAllScores()

    fun getTopScores(gameMode: String): Flow<List<GameScore>> {
        return gameDao.getTopScoresForMode(gameMode)
    }

    suspend fun savePlayerProfile(profile: PlayerProfile) {
        gameDao.insertOrUpdatePlayer(profile)
    }

    suspend fun addScoreAndUpdatePlayerXp(score: GameScore, currentPlayer: PlayerProfile?) {
        gameDao.insertScore(score)
        if (currentPlayer != null) {
            val newXp = currentPlayer.xp + score.score
            val newLevel = (newXp / 150) + 1
            gameDao.insertOrUpdatePlayer(currentPlayer.copy(xp = newXp, level = newLevel))
        } else {
            val defaultPlayer = PlayerProfile(name = "Champion", grade = score.grade, xp = score.score, level = (score.score / 150) + 1)
            gameDao.insertOrUpdatePlayer(defaultPlayer)
        }
    }

    suspend fun clearHistory() {
        gameDao.clearAllScores()
    }
}
