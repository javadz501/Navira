package app.vela.core.nav

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpeedHumpAlertsTest {
    private val humps = listOf(200.0, 900.0, 1_100.0)

    @Test fun `warns at the fixed 200 meter threshold`() {
        assertNull(SpeedHumpAlerts.due(listOf(201.0), 0.0, 15.0, emptySet()))
        assertEquals(0, SpeedHumpAlerts.due(humps, 0.0, 15.0, emptySet()))
    }

    @Test fun `warns only once for each hump`() {
        assertEquals(0, SpeedHumpAlerts.due(humps, 100.0, 15.0, emptySet()))
        assertNull(SpeedHumpAlerts.due(humps, 100.0, 15.0, setOf(0)))
    }

    @Test fun `does not warn about a hump already passed`() {
        assertNull(SpeedHumpAlerts.due(humps, 250.0, 15.0, emptySet()))
    }

    @Test fun `stays silent while stationary or crawling`() {
        assertNull(SpeedHumpAlerts.due(humps, 100.0, 0.0, emptySet()))
        assertNull(SpeedHumpAlerts.due(humps, 100.0, 1.9, emptySet()))
    }

    @Test fun `chooses the nearest unannounced hump`() {
        val points = listOf(100.0, 300.0, 350.0)
        assertEquals(1, SpeedHumpAlerts.due(points, 220.0, 15.0, emptySet()))
        assertEquals(2, SpeedHumpAlerts.due(points, 220.0, 15.0, setOf(1)))
    }

    @Test fun `groups duplicate nearby mapped nodes`() {
        assertEquals(listOf(100.0, 300.0, 500.0), SpeedHumpAlerts.group(listOf(100.0, 120.0, 140.0, 300.0, 500.0)))
        assertEquals(emptyList<Double>(), SpeedHumpAlerts.group(emptyList()))
    }

    @Test fun `keyed warnings survive rebuilt driving scans`() {
        val scan = listOf("hump-a" to 180.0, "hump-b" to 450.0)
        assertEquals("hump-a", SpeedHumpAlerts.dueKeyed(scan, 0.0, 20.0, emptySet()))
        assertNull(SpeedHumpAlerts.dueKeyed(scan, 20.0, 20.0, setOf("hump-a")))
        assertEquals("hump-b", SpeedHumpAlerts.dueKeyed(scan, 260.0, 20.0, setOf("hump-a")))
    }

    @Test fun `keyed grouping retains the first stable key`() {
        assertEquals(
            listOf("a" to 100.0, "c" to 300.0),
            SpeedHumpAlerts.groupKeyed(listOf("a" to 100.0, "b" to 120.0, "c" to 300.0)),
        )
    }
}
