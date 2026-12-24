package kenzo.app.navira.core.i18n

import kenzo.app.navira.core.model.LaneSide
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class NavStringsTest {

    @After
    fun resetToEnglish() = NavStringsRegistry.setLocale(Locale.ENGLISH)

    @Test
    fun `english navigation templates remain unchanged`() {
        assertEquals(
            "Turn right onto the local street",
            EnNavStrings.phrase("turn", "right", "the local street", null, null, null),
        )
        assertEquals(
            "Take exit 15 toward Sacramento",
            EnNavStrings.phrase("off ramp", null, null, "Sacramento", "15", null),
        )
        assertEquals(
            "At the roundabout, take the 2nd exit onto Elm St",
            EnNavStrings.phrase("roundabout", null, "Elm St", null, null, 2),
        )
        assertEquals("Make a U-turn onto Main St", EnNavStrings.phrase("uturn", null, "Main St", null, null, null))
        assertEquals("You have arrived;", EnNavStrings.arrived())
    }

    @Test
    fun `persian navigation localizes maneuver types and keeps road names intact`() {
        assertEquals("به سمت راست بپیچید", FaNavStrings.phrase("turn", "right", null, null, null, null))
        assertEquals(
            "به سمت راست بپیچید و وارد مسیر «امام خمینی» شوید",
            FaNavStrings.phrase("turn", "right", "امام خمینی", null, null, null),
        )
        assertEquals(
            "در مسیر «خیابان آزادی» به حرکت ادامه دهید",
            FaNavStrings.phrase("continue", "straight", "خیابان آزادی", null, null, null),
        )
        assertEquals(
            "از خروجی شماره ۲ به سمت «مرکز شهر» خارج شوید",
            FaNavStrings.phrase("off ramp", null, null, "مرکز شهر", "2", null),
        )
        assertEquals("دور بزنید", FaNavStrings.phrase("uturn", null, null, null, null, null))
        assertEquals(
            "از میدان خارج شوید و وارد مسیر «خیابان آزادی» شوید",
            FaNavStrings.phrase("exit roundabout", null, "خیابان آزادی", null, null, null),
        )
        assertEquals("وارد میدان شوید", FaNavStrings.phrase("roundabout", null, null, null, null, null))
        assertEquals(
            "وارد میدان شوید و از مسیر اول خارج شوید",
            FaNavStrings.phrase("roundabout", null, null, null, null, 1),
        )
        assertEquals(
            "وارد میدان شوید و از مسیر دوم خارج شوید",
            FaNavStrings.phrase("roundabout", null, null, null, null, 2),
        )
        assertEquals(
            "وارد میدان شوید و از مسیر سوم خارج شوید",
            FaNavStrings.phrase("roundabout", null, null, null, null, 3),
        )
        assertEquals(
            "وارد میدان شوید و از مسیر شماره ۴ خارج شوید",
            FaNavStrings.phrase("rotary", null, null, null, null, 4),
        )
        assertEquals(
            "سر دو راهی، راه سمت راست را به‌سمت «مرکز شهر» بگیرید",
            FaNavStrings.phrase("fork", "right", null, "مرکز شهر", null, null),
        )
        assertEquals("وارد مسیر اصلی شوید", FaNavStrings.phrase("merge", null, null, null, null, null))
        assertEquals("وارد راه ورودی شوید", FaNavStrings.phrase("on ramp", null, null, null, null, null))
        assertEquals(
            "از راه ورودی به‌سمت «مرکز شهر» بروید",
            FaNavStrings.phrase("on ramp", null, null, "مرکز شهر", null, null),
        )
    }

    @Test
    fun `persian spoken distances and lane guidance use Persian digits`() {
        assertEquals("۴۰۰ متر", FaNavStrings.spokenDistance(400.0, imperial = false))
        assertEquals("۱.۵ کیلومتر", FaNavStrings.spokenDistance(1500.0, imperial = false))
        assertEquals("از ۲ خط سمت راست استفاده کنید", FaNavStrings.useLanes(LaneSide.RIGHT, 2))
        assertEquals("از خط سمت چپ استفاده کنید", FaNavStrings.useLanes(LaneSide.LEFT, 1))
        assertEquals(
            "از ۲ خط سمت راست استفاده کنید. از خروجی شماره ۲ خارج شوید",
            FaNavStrings.useLanesToDo(
                LaneSide.RIGHT,
                2,
                FaNavStrings.phrase("off ramp", null, null, null, "2", null),
            ),
        )
    }

    @Test
    fun `persian arrival stop and rerouting prompts are localized`() {
        assertEquals("به مقصد رسیدید", FaNavStrings.arrived())
        assertEquals("مقصد در سمت چپ شماست", FaNavStrings.destinationSide(left = true))
        assertEquals("مقصد در سمت راست شما خواهد بود", FaNavStrings.destinationWillBe(left = false))
        assertEquals("مقصد در پیش روی شماست", FaNavStrings.destinationAhead())
        assertEquals("مسیریابی آغاز شد. به مسیر ادامه دهید", FaNavStrings.startNav("به مسیر ادامه دهید"))
        assertEquals("به Costco رسیدید", FaNavStrings.reachedStop("Costco"))
        assertEquals("به ایستگاه رسیدید", FaNavStrings.reachedStop(""))
        assertEquals("ایستگاه شما در سمت راست شما خواهد بود", FaNavStrings.stopAhead("", left = false))
        assertEquals("در جست‌وجوی مسیر جدید", FaNavStrings.rerouting())
        assertEquals(
            "مسیر سریع‌تری با حدود ۳ دقیقه صرفه‌جویی در دسترس است",
            FaNavStrings.fasterRouteAvailable(3),
        )
        assertEquals("راهنمای صوتی فعال است. پس از چهارصد متر، به راست بروید.", FaNavStrings.voiceTest())
        assertEquals("با کشتی عبور کنید", FaNavStrings.ferry())
    }

    @Test
    fun `persian overrides every english-specific navigation helper`() {
        assertEquals("از چراغ راهنمایی عبور کنید", FaNavStrings.passLights(1))
        assertEquals("از ۲ چراغ راهنمایی عبور کنید", FaNavStrings.passLights(2))
        assertEquals(
            "از چراغ راهنمایی عبور کنید، سپس به راست بپیچید",
            FaNavStrings.lightThen("از چراغ راهنمایی عبور کنید", "به راست بپیچید"),
        )
        assertEquals("به راست بپیچید، سپس به چپ بپیچید", FaNavStrings.thenNext("به راست بپیچید", "به چپ بپیچید"))
        assertEquals("به سمت راست بپیچید", FaNavStrings.spokenSign("به سمت راست بپیچید"))
        assertEquals("به سمت راست بپیچید", FaNavStrings.repeatShort("به سمت راست بپیچید"))
        assertEquals("از خروجی شماره ۲ خارج شوید", FaNavStrings.repeatShort("از خروجی شماره ۲ به سمت «مرکز شهر» خارج شوید"))
        assertEquals("سر دو راهی، راه سمت راست را بگیرید", FaNavStrings.repeatShort("سر دو راهی، راه سمت راست را به‌سمت «مرکز شهر» بگیرید"))
        assertEquals("به سمت راست بپیچید", FaNavStrings.repeatWithRoute("به سمت راست بپیچید"))
        assertEquals(emptyList<String>(), FaNavStrings.signParts("به سمت مرکز شهر"))
        assertEquals(null, FaNavStrings.stayOn("به مسیر ادامه دهید", "I 80"))
        assertEquals("نام خیابان.", FaNavStrings.expandForSpeech("نام خیابان"))
        assertEquals("به راست بروید.", FaNavStrings.expandForSpeech("به سمت راست بپیچید"))
        assertEquals("به چپ بروید.", FaNavStrings.expandForSpeech("به چپ گردش کنید"))
        assertEquals("به راست بروید.", FaNavStrings.expandForSpeech("به راست بچرخید"))
        assertEquals(
            "وارد میدان شوید، سپس از مسیر دوم خارج شوید.",
            FaNavStrings.expandForSpeech("وارد میدان شوید و از مسیر دوم خارج شوید"),
        )
        assertEquals("وارد مسیر اصلی شوید.", FaNavStrings.expandForSpeech("وارد مسیر اصلی شوید"))
        assertEquals("وارد راه ورودی شوید.", FaNavStrings.expandForSpeech("وارد راه ورودی شوید"))
        assertEquals(
            "از میدان خارج شوید، سپس وارد مسیر «خیابان آزادی» شوید.",
            FaNavStrings.expandForSpeech("از میدان خارج شوید و وارد مسیر «خیابان آزادی» شوید"),
        )
        assertEquals(
            "به سمت چپ وارد پارکینگ شوید.",
            FaNavStrings.expandForSpeech("به سمت چپ وارد پارکینگ شوید"),
        )
        assertEquals(
            "از خروجی شماره ۲ به سمت «مرکز شهر» خارج شوید.",
            FaNavStrings.expandForSpeech("از خروجی شماره ۲ به سمت «مرکز شهر» خارج شوید"),
        )
        assertEquals("بایستید.", FaNavStrings.expandForSpeech("بایستید"))
        assertEquals("دور بزنید.", FaNavStrings.expandForSpeech("دور بزنید"))
        assertEquals("حرکت کنید.", FaNavStrings.expandForSpeech("حرکت کنید"))
        assertEquals(
            "پس از چهارصد متر، به راست بروید؛ مقصد در سمت چپ است.",
            FaNavStrings.expandForSpeech("پس از چهارصد متر، به سمت راست بپیچید؛ مقصد در سمت چپ است."),
        )
        assertEquals(
            "وارد مسیر «خیابان آزادی» شوید.",
            FaNavStrings.expandForSpeech("وارد مسیر «خیابان آزادی» شوید"),
        )
    }

    @Test
    fun `route selection confirmation is localized`() {
        assertEquals("Selected route activated", EnNavStrings.routeSelected())
        assertEquals("مسیر انتخاب‌شده فعال شد", FaNavStrings.routeSelected())
    }

    @Test
    fun `persian long road actions keep enter and exit verbs and split into speech clauses`() {
        val spoken = FaNavStrings.expandForSpeech("وارد میدان شوید و از مسیر دوم خارج شوید")
        assertEquals("وارد میدان شوید، سپس از مسیر دوم خارج شوید.", spoken)
        assertEquals(
            listOf(
                "وارد میدان شوید،" to 0.16f,
                "سپس از مسیر دوم خارج شوید." to 0f,
            ),
            kenzo.app.navira.core.voice.SpeechText.speechFragments(spoken, 0.32f, 0.16f),
        )
        val turnWithRoad = FaNavStrings.expandForSpeech(FaNavStrings.phrase("turn", "right", "خیابان آزادی", null, null, null))
        assertEquals("به راست بروید، سپس وارد مسیر «خیابان آزادی» شوید.", turnWithRoad)
        assertEquals(2, kenzo.app.navira.core.voice.SpeechText.speechFragments(turnWithRoad, 0.32f, 0.16f).size)
        listOf("وارد مسیر اصلی شوید", "از مسیر دوم خارج شوید", "دور بزنید", "بایستید", "حرکت کنید")
            .forEach { assertTrue("$it must keep a terminal contour", FaNavStrings.expandForSpeech(it).endsWith(".")) }
    }

    @Test
    fun `persian generated prompts do not fall back to english templates`() {
        assertEquals("در جست‌وجوی مسیر جدید", FaNavStrings.rerouting())
        val prompts = listOf(
            FaNavStrings.inThen("۴۰۰ متر", "به راست بپیچید"),
            FaNavStrings.startNav("به راست بپیچید"),
            FaNavStrings.fasterRoute("به راست بپیچید"),
            FaNavStrings.rerouting(),
            FaNavStrings.stopsNotIncluded(),
            FaNavStrings.leftYourRoute(),
            FaNavStrings.destinationAhead(),
            FaNavStrings.useLanes(LaneSide.RIGHT, 2),
        )
        val englishFragments = listOf("Turn", "Continue", "Starting navigation", "Taking the faster route", "Rerouting", "Your destination")
        for (prompt in prompts) {
            assertTrue(prompt.isNotBlank())
            for (fragment in englishFragments) assertFalse("Unexpected '$fragment' in: $prompt", prompt.contains(fragment))
        }
        assertEquals("Main St", FaNavStrings.expandForSpeech("Main St"))
        assertEquals("در جست‌وجوی مسیر جدید.", FaNavStrings.expandForSpeech("در جست‌وجوی مسیر جدید"))
        assertEquals("در جست‌وجوی مسیر جدید.", FaNavStrings.expandForSpeech("در جست‌وجوی مسیر جدید."))
    }

    @Test
    fun `registry exposes only english and persian with english fallback`() {
        assertEquals(EnNavStrings, NavStringsRegistry.forLanguage("en"))
        assertEquals(FaNavStrings, NavStringsRegistry.forLanguage("fa"))
        assertEquals(EnNavStrings, NavStringsRegistry.forLanguage("xx"))
        assertEquals("fa", NavStringsRegistry.tagOf(Locale.forLanguageTag("fa-IR")))
        assertEquals("en", NavStringsRegistry.tagOf(Locale.FRANCE))

        NavStringsRegistry.setLocale(Locale.forLanguageTag("fa-IR"))
        assertEquals(FaNavStrings, NavStringsRegistry.current())
        NavStringsRegistry.setLocale(Locale.FRANCE)
        assertEquals(EnNavStrings, NavStringsRegistry.current())
    }

    @Test
    fun `only supported language implementations remain in the registry`() {
        assertEquals("en", EnNavStrings.locale.language)
        assertEquals("fa", FaNavStrings.locale.language)
        assertTrue(NavStringsRegistry.forLanguage("xx") === EnNavStrings)
    }
}
