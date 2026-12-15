package com.example.task_tracker_v2

class CommandParser {
    fun applyReply(reply: String, settings: AppSettings): String {
        val parts = reply.split("||")
        for (command in parts.drop(1)) {
            val pieces = command.split("=")
            if (pieces.size != 2) continue
            val key = pieces[0].trim().lowercase()
            val value = pieces[1].trim().lowercase()
            when (key) {
                "color" -> if (value in listOf("blue", "green", "purple", "red")) settings.color = value
                "size" -> if (value in listOf("large", "medium", "small")) settings.size = value
                "font" -> if (value in listOf("roboto", "serif", "monospace")) settings.font = value
            }
        }
        return parts[0].trim()
    }
}