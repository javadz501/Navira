package kenzo.app.navira.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf

/**
 * Master switch for audible navigation warnings. Per-category switches remain authoritative too.
 * The legacy alerts-only mode is migrated once so existing users keep their previous alert choice.
 */
object NavigationAlerts {
    val on = mutableStateOf(true)

    fun init(context: Context) {
        val prefs = context.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)
        if (!prefs.contains(KEY)) {
            // Preserve the old three-state behavior for existing installs. Previously a warning
            // chime was audible only when guidance was muted AND Alerts Only was selected.
            // A fresh install has no legacy keys, so the independent warning channel defaults on.
            val hasLegacyVoicePrefs =
                prefs.contains("spoken_directions") || prefs.contains("spoken_alerts_only")
            val legacyEnabled = if (hasLegacyVoicePrefs) {
                !prefs.getBoolean("spoken_directions", true) &&
                    prefs.getBoolean("spoken_alerts_only", false)
            } else {
                true
            }
            prefs.edit().putBoolean(KEY, legacyEnabled).apply()
        }
        on.value = prefs.getBoolean(KEY, true)
    }

    fun set(context: Context, enabled: Boolean) {
        on.value = enabled
        context.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY, enabled)
            .apply()
    }

    private const val KEY = "navigation_alerts_enabled"
}
