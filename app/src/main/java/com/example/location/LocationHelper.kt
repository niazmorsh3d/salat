package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.domain.astronomy.PresetCities
import com.example.domain.model.CityLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlin.math.abs

/**
 * 100% offline GPS-only location detector.
 * Never uses NETWORK_PROVIDER or online Geocoder network calls.
 */
class LocationHelper(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(): Result<CityLocation> = withContext(Dispatchers.IO) {
        if (!hasLocationPermission()) {
            return@withContext Result.failure(SecurityException("Location permission not granted"))
        }

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext Result.failure(IllegalStateException("LocationManager unavailable"))
        // Strictly offline GPS_PROVIDER first, with PASSIVE_PROVIDER fallback (never NETWORK_PROVIDER)
        val offlineProviders = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )

        var bestLocation: Location? = null
        for (provider in offlineProviders) {
            val enabled = try {
                lm.isProviderEnabled(provider)
            } catch (_: Exception) {
                false
            }
            if (!enabled) continue

            val candidate = try {
                lm.getLastKnownLocation(provider)
            } catch (_: Exception) {
                null
            }
            if (candidate != null && (bestLocation == null || candidate.time > bestLocation.time)) {
                bestLocation = candidate
            }
        }

        val gpsEnabled = try {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
        } catch (_: Exception) {
            false
        }

        // If no recent fix (< 5 min), try active GPS fix offline
        val isStale = bestLocation == null || (System.currentTimeMillis() - bestLocation.time) > 300_000L
        if (isStale && gpsEnabled) {
            val freshGps = requestSingleGpsFix(lm)
            if (freshGps != null) {
                bestLocation = freshGps
            }
        }

        val location = bestLocation ?: return@withContext Result.failure(
            IllegalStateException("Unable to obtain offline GPS location")
        )

        Result.success(resolveOfflineCityOrCoords(location.latitude, location.longitude))
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private suspend fun requestSingleGpsFix(lm: LocationManager): Location? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            withTimeoutOrNull(6_000L) {
                suspendCancellableCoroutine { cont ->
                    val signal = CancellationSignal()
                    cont.invokeOnCancellation { signal.cancel() }
                    try {
                        lm.getCurrentLocation(
                            LocationManager.GPS_PROVIDER,
                            signal,
                            ContextCompat.getMainExecutor(context)
                        ) { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            withTimeoutOrNull(6_000L) {
                suspendCancellableCoroutine { cont ->
                    val listener = object : LocationListener {
                        override fun onLocationChanged(loc: Location) {
                            lm.removeUpdates(this)
                            if (cont.isActive) cont.resume(loc)
                        }

                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                    }
                    cont.invokeOnCancellation { lm.removeUpdates(listener) }
                    try {
                        lm.requestSingleUpdate(LocationManager.GPS_PROVIDER, listener, Looper.getMainLooper())
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        }
    }

    private fun resolveOfflineCityOrCoords(lat: Double, lon: Double): CityLocation {
        val tzId = TimeZone.getDefault().id
        val nearest = PresetCities.all.minByOrNull {
            abs(it.latitude - lat) + abs(it.longitude - lon)
        }
        val isNearKnownCity = nearest != null &&
            abs(nearest.latitude - lat) < 0.40 &&
            abs(nearest.longitude - lon) < 0.40

        if (isNearKnownCity && nearest != null) {
            return nearest.copy(
                latitude = lat,
                longitude = lon,
                timeZoneId = tzId,
                isGpsDetected = true
            )
        }

        val coordLabel = String.format(Locale.US, "%.2f°, %.2f°", lat, lon)
        return CityLocation(
            nameEn = "GPS ($coordLabel)",
            nameBn = "জিপিএস ($coordLabel)",
            countryEn = "Offline GPS",
            countryBn = "অফলাইন জিপিএস",
            latitude = lat,
            longitude = lon,
            timeZoneId = tzId,
            isGpsDetected = true
        )
    }
}
