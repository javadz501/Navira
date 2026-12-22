package kenzo.app.navira.core.nav

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpeedHumpAlertsTest {
    @Test fun `lead distance follows speed with safe lower and upper bounds`() {
        assertEquals(60.0, SpeedHumpAlerts.leadDistanceM(30.0 / 3.6), 0.001)
        assertEquals(97.222, SpeedHumpAlerts.leadDistanceM(50.0 / 3.6), 0.01)
        assertEquals(136.111, SpeedHumpAlerts.leadDistanceM(70.0 / 3.6), 0.01)
        assertEquals(150.0, SpeedHumpAlerts.leadDistanceM(100.0 / 3.6), 0.001)
    }

    @Test fun `warns at the adaptive threshold but not beyond it`() {
        val speed = 10.0
        assertNull(SpeedHumpAlerts.due(listOf(70.01), 0.0, speed, emptySet()))
        assertEquals(0, SpeedHumpAlerts.due(listOf(70.0), 0.0, speed, emptySet()))
    }

    @Test fun `warns only once for each hump`() {
        val humps = listOf(100.0, 300.0)
        assertEquals(0, SpeedHumpAlerts.due(humps, 30.0, 10.0, emptySet()))
        assertNull(SpeedHumpAlerts.due(humps, 30.0, 10.0, setOf(0)))
    }

    @Test fun `does not warn about a hump already passed`() {
        assertNull(SpeedHumpAlerts.due(listOf(100.0), 101.0, 15.0, emptySet()))
    }

    @Test fun `stays silent while stationary crawling or speed is invalid`() {
        assertNull(SpeedHumpAlerts.due(listOf(100.0), 0.0, 0.0, emptySet()))
        assertNull(SpeedHumpAlerts.due(listOf(100.0), 0.0, 1.9, emptySet()))
        assertNull(SpeedHumpAlerts.due(listOf(100.0), 0.0, Double.NaN, emptySet()))
    }

    @Test fun `chooses the nearest unannounced hump`() {
        val points = listOf(100.0, 300.0, 320.0)
        assertEquals(1, SpeedHumpAlerts.due(points, 220.0, 15.0, emptySet()))
        assertEquals(2, SpeedHumpAlerts.due(points, 220.0, 15.0, setOf(1)))
    }

    @Test fun `groups duplicate nearby mapped nodes`() {
        assertEquals(listOf(100.0, 300.0, 500.0), SpeedHumpAlerts.group(listOf(100.0, 120.0, 140.0, 300.0, 500.0)))
        assertEquals(emptyList<Double>(), SpeedHumpAlerts.group(emptyList()))
    }

    @Test fun `keyed warnings survive rebuilt driving scans`() {
        val scan = listOf("hump-a" to 140.0, "hump-b" to 450.0)
        assertEquals("hump-a", SpeedHumpAlerts.dueKeyed(scan, 0.0, 20.0, emptySet()))
        assertNull(SpeedHumpAlerts.dueKeyed(scan, 20.0, 20.0, setOf("hump-a")))
        assertEquals("hump-b", SpeedHumpAlerts.dueKeyed(scan, 320.0, 20.0, setOf("hump-a")))
        assertNull(SpeedHumpAlerts.dueKeyed(scan, 0.0, Double.NaN, emptySet()))
    }
}
