package com.example.holamundokmp.map

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan

data class GeoPoint(val latitude: Double, val longitude: Double)

/** Punto de partida fijo (La Mariscal, Quito): la app no pide permiso de ubicación. */
val REFERENCE_LOCATION = GeoPoint(-0.2085, -78.4950)

private fun Double.toRadians() = this * PI / 180

/** Distancia en metros sobre la superficie terrestre (fórmula del haversine). */
fun GeoPoint.distanceTo(other: GeoPoint): Double {
    val dLat = (other.latitude - latitude).toRadians()
    val dLon = (other.longitude - longitude).toRadians()
    val a = sin(dLat / 2).pow(2) +
        cos(latitude.toRadians()) * cos(other.latitude.toRadians()) * sin(dLon / 2).pow(2)
    return 2 * 6_371_000 * asin(sqrt(a))
}

fun formatDistance(meters: Double): String {
    val tens = (meters / 10).roundToInt() * 10
    if (tens < 1000) return "$tens m"
    val tenthsOfKm = (meters / 100).roundToInt()
    return "${tenthsOfKm / 10},${tenthsOfKm % 10} km"
}

/** Proyección Web Mercator, la de las teselas de OpenStreetMap: el mundo entero ocupa de 0 a 1 en cada eje. */
internal data class WorldPoint(val x: Double, val y: Double)

internal fun GeoPoint.toWorld(): WorldPoint {
    val lat = latitude.toRadians()
    return WorldPoint((longitude + 180) / 360, (1 - ln(tan(lat) + 1 / cos(lat)) / PI) / 2)
}

internal fun WorldPoint.toGeo() = GeoPoint(atan(sinh(PI * (1 - 2 * y))) * 180 / PI, x * 360 - 180)

/** Distancia en píxeles desde [center] cuando el mundo mide [worldSize] píxeles. */
internal fun WorldPoint.offsetFrom(center: WorldPoint, worldSize: Double) =
    Offset(((x - center.x) * worldSize).toFloat(), ((y - center.y) * worldSize).toFloat())
