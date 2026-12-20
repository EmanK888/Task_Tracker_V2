package com.example.task_tracker_v2.agent

import kotlinx.coroutines.CancellationException
import org.json.JSONArray

data class AgentResponse(
    val message: String,
    val isError: Boolean = false
)

class Agent(
    private val llmClient: LlmClient,
    private val settingsRepository: SettingsRepository
) {

    suspend fun process(
        prompt: String,
        history: JSONArray
    ): AgentResponse {
        return try {
            val result = llmClient.generateText(prompt, history)

            val actions = result.toolCalls.map { toolCall ->
                val value = toolCall.getValue()
                    ?: return AgentResponse("Invalid tool arguments.", true)

                when (toolCall.name) {
                    "set_theme_color" -> {
                        if (toolCall.arguments.length() != 1 ||
                            value !in listOf("blue", "green", "purple", "red")
                        ) {
                            return AgentResponse("Invalid color value.", true)
                        }
                        { settingsRepository.setColor(value) }
                    }

                    "set_font" -> {
                        if (toolCall.arguments.length() != 1 ||
                            value !in listOf("roboto", "serif", "monospace")
                        ) {
                            return AgentResponse("Invalid font value.", true)
                        }
                        { settingsRepository.setFont(value) }
                    }

                    "set_font_size" -> {
                        if (toolCall.arguments.length() != 1 ||
                            value !in listOf("small", "medium", "large")
                        ) {
                            return AgentResponse("Invalid font size.", true)
                        }
                        { settingsRepository.setFontSize(value) }
                    }

                    else -> return AgentResponse("Unknown tool.", true)
                }
            }

            actions.forEach { it() }

            val message = result.text
                ?: if (actions.isNotEmpty()) "Settings updated successfully."
                else "I couldn't understand your request."

            AgentResponse(message)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            AgentResponse("Sorry, something went wrong. Please try again.", true)
        }
    }
}
