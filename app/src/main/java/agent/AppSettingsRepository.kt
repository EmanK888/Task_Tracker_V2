package com.example.task_tracker_v2.agent

import com.example.task_tracker_v2.AppSettings

class AppSettingsRepository(
    private val settings: AppSettings
) : SettingsRepository {

    override fun setColor(color: String) {
        settings.color = color
    }

    override fun setFont(font: String) {
        settings.font = font
    }

    override fun setFontSize(size: String) {
        settings.size = size
    }
}
