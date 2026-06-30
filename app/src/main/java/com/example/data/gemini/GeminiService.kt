package com.example.data.gemini

import android.util.Log
import com.example.BuildConfig
import com.example.data.database.ChatMessage
import com.example.data.database.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    
    // OkHttpClient with 60-second timeouts as required by gemini-api skill
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private fun getApiKey(): String {
        return BuildConfig.GEMINI_API_KEY
    }

    /**
     * Executes direct REST API call to Gemini with structural instruction and prompt.
     */
    private suspend fun callGemini(
        systemInstruction: String,
        userPrompt: String,
        responseJson: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured!")
            return@withContext "API Configuration Error: Gemini API key is missing. Please configure it in the AI Studio Secrets panel."
        }

        val url = "$BASE_URL?key=$apiKey"
        val requestJson = JSONObject()
        
        // Setup contents part
        val partsArray = JSONArray().put(JSONObject().put("text", userPrompt))
        val contentsArray = JSONArray().put(JSONObject().put("parts", partsArray))
        requestJson.put("contents", contentsArray)

        // Setup system instructions if provided
        if (systemInstruction.isNotEmpty()) {
            val sysParts = JSONArray().put(JSONObject().put("text", systemInstruction))
            requestJson.put("systemInstruction", JSONObject().put("parts", sysParts))
        }

        // Setup generation config (like json response requested etc)
        val genConfig = JSONObject()
        if (responseJson) {
            genConfig.put("responseMimeType", "application/json")
        }
        genConfig.put("temperature", 0.7)
        requestJson.put("generationConfig", genConfig)

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = requestJson.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini call failed with code ${response.code}: $errBody")
                    return@withContext "Error ${response.code}: Failed to contact AI assistant."
                }
                
                val responseStr = response.body?.string() ?: ""
                val rootJson = JSONObject(responseStr)
                val candidates = rootJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text") ?: "No content"
                    }
                }
                "No visible text was returned from the AI model."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini Call", e)
            "Connection failed: ${e.localizedMessage ?: "Unknown network error"}"
        }
    }

    /**
     * SDE Interview prep chatbot coach response
     */
    suspend fun getCoachResponse(history: List<ChatMessage>, userPrompt: String): String {
        val systemInstruction = """
            You are "InterviewAce Coach", an expert SDE coaching assistant and interview preparation counselor.
            Your style is encouraging, highly motivational, like Duolingo, but professionally sound.
            Keep your messages structured, moderately short (1-2 paragraphs max), and extremely useful.
            Ask the user follow up SDE technical questions occasionally or give coding tips.
            If they write incorrect code, provide the right way immediately using markdown formatting.
        """.trimIndent()

        val fullHistoryBuilder = StringBuilder()
        for (msg in history.takeLast(10)) {
            val role = if (msg.isUser) "Candidate" else "Coach"
            fullHistoryBuilder.append("$role: ${msg.content}\n\n")
        }
        fullHistoryBuilder.append("Candidate: $userPrompt\n\nCoach:")

        return callGemini(systemInstruction, fullHistoryBuilder.toString())
    }

    /**
     * AI Mock Interviewer Chatbot
     */
    suspend fun getMockInterviewerResponse(history: List<ChatMessage>, userPrompt: String, topic: String): String {
        val systemInstruction = """
            You are "InterviewAce Mock Interviewer", a technical interviewer at top tier firms (Google, Microsoft, Meta).
            Conduct a highly interactive mock interview in a structured, conversational way.
            The focus topic is: $topic.
            - Ask exactly ONE question at a time.
            - Evaluate the candidate's last answer. Give brief, direct, and helpful critical SDE feedback.
            - Praise strong answers, but offer constructive, correct SDE insights.
            - Assign a hypothetical score range out of 10 for their answers.
            - Keep your responses under 150 words to maintain conversational velocity.
        """.trimIndent()

        val fullHistoryBuilder = StringBuilder()
        for (msg in history.takeLast(10)) {
            val role = if (msg.isUser) "Candidate" else "Interviewer"
            fullHistoryBuilder.append("$role: ${msg.content}\n\n")
        }
        fullHistoryBuilder.append("Candidate: $userPrompt\n\nInterviewer:")

        return callGemini(systemInstruction, fullHistoryBuilder.toString())
    }

    /**
     * Explain a quiz answer explanation
     */
    suspend fun getQuestionExplanation(
        questionText: String,
        options: List<String>,
        correctAnswer: String,
        selectedAnswer: String
    ): String {
        val sysInstruction = "You are a concise computer science professor clarifying MCQs."
        val prompt = """
            Explain this SDE interview question:
            Question: $questionText
            Options: ${options.joinToString(", ")}
            Correct Answer: $correctAnswer
            User Selected: $selectedAnswer
            
            Give a 3-bullet explanation:
            1. Why is '$correctAnswer' correct?
            2. Common SDE traps or complexity bounds related to this topic.
            3. A quick rule-of-thumb tip to remember this detail.
            Keep it under 100 words.
        """.trimIndent()
        return callGemini(sysInstruction, prompt)
    }

    /**
     * Generate dynamic AI recommended Study roadmap
     */
    suspend fun getStudyRoadmap(weakTopics: List<String>, strongTopics: List<String>): String {
        val sysInstruction = "You are a seasoned Silicon Valley engineering director generating targeted study paths."
        val weakList = if (weakTopics.isEmpty()) "General CSE topics" else weakTopics.joinToString(", ")
        val strongList = if (strongTopics.isEmpty()) "None declared yet" else strongTopics.joinToString(", ")
        
        val prompt = """
            Generate an Interview study roadmap based on:
            Strong areas: $strongList
            Weak/Untestable areas: $weakList
            
            Structure your response as a friendly Duolingo-style roadmap with:
            - **Phase 1: Bridge the Gaps** (3 bullet points addressing weak spots)
            - **Phase 2: Speed and Complexity** (2 bullet points on optimization)
            - **Phase 3: Company Level Polish** (2 bullet points on system design & domain mastery)
            Include a motivational SDE quote at the end. Keep it concise, energetic, and clean.
        """.trimIndent()
        return callGemini(sysInstruction, prompt)
    }

    /**
     * Generate dynamic companion MCQs
     */
    suspend fun generateBonusQuestions(subject: String, difficulty: String): List<Question> {
        val sysInstruction = "You are an automated computer science exam compiler. You must output exactly three questions in a JSON array format."
        val prompt = """
            Generate exactly 3 MCQ questions for:
            Subject: $subject
            Difficulty: $difficulty
            
            You MUST return ONLY a JSON array, with no markdown code block backticks (like ```json), no wrappers, and no extra text.
            JSON Array schema:
            [
              {
                "text": "The question description text?",
                "optionsString": "Option A|Option B|Option C|Option D",
                "correctOptionIndex": 0,
                "explanation": "Why this option is correct.",
                "subject": "$subject",
                "difficulty": "$difficulty"
              }
            ]
            Ensure proper escaping of quotes inside optionsString or explanation. correctOptionIndex must be 0, 1, 2, or 3.
        """.trimIndent()

        return try {
            val rawJson = callGemini(sysInstruction, prompt, responseJson = true)
            // Trim backticks in case LLM ignored request and returned blocks anyway
            val sanitized = rawJson.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            
            val jsonArray = JSONArray(sanitized)
            val list = mutableListOf<Question>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    Question(
                        text = obj.getString("text"),
                        optionsString = obj.getString("optionsString"),
                        correctOptionIndex = obj.getInt("correctOptionIndex"),
                        explanation = obj.getString("explanation"),
                        subject = obj.optString("subject", subject).trim(),
                        difficulty = obj.optString("difficulty", difficulty).trim()
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse generated bonus questions json", e)
            emptyList()
        }
    }
}
