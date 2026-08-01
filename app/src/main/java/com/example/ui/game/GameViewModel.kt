package com.example.ui.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.GameScore
import com.example.data.model.PlayerProfile
import com.example.data.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface Screen {
    object ProfileCreation : Screen
    object Dashboard : Screen
    object GameSelection : Screen
    object PatternMatcherGame : Screen
    object LogicQuestGame : Screen
    object PairPopGame : Screen
    object AlphabetQuestGame : Screen
    object NumberQuestGame : Screen
    object PoemGame : Screen
}

data class MemoryCard(
    val id: Int,
    val emoji: String,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

// UI State for Pattern Matcher
data class PatternMatcherState(
    val sequence: List<Int> = emptyList(),
    val playerInput: List<Int> = emptyList(),
    val isShowingSequence: Boolean = false,
    val highlightedTileIndex: Int? = null,
    val score: Int = 0,
    val round: Int = 1,
    val lives: Int = 3,
    val gameState: String = "INTRO", // "INTRO", "MEMORIZING", "PLAYING", "SUCCESS", "GAMEOVER"
    val gridCount: Int = 4 // 2x2 = 4 tiles, 3x3 = 9, 4x4 = 16
)

// UI State for Logic Quest
data class LogicQuestState(
    val questions: List<LogicQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val lives: Int = 3,
    val timeLeftSec: Float = 15f,
    val gameState: String = "INTRO", // "INTRO", "PLAYING", "FEEDBACK_CORRECT", "FEEDBACK_WRONG", "GAMEOVER", "FINISHED"
    val selectedOption: String? = null,
    val feedbackMessage: String = ""
)

// UI State for Pair Pop
data class PairPopState(
    val cards: List<MemoryCard> = emptyList(),
    val score: Int = 0,
    val matchedPairs: Int = 0,
    val totalPairs: Int = 4,
    val lives: Int = 3,
    val timeLeftSec: Float = 45f,
    val gameState: String = "INTRO", // "INTRO", "PLAYING", "GAMEOVER", "FINISHED"
    val firstSelectedIdx: Int? = null,
    val secondSelectedIdx: Int? = null,
    val canFlip: Boolean = true
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GameRepository
    
    val playerProfile: StateFlow<PlayerProfile?>
    val allScores: StateFlow<List<GameScore>>

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Dashboard)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Game states
    private val _patternState = MutableStateFlow(PatternMatcherState())
    val patternState: StateFlow<PatternMatcherState> = _patternState.asStateFlow()

    private val _logicState = MutableStateFlow(LogicQuestState())
    val logicState: StateFlow<LogicQuestState> = _logicState.asStateFlow()

    private val _pairState = MutableStateFlow(PairPopState())
    val pairState: StateFlow<PairPopState> = _pairState.asStateFlow()

    // Jobs for timing loops
    private var logicTimerJob: Job? = null
    private var pairTimerJob: Job? = null
    private var patternSequenceJob: Job? = null

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GameRepository(database.gameDao())
        
        playerProfile = repository.playerProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
        
        allScores = repository.allScores.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Determine starting screen based on profile existence
        viewModelScope.launch {
            playerProfile.collect { profile ->
                if (profile == null) {
                    _currentScreen.value = Screen.ProfileCreation
                } else {
                    if (_currentScreen.value is Screen.ProfileCreation) {
                        _currentScreen.value = Screen.Dashboard
                    }
                }
            }
        }
    }

    fun navigateTo(screen: Screen) {
        // Cancel any running timers/game loops when navigating away from a game
        cancelAllJobs()
        _currentScreen.value = screen
    }

    private fun cancelAllJobs() {
        logicTimerJob?.cancel()
        pairTimerJob?.cancel()
        patternSequenceJob?.cancel()
    }

    // ==========================================
    // Profile Management
    // ==========================================
    fun createProfile(name: String, grade: Int) {
        viewModelScope.launch {
            val defaultProfile = PlayerProfile(
                name = name.takeIf { it.isNotBlank() } ?: "Super Star",
                grade = grade,
                xp = 0,
                level = 1
            )
            repository.savePlayerProfile(defaultProfile)
            _currentScreen.value = Screen.Dashboard
        }
    }

    fun updateProfile(name: String, grade: Int) {
        viewModelScope.launch {
            val current = playerProfile.value
            if (current != null) {
                repository.savePlayerProfile(current.copy(name = name, grade = grade))
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // ==========================================
    // Game 1: Pattern Matcher Logic
    // ==========================================
    fun startPatternMatcher() {
        cancelAllJobs()
        val grade = playerProfile.value?.grade ?: 1
        val gridCount = when (grade) {
            1, 2 -> 4   // 2x2
            3 -> 9      // 3x3
            else -> 16  // 4x4
        }
        
        _patternState.value = PatternMatcherState(
            gridCount = gridCount,
            gameState = "INTRO"
        )
    }

    fun startPatternGamePlaying() {
        _patternState.update { it.copy(gameState = "MEMORIZING", round = 1, score = 0, lives = 3) }
        nextPatternRound()
    }

    private fun nextPatternRound() {
        val currentState = _patternState.value
        val nextRound = currentState.round
        val nextSeqSize = 2 + nextRound // start with sequence of 3 tiles
        
        val gridCount = currentState.gridCount
        val nextSequence = List(nextSeqSize) { Random.nextInt(gridCount) }
        
        _patternState.update { 
            it.copy(
                sequence = nextSequence,
                playerInput = emptyList(),
                isShowingSequence = true,
                gameState = "MEMORIZING"
            )
        }
        
        playPatternSequence(nextSequence)
    }

    private fun playPatternSequence(sequence: List<Int>) {
        patternSequenceJob?.cancel()
        patternSequenceJob = viewModelScope.launch {
            delay(1000) // initial pause
            val grade = playerProfile.value?.grade ?: 1
            // Speed adjusts by grade
            val duration = when (grade) {
                1, 2 -> 700L
                3 -> 500L
                else -> 350L
            }
            
            for (idx in sequence) {
                _patternState.update { it.copy(highlightedTileIndex = idx) }
                delay(duration)
                _patternState.update { it.copy(highlightedTileIndex = null) }
                delay(150L) // gap between flashes
            }
            
            _patternState.update { 
                it.copy(
                    isShowingSequence = false,
                    gameState = "PLAYING"
                )
            }
        }
    }

    fun onPatternTileClicked(tileIndex: Int) {
        val currentState = _patternState.value
        if (currentState.isShowingSequence || currentState.gameState != "PLAYING") return
        
        val expectedIndex = currentState.sequence[currentState.playerInput.size]
        val isCorrect = (tileIndex == expectedIndex)
        
        val newInput = currentState.playerInput + tileIndex
        
        if (isCorrect) {
            _patternState.update { it.copy(playerInput = newInput) }
            
            // Check if player has fully copied the sequence
            if (newInput.size == currentState.sequence.size) {
                val roundBonus = currentState.round * 10
                _patternState.update { 
                    it.copy(
                        score = it.score + roundBonus,
                        gameState = "SUCCESS"
                    )
                }
                
                // Pause and move to next round
                viewModelScope.launch {
                    delay(1500)
                    _patternState.update { it.copy(round = it.round + 1) }
                    nextPatternRound()
                }
            }
        } else {
            // Wrong click
            val nextLives = currentState.lives - 1
            if (nextLives <= 0) {
                _patternState.update { it.copy(lives = 0, gameState = "GAMEOVER") }
                saveFinalGameScore("PATTERN", currentState.score, currentState.round)
            } else {
                // Flash red and play sequence again
                _patternState.update { 
                    it.copy(
                        lives = nextLives,
                        playerInput = emptyList(),
                        gameState = "MEMORIZING"
                    )
                }
                playPatternSequence(currentState.sequence)
            }
        }
    }

    // ==========================================
    // Game 2: Logic Quest Logic
    // ==========================================
    fun startLogicQuest() {
        cancelAllJobs()
        val grade = playerProfile.value?.grade ?: 1
        val generated = LogicQuestGenerator.generateQuestions(grade, count = 10)
        
        _logicState.value = LogicQuestState(
            questions = generated,
            currentQuestionIndex = 0,
            score = 0,
            lives = 3,
            gameState = "INTRO"
        )
    }

    fun startLogicGamePlaying() {
        _logicState.update { it.copy(gameState = "PLAYING", currentQuestionIndex = 0, score = 0, lives = 3) }
        loadLogicQuestion(0)
    }

    private fun loadLogicQuestion(index: Int) {
        val questions = _logicState.value.questions
        if (index >= questions.size) {
            // Player answered all questions!
            _logicState.update { it.copy(gameState = "FINISHED") }
            saveFinalGameScore("LOGIC", _logicState.value.score, index)
            return
        }
        
        val grade = playerProfile.value?.grade ?: 1
        val questionTimer = when (grade) {
            1, 2 -> 20f
            3 -> 15f
            else -> 10f
        }
        
        _logicState.update { 
            it.copy(
                currentQuestionIndex = index,
                selectedOption = null,
                timeLeftSec = questionTimer,
                gameState = "PLAYING",
                feedbackMessage = ""
            )
        }
        
        startLogicTimer(questionTimer)
    }

    private fun startLogicTimer(startTime: Float) {
        logicTimerJob?.cancel()
        logicTimerJob = viewModelScope.launch {
            var timeRemaining = startTime
            while (timeRemaining > 0f) {
                delay(100)
                if (_logicState.value.gameState == "PLAYING") {
                    timeRemaining -= 0.1f
                    _logicState.update { it.copy(timeLeftSec = timeRemaining.coerceAtLeast(0f)) }
                } else {
                    break
                }
            }
            if (timeRemaining <= 0f && _logicState.value.gameState == "PLAYING") {
                // Time's up!
                handleLogicAnswerTimeout()
            }
        }
    }

    private fun handleLogicAnswerTimeout() {
        val currentState = _logicState.value
        val nextLives = currentState.lives - 1
        
        if (nextLives <= 0) {
            _logicState.update { 
                it.copy(
                    lives = 0, 
                    gameState = "GAMEOVER", 
                    feedbackMessage = "Time's Up! Game Over."
                ) 
            }
            saveFinalGameScore("LOGIC", currentState.score, currentState.currentQuestionIndex)
        } else {
            _logicState.update { 
                it.copy(
                    lives = nextLives, 
                    gameState = "FEEDBACK_WRONG",
                    feedbackMessage = "Oops! Time's Up!"
                ) 
            }
            viewModelScope.launch {
                delay(2000)
                loadLogicQuestion(currentState.currentQuestionIndex + 1)
            }
        }
    }

    fun submitLogicAnswer(answer: String) {
        val currentState = _logicState.value
        if (currentState.gameState != "PLAYING") return
        
        val question = currentState.questions[currentState.currentQuestionIndex]
        val isCorrect = (answer == question.correctAnswer)
        
        logicTimerJob?.cancel()
        
        if (isCorrect) {
            // Speed bonus score
            val speedBonus = (currentState.timeLeftSec * 3).toInt()
            val questionScore = 20 + speedBonus
            
            _logicState.update { 
                it.copy(
                    selectedOption = answer,
                    score = it.score + questionScore,
                    gameState = "FEEDBACK_CORRECT",
                    feedbackMessage = "Awesome! +$questionScore Points!"
                ) 
            }
            viewModelScope.launch {
                delay(1800)
                loadLogicQuestion(currentState.currentQuestionIndex + 1)
            }
        } else {
            val nextLives = currentState.lives - 1
            if (nextLives <= 0) {
                _logicState.update { 
                    it.copy(
                        selectedOption = answer,
                        lives = 0,
                        gameState = "GAMEOVER",
                        feedbackMessage = "Not quite! Game Over."
                    ) 
                }
                saveFinalGameScore("LOGIC", currentState.score, currentState.currentQuestionIndex)
            } else {
                _logicState.update { 
                    it.copy(
                        selectedOption = answer,
                        lives = nextLives,
                        gameState = "FEEDBACK_WRONG",
                        feedbackMessage = "Let's try the next one!"
                    ) 
                }
                viewModelScope.launch {
                    delay(2000)
                    loadLogicQuestion(currentState.currentQuestionIndex + 1)
                }
            }
        }
    }

    // ==========================================
    // Game 3: Pair Pop (Memory Cards) Logic
    // ==========================================
    fun startPairPop() {
        cancelAllJobs()
        val grade = playerProfile.value?.grade ?: 1
        
        // Match standard pairs based on Class
        val numPairs = when (grade) {
            1, 2 -> 3 // 3 pairs (6 cards)
            3 -> 6    // 6 pairs (12 cards)
            else -> 8 // 8 pairs (16 cards)
        }
        
        val emojis = listOf("🐶", "🐱", "🦁", "🐼", "🦊", "🐨", "🐸", "🍎", "🍕", "🚗", "🚀", "⭐️", "🎈", "🎁")
        val selectedEmojis = emojis.shuffled().take(numPairs)
        val cardEmojis = (selectedEmojis + selectedEmojis).shuffled()
        
        val initialCards = cardEmojis.mapIndexed { index, emoji ->
            MemoryCard(id = index, emoji = emoji)
        }

        _pairState.value = PairPopState(
            cards = initialCards,
            totalPairs = numPairs,
            score = 0,
            lives = 3,
            gameState = "INTRO"
        )
    }

    fun startPairGamePlaying() {
        _pairState.update { it.copy(gameState = "PLAYING", score = 0, matchedPairs = 0) }
        startPairTimer(45f)
    }

    private fun startPairTimer(startTime: Float) {
        pairTimerJob?.cancel()
        pairTimerJob = viewModelScope.launch {
            var timeRemaining = startTime
            while (timeRemaining > 0f) {
                delay(200)
                if (_pairState.value.gameState == "PLAYING") {
                    timeRemaining -= 0.2f
                    _pairState.update { it.copy(timeLeftSec = timeRemaining.coerceAtLeast(0f)) }
                } else {
                    break
                }
            }
            if (timeRemaining <= 0f && _pairState.value.gameState == "PLAYING") {
                _pairState.update { it.copy(gameState = "GAMEOVER") }
                saveFinalGameScore("PAIR", _pairState.value.score, _pairState.value.matchedPairs)
            }
        }
    }

    fun onCardClicked(index: Int) {
        val currentState = _pairState.value
        if (!currentState.canFlip || currentState.gameState != "PLAYING") return
        
        val clickedCard = currentState.cards[index]
        if (clickedCard.isFlipped || clickedCard.isMatched) return

        // Flip the clicked card
        val updatedCards = currentState.cards.mapIndexed { i, card ->
            if (i == index) card.copy(isFlipped = true) else card
        }

        if (currentState.firstSelectedIdx == null) {
            // First card flipped
            _pairState.update { 
                it.copy(
                    cards = updatedCards,
                    firstSelectedIdx = index
                )
            }
        } else if (currentState.secondSelectedIdx == null) {
            // Second card flipped
            _pairState.update { 
                it.copy(
                    cards = updatedCards,
                    secondSelectedIdx = index,
                    canFlip = false
                )
            }

            // Check match
            val firstCard = currentState.cards[currentState.firstSelectedIdx]
            val secondCard = currentState.cards[index]
            
            viewModelScope.launch {
                delay(800) // brief delay so kid can see the cards
                
                if (firstCard.emoji == secondCard.emoji) {
                    // Match found!
                    val finalCards = _pairState.value.cards.mapIndexed { i, card ->
                        if (i == currentState.firstSelectedIdx || i == index) {
                            card.copy(isMatched = true)
                        } else card
                    }
                    val nextMatchedCount = currentState.matchedPairs + 1
                    val matchScore = 30 + (currentState.timeLeftSec * 0.5).toInt()
                    val isFinished = nextMatchedCount == currentState.totalPairs
                    
                    _pairState.update { 
                        it.copy(
                            cards = finalCards,
                            matchedPairs = nextMatchedCount,
                            score = it.score + matchScore,
                            firstSelectedIdx = null,
                            secondSelectedIdx = null,
                            canFlip = true,
                            gameState = if (isFinished) "FINISHED" else "PLAYING"
                        )
                    }

                    if (isFinished) {
                        pairTimerJob?.cancel()
                        saveFinalGameScore("PAIR", _pairState.value.score, nextMatchedCount)
                    }
                } else {
                    // No match, flip back
                    val finalCards = _pairState.value.cards.mapIndexed { i, card ->
                        if (i == currentState.firstSelectedIdx || i == index) {
                            card.copy(isFlipped = false)
                        } else card
                    }
                    val nextLives = currentState.lives - 1
                    val isGameOver = nextLives <= 0
                    
                    _pairState.update { 
                        it.copy(
                            cards = finalCards,
                            lives = nextLives,
                            firstSelectedIdx = null,
                            secondSelectedIdx = null,
                            canFlip = !isGameOver,
                            gameState = if (isGameOver) "GAMEOVER" else "PLAYING"
                        )
                    }

                    if (isGameOver) {
                        pairTimerJob?.cancel()
                        saveFinalGameScore("PAIR", _pairState.value.score, currentState.matchedPairs)
                    }
                }
            }
        }
    }

    // ==========================================
    // Save Game Score
    // ==========================================
    private fun saveFinalGameScore(gameMode: String, finalScore: Int, levelReached: Int) {
        viewModelScope.launch {
            val grade = playerProfile.value?.grade ?: 1
            val newScore = GameScore(
                gameMode = gameMode,
                score = finalScore,
                grade = grade,
                levelReached = levelReached
            )
            repository.addScoreAndUpdatePlayerXp(newScore, playerProfile.value)
        }
    }

    fun saveAlphabetScore(finalScore: Int, level: Int) {
        saveFinalGameScore("ALPHABET", finalScore, level)
    }

    fun saveNumberScore(finalScore: Int, level: Int) {
        saveFinalGameScore("NUMBER", finalScore, level)
    }

    fun savePoemScore(finalScore: Int, level: Int) {
        saveFinalGameScore("POEM", finalScore, level)
    }

    override fun onCleared() {
        super.onCleared()
        cancelAllJobs()
    }
}
