package com.example.task_tracker_v2;

import androidx.appcompat.app.AppCompatActivity
import android.content.Context
import android.os.Bundle

open class BaseActivity: AppCompatActivity() {
    private var applied=""

    override fun attachBaseContext(newBase:Context){
        val config = newBase.resources.configuration
        config.fontScale= AppSettings(newBase).fontScale()
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val settings= AppSettings(this)
        theme.applyStyle(settings.colorStyle(),true)
        theme.applyStyle(settings.fontStyle(),true)
        applied=settings.snapshot()
        super.onCreate(savedInstanceState)
    }
    protected fun refreshIfSettingsChanged() {
        if (AppSettings(this).snapshot() != applied) recreate()
    }

    override fun onResume() {
        super.onResume()
        if (AppSettings(this).snapshot() != applied) recreate()
    }
}

class AppSettings(context:Context) {
    private val prefs= context.getSharedPreferences("app_sittings",Context.MODE_PRIVATE)

    var color: String
        get()=prefs.getString("color","blue")?:"blue"
        set(value) = prefs.edit().putString("color",value).apply()

    var font : String
        get()= prefs.getString("font","roboto")?:"roboto"
        set(value) = prefs.edit().putString("font",value).apply()

    var size: String
        get() = prefs.getString("size","medium")?:"medium"
        set(value) = prefs.edit().putString("size",value).apply()



    fun fontScale(): Float = when (size) {
        "small" -> 0.85f
        "large" -> 1.3f
        else -> 1.0f
    }

    fun colorStyle(): Int = when (color) {
        "green" -> R.style.Overlay_Color_Green
        "purple" -> R.style.Overlay_Color_Purple
        "red" -> R.style.Overlay_Color_Red
        else -> R.style.Overlay_Color_Blue
    }

    fun fontStyle(): Int = when (font) {
        "serif" -> R.style.Overlay_Font_Serif
        "monospace" -> R.style.Overlay_Font_Monospace
        else -> R.style.Overlay_Font_Roboto
    }

    fun snapshot() = "$color|$font|$size"
}