package com.example.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class LiveRunState(
    val active: Boolean = false,
    val paused: Boolean = false,
    val distanceMeters: Double = 0.0,
    val durationSeconds: Int = 0,
    val currentSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val avgPaceSecPerKm: Int = 0,
    val calories: Int = 0,
    val routePoints: List<Pair<Double, Double>> = emptyList(),
    val gpsFixAcquired: Boolean = false
)

class RunTrackerManager(context: Context) {
    private val client: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context.applicationContext)

    private val _state = MutableStateFlow(LiveRunState())
    val state: StateFlow<LiveRunState> = _state.asStateFlow()

    private var lastLocation: Location? = null
    private var weightKg: Double = 65.0

    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val current = _state.value
            if (!current.active || current.paused) return
            for (loc in result.locations) {
                if (loc.accuracy > 45f) continue
                val prev = lastLocation
                var deltaMeters = 0.0
                if (prev != null) {
                    val out = FloatArray(1)
                    Location.distanceBetween(prev.latitude, prev.longitude, loc.latitude, loc.longitude, out)
                    if (out[0] in 1.5f..120f) {
                        deltaMeters = out[0].toDouble()
                    }
                }
                lastLocation = loc
                val speedKmh = if (loc.hasSpeed()) (loc.speed * 3.6).coerceIn(0.0, 45.0) else 0.0
                val newDist = current.distanceMeters + deltaMeters
                val newMax = maxOf(current.maxSpeedKmh, speedKmh)
                val newPoints = (current.routePoints + (loc.latitude to loc.longitude)).takeLast(500)
                val km = newDist / 1000.0
                val pace = if (km > 0.02) (current.durationSeconds / km).toInt() else 0
                val cals = (km * weightKg * 1.036).toInt()

                _state.value = _state.value.copy(
                    distanceMeters = newDist,
                    currentSpeedKmh = speedKmh,
                    maxSpeedKmh = newMax,
                    avgPaceSecPerKm = pace,
                    calories = cals,
                    routePoints = newPoints,
                    gpsFixAcquired = true
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun start(userWeightKg: Double) {
        weightKg = if (userWeightKg in 30.0..200.0) userWeightKg else 65.0
        lastLocation = null
        _state.value = LiveRunState(active = true, paused = false)
        val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2500L)
            .setMinUpdateIntervalMillis(1500L)
            .setMinUpdateDistanceMeters(2f)
            .build()
        try {
            client.requestLocationUpdates(req, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            // Permission checked in UI; fallback cleanly
        }
    }

    fun tickSecond() {
        val current = _state.value
        if (!current.active || current.paused) return
        val newDur = current.durationSeconds + 1
        val km = current.distanceMeters / 1000.0
        val pace = if (km > 0.02) (newDur / km).toInt() else 0
        _state.value = current.copy(durationSeconds = newDur, avgPaceSecPerKm = pace)
    }

    fun pause() {
        _state.value = _state.value.copy(paused = true, currentSpeedKmh = 0.0)
    }

    fun resume() {
        lastLocation = null
        _state.value = _state.value.copy(paused = false)
    }

    fun finish(): LiveRunState {
        try {
            client.removeLocationUpdates(callback)
        } catch (_: Exception) {
        }
        val finalState = _state.value
        _state.value = LiveRunState()
        lastLocation = null
        return finalState
    }

    fun formatRoutePoints(points: List<Pair<Double, Double>>): List<String> =
        points.map { String.format(Locale.US, "%.5f,%.5f", it.first, it.second) }
}
