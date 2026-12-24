package kenzo.app.navira

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AlertDialog
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kenzo.app.navira.core.data.MapLinkParser
import kenzo.app.navira.ui.AppLocale
import kenzo.app.navira.ui.NaviraRoot
import kenzo.app.navira.ui.map.MapViewModel
import kenzo.app.navira.ui.theme.NaviraTheme
import kenzo.app.navira.ui.theme.isAppInDarkTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.core.content.ContextCompat
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private companion object {
        const val TAG = "NaviraLocationSetup"
    }

    // Same instance the Compose tree gets (both resolve to this activity's store),
    // so a deep link handled here shows up in the UI.
    private val vm: MapViewModel by viewModels()

    private val gpsSettingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        // This is a one-shot launch flow. The next fresh process launch asks again;
        // no answer or device state is persisted by Navira.
        showGoogleLocationAccuracyPrompt()
    }

    private val locationAccuracyResolution = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { /* The system resolution is user-controlled; never nag after returning. */ }

    /** Apply the in-app language override to this Activity's resources (no-op when following the
     *  system locale) so `stringResource` resolves in the chosen language. */
    override fun attachBaseContext(newBase: Context) {
        // Adaptive small-screen density first (a no-op on normal screens), then the language override.
        super.attachBaseContext(AppLocale.wrap(kenzo.app.navira.ui.AdaptiveDensity.wrap(newBase)))
    }

    /** The LIVE configuration, kept for the Compose tree. The manifest declares `configChanges`
     *  for orientation/screenSize, so Android hands the change to this Activity and never notifies
     *  the application-level callbacks Compose's own `LocalConfiguration` listens to - so rotating
     *  the phone left every `LocalConfiguration.current` read stuck on the PREVIOUS orientation
     *  (the landscape side panels stayed portrait-shaped until the app was restarted, user
     *  2026-09-17). Providing this state below keeps every screen-size read honest. */
    private val liveConfig = androidx.compose.runtime.mutableStateOf<android.content.res.Configuration?>(null)

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        liveConfig.value = android.content.res.Configuration(newConfig)
    }

    override fun onResume() {
        super.onResume()
        // The 12/24-hour clock setting can change while Navira sits in the background (issue #357).
        kenzo.app.navira.ui.Clock24.refresh(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A language change re-creates this Activity so the whole UI re-reads localized resources.
        AppLocale.onLocaleChanged = { recreate() }
        // Picture-in-picture mini map while navigating (user 2026-07-24, the Google Maps
        // behavior): on Android 12+ the system auto-enters PiP on Home/gesture-up whenever the
        // params say so, so keep autoEnter in lockstep with the nav state; pre-12 the
        // onUserLeaveHint below calls enterPictureInPictureMode by hand. Everything is
        // best-effort (runCatching): a launcher or ROM that forbids PiP just falls back to the
        // notification-only background nav that already works.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            lifecycleScope.launch {
                var last: Boolean? = null
                vm.state.collect { s ->
                    if (s.navigating != last) {
                        last = s.navigating
                        runCatching { setPictureInPictureParams(pipParams(s.navigating)) }
                            .onFailure { android.util.Log.w("NaviraPip", "setPictureInPictureParams failed", it) }
                    }
                }
            }
        }
        handleIntent(intent)
        // After the intent, before the map exists: a link keeps the camera, anything else opens
        // on the view chosen in Settings > Map.
        vm.openStartView()
        setContent {
            // Read the theme at the call site (a recomposing scope) and pass it in
            // — reading it inside NaviraTheme's default arg didn't reliably invalidate
            // NaviraTheme, so MaterialTheme never flipped when the user changed it.
            val dark = isAppInDarkTheme()
            // The system status/nav bar ICONS (clock, wifi, battery) must contrast with the
            // MAP under them, which follows Navira's own theme — not the system's. In light mode
            // the map is white, so the icons must go DARK; edge-to-edge alone left them light
            // (white-on-white, unreadable). Flip the appearance whenever the app theme changes.
            androidx.compose.runtime.LaunchedEffect(dark) {
                val controller = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalConfiguration provides
                    (liveConfig.value ?: androidx.compose.ui.platform.LocalConfiguration.current),
            ) {
                NaviraTheme(darkTheme = dark) {
                    NaviraRoot(vm = vm)
                }
            }
        }
        // Ask only once per fresh Activity/process launch. Nothing is written to
        // SharedPreferences or another persistent store; a later launch asks again.
        if (savedInstanceState == null) {
            window.decorView.post { promptStartupLocationSettings() }
        }
    }

    private fun promptStartupLocationSettings() {
        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        val gpsDisabled = runCatching {
            !locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }.getOrDefault(false)

        if (gpsDisabled) {
            AlertDialog.Builder(this)
                .setTitle(R.string.startup_gps_title)
                .setMessage(R.string.startup_gps_message)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    runCatching {
                        gpsSettingsLauncher.launch(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                    }.onFailure {
                        android.util.Log.w(TAG, "Unable to open Android location settings", it)
                        showGoogleLocationAccuracyPrompt()
                    }
                }
                .setNegativeButton(android.R.string.cancel) { _, _ ->
                    showGoogleLocationAccuracyPrompt()
                }
                .setOnCancelListener { showGoogleLocationAccuracyPrompt() }
                .show()
        } else {
            showGoogleLocationAccuracyPrompt()
        }
    }

    /**
     * Google Location Accuracy is managed by Google Play services, not by Navira.
     * With Play services, ask the official SettingsClient to resolve disabled
     * high-accuracy settings. Without it, be explicit about the limitation and
     * offer Android's general location settings instead of claiming the Google
     * option exists. No answer is persisted and no retry occurs in this session.
     */
    private fun showGoogleLocationAccuracyPrompt() {
        val playServicesAvailable = GoogleApiAvailability.getInstance()
            .isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS

        if (!playServicesAvailable) {
            AlertDialog.Builder(this)
                .setTitle(R.string.startup_accuracy_title)
                .setMessage(R.string.startup_accuracy_unavailable_message)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    runCatching {
                        startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                    }.onFailure { android.util.Log.w(TAG, "Unable to open Android location settings", it) }
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
            return
        }

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1_000L).build()
        val settingsRequest = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
            .setAlwaysShow(true)
            .build()

        runCatching {
            LocationServices.getSettingsClient(this)
                .checkLocationSettings(settingsRequest)
                .addOnSuccessListener {
                    // Location settings already satisfy the request; do not show a false prompt.
                }
                .addOnFailureListener { error ->
                    if (error is ResolvableApiException) {
                        runCatching {
                            locationAccuracyResolution.launch(
                                IntentSenderRequest.Builder(error.resolution).build(),
                            )
                        }.onFailure {
                            android.util.Log.w(TAG, "Google location accuracy resolution failed", it)
                            showAndroidLocationSettingsFallback()
                        }
                    } else {
                        showAndroidLocationSettingsFallback()
                    }
                }
        }.onFailure {
            android.util.Log.w(TAG, "Google location settings check failed", it)
            showAndroidLocationSettingsFallback()
        }
    }

    private fun showAndroidLocationSettingsFallback() {
        AlertDialog.Builder(this)
            .setTitle(R.string.startup_accuracy_title)
            .setMessage(R.string.startup_accuracy_message)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                runCatching {
                    startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                }.onFailure { android.util.Log.w(TAG, "Unable to open Android location settings", it) }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    /** A portrait-ish mini map, Google's PiP proportions. */
    private fun pipParams(autoEnter: Boolean): android.app.PictureInPictureParams {
        val b = android.app.PictureInPictureParams.Builder()
            .setAspectRatio(android.util.Rational(3, 4))
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            b.setAutoEnterEnabled(autoEnter)
            b.setSeamlessResizeEnabled(false) // map surfaces cross-fade better than they stretch
        }
        // Android 13+: the PiP menu's expand toggle (and a double-tap on some launchers) grows
        // the window to a taller shape, which for a map means more road ahead; without it the
        // window has one size and the only other option is the full app (user 2026-09-13).
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            b.setExpandedAspectRatio(android.util.Rational(9, 16))
        }
        return b.build()
    }

    @Deprecated("Deprecated in Java")
    /** The assigned zoom keys (Settings > Navigation, issue #694). A key that types is offered
     *  only after nothing else took it, so a digit still types in a text field. */
    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        val typing = event.isPrintingKey
        if (!typing && kenzo.app.navira.ui.ZoomKeys.handle(event)) return true
        if (super.dispatchKeyEvent(event)) return true
        return typing && kenzo.app.navira.ui.ZoomKeys.handle(event)
    }

    override fun onUserLeaveHint() {
        @Suppress("DEPRECATION")
        super.onUserLeaveHint()
        // Pre-Android-12 manual PiP entry (12+ auto-enters via the params above).
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S &&
            vm.state.value.navigating
        ) {
            runCatching { enterPictureInPictureMode(pipParams(true)) }
                .onFailure { android.util.Log.w("NaviraPip", "enterPictureInPictureMode failed", it) }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        kenzo.app.navira.ui.PipMode.active.value = isInPictureInPictureMode
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        kenzo.app.navira.ui.AppVisibility.foreground.value = true
    }

    override fun onStop() {
        super.onStop()
        kenzo.app.navira.ui.AppVisibility.foreground.value = false
        kenzo.app.navira.ui.StartView.saveLast(this) // the view the map was left on, for the next launch
    }

    /** Navira registers for `geo:` URIs and Google-Maps web links so it can be the
     *  system maps handler; turn whichever we got into a search or a dropped pin. */
    private fun handleIntent(intent: Intent?) {
        when (intent?.action) {
            // A trip pinned to the home screen from the route picker (issue #675).
            kenzo.app.navira.ui.TripShortcut.ACTION -> kenzo.app.navira.ui.TripShortcut.read(intent)?.let { (points, mode) -> vm.openTripShortcut(points, mode) }
            Intent.ACTION_VIEW -> {
                val data = intent.data?.toString() ?: return
                // A My Maps custom map link imports like a shared list (issue #669), and a short
                // share link is resolved first (issue #796): parsed as it is, a shortener's URL
                // names nothing.
                if (MapLinkParser.myMapId(data) != null || kenzo.app.navira.core.data.ShortLinks.isShortener(data)) vm.openSharedText(data)
                else MapLinkParser.parse(data)?.let { vm.openDeepLink(it) }
            }
            // Share TO Navira: a Google Maps share link imports without the copy-paste dance, a
            // geo:/maps URL opens like a deep link, plain text (an address someone texted you)
            // just searches.
            Intent.ACTION_SEND -> {
                val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
                vm.openSharedText(text)
            }
        }
    }
}
