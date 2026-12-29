package com.eliudsystems.saboresdelbarrio.util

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
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// Resultado simple de ubicación del usuario.
data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val label: String,
)

// Helper de GPS sin librerías pesadas: usa LocationManager + Geocoder nativos de Android
// y la misma fórmula de Haversine que frontend-client/src/services/location.js.
object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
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

    // Distancia en kilómetros entre dos coordenadas (fórmula de Haversine).
    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 2 * earthRadiusKm * asin(sqrt(a))
    }

    // Formato amigable igual que la web: "350 m" o "1.2 km".
    fun formatDistance(km: Double): String {
        return if (km < 1.0) {
            "${(km * 1000).roundToInt()} m"
        } else {
            String.format(Locale.US, "%.1f km", km)
        }
    }

    // Obtiene la última ubicación disponible del dispositivo y la convierte a nombre de zona.
    @SuppressLint("MissingPermission")
    suspend fun getLastKnownLocation(context: Context): UserLocation? = withContext(Dispatchers.IO) {
        if (!hasLocationPermission(context)) return@withContext null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext null

        val providers = listOf(
            LocationManager.FUSED_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )

        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            if (loc != null && (best == null || loc.accuracy < best.accuracy)) {
                best = loc
            }
        }
        val location = best ?: return@withContext null
        val label = reverseGeocode(context, location.latitude, location.longitude)
        UserLocation(location.latitude, location.longitude, label)
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocode(context: Context, lat: Double, lon: Double): String {
        val locale = Locale.Builder().setLanguage("es").setRegion("MX").build()
        val geocoder = Geocoder(context, locale)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            kotlinx.coroutines.suspendCancellableCoroutine { cont ->
                runCatching {
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        if (cont.isActive) {
                            cont.resume(formatAddressLabel(addresses.firstOrNull())) { _, _, _ -> }
                        }
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume("Tu zona") { _, _, _ -> }
                }
            }
        } else {
            runCatching {
                formatAddressLabel(geocoder.getFromLocation(lat, lon, 1)?.firstOrNull())
            }.getOrDefault("Tu zona")
        }
    }

    private fun formatAddressLabel(addr: android.location.Address?): String {
        val zone = addr?.subLocality ?: addr?.thoroughfare ?: addr?.locality
        val city = addr?.locality ?: addr?.adminArea
        return when {
            !zone.isNullOrBlank() && !city.isNullOrBlank() && zone != city -> "$zone, $city"
            !zone.isNullOrBlank() -> zone
            !city.isNullOrBlank() -> city
            else -> "Tu zona"
        }
    }
}
