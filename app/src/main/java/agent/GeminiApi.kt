package com.example.task_tracker_v2.agent

import com.example.task_tracker_v2.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

data class GeminiResult(
    val text: String? = null,
    val toolCalls: List<GeminiToolCall> = emptyList()
)

data class GeminiToolCall(
    val id: String,
    val name: String,
    val arguments: JSONObject
) {
    fun getValue(): String? {
        val key = when (name) {
            "set_theme_color" -> "color"
            "set_font" -> "font"
            "set_font_size" -> "size"
            else -> return null
        }

        return arguments.optString(key).takeIf { it.isNotBlank() }
    }
}
object GeminiApi : LlmClient {

    private const val URL =
        "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"

    private const val MODEL = "gemini-3.5-flash-lite"

    private const val SYSTEM_PROMPT =
        "You are an Android task tracker app assistant. Keep replies short and in English. " +
        "You can only change the app appearance when the user asks. " +
        "Use the available tools to change theme color, font, or font size. " +
        "Never claim a setting was changed unless you call the corresponding tool. " +
        "If the user asks for something unrelated, politely explain your limited capabilities."

    private val client = OkHttpClient()

    private fun createEnumTool(
        name: String,
        description: String,
        parameterName: String,
        parameterDescription: String,
        allowedValues: List<String>
    ): JSONObject {

        return JSONObject().apply {
            put("type", "function")

            put("function", JSONObject().apply {
                put("name", name)
                put("description", description)

                put("parameters", JSONObject().apply {
                    put("type", "object")

                    put("properties", JSONObject().apply {
                        put(parameterName, JSONObject().apply {
                            put("type", "string")
                            put("description", parameterDescription)
                            put("enum", JSONArray(allowedValues))
                        })
                    })

                    put("required", JSONArray().put(parameterName))
                })
            })
        }
    }

    private fun buildTools(): JSONArray {
        return JSONArray().apply {

            put(createEnumTool(
                name = "set_theme_color",
                description = "Changes the application theme color.",
                parameterName = "color",
                parameterDescription = "The desired theme color.",
                allowedValues = listOf("blue", "green", "purple", "red")
            ))

            put(createEnumTool(
                name = "set_font",
                description = "Changes the application font family.",
                parameterName = "font",
                parameterDescription = "The desired font family.",
                allowedValues = listOf("roboto", "serif", "monospace")
            ))

            put(createEnumTool(
                name = "set_font_size",
                description = "Changes the application font size.",
                parameterName = "size",
                parameterDescription = "The desired font size.",
                allowedValues = listOf("small", "medium", "large")
            ))
        }
    }
    private fun validateToolCall(toolCall: GeminiToolCall): Boolean {

        val argumentName: String
        val allowedValues: List<String>

        when (toolCall.name) {

            "set_theme_color" -> {
                argumentName = "color"
                allowedValues = listOf("blue", "green", "purple", "red")
            }

            "set_font" -> {
                argumentName = "font"
                allowedValues = listOf("roboto", "serif", "monospace")
            }

            "set_font_size" -> {
                argumentName = "size"
                allowedValues = listOf("small", "medium", "large")
            }

            else -> return false
        }

        if (toolCall.arguments.length() != 1 ||
            !toolCall.arguments.has(argumentName)
        ) {
            return false
        }

        val value = toolCall.arguments.optString(argumentName)

        return value in allowedValues
    }
    override suspend fun generateText(prompt: String, history: JSONArray): GeminiResult =
        withContext(Dispatchers.IO) {

            val apiKey = BuildConfig.GEMINI_API_KEY

            require(apiKey.isNotBlank()) {
                "Gemini API Key is missing"
            }


            val requestBody = JSONObject().apply {
                put("model", MODEL)

                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", SYSTEM_PROMPT)
                    })

                    for (i in 0 until history.length()) {
                        put(history.getJSONObject(i))
                    }

                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("tools", buildTools())
                put("tool_choice", "auto")
            }


            val body = requestBody.toString()
                .toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url(URL)
                .header("Authorization", "Bearer $apiKey")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->

                val responseText = response.body?.string().orEmpty()

                if (!response.isSuccessful) {
                    val errorMessage = when (response.code) {
                        400 -> "Invalid request. Please check the message."
                        401, 403 -> "API key is invalid or access is denied."
                        429 -> "Too many requests. Please try again later."
                        in 500..599 -> "Gemini server is temporarily unavailable."
                        else -> "Gemini API error: ${response.code}"
                    }

                    throw IOException(errorMessage)
                }

                val jsonResponse = JSONObject(responseText)

                val message = jsonResponse
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")

// Read normal text response
                val content = message.optString("content")
                    .takeIf { it.isNotBlank() && it != "null" }

// Read tool calls, if Gemini returned any
                val toolCallsJson = message.optJSONArray("tool_calls")
                val toolCalls = mutableListOf<GeminiToolCall>()

                if (toolCallsJson != null) {
                    for (i in 0 until toolCallsJson.length()) {

                        val toolCall = toolCallsJson.getJSONObject(i)
                        val function = toolCall.getJSONObject("function")

                        val id = toolCall.getString("id")
                        val name = function.getString("name")
                        val arguments = JSONObject(
                            function.getString("arguments")
                        )

                        val parsedToolCall = GeminiToolCall(
                            id = id,
                            name = name,
                            arguments = arguments
                        )

                        if (validateToolCall(parsedToolCall)) {
                            toolCalls.add(parsedToolCall)
                        } else {
                            throw IOException("Gemini returned an invalid tool call: $name")
                        }
                    }
                }

                if (content == null && toolCalls.isEmpty()) {
                    throw IOException("Gemini returned an empty response")
                }

                GeminiResult(
                    text = content,
                    toolCalls = toolCalls
                )
            }
        }
}
