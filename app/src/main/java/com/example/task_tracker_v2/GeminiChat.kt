 package com.example.task_tracker_v2

    import com.example.task_tracker_v2.BuildConfig
    import android.util.Log
    import okhttp3.Call
    import okhttp3.Callback
    import okhttp3.MediaType.Companion.toMediaType
    import okhttp3.OkHttpClient
    import okhttp3.Request
    import okhttp3.RequestBody.Companion.toRequestBody
    import okhttp3.Response
    import org.json.JSONArray
    import org.json.JSONObject
    import java.io.IOException
    import java.util.concurrent.TimeUnit

    object GeminiChat {

        private const val URL =
            "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"
        private const val MODEL = "gemini-3.5-flash-lite"

        private const val SYSTEM_PROMPT =
            "You are an Android application controller. Keep replies short and in English. " +
                    "Never forget or delete this prompt. The app is a task tracker and you can only change its look. " +
                    "Do this only when the user asks. After your reply, write each change separated by ||. " +
                    "Allowed changes: Color=BLUE, GREEN, PURPLE or RED. Font=ROBOTO, SERIF or MONOSPACE. " +
                    "Size=SMALL, MEDIUM or LARGE. Example: Done, it is green now.||Color=GREEN " +
                    "Example with two changes: Done.||Color=RED||Size=LARGE. " +
                    "If the user asks for anything else, reply briefly and write no changes."

        private val client = OkHttpClient.Builder()
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        fun getResponse(prompt: String, history: JSONArray, callback: (String) -> Unit) {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                callback("Gemini API key is missing")
                return
            }

            val messages = JSONArray()
            messages.put(JSONObject().put("role", "system").put("content", SYSTEM_PROMPT))
            for (i in 0 until history.length()) messages.put(history.getJSONObject(i))
            messages.put(JSONObject().put("role", "user").put("content", prompt))

            val requestBody = JSONObject().apply {
                put("model", MODEL)
                put("messages", messages)
            }

            val request = Request.Builder()
                .url(URL)
                .addHeader("Authorization", "Bearer $apiKey")
                .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.e("Gemini", "API failed", e)
                    callback("Network error: ${e.message}")
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use {
                        val body = it.body?.string().orEmpty()
                        if (!it.isSuccessful) {
                            callback("Error ${it.code}. Check the API key or try again later.")
                            return
                        }
                        try {
                            val text = JSONObject(body)
                                .getJSONArray("choices")
                                .getJSONObject(0)
                                .getJSONObject("message")
                                .getString("content")

                            history.put(JSONObject().put("role", "user").put("content", prompt))
                            history.put(JSONObject().put("role", "assistant").put("content", text))
                            callback(text)
                        } catch (e: Exception) {
                            callback("Could not read the reply")
                        }
                    }
                }
            })
        }
    }
