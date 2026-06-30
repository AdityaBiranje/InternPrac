package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.InterviewViewModel

@Composable
fun OnboardingScreen(
    onComplete: (name: String, email: String, avatar: String) -> Unit,
    darkTheme: Boolean
) {
    var step by remember { mutableStateOf(1) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf("avatar_owl") }
    var forgotPasswordMode by remember { mutableStateOf(false) }
    
    val gradient = Brush.linearGradient(
        colors = if (darkTheme) {
            listOf(Color(0xFF0F172A), Color(0xFF1E1E38))
        } else {
            listOf(Color(0xFFEEF2F6), Color(0xFFE2E8F0))
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            // App Identity Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "App Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "InterviewAce",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> -width } + fadeOut()
                    )
                },
                label = "onboarding_steps"
            ) { targetStep ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    when (targetStep) {
                        1 -> {
                            Text(
                                text = "Ace Your SDE Interviews!",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "A Duolingo-style platform structured to build software mastery. Study 10 minutes a day with micro-sized drills, quizzes, and AI recommendations to land your dream job.",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            Button(
                                onClick = { step = 2 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("onboarding_next_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Get Started", fontSize = 18.dp.value.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        2 -> {
                            Text(
                                text = "Streaks & Gamification",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Build confidence with levels, customizable badges, XP collections, and a leaderboard. Keep your fire burning daily — miss a day and your streak resets unless you freeze it!",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(
                                    onClick = { step = 1 },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Back")
                                }
                                Button(
                                    onClick = { step = 3 },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Continue")
                                }
                            }
                        }
                        3 -> {
                            Text(
                                text = "AI Coach & Mock Interviews",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Powered by Google Gemini. Solve questions and get critical real-time explanations, chat with a private SDE coach, study custom roads, or attempt custom AI mock interviews with instant scores!",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(
                                    onClick = { step = 2 },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Back")
                                }
                                Button(
                                    onClick = { step = 4 },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Let's Go!")
                                }
                            }
                        }
                        4 -> {
                            // Account Setup (Auth Simulation)
                            if (forgotPasswordMode) {
                                Text(
                                    text = "Reset Password",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Enter your SDE registered email to receive mock password reset guidelines",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = { forgotPasswordMode = false },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Send Reset Link")
                                }
                                TextButton(
                                    onClick = { forgotPasswordMode = false },
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text("Back to log in")
                                }
                            } else {
                                Text(
                                    text = "Create Profile",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Dev Nickname") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("SDE Email Address") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text("Create Password") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Select SDE Avatar Character:",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.align(Alignment.Start)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                val avatars = listOf(
                                    Pair("avatar_owl", "Coding Owl"),
                                    Pair("avatar_lion", "Algorithmic Lion"),
                                    Pair("avatar_dragon", "Dev Dragon"),
                                    Pair("avatar_tiger", "Tech Tiger")
                                )
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    avatars.forEach { (avId, desc) ->
                                        val isSel = selectedAvatar == avId
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                                    else MaterialTheme.colorScheme.surface
                                                )
                                                .border(
                                                    width = if (isSel) 2.dp else 1.dp,
                                                    color = if (isSel) MaterialTheme.colorScheme.primary else Color.Gray,
                                                    shape = CircleShape
                                                )
                                                .clickable { selectedAvatar = avId },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when(avId) {
                                                    "avatar_owl" -> Icons.Default.Casino
                                                    "avatar_lion" -> Icons.Default.Face
                                                    "avatar_dragon" -> Icons.Default.SportsEsports
                                                    else -> Icons.Default.AccountCircle
                                                },
                                                contentDescription = desc,
                                                tint = if (isSel) MaterialTheme.colorScheme.primary else Color.Gray,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = {
                                        val finalName = name.ifEmpty { "SDE Aspirant" }
                                        val finalEmail = email.ifEmpty { "dev@example.com" }
                                        onComplete(finalName, finalEmail, selectedAvatar)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("signup_submit_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Begin SDE Prep", fontSize = 16.dp.value.sp, fontWeight = FontWeight.Bold)
                                }
                                
                                TextButton(
                                    onClick = { forgotPasswordMode = true },
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text("Forgot Password?")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
