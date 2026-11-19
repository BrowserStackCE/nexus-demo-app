package com.demobank.app.util

import android.content.Context
import android.telephony.TelephonyManager
import java.util.Locale

/**
 * Phone numbers for the SIMs used in BrowserStack / device labs:
 * Australia, India, USA (T-Mobile), UK (Vodafone), Germany (Telekom / T-Mobile).
 *
 * Typed numbers are matched against the selected region first, then every other
 * region, so a UK Vodafone number still sends if the chip was left on India.
 */
object PhoneNumberHelper {

    enum class SimRegion(val code: String, val label: String, val hint: String) {
        AU("AU", "Australia", "+61 4xx xxx xxx or 04xx xxx xxx"),
        IN("IN", "India", "+91 xxxxx xxxxx or 10-digit mobile"),
        US("US", "USA", "+1 xxx xxx xxxx or 10-digit"),
        UK("UK", "UK", "+44 7xxx xxx xxx or 447…"),
        DE("DE", "Germany", "+49 1xx xxxxxxx or 01xx…")
    }

    data class ParsedPhone(
        val display: String,
        val e164: String,
        val region: SimRegion
    )

    fun detectSimRegion(context: Context): SimRegion {
        val tm = context.getSystemService(TelephonyManager::class.java) ?: return SimRegion.IN
        val mccMnc = runCatching { tm.simOperator.orEmpty() }.getOrDefault("")
            .ifBlank { runCatching { tm.networkOperator.orEmpty() }.getOrDefault("") }
        val iso = listOf(
            runCatching { tm.simCountryIso }.getOrNull(),
            runCatching { tm.networkCountryIso }.getOrNull()
        ).map { it?.trim()?.uppercase(Locale.US).orEmpty() }
            .firstOrNull { it.isNotBlank() }
            .orEmpty()
        val operator = listOf(
            runCatching { tm.simOperatorName }.getOrNull(),
            runCatching { tm.networkOperatorName }.getOrNull()
        ).map { it.orEmpty().lowercase(Locale.US) }
            .joinToString(" ")

        return when {
            mccMnc.startsWith("234") || mccMnc.startsWith("235") -> SimRegion.UK
            mccMnc.startsWith("262") -> SimRegion.DE
            mccMnc.startsWith("310") || mccMnc.startsWith("311") ||
                mccMnc.startsWith("312") || mccMnc.startsWith("313") -> SimRegion.US
            mccMnc.startsWith("505") -> SimRegion.AU
            mccMnc.startsWith("404") || mccMnc.startsWith("405") || mccMnc.startsWith("406") -> SimRegion.IN
            iso in setOf("GB", "UK", "GG", "JE", "IM", "IE") -> SimRegion.UK
            iso == "DE" -> SimRegion.DE
            iso in setOf("US", "CA", "PR") -> SimRegion.US
            iso in setOf("AU", "NZ") -> SimRegion.AU
            iso == "IN" -> SimRegion.IN
            "vodafone" in operator -> when (iso) {
                "DE" -> SimRegion.DE
                "AU" -> SimRegion.AU
                "IN" -> SimRegion.IN
                else -> SimRegion.UK
            }
            "t-mobile" in operator || "t mobile" in operator ||
                "tmobile" in operator || "telekom" in operator -> {
                if (iso == "DE") SimRegion.DE else SimRegion.US
            }
            else -> SimRegion.IN
        }
    }

    fun parse(raw: String, region: SimRegion): ParsedPhone? {
        parseForRegion(raw, region)?.let { return it }
        return SimRegion.entries.firstNotNullOfOrNull { other ->
            if (other == region) null else parseForRegion(raw, other)
        }
    }

    fun isValid(raw: String, region: SimRegion): Boolean = parse(raw, region) != null

    private fun parseForRegion(raw: String, region: SimRegion): ParsedPhone? {
        val compact = raw.trim().replace(Regex("[\\s\\-().]"), "")
        if (!compact.matches(Regex("\\+?[0-9]{8,15}"))) return null
        val digits = compact.removePrefix("+")

        val e164 = when (region) {
            SimRegion.AU -> {
                val national = when {
                    compact.startsWith("+61") || (compact.startsWith("61") && digits.length >= 10) ->
                        digits.removePrefix("61").removePrefix("0")
                    compact.startsWith("04") && digits.length == 10 -> digits.removePrefix("0")
                    digits.length == 9 && digits.startsWith("4") -> digits
                    else -> return null
                }
                if (national.length !in 8..9) return null
                "+61$national"
            }
            SimRegion.IN -> {
                val national = when {
                    compact.startsWith("+91") || (compact.startsWith("91") && digits.length == 12) ->
                        digits.removePrefix("91")
                    digits.length == 10 -> digits
                    else -> return null
                }
                if (national.length != 10) return null
                "+91$national"
            }
            SimRegion.US -> {
                val national = when {
                    compact.startsWith("+1") && digits.length == 11 -> digits.removePrefix("1")
                    digits.length == 11 && digits.startsWith("1") -> digits.removePrefix("1")
                    digits.length == 10 -> digits
                    else -> return null
                }
                if (national.length != 10) return null
                "+1$national"
            }
            SimRegion.UK -> {
                val national = when {
                    compact.startsWith("+44") || (digits.startsWith("44") && digits.length >= 11) ->
                        digits.removePrefix("44").removePrefix("0")
                    compact.startsWith("07") && digits.length == 11 -> digits.removePrefix("0")
                    digits.length == 10 && digits.startsWith("7") -> digits
                    else -> return null
                }
                if (national.length != 10) return null
                "+44$national"
            }
            SimRegion.DE -> {
                val national = when {
                    compact.startsWith("+49") || (digits.startsWith("49") && digits.length >= 11) ->
                        digits.removePrefix("49").removePrefix("0")
                    compact.startsWith("01") && digits.length in 11..13 -> digits.removePrefix("0")
                    else -> return null
                }
                if (national.length !in 10..13) return null
                "+49$national"
            }
        }
        return ParsedPhone(display = compact, e164 = e164, region = region)
    }
}
