package com.example.corpaliv.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

private const val ESPERA_UBICACION_MS = 18_000L
private const val UBICACION_RECIENTE_MS = 2 * 60 * 1000L

/** Solicita permiso y obtiene una ubicación reciente para completar la dirección. */
@Composable
fun rememberObtenerUbicacion(
    onUbicacionObtenida: (String) -> Unit,
    onPermisoDenegado: () -> Unit,
    onError: (String) -> Unit,
    onCargando: (Boolean) -> Unit = {}
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mensajeSinUbicacion = remember {
        "No llegó una ubicación del dispositivo. Activa los servicios de ubicación y vuelve a intentar."
    }

    val buscarUbicacion = {
        scope.launch {
            onCargando(true)
            try {
                val direccion = obtenerDireccionDesdeDispositivo(context)
                if (direccion.isNullOrBlank()) onError(mensajeSinUbicacion)
                else onUbicacionObtenida(direccion)
            } catch (_: SecurityException) {
                onPermisoDenegado()
            } catch (_: Exception) {
                onError(mensajeSinUbicacion)
            } finally {
                onCargando(false)
            }
        }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val concedido = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concedido) buscarUbicacion() else onPermisoDenegado()
    }

    return {
        val tieneFina = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val tieneAproximada = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (tieneFina || tieneAproximada) {
            buscarUbicacion()
        } else {
            permisoLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun obtenerDireccionDesdeDispositivo(context: Context): String? {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        ?: return null
    val ubicacion = obtenerUbicacionActual(locationManager) ?: return null

    return withContext(kotlinx.coroutines.Dispatchers.IO) {
        @Suppress("DEPRECATION")
        val direcciones = try {
            if (Geocoder.isPresent()) {
                Geocoder(context, Locale.forLanguageTag("es-CL"))
                    .getFromLocation(ubicacion.latitude, ubicacion.longitude, 1)
            } else null
        } catch (_: Exception) {
            null
        }

        val primera = direcciones?.firstOrNull()
        val partes = listOfNotNull(
            primera?.thoroughfare,
            primera?.subThoroughfare,
            primera?.locality ?: primera?.subAdminArea,
            primera?.countryName
        ).filter { it.isNotBlank() }

        if (partes.isNotEmpty()) {
            partes.joinToString(", ")
        } else {
            String.format(
                Locale.US,
                "Lat %.4f, Lon %.4f",
                ubicacion.latitude,
                ubicacion.longitude
            )
        }
    }
}

@SuppressLint("MissingPermission")
@Suppress("DEPRECATION")
private suspend fun obtenerUbicacionActual(locationManager: LocationManager): Location? {
    val proveedores = locationManager.allProviders.filter { proveedor ->
        try {
            locationManager.isProviderEnabled(proveedor)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    val ahora = System.currentTimeMillis()
    val ultimaReciente = locationManager.allProviders
        .mapNotNull { proveedor ->
            try {
                locationManager.getLastKnownLocation(proveedor)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
        .filter { ahora - it.time in 0..UBICACION_RECIENTE_MS }
        .minByOrNull { it.accuracy }

    if (ultimaReciente != null && ultimaReciente.accuracy <= 1_000f) return ultimaReciente
    if (proveedores.isEmpty()) return ultimaReciente

    return withTimeoutOrNull(ESPERA_UBICACION_MS + 500L) {
        suspendCancellableCoroutine { continuation ->
            val handler = Handler(Looper.getMainLooper())
            var mejorUbicacion = ultimaReciente
            lateinit var listener: LocationListener

            fun terminar(ubicacion: Location?) {
                if (!continuation.isActive) return
                continuation.resume(ubicacion)
                handler.removeCallbacksAndMessages(null)
                try {
                    locationManager.removeUpdates(listener)
                } catch (_: SecurityException) {
                    // El permiso puede revocarse mientras se espera la ubicación.
                }
            }

            listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    val actual = mejorUbicacion
                    if (actual == null || location.accuracy < actual.accuracy ||
                        System.currentTimeMillis() - actual.time > UBICACION_RECIENTE_MS
                    ) {
                        mejorUbicacion = location
                    }
                    terminar(mejorUbicacion)
                }

                @Deprecated("Deprecated in Android")
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit

                override fun onProviderEnabled(provider: String) = Unit

                override fun onProviderDisabled(provider: String) = Unit
            }

            continuation.invokeOnCancellation {
                handler.removeCallbacksAndMessages(null)
                try {
                    locationManager.removeUpdates(listener)
                } catch (_: SecurityException) {
                    // El permiso pudo revocarse al cancelar.
                }
            }

            var solicitado = false
            proveedores.forEach { proveedor ->
                try {
                    locationManager.requestSingleUpdate(proveedor, listener, Looper.getMainLooper())
                    solicitado = true
                } catch (_: IllegalArgumentException) {
                    // Continúa con otro proveedor disponible.
                }
            }

            if (!solicitado) {
                terminar(mejorUbicacion)
            } else {
                handler.postDelayed({ terminar(mejorUbicacion) }, ESPERA_UBICACION_MS)
            }
        }
    }
}
