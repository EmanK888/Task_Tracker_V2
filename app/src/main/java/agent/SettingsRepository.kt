package com.example.task_tracker_v2.agent

interface SettingsRepository {
    fun setColor(color: String)
    fun setFont(font: String)
    fun setFontSize(size: String)
}
