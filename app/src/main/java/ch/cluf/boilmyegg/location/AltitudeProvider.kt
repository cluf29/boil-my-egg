package ch.cluf.boilmyegg.location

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
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat

/**
 * Altitude via LocationManager natif (aucune dépendance Google Play Services).
 * Permission ponctuelle ACCESS_FINE/COARSE_LOCATION vérifiée avant tout appel.
 */
class AltitudeProvider(private val context: Context) {

    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val mainHandler = Handler(Looper.getMainLooper())

    fun hasPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun requestAltitude(onResult: (Double?) -> Unit) {
        if (!hasPermission()) {
            onResult(null)
            return
        }

        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
        ).filter { provider ->
            runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
        }
        if (providers.isEmpty()) {
            onResult(null)
            return
        }

        var completed = false
        var legacyListener: LocationListener? = null
        val cancellationSignal = CancellationSignal()

        val timeoutRunnable = Runnable {
            if (!completed) {
                completed = true
                runCatching { cancellationSignal.cancel() }
                legacyListener?.let { listener ->
                    runCatching { locationManager.removeUpdates(listener) }
                }
                onResult(lastKnownAltitude())
            }
        }
        mainHandler.postDelayed(timeoutRunnable, TIMEOUT_MS)

        val finish: (Location?) -> Unit = { location ->
            if (!completed) {
                completed = true
                mainHandler.removeCallbacks(timeoutRunnable)
                runCatching { cancellationSignal.cancel() }
                val altitude = location?.takeIf { it.hasAltitude() }?.altitude
                    ?: lastKnownAltitude()
                onResult(altitude)
            }
        }

        val provider = providers.first()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                locationManager.getCurrentLocation(
                    provider,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(context),
                ) { location -> finish(location) }
            }.onFailure { finish(null) }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    finish(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String, status: Int, extras: Bundle?) {
                }

                override fun onProviderEnabled(provider: String) {
                }

                override fun onProviderDisabled(provider: String) {
                    finish(null)
                }
            }
            legacyListener = listener
            @Suppress("DEPRECATION")
            runCatching {
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure { finish(null) }
        }
    }

    @SuppressLint("MissingPermission")
    private fun lastKnownAltitude(): Double? {
        if (!hasPermission()) return null
        return runCatching {
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .mapNotNull { provider -> locationManager.getLastKnownLocation(provider) }
                .filter { it.hasAltitude() }
                .maxByOrNull { it.time }
                ?.altitude
        }.getOrNull()
    }

    companion object {
        private const val TIMEOUT_MS = 12_000L
    }
}
