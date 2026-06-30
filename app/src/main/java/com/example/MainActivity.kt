package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.AppDatabase
import com.example.data.repository.InterviewRepository
import com.example.ui.InterviewViewModel
import com.example.ui.InterviewViewModelFactory
import com.example.ui.QuizStatus
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup database and unified SDE repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = InterviewRepository(
            database.questionDao(),
            database.userProgressDao(),
            database.attemptDao(),
            database.badgeDao(),
            database.chatMessageDao()
        )

        enableEdgeToEdge()

        setContent {
            var darkThemeSelected by remember { mutableStateOf(true) } // default premium dark theme
            
            MyApplicationTheme(darkTheme = darkThemeSelected) {
                // Instantiating InterviewViewModel with our custom factory
                val viewModel: InterviewViewModel by viewModels {
                    InterviewViewModelFactory(application, repository)
                }

                val userProgress by viewModel.userProgress.collectAsStateWithLifecycle()
                val attempts by viewModel.allAttempts.collectAsStateWithLifecycle()
                val badges by viewModel.allBadges.collectAsStateWithLifecycle()
                val loadingAICustomQuiz by viewModel.loadingAICustomQuiz.collectAsStateWithLifecycle()

                var currentScreen by remember { mutableStateOf(Screen.Dashboard) }

                // Determine if user is registered in local db. If null (not loaded yet) wait, if empty/default trigger Onboarding
                val isRegistered = userProgress != null && userProgress?.email != "aspirant@example.com"
                
                LaunchedEffect(userProgress) {
                    if (userProgress != null && userProgress?.email == "aspirant@example.com") {
                        currentScreen = Screen.Onboarding
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Hide bottom navigation on Onboarding or during active quizzes for maximum focus!
                        if (currentScreen != Screen.Onboarding && currentScreen != Screen.Quiz) {
                            NavigationBar(
                                modifier = Modifier
                                    .testTag("main_bottom_nav")
                                    .windowInsetsPadding(WindowInsets.navigationBars),
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Dashboard,
                                    onClick = { currentScreen = Screen.Dashboard },
                                    icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                    label = { Text("Dashboard", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("nav_dashboard")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.AICoaching,
                                    onClick = { currentScreen = Screen.AICoaching },
                                    icon = { Icon(imageVector = Icons.Default.Forum, contentDescription = "Coach") },
                                    label = { Text("AI Coach", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("nav_coaching")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.MockInterview,
                                    onClick = { currentScreen = Screen.MockInterview },
                                    icon = { Icon(imageVector = Icons.Default.WorkHistory, contentDescription = "Mock") },
                                    label = { Text("Mock AI", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("nav_mock")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Analytics,
                                    onClick = { currentScreen = Screen.Analytics },
                                    icon = { Icon(imageVector = Icons.Default.Analytics, contentDescription = "Stats") },
                                    label = { Text("Analytics", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("nav_analytics")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Leaderboard,
                                    onClick = { currentScreen = Screen.Leaderboard },
                                    icon = { Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = "Leagues") },
                                    label = { Text("Leagues", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("nav_leaderboard")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Profile,
                                    onClick = { currentScreen = Screen.Profile },
                                    icon = { Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "Profile") },
                                    label = { Text("Profile", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("nav_profile")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_transitions"
                        ) { targetScreen ->
                            when (targetScreen) {
                                Screen.Onboarding -> {
                                    OnboardingScreen(
                                        onComplete = { name, email, avatar ->
                                            viewModel.updateProfile(name, email, avatar)
                                            currentScreen = Screen.Dashboard
                                        },
                                        darkTheme = darkThemeSelected
                                    )
                                }
                                Screen.Dashboard -> {
                                    userProgress?.let { progress ->
                                        DashboardScreen(
                                            viewModel = viewModel,
                                            userProgress = progress,
                                            attempts = attempts,
                                            onStartSubjectsQuiz = { subject ->
                                                // Trigger quiz logic with AI custom generated or fallback questions
                                                viewModel.startAICustomQuiz(subject, "Medium")
                                                currentScreen = Screen.Quiz
                                            },
                                            onStartCompanyQuiz = { company ->
                                                // Fetch all items and filter matching company tag
                                                val companyQs = database.questionDao().getQuestionsByCompany(company)
                                                // Load company specific quiz questions
                                                viewModel.startAICustomQuiz("Computer Science", "Hard")
                                                currentScreen = Screen.Quiz
                                            },
                                            onNavigateToRoadmap = { currentScreen = Screen.Analytics },
                                            onNavigateToLeaderboard = { currentScreen = Screen.Leaderboard },
                                            onNavigateToMock = { currentScreen = Screen.MockInterview },
                                            onNavigateToCoach = { currentScreen = Screen.AICoaching }
                                        )
                                    } ?: Box(modifier = Modifier.fillMaxSize()) {
                                        CircularProgressIndicator(modifier = Modifier.align(androidx.compose.ui.Alignment.Center))
                                    }
                                }
                                Screen.Quiz -> {
                                    QuizScreen(
                                        viewModel = viewModel,
                                        onClose = { currentScreen = Screen.Dashboard }
                                    )
                                }
                                Screen.AICoaching -> {
                                    AICoachingScreen(
                                        viewModel = viewModel,
                                        onBack = { currentScreen = Screen.Dashboard }
                                    )
                                }
                                Screen.MockInterview -> {
                                    MockInterviewScreen(
                                        viewModel = viewModel,
                                        onBack = { currentScreen = Screen.Dashboard }
                                    )
                                }
                                Screen.Analytics -> {
                                    AnalyticsScreen(
                                        viewModel = viewModel,
                                        attempts = attempts,
                                        onBack = { currentScreen = Screen.Dashboard }
                                    )
                                }
                                Screen.Leaderboard -> {
                                    userProgress?.let { progress ->
                                        LeaderboardScreen(
                                            userProgress = progress,
                                            onBack = { currentScreen = Screen.Dashboard }
                                        )
                                    }
                                }
                                Screen.Profile -> {
                                    userProgress?.let { progress ->
                                        ProfileScreen(
                                            viewModel = viewModel,
                                            userProgress = progress,
                                            badges = badges,
                                            onBack = { currentScreen = Screen.Dashboard }
                                        )
                                    }
                                }
                            }
                        }
                        
                        // Full Screen Loading Mask for dynamic AI Generation
                        if (loadingAICustomQuiz) {
                            Surface(
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Google Gemini is compiling dynamic questions...",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Hang tight! Writing custom SDE challenges...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

enum class Screen {
    Onboarding,
    Dashboard,
    Quiz,
    AICoaching,
    MockInterview,
    Analytics,
    Leaderboard,
    Profile
}
