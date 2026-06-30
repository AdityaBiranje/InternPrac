package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar

class InterviewRepository(
    private val questionDao: QuestionDao,
    private val userProgressDao: UserProgressDao,
    private val attemptDao: AttemptDao,
    private val badgeDao: BadgeDao,
    private val chatMessageDao: ChatMessageDao
) {
    val userProgress: Flow<UserProgress?> = userProgressDao.getUserProgress()
    val allAttempts: Flow<List<Attempt>> = attemptDao.getAllAttempts()
    val allBadges: Flow<List<Badge>> = badgeDao.getAllBadges()

    fun getQuestionsSubject(subject: String): Flow<List<Question>> = questionDao.getQuestionsBySubject(subject)
    fun getQuestionsCompany(company: String): Flow<List<Question>> = questionDao.getQuestionsByCompany(company)
    fun getAllQuestions(): Flow<List<Question>> = questionDao.getAllQuestions()

    fun getChatHistory(sessionType: String): Flow<List<ChatMessage>> = chatMessageDao.getChatMessages(sessionType)

    suspend fun addChatMessage(sessionType: String, isUser: Boolean, content: String) {
        chatMessageDao.insertMessage(
            ChatMessage(
                sessionType = sessionType,
                isUser = isUser,
                content = content
            )
        )
    }

    suspend fun clearChat(sessionType: String) {
        chatMessageDao.clearChat(sessionType)
    }

    suspend fun updateProgress(progress: UserProgress) {
        userProgressDao.insertOrUpdateUserProgress(progress)
    }

    suspend fun saveAttempt(attempt: Attempt) {
        attemptDao.insertAttempt(attempt)
        
        // Retrieve current progress and update streak/XP/level
        val currentProgress = userProgressDao.getUserProgressOnce() ?: UserProgress()
        
        // Handle streak logic
        var newStreak = currentProgress.streak
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val lastActive = currentProgress.lastActiveDate
        val differenceMs = today - lastActive
        val oneDayMs = 24 * 60 * 60 * 1000L

        if (lastActive == 0L) {
            newStreak = 1
        } else if (differenceMs in oneDayMs until (oneDayMs * 2)) {
            newStreak += 1
        } else if (differenceMs >= (oneDayMs * 2)) {
            // Did they miss a day? Check if they have streak freeze
            if (currentProgress.streakFreezeCount > 0) {
                // Keep the streak intact! Consume one freeze
                userProgressDao.insertOrUpdateUserProgress(
                    currentProgress.copy(
                        streakFreezeCount = currentProgress.streakFreezeCount - 1,
                        lastActiveDate = today
                    )
                )
                // Return early so we don't overwrite below
            } else {
                newStreak = 1 // reset
            }
        }

        // Add XP
        val totalXp = currentProgress.xp + attempt.xpEarned
        // 1 level per 1000 XP
        val newLevel = (totalXp / 500) + 1

        val updatedProgress = currentProgress.copy(
            streak = if(newStreak == currentProgress.streak) newStreak else newStreak,
            xp = totalXp,
            level = if (newLevel > currentProgress.level) newLevel else currentProgress.level,
            lastActiveDate = today,
            hearts = 3 // Refill lives after test completion
        )
        userProgressDao.insertOrUpdateUserProgress(updatedProgress)

        // Check for badge achievements
        checkAndUnlockBadges(updatedProgress)
    }

    suspend fun awardDailyXPReward(rewardAmount: Int) {
        val currentProgress = userProgressDao.getUserProgressOnce() ?: UserProgress()
        val totalXp = currentProgress.xp + rewardAmount
        val newLevel = (totalXp / 500) + 1
        
        userProgressDao.insertOrUpdateUserProgress(
            currentProgress.copy(
                xp = totalXp,
                level = if (newLevel > currentProgress.level) newLevel else currentProgress.level
            )
        )
    }

    suspend fun buyStreakFreeze() {
        val currentProgress = userProgressDao.getUserProgressOnce() ?: UserProgress()
        if (currentProgress.xp >= 150) {
            userProgressDao.insertOrUpdateUserProgress(
                currentProgress.copy(
                    xp = currentProgress.xp - 150,
                    streakFreezeCount = currentProgress.streakFreezeCount + 1
                )
            )
        }
    }

    suspend fun checkAndUnlockBadges(progress: UserProgress) {
        val badges = badgeDao.getAllBadges().firstOrNull() ?: emptyList()
        val hasBadge = { name: String -> badges.any { it.name == name } }

        // Unlock "First Step"
        if (!hasBadge("First Step") && progress.xp > 0) {
            badgeDao.insertBadge(
                Badge(
                    name = "First Step",
                    description = "Earned your first technical XP!",
                    iconName = "ic_badge_first_step"
                )
            )
        }

        // Unlock "Streak Master"
        if (!hasBadge("Streak Master") && progress.streak >= 3) {
            badgeDao.insertBadge(
                Badge(
                    name = "Streak Master",
                    description = "Maintained a 3-day interview prep streak!",
                    iconName = "ic_badge_streak"
                )
            )
        }

        // Unlock "Elite Coder"
        if (!hasBadge("Elite Coder") && progress.level >= 5) {
            badgeDao.insertBadge(
                Badge(
                    name = "Elite Coder",
                    description = "Reached Level 5 or higher!",
                    iconName = "ic_badge_level"
                )
            )
        }
    }

    suspend fun initializeDatabaseIfEmpty() {
        val count = questionDao.getQuestionCount()
        if (count > 0) return

        val sampleQuestions = listOf(
            // Data Structures
            Question(
                text = "What is the worst-case time complexity of searching in a binary search tree (BST)?",
                optionsString = "O(1)|O(log n)|O(n)|O(n log n)",
                correctOptionIndex = 2,
                explanation = "In the worst case, a binary search tree can become highly skewed (like a linked list), resulting in a time complexity of O(n) for searching.",
                subject = "Data Structures",
                difficulty = "Medium"
            ),
            Question(
                text = "Which data structure operates on a Last-In, First-Out (LIFO) basis?",
                optionsString = "Queue|Stack|Heap|Linked List",
                correctOptionIndex = 1,
                explanation = "A Stack handles insertion and deletion at the same end, making it operate on a Last-In, First-Out basis.",
                subject = "Data Structures",
                difficulty = "Easy"
            ),
            Question(
                text = "What is the time complexity to insert an element at the beginning of a singly-linked list of size n?",
                optionsString = "O(1)|O(log n)|O(n)|O(n log n)",
                correctOptionIndex = 0,
                explanation = "Inserting at the head of a linked list only requires modifying the head pointer which takes O(1) constant time.",
                subject = "Data Structures",
                difficulty = "Easy"
            ),
            // Algorithms
            Question(
                text = "What is the average runtime complexity of the Quick Sort algorithm?",
                optionsString = "O(n)|O(n log n)|O(n²)|O(log n)",
                correctOptionIndex = 1,
                explanation = "Quick Sort divides the list recursively. On average, the partition reduces sizes by half, achieving O(n log n) runtime.",
                subject = "Algorithms",
                difficulty = "Medium"
            ),
            Question(
                text = "Which algorithmic design paradigm does Dijkstra's shortest path algorithm use?",
                optionsString = "Dynamic Programming|Divide and Conquer|Greedy Strategy|Backtracking",
                correctOptionIndex = 2,
                explanation = "Dijkstra's shortest path algorithm greedily chooses the closest unvisited vertex, optimizing locally at each step.",
                subject = "Algorithms",
                difficulty = "Medium"
            ),
            Question(
                text = "Which sorting algorithm is stable and guarantees O(n log n) worst-case performance?",
                optionsString = "Quick Sort|Merge Sort|Selection Sort|Heap Sort",
                correctOptionIndex = 1,
                explanation = "Merge Sort guarantees O(n log n) complex bound in all cases and preserves relative order of duplicate elements (stable).",
                subject = "Algorithms",
                difficulty = "Hard"
            ),
            // OOP
            Question(
                text = "What is the core OOP concept that allows a subclass to provide a specific implementation of a method defined in its superclass?",
                optionsString = "Encapsulation|Abstraction|Method Overriding|Polymorphism",
                correctOptionIndex = 2,
                explanation = "Method overriding lets a subclass customize or override a superclass method implementation.",
                subject = "OOP",
                difficulty = "Easy"
            ),
            Question(
                text = "Which form of polymorphism is resolved during compilation time rather than runtime?",
                optionsString = "Method Overload|Method Override|Dynamic binding|Upcasting",
                correctOptionIndex = 0,
                explanation = "Method overloading (same name, changed params) is resolved at compile time, known as static polymorphism.",
                subject = "OOP",
                difficulty = "Easy"
            ),
            // DBMS
            Question(
                text = "In database transaction processing, what does the 'I' stand for in ACID properties?",
                optionsString = "Inheritance|Isolation|Index|Integrity",
                correctOptionIndex = 1,
                explanation = "Isolation guarantees that concurrently executed transactions do not interfere with each other.",
                subject = "DBMS",
                difficulty = "Easy"
            ),
            Question(
                text = "Which normal form addresses transitively nested dependencies?",
                optionsString = "1NF|2NF|3NF|BCNF",
                correctOptionIndex = 2,
                explanation = "Third Normal Form deals with eliminating transitive functional dependencies.",
                subject = "DBMS",
                difficulty = "Hard"
            ),
            // Operating Systems
            Question(
                text = "What is a major condition required to trigger a deadlock in an Operating System?",
                optionsString = "Mutual Exclusion|Preemption|Polling|No hold and wait",
                correctOptionIndex = 0,
                explanation = "The four Coffman conditions for deadlock are: Mutual Exclusion, Hold and Wait, No Preemption, and Circular Wait.",
                subject = "Operating Systems",
                difficulty = "Medium"
            ),
            // Computer Networks
            Question(
                text = "Which protocol operates at the Transport Layer of the OSI Model to provide connectionless transfer?",
                optionsString = "TCP|UDP|IP|HTTP",
                correctOptionIndex = 1,
                explanation = "User Datagram Protocol (UDP) is connectionless and operates at the Transport Layer.",
                subject = "Computer Networks",
                difficulty = "Easy"
            ),
            // AI / ML / Deep Learning / GenAI
            Question(
                text = "In deep learning, what is the activation function typically used in the hidden layers to solve vanishing gradients?",
                optionsString = "Sigmoid|Tanh|ReLU|Softmax",
                correctOptionIndex = 2,
                explanation = "ReLU (Rectified Linear Unit) has a constant gradient of 1 for active inputs, dampening the vanishing gradient issue.",
                subject = "AI/ML",
                difficulty = "Easy"
            ),
            Question(
                text = "What is the core architecture underpinning modern Large Language Models (LLMs) like GPT and Gemini?",
                optionsString = "RNN|CNN|Transformer|LSTM",
                correctOptionIndex = 2,
                explanation = "Transformers, introduced in 2017 with self-attention layers, power modern LLMs and ChatGPT/Gemini engines.",
                subject = "GenAI",
                difficulty = "Easy"
            ),
            
            // Company Specific (Google)
            Question(
                text = "Given a list of strings, how do you find the longest common prefix efficiently using a Trie? (A common Google Interview question)",
                optionsString = "DFS traverse until branch|Sort and compare ends|Loop comparison|Divide and conquer",
                correctOptionIndex = 0,
                explanation = "By building a Trie of all words, we inspect the single path branches till a multi-child fork or word termination is met.",
                subject = "Data Structures",
                company = "Google",
                difficulty = "Hard"
            ),
            // Company Specific (Microsoft)
            Question(
                text = "What algorithm is optimized to detect a cycle in a linked list in O(n) time and O(1) space? (A Microsoft Classic)",
                optionsString = "Hashmap storage|Binary search|Floyd's Tortoise and Hare|Two-pointer head-tail",
                correctOptionIndex = 2,
                explanation = "Floyd's cycle-finding algorithm moves a slow pointer by 1 and a fast pointer by 2. If they meet, a cycle exists.",
                subject = "Algorithms",
                company = "Microsoft",
                difficulty = "Medium"
            ),
            // Company Specific (Meta)
            Question(
                text = "How do you restore a sorted array containing index-swapped endpoints in O(1) auxiliary space? (Favored by Meta recruiters)",
                optionsString = "Quick Sort|Single scan pointers swap|Merge Sort |Double loop",
                correctOptionIndex = 1,
                explanation = "We scan from left and right to locate misplaced elements and perform a single swap in linear time & constant space.",
                subject = "Algorithms",
                company = "Meta",
                difficulty = "Hard"
            ),
            // Company Specific (Amazon)
            Question(
                text = "Which data structure is excellent for keeping track of the top k items sold in real-time? (Amazon system prep classic)",
                optionsString = "Sorted Array|Min-Heap|Hashmap|Binary Search Tree",
                correctOptionIndex = 1,
                explanation = "A Min-Heap of size k is perfect. When a new element comes, we compare to min in O(log k) to maintain the top k sold.",
                subject = "Data Structures",
                company = "Amazon",
                difficulty = "Medium"
            ),
            // Company Specific (OpenAI)
            Question(
                text = "To scale context training size of Generative Models, which attention optimization uses GPU SRAM memory blocks effectively?",
                optionsString = "Sparse Attention|FlashAttention|Multi-Query Attention|Windowed Attention",
                correctOptionIndex = 1,
                explanation = "FlashAttention increases execution efficiency by carefully chunking inputs between GPU HBM and fast SRAM.",
                subject = "GenAI",
                company = "OpenAI",
                difficulty = "Hard"
            )
        )

        questionDao.insertQuestions(sampleQuestions)
        
        // Seed default profile
        val defaultProfile = UserProgress(
            streak = 1,
            lastActiveDate = System.currentTimeMillis(),
            xp = 120,
            level = 1,
            hearts = 3
        )
        userProgressDao.insertOrUpdateUserProgress(defaultProfile)

        // Seed some initial achievements
        badgeDao.insertBadge(
            Badge(
                name = "Launch Off",
                description = "Successfully onboarded with InterviewAce!",
                iconName = "ic_badge_onboard"
            )
        )
    }
}
