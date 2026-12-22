package kenzo.app.navira

import android.app.Application
import android.content.Context
import kenzo.app.navira.core.diag.DiagLog
import kenzo.app.navira.diag.CrashCatcher
import kenzo.app.navira.ui.AppLocale
import kenzo.app.navira.ui.Onboarding
import kenzo.app.navira.ui.Traffic
import kenzo.app.navira.ui.TransitLayer
import kenzo.app.navira.ui.Units
import kenzo.app.navira.ui.theme.AppTheme
import kenzo.app.navira.ui.theme.DynamicColor
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class NaviraApp : Application(), coil.ImageLoaderFactory {
    @Inject lateinit var diag: DiagLog
    @Inject lateinit var http: okhttp3.OkHttpClient
    @Inject lateinit var locationProvider: kenzo.app.navira.core.location.LocationProvider
    // Built here, before anything below asks for a link: the store applies the cached bundle's
    // pushed links as it is made, and the fonts and camera fetches at start read them.
    @Inject lateinit var calibrationStore: kenzo.app.navira.core.config.CalibrationStore

    /** Coil with a HARD memory-cache cap. The default budget is ~25% of the app's heap CLASS,
     *  and largeHeap makes that class huge - on a 512 MB large heap Coil happily retains up to
     *  ~128 MB of decoded gallery bitmaps by design, which is most of the "rapid place churn
     *  runs into the ceiling" OOM (issue #182; measured: 3 gallery-bearing places grew the live
     *  Dalvik heap 14 -> 94 MB). 48 MB still holds a couple of screens of thumbnails + a hero
     *  or two; everything else re-decodes from Coil's disk cache, which is untouched. */
    override fun newImageLoader(): coil.ImageLoader = coil.ImageLoader.Builder(this)
        // The shared client (Google hosts go over Cronet and are counted), with Chrome's image
        // headers put on Google image requests first; Coil's own client said "okhttp/4.12.0".
        .okHttpClient { http.newBuilder().apply { interceptors().add(0, kenzo.app.navira.core.net.GoogleTransport.imageHeaders) }.build() }
        .memoryCache {
            coil.memory.MemoryCache.Builder(this)
                .maxSizeBytes(if (kenzo.app.navira.ui.MemoryPressure.lowRam) 16 * 1024 * 1024 else 48 * 1024 * 1024)
                .build()
        }
        .build()

    /** Apply the persisted in-app language to the Application context too (no-op when following the
     *  system), so `getString` from the ViewModel/nav-notification also localizes — resolved at launch
     *  from the saved pref (an in-session change re-reads it on next launch). */
    /**
     * Hand OS memory pressure to every holder that owns a large or native allocation (ported from
     * vela-dpad, 2026-07-23). Before this existed nothing in the app implemented
     * ComponentCallbacks2, so a TRIM_MEMORY_COMPLETE released nothing at all and the OS had no
     * option but to kill us. Coil's own cache is trimmed here; everything else releases through
     * [kenzo.app.navira.ui.MemoryPressure].
     */
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        kenzo.app.navira.ui.MemoryPressure.dispatch(level)
        kenzo.app.navira.diag.TripNote.add("memory: the system asked for memory back (level $level)")
        if (kenzo.app.navira.ui.MemoryPressure.isSevere(level)) {
            runCatching { coil.Coil.imageLoader(this).memoryCache?.clear() }
        }
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppLocale.wrap(kenzo.app.navira.ui.AdaptiveDensity.wrap(base)))
    }

    override fun onCreate() {
        super.onCreate()
        // A build's own data links (a local test server, -PobfManifestUrl= and the like), before
        // anything fetches. Blank means the compiled default in NaviraLinks.
        kenzo.app.navira.core.config.NaviraLinks.compiled = mapOf(
            kenzo.app.navira.core.config.NaviraLinks.OBF_MANIFEST to BuildConfig.OBF_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.OVERLAY_MANIFEST to BuildConfig.OVERLAY_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.MAXSPEED_MANIFEST to BuildConfig.MAXSPEED_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.ADDRESS_MANIFEST to BuildConfig.ADDRESS_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.PLACES_MANIFEST to BuildConfig.PLACES_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.CELLS_MANIFEST to BuildConfig.CELLS_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.BASEMAP_MANIFEST to BuildConfig.BASEMAP_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.WORLD_BASEMAP to BuildConfig.WORLD_BASEMAP_URL,
            kenzo.app.navira.core.config.NaviraLinks.POI_PACK_MANIFEST to BuildConfig.POI_PACK_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.FLOCK_MANIFEST to BuildConfig.FLOCK_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.ROAD_FEATURES_MANIFEST to BuildConfig.ROAD_FEATURES_MANIFEST_URL,
            kenzo.app.navira.core.config.NaviraLinks.MAP_FONTS to BuildConfig.MAP_FONTS_URL,
        ).filterValues { it.isNotBlank() }
        // Device memory class first: the Coil cap and the eager-warm decisions read it.
        kenzo.app.navira.ui.MemoryPressure.init(this)
        kenzo.app.navira.ui.FullPlaceLoad.init(this)
        // Google-host requests over Chrome's network stack (Cronet), built lazily on the first one.
        // Calibration `useCronet` 0, or an engine that fails to build, leaves them on OkHttp.
        // Before Cronet opens its cache: a due rotation deletes it (Settings > Privacy).
        kenzo.app.navira.web.SessionRotation.init(this)
        kenzo.app.navira.web.GoogleStanding.init(this)
        kenzo.app.navira.web.GoogleTelemetry.init(this)
        kenzo.app.navira.diag.GoogleUsageStore.init(this) // Settings > Privacy > Requests to Google
        // adb-only: `setprop debug.vela.tune.feedDump 1` saves raw review-feed replies to
        // Android/data/kenzo.app.navira/files/feeddump/ (ReviewFeedDebug). Never on otherwise.
        if (kenzo.app.navira.ui.AppTune.localOn("feedDump")) {
            val dir = getExternalFilesDir("feeddump")
            kenzo.app.navira.core.data.google.ReviewFeedDebug.sink = { raw ->
                dir?.let { java.io.File(it, "qv9Egd-${System.currentTimeMillis()}.txt").writeText(raw) }
            }
        }
        // adb-only: `setprop debug.vela.tune.netLog 1` also opens the WebViews to Chrome's remote
        // inspector (adb forward to webview_devtools_remote_<pid>), for reading their real headers.
        if (kenzo.app.navira.ui.AppTune.localOn("netLog")) android.webkit.WebView.setWebContentsDebuggingEnabled(true)
        // A test switch for the routes' fallbacks (ValhallaRouter.matchOff). adb only.
        kenzo.app.navira.core.data.ValhallaRouter.matchOff = kenzo.app.navira.ui.AppTune.localOn("noMatch")
        kenzo.app.navira.web.SessionRotation.appJar = http.cookieJar as? kenzo.app.navira.core.di.ResettableCookieJar
        kenzo.app.navira.net.CronetHolder.init(this)
        kenzo.app.navira.core.net.GoogleTransport.interceptor = kenzo.app.navira.net.CronetTransport(http.cookieJar, kenzo.app.navira.web.WebViewCookieJar())
        // Push the device class down to :core, which cannot read an :app holder (same seam as
        // CategoryFilter.enabled). Gates the ambient POI fan-out in GoogleMapsDataSource.
        kenzo.app.navira.core.data.LowRamMode.enabled = kenzo.app.navira.ui.MemoryPressure.lowRam
        kenzo.app.navira.core.data.RouterTestHooks.openRouterDown = kenzo.app.navira.ui.AppTune.localOn("openRouterDown")
        kenzo.app.navira.offline.StorageLocation.init(this)
        kenzo.app.navira.offline.RoadNameTileSource.install(this) // street names for LineNamer (issue #478)
        Units.init(this)
        // The desktop window size Google's requests describe: picked once per install, then kept
        // (a size that changed per launch would be its own oddity). See BrowserViewport.
        run {
            val p = getSharedPreferences("vela_settings", MODE_PRIVATE)
            val idx = p.getInt("browser_viewport", -1).takeIf { it >= 0 }
                ?: kotlin.random.Random.nextInt(kenzo.app.navira.core.data.google.BrowserViewport.CHOICES.size).also { p.edit().putInt("browser_viewport", it).apply() }
            val (w, h) = kenzo.app.navira.core.data.google.BrowserViewport.choice(idx)
            kenzo.app.navira.core.data.google.BrowserViewport.set(w, h)
        }
        kenzo.app.navira.ui.Clock24.refresh(this) // the 12/24-hour clock setting (issue #357); MainActivity refreshes it on resume
        kenzo.app.navira.core.data.transit.Transitous.durationFormatter = { secs -> kenzo.app.navira.ui.formatDuration(secs.toDouble()) }
        kenzo.app.navira.core.i18n.DelayText.formatter = { min ->
            if (min > 0) getString(R.string.transit_min_late, min) else getString(R.string.transit_min_early, -min)
        }
        AppTheme.init(this)
        DynamicColor.init(this)
        AppLocale.init(this) // resolve the app language (system default) → drives the nav-text locale
        Traffic.init(this)
        TransitLayer.init(this)
        kenzo.app.navira.ui.SatelliteLayer.init(this) // persisted satellite-imagery toggle
        kenzo.app.navira.ui.LayersButton.init(this) // persisted show/hide of the map layers button
        kenzo.app.navira.ui.MapTilt.init(this) // two-finger tilt on/off (issue #627)
        kenzo.app.navira.ui.NorthLock.init(this) // Settings > Map "Keep north up"
        kenzo.app.navira.ui.ParkingButton.init(this) // parking button shown with no spot saved (issue #626)
        kenzo.app.navira.ui.LinkAction.init(this) // what a location link from another app does (discussion #640)
        kenzo.app.navira.ui.StartView.init(this) // where the map opens, and the view picked for it
        kenzo.app.navira.ui.NavEndConfirm.init(this) // ask before ending a drive, off by default (issue #624)
        kenzo.app.navira.ui.SpeedDisplay.init(this) // speed + limit badge on/off, phone and car (issue #625)
        kenzo.app.navira.ui.Topography.init(this)
        kenzo.app.navira.ui.Flock.init(this) // load the persisted surveillance-camera toggle (else it read false every launch)
        kenzo.app.navira.ui.SpeedCams.init(this) // same init-or-it-reads-false trap as Flock
        kenzo.app.navira.ui.SpeedCamWarn.init(this) // spoken camera warning (issue #229), on by default
        kenzo.app.navira.ui.SpeedHumpWarn.init(this) // independent speed-hump proximity chime
        kenzo.app.navira.ui.SpeedingAlert.init(this) // spoken over-the-limit alert (issue #404), off by default
        kenzo.app.navira.ui.BridgeAlert.init(this) // bridge openings on the route in the Netherlands, on by default
        kenzo.app.navira.ui.BikeSafe.init(this) // bike routes prefer lanes and quiet streets (issue #401), on by default
        // The chooser's sticky avoid toggles, for the nav session's own fetches from the first
        // drive on (a resumed drive or an Android Auto start never opens the phone's chooser).
        getSharedPreferences("vela_settings", MODE_PRIVATE).let { p ->
            kenzo.app.navira.core.data.RoutingPrefs.avoidTolls = p.getBoolean("avoid_tolls", false)
            kenzo.app.navira.core.data.RoutingPrefs.avoidHighways = p.getBoolean("avoid_highways", false)
            kenzo.app.navira.core.data.RoutingPrefs.avoidFerries = p.getBoolean("avoid_ferries", false)
        }
        kenzo.app.navira.ui.FlockRouteAlert.init(this) // load the persisted "warn about cameras on route" toggle
        kenzo.app.navira.ui.FlockDetour.init(this) // side-street detours around cameras (issue #600), nested under it
        kenzo.app.navira.ui.FlockNavAlert.init(this) // plate-camera card + spoken alert while navigating, off by default
        // Parse the bundled on-device ALPR/Flock camera dataset off the main thread (map layer draws
        // instantly, route counts are reliable), then refresh from the hosted manifest so the data updates
        // without an app release (weekly CI cron re-hosts a newer version; a bump swaps it in on next launch).
        CoroutineScope(Dispatchers.IO).launch {
            // The "maps app" entry follows the launcher's name (one call, then a no-op).
            runCatching { kenzo.app.navira.ui.AppNameAlias.syncPanel(this@NaviraApp) }
            // The catalog regions' real boundaries (issue #599): until this lands, region picks
            // fall back to their boxes, which is what they always were.
            kenzo.app.navira.offline.RegionPolys.ensureLoaded(this@NaviraApp)
            kenzo.app.navira.data.FlockCameras.ensureLoaded(this@NaviraApp)
            kenzo.app.navira.data.FlockCameras.refresh(this@NaviraApp, kenzo.app.navira.core.config.NaviraLinks.flockManifest())
        }
        kenzo.app.navira.ui.SimLocation.onChange = {
            locationProvider.pinned = it
            android.util.Log.i("NaviraSim", "simulated location " + if (it != null) "on" else "off")
        }
        kenzo.app.navira.ui.SimLocation.init(this)
        kenzo.app.navira.ui.UiScale.init(this)
        kenzo.app.navira.ui.PageTransitions.init(this)
        kenzo.app.navira.ui.AppFont.init(this) // user-supplied UI font (issue #252)
        kenzo.app.navira.ui.MapColors.init(this)
        kenzo.app.navira.ui.MapButtonShape.init(this) // round or square map buttons (issue #797)
        kenzo.app.navira.ui.TurnArrows.init(this) // arrows on the route at the turns ahead (issue #804)
        kenzo.app.navira.ui.CarSpeed.init(this) // the car's speed badge, off by default
        kenzo.app.navira.ui.LiveReviews.init(this)
        kenzo.app.navira.ui.ShowReviews.init(this)
        kenzo.app.navira.ui.LoadPhotos.init(this)
        kenzo.app.navira.ui.OfflinePlaces.init(this)
        kenzo.app.navira.ui.ReviewsOnTap.init(this)
        kenzo.app.navira.ui.PhotosOnTap.init(this)
        kenzo.app.navira.ui.DetailsRetry.init(this)
        kenzo.app.navira.ui.OtherLocationsAuto.init(this)
        kenzo.app.navira.ui.RouteTrafficOnTap.init(this)
        kenzo.app.navira.core.data.RoutingPrefs.googleTraffic = !kenzo.app.navira.ui.RouteTrafficOnTap.on.value
        kenzo.app.navira.ui.HideAdult.init(this)
        kenzo.app.navira.ui.HideExternalLinks.init(this)
        kenzo.app.navira.ui.GoogleFree.init(this) // "Use Navira without Google": mirrors into the :core NoGoogle flag
        kenzo.app.navira.ui.Buildings3d.init(this)
        kenzo.app.navira.ui.RouteTrail.init(this)
        kenzo.app.navira.ui.TurnDeclutterPref.init(this)
        kenzo.app.navira.ui.CategoryChipsPref.init(this)
        kenzo.app.navira.ui.QuickChipsPref.init(this) // which quick-category chips show, and their order (issue #779)
        kenzo.app.navira.ui.RoadLabel.init(this)
        kenzo.app.navira.ui.NavNorthUp.init(this)
        kenzo.app.navira.ui.ZoomToTurn.init(this) // zoom out to the next turn while driving, off by default (issue #781)
        kenzo.app.navira.ui.PuckStyle.init(this)
        kenzo.app.navira.ui.RouteAppearance.init(this)
        kenzo.app.navira.ui.HouseNumbers.init(this) // house-number zoom gate (issue #329)
        kenzo.app.navira.ui.MapNames.init(this) // which name a map label shows (issue #738)
        kenzo.app.navira.ui.PreferButtons.init(this)
        kenzo.app.navira.ui.ZoomKeys.init(this)
        kenzo.app.navira.ui.PauseInBar.init(this)
        kenzo.app.navira.ui.FasterRouteAuto.init(this)
        kenzo.app.navira.ui.RegionUpdates.init(this)
        kenzo.app.navira.ui.BuildingOverlay.init(this)
        kenzo.app.navira.ui.BuildingDebug.init(this)
        kenzo.app.navira.ui.MapPoiPrefs.init(this)
        // Mirrors into the :core flag NavEngine reads (issue #596).
        kenzo.app.navira.ui.SpokenRoadNames.init(this)
        kenzo.app.navira.ui.RoadNumbers.init(this) // numbered roads go by their number (issue #836), off by default
        kenzo.app.navira.ui.SpokenDetail.init(this)
        kenzo.app.navira.ui.RoutePicker.init(this)
        kenzo.app.navira.ui.ContactsSearch.init(this) // contacts-in-search toggle (issue #243)
        kenzo.app.navira.diag.NavTrace.init(this) // opt-in nav smoothness trace (issue #251)
        kenzo.app.navira.ui.MapLook.init(this) // which OpenFreeMap look the basemap loads (issue #750); before MapFonts
        kenzo.app.navira.ui.map.MapFonts.init(this) // Roboto basemap glyphs (cached patched style + async refresh)
        Onboarding.init(this)
        kenzo.app.navira.ui.WhatsNew.init(this)
        // Persist any fatal crash (stack trace + breadcrumbs) so it survives the
        // restart and can be exported from Settings → Diagnostics next launch.
        CrashCatcher.install(this) { diag.snapshot() }
    }
}
