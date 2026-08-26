package com.podtvcast.app.data

import java.util.Locale

object ChartLocale {
    private val languageFallbackCountries = mapOf(
        "es" to "es",
        "pt" to "br",
        "fr" to "fr",
        "ja" to "jp",
        "zh" to "cn",
        "en" to "us"
    )

    fun countryFor(locale: Locale): String {
        val language = locale.language.lowercase()
        val country = locale.country.lowercase()
        return if (country.isEmpty() || country == "us") {
            languageFallbackCountries[language] ?: country.ifEmpty { "us" }
        } else {
            country
        }
    }

    fun normalizeCountryCode(country: String): String? {
        val normalized = country.trim().lowercase()
        if (normalized.length == 2) return normalized
        if (normalized.length != 3) return null

        return Locale.getISOCountries().firstOrNull { iso2 ->
            runCatching {
                Locale.Builder().setRegion(iso2).build().isO3Country.lowercase() == normalized
            }.getOrDefault(false)
        }?.lowercase()
    }
}
