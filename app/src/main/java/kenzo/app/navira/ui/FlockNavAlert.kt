package kenzo.app.navira.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf

/**
 * Heads-up for license-plate (Flock / ALPR) cameras coming up on the route while navigating.
 *
 * Two independent options, both ON by default: [card] shows the heads-up card, [voice] plays
 * a short tone. Neither depends on the map layer ([Flock]): the bundled camera dataset is in memory
 * either way. Only cameras that face along the route count ([kenzo.app.navira.core.nav.CameraFacing]).
 * Timing is the speed-camera warning's, shared in :core [kenzo.app.navira.core.nav.CameraAlerts].
 */
object FlockNavAlert {
    val card = mutableStateOf(true)
    val voice = mutableStateOf(true)

    val any: Boolean get() = card.value || voice.value

    fun init(context: Context) {
        val p = prefs(context)
        card.value = p.getBoolean(KEY_CARD, true)
        voice.value = p.getBoolean(KEY_VOICE, true)
    }

    fun setCard(context: Context, value: Boolean) {
        card.value = value
        prefs(context).edit().putBoolean(KEY_CARD, value).apply()
    }

    fun setVoice(context: Context, value: Boolean) {
        voice.value = value
        prefs(context).edit().putBoolean(KEY_VOICE, value).apply()
    }

    private fun prefs(c: Context) = c.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)
    private const val KEY_CARD = "flock_nav_alert_card"
    private const val KEY_VOICE = "flock_nav_alert_voice"
}
