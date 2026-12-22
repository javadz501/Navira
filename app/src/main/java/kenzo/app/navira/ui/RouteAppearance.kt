package kenzo.app.navira.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import java.util.Locale

/** User overrides for the route line and maneuver arrows. Null route color preserves traffic coloring. */
object RouteAppearance {
    private const val PREFS = "vela_settings"
    private const val KEY_ROUTE = "route_line_color"
    private const val KEY_TURN = "turn_arrow_color"
    const val DEFAULT_ROUTE_COLOR = "#1F6FEB"
    const val DEFAULT_TURN_ARROW_COLOR = "#FFFFFF"
    val routeColor = mutableStateOf<String?>(null)
    val turnArrowColor = mutableStateOf(DEFAULT_TURN_ARROW_COLOR)
    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        routeColor.value = normalize(prefs.getString(KEY_ROUTE, null))
        turnArrowColor.value = normalize(prefs.getString(KEY_TURN, null)) ?: DEFAULT_TURN_ARROW_COLOR
    }
    fun setRouteColor(context: Context, value: String) {
        val color = normalize(value) ?: return
        routeColor.value = color
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_ROUTE, color).apply()
    }
    fun resetRouteColor(context: Context) {
        routeColor.value = null
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_ROUTE).apply()
    }
    fun setTurnArrowColor(context: Context, value: String) {
        val color = normalize(value) ?: return
        turnArrowColor.value = color
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_TURN, color).apply()
    }
    fun resetTurnArrowColor(context: Context) = setTurnArrowColor(context, DEFAULT_TURN_ARROW_COLOR)
    private fun normalize(value: String?): String? {
        val raw = value?.trim()?.removePrefix("#")?.uppercase(Locale.US) ?: return null
        return if (raw.matches(Regex("[0-9A-F]{6}"))) "#$raw" else null
    }
}
