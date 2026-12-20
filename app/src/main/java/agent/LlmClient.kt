package com.example.task_tracker_v2.agent

import org.json.JSONArray

interface LlmClient {
    suspend fun generateText(
        prompt: String,
        history: JSONArray
    ): GeminiResult
}
