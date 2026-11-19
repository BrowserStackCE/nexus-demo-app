package com.demobank.app.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Reads device GPS and reverse-geocodes to a state / admin area
 * used as the DemoBank branch name: "DemoBank (California)".
 */
object GpsBranchHelper {

    data class GpsBranchInfo(
        val gpsEnabled: Boolean,
        val hasPermission: Boolean,
        val stateName: String?,
        val cityName: String? = null,
        val countryCode: String? = null,
        val countryName: String? = null,
        val latitude: Double? = null,
        val longitude: Double? = null,
        val statusLabel: String
    )

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isGpsEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return runCatching {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
    }

    suspend fun resolveBranch(context: Context): GpsBranchInfo {
        val gpsOn = isGpsEnabled(context)
        val permitted = hasLocationPermission(context)

        if (!permitted) {
            return GpsBranchInfo(
                gpsEnabled = gpsOn,
                hasPermission = false,
                stateName = null,
                statusLabel = if (gpsOn) "GPS On · Permission needed" else "GPS Off · Permission needed"
            )
        }

        if (!gpsOn) {
            return GpsBranchInfo(
                gpsEnabled = false,
                hasPermission = true,
                stateName = null,
                statusLabel = "GPS Off"
            )
        }

        val location = withTimeoutOrNull(12_000) { fetchLocation(context) }
        if (location == null) {
            return GpsBranchInfo(
                gpsEnabled = true,
                hasPermission = true,
                stateName = null,
                statusLabel = "GPS On · Locating…"
            )
        }

        // Geocoding needs the network; never let a slow / failed lookup hang the GPS status.
        val place = withTimeoutOrNull(10_000) {
            reverseGeocodePlace(context, location.latitude, location.longitude)
        }
        val state = place?.state
        val where = listOfNotNull(place?.city, state, place?.countryName)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
        return GpsBranchInfo(
            gpsEnabled = true,
            hasPermission = true,
            stateName = state,
            cityName = place?.city,
            countryCode = place?.countryCode,
            countryName = place?.countryName,
            latitude = location.latitude,
            longitude = location.longitude,
            statusLabel = if (where.isNotBlank()) "GPS On · $where" else "GPS On · State unknown"
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchLocation(context: Context): Location? = withContext(Dispatchers.IO) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val last = sequenceOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).mapNotNull { provider ->
            runCatching {
                if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
            }.getOrNull()
        }.maxByOrNull { it.time }

        if (last != null && System.currentTimeMillis() - last.time < 5 * 60 * 1000) {
            return@withContext last
        }

        // Fresh single update (best-effort)
        requestSingleUpdate(lm) ?: last
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleUpdate(lm: LocationManager): Location? =
        suspendCancellableCoroutine { cont ->
            val provider = when {
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                    LocationManager.NETWORK_PROVIDER
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                    LocationManager.GPS_PROVIDER
                else -> {
                    cont.resume(null)
                    return@suspendCancellableCoroutine
                }
            }
            val listener = object : android.location.LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { lm.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }
                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            cont.invokeOnCancellation {
                runCatching { lm.removeUpdates(listener) }
            }
            runCatching {
                lm.requestLocationUpdates(
                    provider,
                    0L,
                    0f,
                    listener,
                    android.os.Looper.getMainLooper()
                )
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }

    private data class GeoPlace(
        val city: String?,
        val state: String?,
        val countryCode: String?,
        val countryName: String?
    )

    private suspend fun reverseGeocodePlace(
        context: Context,
        lat: Double,
        lon: Double
    ): GeoPlace? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        val geocoder = Geocoder(context, Locale.getDefault())
        fun fromAddress(address: android.location.Address?): GeoPlace? {
            address ?: return null
            val city = address.locality ?: address.subAdminArea ?: address.subLocality
            val state = address.adminArea ?: address.subAdminArea
            return GeoPlace(
                city = city,
                state = state,
                countryCode = address.countryCode,
                countryName = address.countryName
            )
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<android.location.Address>) {
                            if (cont.isActive) cont.resume(fromAddress(addresses.firstOrNull()))
                        }

                        // Without this the coroutine never resumes when geocoding fails.
                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    })
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                fromAddress(addresses?.firstOrNull())
            }
        } catch (_: Exception) {
            null
        }
    }
}
