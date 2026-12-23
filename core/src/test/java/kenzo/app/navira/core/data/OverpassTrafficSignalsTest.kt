package kenzo.app.navira.core.data

import kenzo.app.navira.core.model.LatLng
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OverpassTrafficSignalsTest {

    @Test
    fun `way center is used when OSM element has no node coordinates`() {
        assertEquals(
            LatLng(51.5, -0.12),
            OverpassTrafficSignals.controlLocation(null, null, 51.5, -0.12),
        )
    }

    @Test
    fun `explicit node coordinates take precedence over way center`() {
        assertEquals(
            LatLng(48.85, 2.35),
            OverpassTrafficSignals.controlLocation(48.85, 2.35, 51.5, -0.12),
        )
    }

    @Test
    fun `incomplete coordinates are rejected`() {
        assertNull(OverpassTrafficSignals.controlLocation(null, null, 51.5, null))
    }
}
