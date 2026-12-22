package com.tj.kareoke.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How far the menu bar and drawer sit from the screen edges (TV overscan safe area). */
enum class ScreenMargin(val label: String, val horizontal: Dp, val vertical: Dp) {
    OFF("Off", 0.dp, 0.dp),
    SMALL("Small", 24.dp, 12.dp),
    MEDIUM("Medium", 36.dp, 18.dp),
    LARGE("Large", 48.dp, 27.dp)
}

/** Per-device settings, remembered across restarts. Reading a property is Compose-observable. */
class AppSettings(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("kareoke_settings", Context.MODE_PRIVATE)

    var screenMargin by mutableStateOf(
        ScreenMargin.values().firstOrNull { it.name == prefs.getString(KEY_MARGIN, null) }
            ?: ScreenMargin.SMALL
    )
        private set

    var keepScreenAwake by mutableStateOf(prefs.getBoolean(KEY_KEEP_AWAKE, true))
        private set

    fun updateScreenMargin(value: ScreenMargin) {
        screenMargin = value
        prefs.edit().putString(KEY_MARGIN, value.name).apply()
    }

    fun updateKeepScreenAwake(value: Boolean) {
        keepScreenAwake = value
        prefs.edit().putBoolean(KEY_KEEP_AWAKE, value).apply()
    }

    private companion object {
        const val KEY_MARGIN = "screen_margin"
        const val KEY_KEEP_AWAKE = "keep_screen_awake"
    }
}
