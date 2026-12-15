package app.vela.core.nav

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpeedHumpAlertsTest {
    private val humps = listOf(200.0, 900.0, 1_100.0)

    @Test fun `lead distance scales with speed and respects both bounds`() {
        assertEquals(60.0, SpeedHumpAlerts.leadDistanceM(0.0), 0.0)
        assertEquals(60.0, SpeedHumpAlerts.leadDistanceM(30.0 / 3.6), 0.0)
        assertEquals(97.2222222222, SpeedHumpAlerts.leadDistanceM(50.0 / 3.6), 0.001)
        assertEquals(150.0, SpeedHumpAlerts.leadDistanceM(100.0 / 3.6), 0.0)
    }

    @Test fun `warns at the adaptive threshold but not beyond it`() {
        val speed = 50.0 / 3.6
        assertNull(SpeedHumpAlerts.due(listOf(98.0), 0.0, speed, emptySet()))
        assertEquals(0, SpeedHumpAlerts.due(listOf(97.0), 0.0, speed, emptySet()))
    }

    @Test fun `minimum and maximum lead distances are respected`() {
        assertNull(SpeedHumpAlerts.due(listOf(61.0), 0.0, 30.0 / 3.6, emptySet()))
        assertEquals(0, SpeedHumpAlerts.due(listOf(60.0), 0.0, 30.0 / 3.6, emptySet()))
        assertEquals(0, SpeedHumpAlerts.due(listOf(150.0), 0.0, 100.0 / 3.6, emptySet()))
        assertNull(SpeedHumpAlerts.due(listOf(151.0), 0.0, 100.0 / 3.6, emptySet()))
    }

    @Test fun `warns only once for each hump`() {
        assertEquals(0, SpeedHumpAlerts.due(humps, 100.0, 50.0 / 3.6, emptySet()))
        assertNull(SpeedHumpAlerts.due(humps, 100.0, 50.0 / 3.6, setOf(0)))
    }

    @Test fun `does not warn about a hump already passed`() {
        assertNull(SpeedHumpAlerts.due(humps, 250.0, 50.0 / 3.6, emptySet()))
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

    @Test fun `keyed warnings use adaptive distance across rebuilt scans`() {
        val scan = listOf("hump-a" to 180.0, "hump-b" to 450.0)
        assertNull(SpeedHumpAlerts.dueKeyed(scan, 0.0, 50.0 / 3.6, emptySet()))
        assertEquals("hump-a", SpeedHumpAlerts.dueKeyed(scan, 90.0, 50.0 / 3.6, emptySet()))
        assertNull(SpeedHumpAlerts.dueKeyed(scan, 100.0, 50.0 / 3.6, setOf("hump-a")))
        assertEquals("hump-b", SpeedHumpAlerts.dueKeyed(scan, 360.0, 50.0 / 3.6, setOf("hump-a")))
    }

    @Test fun `keyed grouping retains the first stable key`() {
        assertEquals(
            listOf("a" to 100.0, "c" to 300.0),
            SpeedHumpAlerts.groupKeyed(listOf("a" to 100.0, "b" to 120.0, "c" to 300.0)),
        )
    }
}
