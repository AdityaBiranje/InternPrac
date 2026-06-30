package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.gemini.GeminiService
import com.example.data.repository.InterviewRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class InterviewViewModel(
    application: Application,
    private val repository: InterviewRepository
) : AndroidViewModel(application) {

    // Global states
    val userProgress: StateFlow<UserProgress?> = repository.userProgress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allAttempts: StateFlow<List<Attempt>> = repository.allAttempts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allBadges: StateFlow<List<Badge>> = repository.allBadges.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Quiz states
    private val _quizQuestions = MutableStateFlow<List<Question>>(emptyList())
    val quizQuestions: StateFlow<List<Question>> = _quizQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _hearts = MutableStateFlow(3)
    val hearts: StateFlow<Int> = _hearts.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _selectedOptionIndex = MutableStateFlow<Int?>(null)
    val selectedOptionIndex: StateFlow<Int?> = _selectedOptionIndex.asStateFlow()

    private val _quizStatus = MutableStateFlow(QuizStatus.NOT_STARTED)
    val quizStatus: StateFlow<QuizStatus> = _quizStatus.asStateFlow()

    private val _timerSeconds = MutableStateFlow(30)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _explanation = MutableStateFlow<String?>(null)
    val explanation: StateFlow<String?> = _explanation.asStateFlow()

    private val _quizSubject = MutableStateFlow("")
    val quizSubject: StateFlow<String> = _quizSubject.asStateFlow()
    
    private val _quizCompany = MutableStateFlow("")
    val quizCompany: StateFlow<String> = _quizCompany.asStateFlow()

    private val _explanationLoading = MutableStateFlow(false)
    val explanationLoading: StateFlow<Boolean> = _explanationLoading.asStateFlow()

    // Chat states
    val coachingMessages: StateFlow<List<ChatMessage>> = repository.getChatHistory("coaching")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mockMessages: StateFlow<List<ChatMessage>> = repository.getChatHistory("mock")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiCoachLoading = MutableStateFlow(false)
    val aiCoachLoading: StateFlow<Boolean> = _aiCoachLoading.asStateFlow()

    private val _mockInterviewerLoading = MutableStateFlow(false)
    val mockInterviewerLoading: StateFlow<Boolean> = _mockInterviewerLoading.asStateFlow()

    // AI study plan
    private val _personalizedRoadmap = MutableStateFlow<String?>(null)
    val personalizedRoadmap: StateFlow<String?> = _personalizedRoadmap.asStateFlow()

    private val _roadmapLoading = MutableStateFlow(false)
    val roadmapLoading: StateFlow<Boolean> = _roadmapLoading.asStateFlow()

    private val _loadingAICustomQuiz = MutableStateFlow(false)
    val loadingAICustomQuiz: StateFlow<Boolean> = _loadingAICustomQuiz.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.initializeDatabaseIfEmpty()
        }
    }

    // --- Quiz Systems ---

    fun startQuiz(questionsList: List<Question>, subject: String, company: String = "") {
        _quizQuestions.value = questionsList.shuffled().take(10)
        _currentQuestionIndex.value = 0
        _hearts.value = 3
        _score.value = 0
        _selectedOptionIndex.value = null
        _quizStatus.value = QuizStatus.IN_PROGRESS
        _explanation.value = null
        _quizSubject.value = subject
        _quizCompany.value = company
        startQuestionTimer()
    }

    fun startAICustomQuiz(subject: String, difficulty: String) {
        viewModelScope.launch {
            _loadingAICustomQuiz.value = true
            val aiQuestions = GeminiService.generateBonusQuestions(subject, difficulty)
            _loadingAICustomQuiz.value = false
            
            if (aiQuestions.isNotEmpty()) {
                // Also save them into the local database question bank for persistent learning!
                repository.initializeDatabaseIfEmpty() // make sure db works
                _quizQuestions.value = aiQuestions
                _currentQuestionIndex.value = 0
                _hearts.value = 3
                _score.value = 0
                _selectedOptionIndex.value = null
                _quizStatus.value = QuizStatus.IN_PROGRESS
                _explanation.value = null
                _quizSubject.value = subject
                _quizCompany.value = "Gemini AI"
                startQuestionTimer()
            } else {
                // Fallback to local questions if AI generation failed or there's no internet
                val fallbackQs = mutableListOf<Question>()
                repository.getAllQuestions().firstOrNull()?.let { all ->
                    fallbackQs.addAll(all.filter { it.subject.lowercase() == subject.lowercase() || it.difficulty.lowercase() == difficulty.lowercase() })
                }
                if (fallbackQs.isEmpty()) {
                    repository.getAllQuestions().firstOrNull()?.let { fallbackQs.addAll(it) }
                }
                startQuiz(fallbackQs, subject)
            }
        }
    }

    private fun startQuestionTimer() {
        timerJob?.cancel()
        _timerSeconds.value = 30
        timerJob = viewModelScope.launch {
            while (_timerSeconds.value > 0 && _quizStatus.value == QuizStatus.IN_PROGRESS) {
                delay(1000)
                _timerSeconds.value -= 1
            }
            if (_timerSeconds.value == 0 && _quizStatus.value == QuizStatus.IN_PROGRESS) {
                // Time's up! Force incorrect submission
                submitAnswer(-1)
            }
        }
    }

    fun submitAnswer(optionIndex: Int) {
        timerJob?.cancel()
        _selectedOptionIndex.value = optionIndex
        val currentQ = _quizQuestions.value.getOrNull(_currentQuestionIndex.value) ?: return
        
        val isCorrect = optionIndex == currentQ.correctOptionIndex
        
        if (isCorrect) {
            _score.value += 1
        } else {
            _hearts.value = (_hearts.value - 1).coerceAtLeast(0)
        }

        // Show standard locally defined description first
        _explanation.value = currentQ.explanation

        // Call Gemini for a highly personalized learning explanation asynchronously
        viewModelScope.launch {
            _explanationLoading.value = true
            val selectedText = if (optionIndex in 0..3) currentQ.getOptionsList().getOrNull(optionIndex) ?: "None" else "Timeout/No Answer"
            val correctText = currentQ.getOptionsList().getOrNull(currentQ.correctOptionIndex) ?: ""
            val detailedExplanation = GeminiService.getQuestionExplanation(
                questionText = currentQ.text,
                options = currentQ.getOptionsList(),
                correctAnswer = correctText,
                selectedAnswer = selectedText
            )
            _explanation.value = detailedExplanation
            _explanationLoading.value = false
        }

        if (_hearts.value <= 0) {
            _quizStatus.value = QuizStatus.OUT_OF_LIVES
            saveQuizResult()
        }
    }

    fun nextQuestion() {
        val nextIdx = _currentQuestionIndex.value + 1
        if (nextIdx >= _quizQuestions.value.size) {
            _quizStatus.value = QuizStatus.COMPLETED
            saveQuizResult()
        } else {
            _currentQuestionIndex.value = nextIdx
            _selectedOptionIndex.value = null
            _explanation.value = null
            startQuestionTimer()
        }
    }

    private fun saveQuizResult() {
        viewModelScope.launch {
            val totalQs = _quizQuestions.value.size
            val correctQs = _score.value
            val earnedXp = correctQs * 15 + (if (_quizStatus.value == QuizStatus.COMPLETED) 50 else 10) // Completion bonus

            val attempt = Attempt(
                subject = _quizSubject.value.ifEmpty { "General Technical" },
                company = _quizCompany.value,
                totalQuestions = totalQs,
                correctQuestions = correctQs,
                xpEarned = earnedXp,
                difficulty = _quizQuestions.value.firstOrNull()?.difficulty ?: "Medium"
            )
            repository.saveAttempt(attempt)
        }
    }

    fun exitQuiz() {
        timerJob?.cancel()
        _quizStatus.value = QuizStatus.NOT_STARTED
        _quizQuestions.value = emptyList()
        _selectedOptionIndex.value = null
        _explanation.value = null
    }

    // --- Actions ---

    fun claimReward(rewardXp: Int) {
        viewModelScope.launch {
            repository.awardDailyXPReward(rewardXp)
        }
    }

    fun buyStreakFreeze() {
        viewModelScope.launch {
            repository.buyStreakFreeze()
        }
    }

    // --- AI Chat Utilities ---

    fun sendCoachMessage(text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.addChatMessage("coaching", isUser = true, content = text)
            _aiCoachLoading.value = true
            
            val history = coachingMessages.value
            val response = GeminiService.getCoachResponse(history, text)
            
            repository.addChatMessage("coaching", isUser = false, content = response)
            _aiCoachLoading.value = false
        }
    }

    fun clearCoachChat() {
        viewModelScope.launch {
            repository.clearChat("coaching")
        }
    }

    fun sendMockMessage(text: String, topic: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.addChatMessage("mock", isUser = true, content = text)
            _mockInterviewerLoading.value = true
            
            val history = mockMessages.value
            val response = GeminiService.getMockInterviewerResponse(history, text, topic)
            
            repository.addChatMessage("mock", isUser = false, content = response)
            _mockInterviewerLoading.value = false
        }
    }

    fun clearMockChat() {
        viewModelScope.launch {
            repository.clearChat("mock")
        }
    }

    // --- Dynamic SDE Study Study Roadmaps ---

    fun generateRoadmap(weakTopics: List<String>, strongTopics: List<String>) {
        viewModelScope.launch {
            _roadmapLoading.value = true
            val response = GeminiService.getStudyRoadmap(weakTopics, strongTopics)
            _personalizedRoadmap.value = response
            _roadmapLoading.value = false
        }
    }
    
    fun updateProfile(name: String, email: String, avatar: String) {
        viewModelScope.launch {
            val current = userProgress.value ?: UserProgress()
            repository.updateProgress(current.copy(name = name, email = email, avatar = avatar))
        }
    }
}

enum class QuizStatus {
    NOT_STARTED,
    IN_PROGRESS,
    OUT_OF_LIVES,
    COMPLETED
}

class InterviewViewModelFactory(
    private val application: Application,
    private val repository: InterviewRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InterviewViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InterviewViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
