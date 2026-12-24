package kenzo.app.navira.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import java.util.Locale

/** Named route and maneuver colors. Persist the resolved RGB value, never the display label. */
object RouteAppearance {
    private const val PREFS = "vela_settings"
    private const val KEY_ROUTE = "route_line_color"
    private const val KEY_TURN = "turn_arrow_color"

    const val DEFAULT_ROUTE_COLOR = "#007FFF"
    const val DEFAULT_TURN_ARROW_COLOR = "#FFFFFF"

    val ROUTE_COLORS = listOf(
        "Azure" to "#007FFF",
        "Scarlet" to "#FF2400",
        "Amber" to "#FFBF00",
        "Zinzolin" to "#6C0277",
        "Zarqa" to "#FF4500",
        "Platinum" to "#E5E4E2",
        "Genmetal" to "#2A3439",
    )
    val TURN_ARROW_COLORS = listOf(
        "White" to "#FFFFFF",
        "Black" to "#000000",
    )

    val routeColor = mutableStateOf<String?>(DEFAULT_ROUTE_COLOR)
    val turnArrowColor = mutableStateOf(DEFAULT_TURN_ARROW_COLOR)

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val route = normalize(prefs.getString(KEY_ROUTE, null))
            ?.takeIf { color -> ROUTE_COLORS.any { it.second == color } }
            ?: DEFAULT_ROUTE_COLOR
        val turn = normalize(prefs.getString(KEY_TURN, null))
            ?.takeIf { color -> TURN_ARROW_COLORS.any { it.second == color } }
            ?: DEFAULT_TURN_ARROW_COLOR
        routeColor.value = route
        turnArrowColor.value = turn
        prefs.edit()
            .putString(KEY_ROUTE, route)
            .putString(KEY_TURN, turn)
            .apply()
    }

    fun setRouteColor(context: Context, value: String) {
        val color = normalize(value) ?: return
        if (ROUTE_COLORS.none { it.second == color }) return
        routeColor.value = color
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_ROUTE, color).apply()
    }

    fun resetRouteColor(context: Context) = setRouteColor(context, DEFAULT_ROUTE_COLOR)

    fun setTurnArrowColor(context: Context, value: String) {
        val color = normalize(value) ?: return
        if (TURN_ARROW_COLORS.none { it.second == color }) return
        turnArrowColor.value = color
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_TURN, color).apply()
    }

    fun resetTurnArrowColor(context: Context) = setTurnArrowColor(context, DEFAULT_TURN_ARROW_COLOR)

    fun routeColorName(value: String?): String =
        ROUTE_COLORS.firstOrNull { it.second.equals(normalize(value), ignoreCase = true) }?.first ?: "Azure"

    fun turnArrowColorName(value: String?): String =
        TURN_ARROW_COLORS.firstOrNull { it.second.equals(normalize(value), ignoreCase = true) }?.first ?: "White"

    private fun normalize(value: String?): String? {
        val raw = value?.trim()?.removePrefix("#")?.uppercase(Locale.US) ?: return null
        return if (raw.matches(Regex("[0-9A-F]{6}"))) "#$raw" else null
    }
}
