package kenzo.app.navira.core.location

import android.content.Context
import android.location.Location
import android.os.Looper
import android.os.SystemClock
import com.google.android.gms.common.ConnectionResult as GoogleConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.LocationCallback as GoogleLocationCallback
import com.google.android.gms.location.LocationRequest as GoogleLocationRequest
import com.google.android.gms.location.LocationResult as GoogleLocationResult
import com.google.android.gms.location.LocationServices as GoogleLocationServices
import com.google.android.gms.location.Priority
import com.huawei.hms.api.ConnectionResult as HuaweiConnectionResult
import com.huawei.hms.api.HuaweiApiAvailability
import com.huawei.hms.location.LocationCallback as HuaweiLocationCallback
import com.huawei.hms.location.LocationRequest as HuaweiLocationRequest
import com.huawei.hms.location.LocationResult as HuaweiLocationResult
import com.huawei.hms.location.LocationServices as HuaweiLocationServices
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Vendor fused-location adapters. Only one adapter is collected at a time.
 * Android LocationManager remains the final fallback in [LocationProvider].
 */
@Singleton
class FusedLocationSources @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun sources(intervalMs: Long): List<Pair<String, Flow<Location>>> = buildList {
        if (googleAvailable()) add("google" to googleUpdates(intervalMs))
        if (huaweiAvailable()) add("huawei" to huaweiUpdates(intervalMs))
    }

    private fun googleAvailable(): Boolean = runCatching {
        GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) ==
            GoogleConnectionResult.SUCCESS
    }.getOrDefault(false)

    private fun huaweiAvailable(): Boolean = runCatching {
        HuaweiApiAvailability.getInstance().isHuaweiMobileServicesAvailable(context) ==
            HuaweiConnectionResult.SUCCESS
    }.getOrDefault(false)

    private fun googleUpdates(intervalMs: Long): Flow<Location> = callbackFlow {
        val client = GoogleLocationServices.getFusedLocationProviderClient(context)
        val callback = object : GoogleLocationCallback() {
            override fun onLocationResult(result: GoogleLocationResult) {
                result.locations.forEach { location ->
                    location.provider = FUSED_PROVIDER
                    trySend(location)
                }
            }
        }
        client.lastLocation.addOnSuccessListener { location ->
            if (location != null && isFreshCachedFix(location)) {
                location.provider = FUSED_PROVIDER
                trySend(location)
            }
        }
        val priority = if (intervalMs >= 3_000L) Priority.PRIORITY_BALANCED_POWER_ACCURACY else Priority.PRIORITY_HIGH_ACCURACY
        val request = GoogleLocationRequest.Builder(priority, intervalMs)
            .setMinUpdateIntervalMillis((intervalMs / 2L).coerceAtLeast(500L))
            .setWaitForAccurateLocation(intervalMs <= 2_500L)
            .build()
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())
            .addOnFailureListener { close(it) }
        awaitClose { runCatching { client.removeLocationUpdates(callback) } }
    }

    private fun huaweiUpdates(intervalMs: Long): Flow<Location> = callbackFlow {
        val client = HuaweiLocationServices.getFusedLocationProviderClient(context)
        val callback = object : HuaweiLocationCallback() {
            override fun onLocationResult(result: HuaweiLocationResult?) {
                result?.locations?.forEach { location ->
                    location.provider = FUSED_PROVIDER
                    trySend(location)
                }
            }
        }
        client.lastLocation.addOnSuccessListener { location ->
            if (location != null && isFreshCachedFix(location)) {
                location.provider = FUSED_PROVIDER
                trySend(location)
            }
        }
        val request = HuaweiLocationRequest().apply {
            setInterval(intervalMs)
            setFastestInterval((intervalMs / 2L).coerceAtLeast(500L))
            setPriority(
                if (intervalMs >= 3_000L) HuaweiLocationRequest.PRIORITY_BALANCED_POWER_ACCURACY
                else HuaweiLocationRequest.PRIORITY_HIGH_ACCURACY,
            )
        }
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())
            .addOnFailureListener { close(it) }
        awaitClose { runCatching { client.removeLocationUpdates(callback) } }
    }

    /** Do not let an old vendor cache overwrite the current puck or reset its stale timer. */
    private fun isFreshCachedFix(location: Location): Boolean {
        val fixNanos = location.elapsedRealtimeNanos
        if (fixNanos <= 0L) return false
        val ageNanos = SystemClock.elapsedRealtimeNanos() - fixNanos
        return ageNanos in 0L..30_000_000_000L
    }
}
