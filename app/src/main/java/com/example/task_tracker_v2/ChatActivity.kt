
package com.example.task_tracker_v2

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import android.widget.EditText
import android.widget.TextView
import android.widget.Button
import com.example.task_tracker_v2.agent.Agent
import com.example.task_tracker_v2.agent.AppSettingsRepository
import com.example.task_tracker_v2.agent.GeminiApi
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class ChatActivity : BaseActivity() {

    private lateinit var storage: SharedPreferences
    private lateinit var chatHistory: JSONArray

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        storage = getSharedPreferences("gemini_chat", MODE_PRIVATE)
        chatHistory = JSONArray(storage.getString("history", "[]"))

        val etPrompt = findViewById<EditText>(R.id.et_prompt)
        val btnSubmit = findViewById<Button>(R.id.btn_submit)
        val tvResponse = findViewById<TextView>(R.id.tv_response)

        val agent = Agent(
            GeminiApi,
            AppSettingsRepository(AppSettings(this))
        )

        tvResponse.text = storage.getString(
            "last_reply", "Ask me to change the color, font or font size."
        )

        btnSubmit.setOnClickListener {
            val prompt = etPrompt.text.toString().trim()
            if (prompt.isEmpty()) return@setOnClickListener

            btnSubmit.isEnabled = false
            tvResponse.text = "Thinking..."

            lifecycleScope.launch {
                val response = agent.process(prompt, chatHistory)

                tvResponse.text = response.message
                etPrompt.text.clear()
                btnSubmit.isEnabled = true

                if (!response.isError) {
                    chatHistory.put(
                        JSONObject().apply {
                            put("role", "user")
                            put("content", prompt)
                        }
                    )

                    chatHistory.put(
                        JSONObject().apply {
                            put("role", "assistant")
                            put("content", response.message)
                        }
                    )
                }

                storage.edit()
                    .putString("history", chatHistory.toString())
                    .putString("last_reply", response.message)
                    .apply()

                refreshIfSettingsChanged()
            }
        }
    }
}
