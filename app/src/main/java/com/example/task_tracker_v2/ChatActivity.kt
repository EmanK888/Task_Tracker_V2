package com.example.task_tracker_v2

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.EditText
import android.widget.TextView
import android.widget.Button
import org.json.JSONArray

class ChatActivity : BaseActivity() {
    private lateinit var storage: SharedPreferences
    private lateinit var chatHistory: JSONArray

    override fun onCreate(savedInstance: Bundle?){
        super.onCreate(savedInstance)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)){v,insets->
            val bars=insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        storage= getSharedPreferences("gemini_chat",MODE_PRIVATE)
        chatHistory= JSONArray(storage.getString("history","[]"))

        val etPrompt = findViewById<EditText>(R.id.et_prompt)
        val btnSubmit = findViewById<Button>(R.id.btn_submit)
        val tvResponse = findViewById<TextView>(R.id.tv_response)

        tvResponse.text= storage.getString(
            "last_reply", "Ask me to change the color, font or font size."
        )
        btnSubmit.setOnClickListener {
            val prompt = etPrompt.text.toString().trim()
            if (prompt.isEmpty()) return@setOnClickListener

            btnSubmit.isEnabled = false
            tvResponse.text = "Thinking..."

            GeminiChat.getResponse(prompt, chatHistory) { response ->
                runOnUiThread {
                    val reply = CommandParser().applyReply(response, AppSettings(this))
                    tvResponse.text = reply
                    etPrompt.text.clear()
                    btnSubmit.isEnabled = true

                    storage.edit()
                        .putString("history", chatHistory.toString())
                        .putString("last_reply", reply)
                        .apply()

                    refreshIfSettingsChanged()
                }
            }
        }
        }
    }
