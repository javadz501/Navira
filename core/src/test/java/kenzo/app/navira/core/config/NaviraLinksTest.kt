package kenzo.app.navira.core.config

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NaviraLinksTest {
    @After fun reset() {
        NaviraLinks.overrides = emptyMap()
        NaviraLinks.compiled = emptyMap()
    }

    @Test fun `defaults derive the files from their bases`() {
        assertEquals("https://github.com/javadz501/Navira/releases/download/obf-regions/obf-manifest.json", NaviraLinks.obfManifest())
        assertEquals("https://raw.githubusercontent.com/javadz501/Navira/Navira/calibration.json", NaviraLinks.calibration())
        assertEquals(NaviraLinks.calibration() + ".sig", NaviraLinks.calibrationSig())
        assertEquals("https://velamaps.org/calibration.json", NaviraLinks.calibrationMirror())
        assertEquals("https://pimpinpumpkin.github.io/Navira/fonts", NaviraLinks.mapFonts())
        assertEquals("https://velamaps.org", NaviraLinks.site())
        // The website and the Pages address are separate keys: moving the site leaves the fonts.
        NaviraLinks.overrides = mapOf(NaviraLinks.SITE to "https://vela.example")
        assertEquals("https://pimpinpumpkin.github.io/Navira/fonts", NaviraLinks.mapFonts())
        assertEquals("https://github.com/javadz501/Navira/releases/download/voices/x.tar.bz2", NaviraLinks.release("voices", "x.tar.bz2"))
        assertEquals("https://api.github.com/repos/javadz501/Navira/releases/latest", NaviraLinks.api("/releases/latest"))
    }

    @Test fun `a pushed base moves every file under it, and a pushed key moves that one`() {
        NaviraLinks.overrides = mapOf(NaviraLinks.RELEASES to "https://github.com/NewName/Navira/releases/download")
        assertEquals("https://github.com/NewName/Navira/releases/download/obf-regions/obf-manifest.json", NaviraLinks.obfManifest())
        assertEquals("https://github.com/NewName/Navira/releases/download/fuel-gb/", NaviraLinks.fuelGb())
        assertEquals("https://github.com/javadz501/Navira", NaviraLinks.repo())
        NaviraLinks.overrides = mapOf(NaviraLinks.RAW to "https://example.org/vela", NaviraLinks.PRIVACY to "https://example.org/privacy")
        assertEquals("https://example.org/vela/calibration.json", NaviraLinks.calibration())
        assertEquals("https://example.org/privacy", NaviraLinks.privacy())
    }

    @Test fun `a pushed link loses its trailing slash and must be printable ascii`() {
        NaviraLinks.overrides = mapOf(NaviraLinks.RAW to "https://example.org/vela/")
        assertEquals("https://example.org/vela/calibration.json", NaviraLinks.calibration())
        assertEquals(true, NaviraLinks.acceptable(mapOf(NaviraLinks.REPO to "https://example.org/Navira")))
        assertEquals(false, NaviraLinks.acceptable(mapOf(NaviraLinks.REPO to "https://véla.example")))
        assertEquals(false, NaviraLinks.acceptable(mapOf(NaviraLinks.REPO to "https://example.org/a b")))
        assertEquals(false, NaviraLinks.acceptable(mapOf("nope" to "https://example.org")))
    }

    @Test fun `a build's own link beats the default and loses to a pushed one`() {
        NaviraLinks.compiled = mapOf(NaviraLinks.OBF_MANIFEST to "http://127.0.0.1:8099/obf-manifest.json", NaviraLinks.CELLS_MANIFEST to "")
        assertEquals("http://127.0.0.1:8099/obf-manifest.json", NaviraLinks.obfManifest())
        assertEquals(NaviraLinks.default(NaviraLinks.CELLS_MANIFEST), NaviraLinks.cellsManifest())
        NaviraLinks.overrides = mapOf(NaviraLinks.OBF_MANIFEST to "https://example.org/obf.json")
        assertEquals("https://example.org/obf.json", NaviraLinks.obfManifest())
    }

    @Test fun `a bundle may push https links under known names only`() {
        assertTrue(NaviraLinks.acceptable(mapOf(NaviraLinks.SITE to "https://vela.example")))
        assertFalse(NaviraLinks.acceptable(mapOf(NaviraLinks.SITE to "http://vela.example")))
        assertFalse(NaviraLinks.acceptable(mapOf("somethingElse" to "https://vela.example")))
        assertFalse(NaviraLinks.acceptable(mapOf(NaviraLinks.SITE to "https://vela.example/a b")))
        val c = CalibrationStore.parseBundle("""{"version": 99, "links": {"site": "https://vela.example", "repo": ""}}""")!!
        assertEquals(mapOf("site" to "https://vela.example"), c.links)
    }
}
