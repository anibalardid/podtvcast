package com.podtvcast.app.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ChartLocaleTest {
    @Test
    fun `spanish app language does not request us charts`() {
        assertEquals("es", ChartLocale.countryFor(locale("es", "US")))
    }

    @Test
    fun `regional locale keeps its country when available`() {
        assertEquals("ar", ChartLocale.countryFor(locale("es", "AR")))
    }

    @Test
    fun `unsupported language falls back to us when country is missing`() {
        assertEquals("us", ChartLocale.countryFor(locale("nl", "")))
    }

    @Test
    fun `normalizes two and three letter country codes for Apple charts`() {
        assertEquals("ar", ChartLocale.normalizeCountryCode("ARG"))
        assertEquals("us", ChartLocale.normalizeCountryCode("us"))
    }

    private fun locale(language: String, region: String): Locale =
        Locale.Builder().setLanguage(language).apply {
            if (region.isNotEmpty()) setRegion(region)
        }.build()
}
