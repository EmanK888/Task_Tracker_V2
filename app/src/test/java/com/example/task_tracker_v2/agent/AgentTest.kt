package com.example.task_tracker_v2.agent

import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify
import org.mockito.kotlin.never

class AgentTest {

    private val llmClient: LlmClient = mock()
    private val settingsRepository: SettingsRepository = mock()

    private val agent = Agent(llmClient, settingsRepository)

    @Test
    fun validColor_isApplied() = runBlocking {
        val history = JSONArray()

        val toolCall = GeminiToolCall(
            id = "1",
            name = "set_theme_color",
            arguments = JSONObject("""{"color":"green"}""")
        )

        whenever(llmClient.generateText("Change color to green", history))
            .thenReturn(GeminiResult(toolCalls = listOf(toolCall)))

        val response = agent.process("Change color to green", history)

        verify(settingsRepository).setColor("green")
        assertFalse(response.isError)
    }

    @Test
    fun invalidColor_isRejected() = runBlocking {
        val history = JSONArray()

        val toolCall = GeminiToolCall(
            id = "2",
            name = "set_theme_color",
            arguments = JSONObject("""{"color":"yellow"}""")
        )

        whenever(llmClient.generateText("Change color to yellow", history))
            .thenReturn(GeminiResult(toolCalls = listOf(toolCall)))

        val response = agent.process("Change color to yellow", history)

        verify(settingsRepository, never()).setColor("yellow")
        assertTrue(response.isError)
        assertEquals("Invalid color value.", response.message)
    }

    @Test
    fun llmFailure_showsError() = runBlocking {
        val history = JSONArray()

        whenever(llmClient.generateText("Hello", history))
            .thenThrow(RuntimeException("Network error"))

        val response = agent.process("Hello", history)

        assertTrue(response.isError)
        assertEquals(
            "Sorry, something went wrong. Please try again.",
            response.message
        )
    }
}
