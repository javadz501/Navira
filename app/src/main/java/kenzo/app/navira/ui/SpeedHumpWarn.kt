package kenzo.app.navira.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf

/**
 * Whether an approaching speed hump triggers an audible navigation chime.
 *
 * Independent of speed-hump map visibility and speed-camera settings.
 */
object SpeedHumpWarn {
    val on = mutableStateOf(true)

    fun init(context: Context) {
        on.value = prefs(context).getBoolean(KEY, true)
    }

    fun set(context: Context, value: Boolean) {
        on.value = value
        prefs(context).edit().putBoolean(KEY, value).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)

    private const val KEY = "speed_hump_warn"
}
