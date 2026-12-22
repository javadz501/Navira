package kenzo.app.navira.core.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PiperCatalogTest {

    @Test
    fun `ids are unique`() {
        val ids = PiperCatalog.ALL.map { it.id }
        assertEquals("no duplicate voice ids", ids.size, ids.toSet().size)
    }

    @Test
    fun `byId round-trips every catalog entry`() {
        for (voice in PiperCatalog.ALL) assertEquals(voice, PiperCatalog.byId(voice.id))
        assertEquals(null, PiperCatalog.byId("en_US-does-not-exist"))
    }

    @Test
    fun `download urls match the sherpa asset scheme`() {
        assertEquals(
            "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-en_US-lessac-medium.tar.bz2",
            PiperCatalog.downloadUrl("en_US-lessac-medium"),
        )
        for (voice in PiperCatalog.ALL) {
            val url = PiperCatalog.downloadUrl(voice.id)
            assertTrue(url.startsWith("https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-"))
            assertTrue(url.endsWith("${voice.id}.tar.bz2"))
        }
    }

    @Test
    fun `English and Persian Piper models are available`() {
        assertEquals(setOf("en", "fa"), PiperCatalog.ALL.map { it.langCode }.toSet())
        assertEquals(listOf("en", "fa"), PiperCatalog.languageCodes())
        assertTrue(PiperCatalog.hasVoiceFor("en"))
        assertTrue(PiperCatalog.hasVoiceFor("fa"))
        assertEquals("English", PiperCatalog.languageLabel("en"))
        assertEquals("فارسی", PiperCatalog.languageLabel("fa"))
    }

    @Test
    fun `Persian resolves to the dedicated recommended voice`() {
        val english = PiperCatalog.defaultFor("en")
        val persian = PiperCatalog.defaultFor("fa")
        assertEquals("en", english.langCode)
        assertTrue(english.recommended)
        assertEquals("fa_IR-amir-medium", persian.id)
        assertEquals("fa", persian.langCode)
        assertTrue(persian.recommended)
    }

    @Test
    fun `langCode and region derive from the voice id`() {
        val us = PiperCatalog.byId("en_US-hfc_female-medium")!!
        assertEquals("en", us.langCode)
        assertEquals("US", us.region)
        val gb = PiperCatalog.byId("en_GB-alba-medium")!!
        assertEquals("en", gb.langCode)
        assertEquals("GB", gb.region)
    }

    @Test
    fun `the default voice is in the catalog and recommended`() {
        val voice = PiperCatalog.byId(NaviraPiper.DEFAULT_VOICE_ID)
        assertNotNull("the default voice must be a catalog entry", voice)
        assertTrue(voice!!.recommended)
    }

    @Test
    fun `the speaker seed voice is the multi speaker pack`() {
        val seed = PiperCatalog.byId(NaviraPiper.LEGACY_ID)
        assertNotNull(seed)
        assertTrue(seed!!.multiSpeaker)
        assertEquals(904, seed.numSpeakers)
    }

    @Test
    fun `sizes and speaker counts are sane`() {
        for (voice in PiperCatalog.ALL) {
            assertTrue("${voice.id} size", voice.sizeMb in 20..200)
            assertTrue("${voice.id} speakers", voice.numSpeakers >= 1)
            assertEquals("${voice.id} gender/speaker agreement", voice.gender == VoiceGender.MULTI, voice.numSpeakers > 1)
        }
    }
}
