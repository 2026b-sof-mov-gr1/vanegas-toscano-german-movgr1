package com.example.holamundokmp.map

import androidx.compose.ui.geometry.Offset
import com.example.holamundokmp.legacyPoint
import com.example.holamundokmp.sampleSqlReports
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GeoTest {

    private fun assertClose(expected: GeoPoint, actual: GeoPoint) {
        assertTrue(expected.distanceTo(actual) < 1, "Se esperaba $expected y se obtuvo $actual")
    }

    @Test
    fun projectionIsReversibleAndMatchesOpenStreetMapTiles() {
        val world = REFERENCE_LOCATION.toWorld()
        assertClose(REFERENCE_LOCATION, world.toGeo())
        // Greenwich y el ecuador se cruzan en el centro del mundo.
        assertEquals(WorldPoint(0.5, 0.5), GeoPoint(0.0, 0.0).toWorld())
        assertEquals(0.0, WorldPoint(0.5, 0.0).toGeo().longitude)
        assertTrue(abs(WorldPoint(0.5, 0.0).toGeo().latitude - 85.0511) < 0.001)
    }

    @Test
    fun distanceIsMeasuredAndFormatted() {
        // Un grado de longitud en el ecuador mide unos 111 km.
        assertTrue(abs(GeoPoint(0.0, 0.0).distanceTo(GeoPoint(0.0, 1.0)) - 111_195) < 10)
        assertEquals("240 m", formatDistance(243.0))
        assertEquals("1,0 km", formatDistance(997.0))
        assertEquals("1,3 km", formatDistance(1_260.0))
    }

    @Test
    fun zoomKeepsTheFocusedPointInPlace() {
        val state = MapState(REFERENCE_LOCATION, zoom = 15.0)
        val focus = Offset(120f, -80f)
        fun pointUnderFocus() = state.worldSize(1f).let {
            WorldPoint(state.world.x + focus.x / it, state.world.y + focus.y / it).toGeo()
        }
        val before = pointUnderFocus()
        state.transform(Offset.Zero, 2f, focus, density = 1f)
        assertEquals(16.0, state.zoom)
        assertClose(before, pointUnderFocus())
    }

    @Test
    fun fitShowsEveryPoint() {
        val points = sampleSqlReports().map { it.point }
        val state = MapState(REFERENCE_LOCATION)
        state.fit(points, 300f, 400f)
        points.forEach {
            val offset = it.toWorld().offsetFrom(state.world, state.worldSize(1f))
            assertTrue(abs(offset.x) <= 150.5f && abs(offset.y) <= 200.5f, "$it queda fuera: $offset")
        }
        state.fit(points.take(1), 300f, 400f)
        assertEquals(16.0, state.zoom)
    }

    @Test
    fun oldPositionsBecomeCoordinates() {
        val sample = sampleSqlReports().first()
        assertEquals(sample.point, legacyPoint(sample.description, 0.35f, 0.48f))
        assertClose(REFERENCE_LOCATION, legacyPoint("Reporte propio", 0.5f, 0.5f))
    }
}
