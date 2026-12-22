package kenzo.app.navira.ui

import androidx.compose.runtime.mutableStateOf

/**
 * Is the activity currently in picture-in-picture? Set by MainActivity's
 * onPictureInPictureModeChanged; MapScreen reads it to strip all chrome down to the bare map.
 * Navigation geometry, route arrows and the location puck remain rendered by the map itself.
 */
object PipMode {
    val active = mutableStateOf(false)
}
