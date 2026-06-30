package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.ui.theme.GlassBackground
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.UserProgress

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    userProgress: UserProgress,
    onBack: () -> Unit
) {
    var selectedLeagues by remember { mutableStateOf("Global") }
    val leagues = listOf("Global", "College", "Friends")

    // Seed mock competitor stats
    val competitors = when (selectedLeagues) {
        "Global" -> listOf(
            LeaderboardCompetitor("Sophia SDE", 5240, "avatar_lion"),
            LeaderboardCompetitor("Aravind Kumar", 4820, "avatar_dragon"),
            LeaderboardCompetitor("James Stanford", 3910, "avatar_owl"),
            LeaderboardCompetitor("You (${userProgress.name})", userProgress.xp, userProgress.avatar, isUser = true),
            LeaderboardCompetitor("Emily Spark", 2150, "avatar_tiger"),
            LeaderboardCompetitor("Kofi Bright", 1820, "avatar_owl")
        ).sortedByDescending { it.xp }
        "College" -> listOf(
            LeaderboardCompetitor("Rohan Patil", 3100, "avatar_tiger"),
            LeaderboardCompetitor("Divya Sharma", 2600, "avatar_owl"),
            LeaderboardCompetitor("You (${userProgress.name})", userProgress.xp, userProgress.avatar, isUser = true),
            LeaderboardCompetitor("Sneha Gupta", 1540, "avatar_lion"),
            LeaderboardCompetitor("Abhishek Rao", 920, "avatar_dragon")
        ).sortedByDescending { it.xp }
        else -> listOf(
            LeaderboardCompetitor("You (${userProgress.name})", userProgress.xp, userProgress.avatar, isUser = true),
            LeaderboardCompetitor("Alex Intern", 840, "avatar_owl"),
            LeaderboardCompetitor("Coding Bro", 510, "avatar_tiger")
        ).sortedByDescending { it.xp }
    }

    GlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
                    title = { Text("Competitive Leaderboard", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("leaderboard_back_button")) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
            // Trophy highlight card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(32.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Trophy",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Daily SDE League",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Top developers earn extra double XP weekend freezes!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // League selector Tab row
            TabRow(
                selectedTabIndex = leagues.indexOf(selectedLeagues),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                leagues.forEach { league ->
                    Tab(
                        selected = selectedLeagues == league,
                        onClick = { selectedLeagues = league },
                        text = { Text(league, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable competitors list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(competitors) { index, comp ->
                    val rank = index + 1
                    val isUser = comp.isUser

                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("competitor_row_$rank"),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Rank indicators
                                Card(
                                    modifier = Modifier.size(28.dp),
                                    shape = CircleShape,
                                    colors = CardDefaults.cardColors(
                                        containerColor = when(rank) {
                                            1 -> Color(0xFFFFD700) // Gold
                                            2 -> Color(0xFFC0C0C0) // Silver
                                            3 -> Color(0xFFCD7F32) // Bronze
                                            else -> Color.Transparent
                                        }
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            rank.toString(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (rank in 1..3) Color.DarkGray else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Avatar icon
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when(comp.avatarId) {
                                            "avatar_owl" -> Icons.Default.Casino
                                            "avatar_lion" -> Icons.Default.Face
                                            "avatar_dragon" -> Icons.Default.Stars
                                            else -> Icons.Default.Face
                                        },
                                        contentDescription = null,
                                        tint = if (isUser) MaterialTheme.colorScheme.primary else Color.Gray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = comp.name,
                                    fontWeight = if (isUser) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = "${comp.xp} XP",
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

data class LeaderboardCompetitor(
    val name: String,
    val xp: Int,
    val avatarId: String,
    val isUser: Boolean = false
)
