package kenzo.app.navira.ui.settings.sections

import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kenzo.app.navira.R
import kenzo.app.navira.core.feedback.Haptics
import kenzo.app.navira.core.model.TravelMode
import kenzo.app.navira.ui.map.MapViewModel
import kenzo.app.navira.ui.settings.GroupDivider
import kenzo.app.navira.ui.settings.settingsAnchor
import kenzo.app.navira.ui.settings.Hint
import kenzo.app.navira.ui.settings.SelectableRow
import kenzo.app.navira.ui.settings.SettingsGroup
import kenzo.app.navira.ui.settings.SettingsScaffold
import kenzo.app.navira.ui.settings.ToggleRow
import kenzo.app.navira.ui.dpadHighlight
import kenzo.app.navira.ui.map.NavFraming
import kenzo.app.navira.ui.dpadRowSibling
import androidx.compose.foundation.shape.RoundedCornerShape as DpadShape

/** Navigation sub-screen: guidance toggles, vibrate chips, cameras, live re-checks. Parking
 *  history moved to Saved places and the demo modes to Diagnostics (2026-09-17). */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun NavigationSettingsScreen(vm: MapViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("vela_settings", android.content.Context.MODE_PRIVATE) }
    var routeColorMenuExpanded by remember { mutableStateOf(false) }
    var turnArrowColorMenuExpanded by remember { mutableStateOf(false) }
    SettingsScaffold(stringResource(R.string.settings_navigation), onBack) { topRow ->
        Spacer(Modifier.height(4.dp))
        var keepAwake by remember { mutableStateOf(prefs.getBoolean("keep_screen_on_nav", true)) }
        SettingsGroup {
        ToggleRow(
            label = stringResource(R.string.settings_keep_screen_on),
            checked = keepAwake,
            onCheckedChange = {
                keepAwake = it
                prefs.edit().putBoolean("keep_screen_on_nav", it).apply()
            },
            hint = stringResource(R.string.settings_keep_screen_on_hint),
            // The top focusable control: Back routes its DOWN here, UP from here goes back to Back.
            switchModifier = topRow,
        )

        // Which route chooser Directions opens. The Google-style picker graduated from an
        // experiment to the default on 2026-09-18; the classic panel stays one toggle away.
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_route_picker),
            checked = kenzo.app.navira.ui.RoutePicker.googleStyle.value,
            onCheckedChange = { kenzo.app.navira.ui.RoutePicker.set(context, it) },
            hint = stringResource(R.string.settings_route_picker_hint),
        )

        // Route bar (issue #228). Off by default: it is extra chrome on the nav screen, and the
        // congestion color already on the route line covers some of the same ground.
        var routeBar by remember { mutableStateOf(prefs.getBoolean("route_bar", false)) }
        GroupDivider()
        // Arrows on the route at the turns ahead (issue #804), on by default.
        ToggleRow(
            label = stringResource(R.string.settings_turn_arrows),
            checked = kenzo.app.navira.ui.TurnArrows.on.value,
            onCheckedChange = { kenzo.app.navira.ui.TurnArrows.set(context, it) },
            hint = stringResource(R.string.settings_turn_arrows_hint),
        )
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_route_bar),
            checked = routeBar,
            onCheckedChange = { routeBar = it; vm.setRouteBar(it) },
            hint = stringResource(R.string.settings_route_bar_hint),
        )
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_nav_north_up),
            checked = kenzo.app.navira.ui.NavNorthUp.on.value,
            onCheckedChange = { kenzo.app.navira.ui.NavNorthUp.set(context, it) },
            hint = stringResource(R.string.settings_nav_north_up_hint),
        )
        // Zoom to the next turn (issue #781): heading-up only, the camera pulls out until the next
        // maneuver sits under the turn card (NavFraming, SPEC 4.7).
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_zoom_to_turn),
            checked = kenzo.app.navira.ui.ZoomToTurn.on.value,
            onCheckedChange = { kenzo.app.navira.ui.ZoomToTurn.set(context, it) },
            hint = stringResource(R.string.settings_zoom_to_turn_hint),
        )
        // How far out it may go (issue #781): three floors as chips, the pick kept on its own.
        if (kenzo.app.navira.ui.ZoomToTurn.on.value) {
            androidx.compose.foundation.layout.Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(stringResource(R.string.settings_zoom_to_turn_floor), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                    val floorFocus = remember { List(3) { FocusRequester() } }
                    val picked = kenzo.app.navira.ui.ZoomToTurn.floor.value.takeIf { it > 0.0 } ?: NavFraming.ZOOM_TURN_MIN
                    listOf(
                        R.string.settings_zoom_to_turn_floor_town,
                        R.string.settings_zoom_to_turn_floor_region,
                        R.string.settings_zoom_to_turn_floor_far,
                    ).forEachIndexed { i, label ->
                        val value = kenzo.app.navira.ui.ZoomToTurn.FLOORS[i]
                        FilterChip(
                            selected = picked == value,
                            onClick = { kenzo.app.navira.ui.ZoomToTurn.setFloor(context, value) },
                            label = { Text(stringResource(label)) },
                            shape = CircleShape,
                            modifier = Modifier.dpadHighlight(CircleShape).dpadRowSibling(floorFocus, i),
                        )
                    }
                }
                Hint(stringResource(R.string.settings_zoom_to_turn_floor_hint))
            }
        }
        // Road numbers first (issue #836): a numbered road goes by its number on the pill, the car
        // screen and the directions, instead of a dedication name no sign shows.
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_road_numbers),
            checked = kenzo.app.navira.ui.RoadNumbers.on.value,
            onCheckedChange = { kenzo.app.navira.ui.RoadNumbers.set(context, it) },
            hint = stringResource(R.string.settings_road_numbers_hint),
        )
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_route_trail),
            checked = kenzo.app.navira.ui.RouteTrail.on.value,
            onCheckedChange = { kenzo.app.navira.ui.RouteTrail.set(context, it) },
            hint = stringResource(R.string.settings_route_trail_hint),
        )

        // Bike routing preference (issue #401): safety over speed, on by default.
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_bike_safe),
            checked = kenzo.app.navira.ui.BikeSafe.on.value,
            onCheckedChange = { kenzo.app.navira.ui.BikeSafe.set(context, it) },
            hint = stringResource(R.string.settings_bike_safe_hint),
        )
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_prefer_buttons),
            checked = kenzo.app.navira.ui.PreferButtons.on.value,
            onCheckedChange = { kenzo.app.navira.ui.PreferButtons.set(context, it) },
            hint = stringResource(R.string.settings_prefer_buttons_hint),
        )
        GroupDivider()
        ZoomKeyRows()
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_faster_auto),
            checked = kenzo.app.navira.ui.FasterRouteAuto.accept.value,
            onCheckedChange = { kenzo.app.navira.ui.FasterRouteAuto.set(context, it) },
            hint = stringResource(R.string.settings_faster_auto_hint),
        )
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_pause_in_bar),
            checked = kenzo.app.navira.ui.PauseInBar.on.value,
            onCheckedChange = { kenzo.app.navira.ui.PauseInBar.set(context, it) },
            // With Prefer buttons on the bar carries the step-list button as well, so say so.
            hint = stringResource(
                if (kenzo.app.navira.ui.PreferButtons.on.value) R.string.settings_pause_in_bar_hint_buttons
                else R.string.settings_pause_in_bar_hint
            ),
        )
        }
        Spacer(Modifier.height(12.dp))
        SettingsGroup {
        Text(
            stringResource(R.string.settings_road_label),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp),
        )
        listOf(
            kenzo.app.navira.ui.RoadLabel.BAR to stringResource(R.string.settings_road_label_bar),
            kenzo.app.navira.ui.RoadLabel.IN_BAR to stringResource(R.string.settings_road_label_inbar),
            kenzo.app.navira.ui.RoadLabel.PUCK to stringResource(R.string.settings_road_label_puck),
            kenzo.app.navira.ui.RoadLabel.OFF to stringResource(R.string.settings_road_label_off),
        ).forEach { (id, label) ->
            SelectableRow(
                label = label,
                selected = kenzo.app.navira.ui.RoadLabel.mode.value == id,
                onClick = { kenzo.app.navira.ui.RoadLabel.set(context, id) },
            )
        }
        Hint(stringResource(R.string.settings_road_label_hint))
        GroupDivider()
        Text(stringResource(R.string.settings_route_line_appearance), style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp))
        androidx.compose.foundation.layout.Box {
            SelectableRow(
                label = stringResource(R.string.settings_route_line_color) + " · " +
                    kenzo.app.navira.ui.RouteAppearance.routeColorName(kenzo.app.navira.ui.RouteAppearance.routeColor.value),
                selected = false,
                onClick = { routeColorMenuExpanded = true },
            )
            DropdownMenu(
                expanded = routeColorMenuExpanded,
                onDismissRequest = { routeColorMenuExpanded = false },
            ) {
                kenzo.app.navira.ui.RouteAppearance.ROUTE_COLORS.forEach { (name, hex) ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            kenzo.app.navira.ui.RouteAppearance.setRouteColor(context, hex)
                            routeColorMenuExpanded = false
                        },
                    )
                }
            }
        }
        GroupDivider()
        androidx.compose.foundation.layout.Box {
            SelectableRow(
                label = stringResource(R.string.settings_turn_arrow_color) + " · " +
                    kenzo.app.navira.ui.RouteAppearance.turnArrowColorName(kenzo.app.navira.ui.RouteAppearance.turnArrowColor.value),
                selected = false,
                onClick = { turnArrowColorMenuExpanded = true },
            )
            DropdownMenu(
                expanded = turnArrowColorMenuExpanded,
                onDismissRequest = { turnArrowColorMenuExpanded = false },
            ) {
                kenzo.app.navira.ui.RouteAppearance.TURN_ARROW_COLORS.forEach { (name, hex) ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            kenzo.app.navira.ui.RouteAppearance.setTurnArrowColor(context, hex)
                            turnArrowColorMenuExpanded = false
                        },
                    )
                }
            }
        }

        // Arrow size + colors (issue #344): bigger targets for aging eyes, and a white disc so
        // the puck does not blend into the blue route line.
        GroupDivider()
        Text(
            stringResource(R.string.settings_puck_size),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.settingsAnchor(stringResource(R.string.settings_puck_size)).padding(start = 20.dp, top = 12.dp, bottom = 4.dp),
        )
        listOf(
            kenzo.app.navira.ui.PuckStyle.SIZE_NORMAL to stringResource(R.string.settings_puck_size_normal),
            kenzo.app.navira.ui.PuckStyle.SIZE_LARGE to stringResource(R.string.settings_puck_size_large),
            kenzo.app.navira.ui.PuckStyle.SIZE_XL to stringResource(R.string.settings_puck_size_xl),
        ).forEach { (id, label) ->
            SelectableRow(
                label = label,
                selected = kenzo.app.navira.ui.PuckStyle.size.value == id,
                onClick = { kenzo.app.navira.ui.PuckStyle.setSize(context, id) },
            )
        }
        if (kenzo.app.navira.ui.PuckStyle.shape.value == kenzo.app.navira.ui.PuckStyle.SHAPE_ARROW) {
        GroupDivider()
        Text(
            stringResource(R.string.settings_puck_style),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.settingsAnchor(stringResource(R.string.settings_puck_style)).padding(start = 20.dp, top = 12.dp, bottom = 4.dp),
        )
        listOf(
            kenzo.app.navira.ui.PuckStyle.STYLE_BLUE to stringResource(R.string.settings_puck_style_blue),
            kenzo.app.navira.ui.PuckStyle.STYLE_WHITE to stringResource(R.string.settings_puck_style_white),
        ).forEach { (id, label) ->
            SelectableRow(
                label = label,
                selected = kenzo.app.navira.ui.PuckStyle.style.value == id,
                onClick = { kenzo.app.navira.ui.PuckStyle.setStyle(context, id) },
            )
        }
        }

        // The nav icon (discussion #611): the arrow above, or a car in one of a few colors.
        GroupDivider()
        Text(
            stringResource(R.string.settings_puck_shape),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp),
        )
        listOf(
            kenzo.app.navira.ui.PuckStyle.SHAPE_ARROW to stringResource(R.string.settings_puck_shape_arrow),
            kenzo.app.navira.ui.PuckStyle.SHAPE_CAR to stringResource(R.string.settings_puck_shape_car),
            kenzo.app.navira.ui.PuckStyle.SHAPE_UFO to stringResource(R.string.settings_puck_shape_ufo),
            kenzo.app.navira.ui.PuckStyle.SHAPE_SHIP to stringResource(R.string.settings_puck_shape_ship),
            kenzo.app.navira.ui.PuckStyle.SHAPE_DUCK to stringResource(R.string.settings_puck_shape_duck),
        ).forEach { (id, label) ->
            SelectableRow(
                label = label,
                selected = kenzo.app.navira.ui.PuckStyle.shape.value == id,
                onClick = { kenzo.app.navira.ui.PuckStyle.setShape(context, id) },
            )
        }
        // What the drive will show, drawn by the same code.
        val puckKey = kenzo.app.navira.ui.PuckStyle.key()
        val puckPreview = androidx.compose.runtime.remember(puckKey) { run {
            // The alternatives preview as the 3D model they drive as; the arrow stays its flat self.
            val mesh = kenzo.app.navira.ui.map.PuckModels.forShape(kenzo.app.navira.ui.PuckStyle.shape.value, kenzo.app.navira.ui.PuckStyle.carColor.value)
            (if (mesh != null) kenzo.app.navira.ui.map.puck3DPreviewBitmap(mesh, 202) else kenzo.app.navira.ui.map.navPuckBitmap()).asImageBitmap()
        } }
        androidx.compose.foundation.Image(
            puckPreview, contentDescription = null,
            modifier = Modifier.padding(start = 20.dp, top = 4.dp).size(64.dp),
        )
        if (kenzo.app.navira.ui.PuckStyle.isCar()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "red" to R.string.settings_car_red, "blue" to R.string.settings_car_blue,
                    "white" to R.string.settings_car_white, "green" to R.string.settings_car_green,
                    "yellow" to R.string.settings_car_yellow,
                ).forEach { (id, label) ->
                    FilterChip(
                        selected = kenzo.app.navira.ui.PuckStyle.carColor.value == id,
                        onClick = { kenzo.app.navira.ui.PuckStyle.setCarColor(context, id) },
                        label = { Text(stringResource(label)) },
                        shape = CircleShape,
                        modifier = Modifier.dpadHighlight(CircleShape),
                    )
                }
            }
        }

        var trafficLights by remember { mutableStateOf(prefs.getBoolean("nav_traffic_lights", false)) }
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_nav_tap_places),
            checked = kenzo.app.navira.ui.MapPoiPrefs.navTapPlaces.value,
            onCheckedChange = { kenzo.app.navira.ui.MapPoiPrefs.setNavTapPlaces(context, it) },
            hint = stringResource(R.string.settings_nav_tap_places_hint),
        )
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_traffic_lights),
            checked = trafficLights,
            onCheckedChange = {
                trafficLights = it
                prefs.edit().putBoolean("nav_traffic_lights", it).apply()
            },
            hint = stringResource(R.string.settings_traffic_lights_hint),
        )
        // Ask before ending a drive (issue #624), off by default.
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_confirm_end_nav),
            checked = kenzo.app.navira.ui.NavEndConfirm.on.value,
            onCheckedChange = { kenzo.app.navira.ui.NavEndConfirm.set(context, it) },
            hint = stringResource(R.string.settings_confirm_end_nav_hint),
        )
        // The speed + limit badge, phone and car (issue #625). On by default; a dash that shows
        // both already makes it clutter.
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_speed_display),
            checked = kenzo.app.navira.ui.SpeedDisplay.on.value,
            onCheckedChange = { kenzo.app.navira.ui.SpeedDisplay.set(context, it) },
            hint = stringResource(R.string.settings_speed_display_hint),
        )
        // The car's own badge, nested: off by default since the car has a speedometer.
        if (kenzo.app.navira.ui.SpeedDisplay.on.value) {
            ToggleRow(
                label = stringResource(R.string.settings_car_speed),
                checked = kenzo.app.navira.ui.CarSpeed.on.value,
                onCheckedChange = { kenzo.app.navira.ui.CarSpeed.set(context, it) },
                hint = stringResource(R.string.settings_car_speed_hint),
            )
        }
        // Over-the-limit voice alert (issue #404): its own opt-in, off by default. Sits with the
        // other spoken extras; the timing is in :core SpeedingAlerts.
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_speeding_alert),
            checked = kenzo.app.navira.ui.SpeedingAlert.on.value,
            onCheckedChange = { kenzo.app.navira.ui.SpeedingAlert.set(context, it) },
            hint = stringResource(R.string.settings_speeding_alert_hint),
        )
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.settings_navigation_alerts),
            checked = kenzo.app.navira.ui.NavigationAlerts.on.value,
            onCheckedChange = { kenzo.app.navira.ui.NavigationAlerts.set(context, it) },
            hint = stringResource(R.string.settings_navigation_alerts_hint),
        )
        }

        SettingsGroup {
        androidx.compose.foundation.layout.Column(Modifier.padding(horizontal = 16.dp)) {
        Text(stringResource(R.string.settings_vibrate_on_turns), style = MaterialTheme.typography.bodyMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium, modifier = Modifier.padding(top = 2.dp))
        // One chip per travel mode (was four stacked switch rows - a lot of vertical space
        // for a setting most people touch once). Selected = that mode vibrates at turns.
        // FlowRow, not a scrollable Row: on a narrow screen / low density the fourth chip
        // rendered partially cut with no hint that the row scrolls (user report, 2026-07-16) -
        // wrapping onto a second line keeps every chip fully visible instead.
        androidx.compose.foundation.layout.FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // The ROOT swallows bare LEFT/RIGHT (SettingsScaffold), so this horizontal row drives
            // its OWN LEFT/RIGHT via FocusRequesters - requestFocus (not moveFocus) never clears at
            // the ends, and consuming the key stops it reaching the root swallow.
            val chipFocus = remember { List(4) { FocusRequester() } }
            listOf(
                TravelMode.DRIVE to stringResource(R.string.settings_mode_driving),
                TravelMode.WALK to stringResource(R.string.settings_mode_walking),
                TravelMode.BICYCLE to stringResource(R.string.settings_mode_cycling),
                TravelMode.TRANSIT to stringResource(R.string.settings_mode_transit),
            ).forEachIndexed { i, (mode, label) ->
                var on by remember(mode) {
                    val default = if (!prefs.getBoolean(Haptics.KEY, true)) false else Haptics.defaultFor(mode)
                    mutableStateOf(prefs.getBoolean(Haptics.keyFor(mode), default))
                }
                FilterChip(
                    selected = on,
                    onClick = {
                        on = !on
                        prefs.edit().putBoolean(Haptics.keyFor(mode), on).apply()
                    },
                    label = { Text(label) },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier
                        .dpadHighlight(androidx.compose.foundation.shape.CircleShape)
                        .focusRequester(chipFocus[i])
                        .onKeyEvent { ev ->
                            if (ev.key == Key.DirectionRight || ev.key == Key.DirectionLeft) {
                                if (ev.type == KeyEventType.KeyDown) {
                                    if (ev.key == Key.DirectionRight && i < chipFocus.lastIndex) chipFocus[i + 1].requestFocus()
                                    if (ev.key == Key.DirectionLeft && i > 0) chipFocus[i - 1].requestFocus()
                                }
                                true
                            } else {
                                false
                            }
                        },
                )
            }
        }
        Hint(stringResource(R.string.settings_vibrate_hint))
        }
        }

        Spacer(Modifier.height(8.dp))
        // What a location link from another app does (discussion #640).
        SettingsGroup(title = stringResource(R.string.settings_link_action)) {
            listOf(
                kenzo.app.navira.ui.LinkAction.PLACE to R.string.settings_link_action_place,
                kenzo.app.navira.ui.LinkAction.DIRECTIONS to R.string.settings_link_action_directions,
                kenzo.app.navira.ui.LinkAction.START to R.string.settings_link_action_start,
            ).forEachIndexed { i, (key, label) ->
                if (i > 0) GroupDivider()
                SelectableRow(
                    label = stringResource(label),
                    selected = kenzo.app.navira.ui.LinkAction.mode.value == key,
                    onClick = { kenzo.app.navira.ui.LinkAction.set(context, key) },
                )
            }
        }
        Hint(stringResource(R.string.settings_link_action_hint))
        Spacer(Modifier.height(8.dp))
        CameraSettingsGroup()
        Spacer(Modifier.height(8.dp))
        SettingsGroup(title = stringResource(R.string.settings_road_alerts_group)) {
            ToggleRow(
                label = stringResource(R.string.settings_bridge_openings),
                checked = kenzo.app.navira.ui.BridgeAlert.on.value,
                onCheckedChange = { kenzo.app.navira.ui.BridgeAlert.set(context, it) },
                hint = stringResource(R.string.settings_bridge_openings_hint),
            )
        }
        Spacer(Modifier.height(8.dp))
        LiveRechecksGroup(vm)
        Spacer(Modifier.height(24.dp))
    }

}
