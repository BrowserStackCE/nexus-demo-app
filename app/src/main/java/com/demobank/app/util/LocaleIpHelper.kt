package com.demobank.app.util

import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.demobank.app.data.api.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject

/**
 * Detects public IP / country (BrowserStack geo-IP change) and switches language.
 * France (FR) → French, Spain (ES) → Spanish, all other countries → English.
 * Always applies a locale so switching IP mid-session is visible without restart.
 */
object LocaleIpHelper {

    private const val TAG = "LocaleIpHelper"

    data class GeoIpResult(
        val ip: String,
        val countryCode: String,
        val countryName: String,
        val languageTag: String
    )

    private val client = NetworkModule.okHttpClient

    /** Last successful lookup — useful for dashboard / debugging. */
    @Volatile
    var lastResult: GeoIpResult? = null
        private set

    suspend fun applyLanguageFromIp(@Suppress("UNUSED_PARAMETER") app: Application): GeoIpResult? {
        val result = fetchGeoIp() ?: return null
        lastResult = result
        Log.d(TAG, "Geo-IP ip=${result.ip} country=${result.countryCode} (${result.countryName})")

        val languageTag = when {
            result.countryCode.equals("FR", true) ||
                result.countryName.contains("France", ignoreCase = true) -> "fr"
            result.countryCode.equals("ES", true) ||
                result.countryName.contains("Spain", ignoreCase = true) ||
                result.countryName.contains("España", ignoreCase = true) -> "es"
            else -> "en"
        }
        val tagged = result.copy(languageTag = languageTag)
        lastResult = tagged

        withContext(Dispatchers.Main) {
            val current = AppCompatDelegate.getApplicationLocales()
                .get(0)
                ?.toLanguageTag()
                ?.substringBefore('-')
                ?.lowercase()
                .orEmpty()
            // Skip setApplicationLocales when unchanged — avoids Activity recreate / nav reset.
            if (current != languageTag) {
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(languageTag)
                )
                Log.d(TAG, "Applied app locale=$languageTag from IP country=${result.countryCode}")
            } else {
                Log.d(TAG, "Locale already $languageTag — skip recreate")
            }
        }
        return tagged
    }

    /**
     * Tries multiple free HTTPS geo-IP endpoints so BrowserStack FR IP changes are reliable.
     */
    private suspend fun fetchGeoIp(): GeoIpResult? = withContext(Dispatchers.IO) {
        fetchFromIpWho()
            ?: fetchFromIpApiCo()
            ?: fetchFromCountryIs()
    }

    private fun fetchFromIpWho(): GeoIpResult? = runCatching {
        val body = httpGet("https://ipwho.is/") ?: return null
        val json = JSONObject(body)
        if (!json.optBoolean("success", true)) return null
        val code = json.optString("country_code")
        if (code.length != 2) return null
        GeoIpResult(
            ip = json.optString("ip"),
            countryCode = code.uppercase(),
            countryName = json.optString("country"),
            languageTag = "en"
        )
    }.onFailure { Log.w(TAG, "ipwho.is failed: ${it.message}") }.getOrNull()

    private fun fetchFromIpApiCo(): GeoIpResult? = runCatching {
        val body = httpGet("https://ipapi.co/json/") ?: return null
        val json = JSONObject(body)
        if (json.has("error")) return null
        val code = json.optString("country_code").ifBlank { json.optString("country") }
        if (code.length != 2) return null
        GeoIpResult(
            ip = json.optString("ip"),
            countryCode = code.uppercase(),
            countryName = json.optString("country_name"),
            languageTag = "en"
        )
    }.onFailure { Log.w(TAG, "ipapi.co failed: ${it.message}") }.getOrNull()

    private fun fetchFromCountryIs(): GeoIpResult? = runCatching {
        val body = httpGet("https://api.country.is/") ?: return null
        val json = JSONObject(body)
        val code = json.optString("country")
        if (code.length != 2) return null
        GeoIpResult(
            ip = json.optString("ip"),
            countryCode = code.uppercase(),
            countryName = code.uppercase(),
            languageTag = "en"
        )
    }.onFailure { Log.w(TAG, "country.is failed: ${it.message}") }.getOrNull()

    private fun httpGet(url: String): String? {
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            return response.body?.string()
        }
    }
}
