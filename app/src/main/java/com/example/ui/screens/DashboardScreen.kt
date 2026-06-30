package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.Question
import com.example.data.database.UserProgress
import com.example.data.database.Attempt
import com.example.ui.InterviewViewModel
import com.example.ui.theme.GlassBackground
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassTheme


@Composable
fun DashboardScreen(
    viewModel: InterviewViewModel,
    userProgress: UserProgress,
    attempts: List<Attempt>,
    onStartSubjectsQuiz: (subject: String) -> Unit,
    onStartCompanyQuiz: (company: String) -> Unit,
    onNavigateToRoadmap: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToMock: () -> Unit,
    onNavigateToCoach: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Core CS") }

    val categories = listOf("Core CS", "Languages", "Specialized", "Assessments")

    val subjectsMap = mapOf(
        "Core CS" to listOf(
            SubjectItem("Data Structures", Icons.Default.Dataset),
            SubjectItem("Algorithms", Icons.Default.Timeline),
            SubjectItem("OOP", Icons.Default.DataObject),
            SubjectItem("DBMS", Icons.Default.Storage),
            SubjectItem("Operating Systems", Icons.Default.Terminal),
            SubjectItem("Computer Networks", Icons.Default.SettingsEthernet)
        ),
        "Languages" to listOf(
            SubjectItem("Python", Icons.Default.Code),
            SubjectItem("Java", Icons.Default.IntegrationInstructions),
            SubjectItem("C++", Icons.Default.Code),
            SubjectItem("JavaScript", Icons.Default.Terminal),
            SubjectItem("Web Development", Icons.Default.Web)
        ),
        "Specialized" to listOf(
            SubjectItem("AI/ML", Icons.Default.Psychology),
            SubjectItem("deep learning", Icons.Default.Memory),
            SubjectItem("GenAI", Icons.Default.AutoAwesome),
            SubjectItem("Software Engineering", Icons.Default.Architecture),
            SubjectItem("SDLC", Icons.Default.ViewWeek)
        ),
        "Assessments" to listOf(
            SubjectItem("Aptitude", Icons.Default.Calculate),
            SubjectItem("Verbal Ability", Icons.Default.Translate)
        )
    )

    val companies = listOf(
        CompanyTrack("Google", Color(0xFFEA4335)),
        CompanyTrack("Meta", Color(0xFF1877F2)),
        CompanyTrack("Microsoft", Color(0xFFF25022)),
        CompanyTrack("Amazon", Color(0xFFFF9900)),
        CompanyTrack("OpenAI", Color(0xFF10A37F)),
        CompanyTrack("Apple", Color(0xFF555555)),
        CompanyTrack("Netflix", Color(0xFFE50914)),
        CompanyTrack("Infosys", Color(0xFF007CC3)),
        CompanyTrack("TCS", Color(0xFF1E2229)),
        CompanyTrack("Wipro", Color(0xFF512DA8)),
        CompanyTrack("Cognizant", Color(0xFF0033A0)),
        CompanyTrack("Accenture", Color(0xFFA12BFF))
    )

    // Calculate aggregated statistics
    val totalSolved = attempts.sumOf { it.totalQuestions }
    val correctSolved = attempts.sumOf { it.correctQuestions }
    val accuracy = if (totalSolved > 0) (correctSolved * 100) / totalSolved else 0
    val readinessScore = calculateReadinessScore(attempts)

    GlassBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcomer & Streak Display
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("welcome_card"),
                    shape = RoundedCornerShape(32.dp)
                ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Welcome back,",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = userProgress.name,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        // Circular Level Track
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(54.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { userProgress.getXpProgress() },
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.tertiary,
                                strokeWidth = 5.dp,
                                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Lvl",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = userProgress.level.toString(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Rank: ${userProgress.getLevelTitle()}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Streak Flame & Stats Quick-Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickStatItem(
                            icon = Icons.Default.LocalFireDepartment,
                            value = "${userProgress.streak} Days",
                            label = "Prep Streak",
                            iconColor = MaterialTheme.colorScheme.secondary
                        )

                        VerticalDivider(
                            modifier = Modifier
                                .height(32.dp)
                                .width(1.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        )

                        QuickStatItem(
                            icon = Icons.Default.Bolt,
                            value = "${userProgress.xp} XP",
                            label = "Total Energy",
                            iconColor = MaterialTheme.colorScheme.tertiary
                        )

                        VerticalDivider(
                            modifier = Modifier
                                .height(32.dp)
                                .width(1.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        )

                        QuickStatItem(
                            icon = Icons.Default.TrendingUp,
                            value = "$readinessScore%",
                            label = "SDE Readiness",
                            iconColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Daily SDE Tasks Selector Banner (Duolingo style)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStartSubjectsQuiz(subjectsMap["Core CS"]?.first()?.name ?: "Data Structures") }
                    .testTag("daily_task_card"),
                colors = CardDefaults.cardColors(
                    containerColor = GlassTheme.PurplePrimary
                ),
                shape = RoundedCornerShape(32.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = "Play Daily Target",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "START TODAY'S DRILLS",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Solve 10 curated MCQs. Protect your streak!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        // SDE AI Diagnosis Study Roadmaps card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToRoadmap() }
                    .testTag("study_plan_card"),
                shape = RoundedCornerShape(32.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Map",
                        tint = GlassTheme.PurplePrimary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DIAGNOSTIC STUDY ROADMAP",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GlassTheme.PurplePrimary
                        )
                        Text(
                            text = "Let Gemini analyze your weak areas and assemble a target syllabus.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Subjects Core Syllabus Lists
        item {
            Column {
                Text(
                    text = "Track Syllabus By Topic",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Category selection tabs
                ScrollableTabRow(
                    selectedTabIndex = categories.indexOf(selectedCategory),
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[categories.indexOf(selectedCategory)]),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                ) {
                    categories.forEach { cat ->
                        Tab(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            text = { Text(cat, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Subject Items list display
                val list = subjectsMap[selectedCategory] ?: emptyList()
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    list.forEach { subject ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStartSubjectsQuiz(subject.name) }
                                .testTag("subject_card_${subject.name}"),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = subject.icon,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = subject.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Start topic quizzes",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Company specific Tracks Block description
        item {
            Column {
                Text(
                    text = "Faang & Corporate Custom Tracks",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Text(
                    text = "Unlock high-yield preparation drills tailored for target companies:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Render grid flow
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.height(290.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    userScrollEnabled = true
                ) {
                    items(companies) { company ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStartCompanyQuiz(company.name) }
                                .testTag("company_card_${company.name}"),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(company.accentColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = company.name.take(1),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = company.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Target Drills",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
fun QuickStatItem(
    icon: ImageVector,
    value: String,
    label: String,
    iconColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

data class SubjectItem(val name: String, val icon: ImageVector)
data class CompanyTrack(val name: String, val accentColor: Color)

fun calculateReadinessScore(attempts: List<Attempt>): Int {
    if (attempts.isEmpty()) return 20 // Base starter SDE rating
    val avgAcc = (attempts.sumOf { it.correctQuestions * 100 } / attempts.sumOf { it.totalQuestions })
    // Scale readiness score taking into account number of attempts (up to 100%)
    val volumeModifier = (attempts.size * 5).coerceAtMost(30)
    return (avgAcc * 0.7 + volumeModifier).toInt().coerceAtMost(100)
}
