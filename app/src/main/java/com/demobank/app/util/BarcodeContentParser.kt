package com.demobank.app.util

import android.net.Uri

/**
 * Interprets the real barcode / QR payload: URL, Play Store / App Store,
 * Android app deep link, or plain text / product code.
 */
object BarcodeContentParser {

    data class Payload(
        val raw: String,
        val kind: Kind,
        val title: String,
        val detail: String,
        val openUri: Uri?
    )

    enum class Kind { URL, APP_LINK, STORE, PRODUCT, TEXT }

    fun parse(raw: String, format: String): Payload {
        val value = raw.trim()
        if (value.isEmpty()) {
            return Payload(value, Kind.TEXT, "Empty", "No value was read.", null)
        }

        val lower = value.lowercase()
        when {
            lower.startsWith("market://") ||
                lower.startsWith("intent://") ||
                lower.startsWith("android-app://") ||
                lower.startsWith("fb://") ||
                lower.startsWith("twitter://") ||
                lower.startsWith("instagram://") -> {
                val uri = value.toUriOrNull()
                return Payload(
                    raw = value,
                    kind = Kind.APP_LINK,
                    title = "App link",
                    detail = "This code opens another app on the device (deep link / custom scheme).",
                    openUri = uri
                )
            }
            isStoreUrl(lower) -> {
                return Payload(
                    raw = value,
                    kind = Kind.STORE,
                    title = "App store listing",
                    detail = "This code points to a Play Store or App Store page.",
                    openUri = httpsUri(value)
                )
            }
            lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("www.") -> {
                val uri = httpsUri(value)
                return Payload(
                    raw = value,
                    kind = Kind.URL,
                    title = "Web link",
                    detail = uri?.host?.let { "Opens $it in the browser." }
                        ?: "This code contains a web URL.",
                    openUri = uri
                )
            }
            format.contains("EAN", ignoreCase = true) ||
                format.contains("UPC", ignoreCase = true) ||
                format.contains("ITF", ignoreCase = true) -> {
                return Payload(
                    raw = value,
                    kind = Kind.PRODUCT,
                    title = "Product code",
                    detail = "Retail barcode ($format). Value below is what the scanner actually read.",
                    openUri = null
                )
            }
            else -> {
                return Payload(
                    raw = value,
                    kind = Kind.TEXT,
                    title = "Text / other",
                    detail = "Plain content from the barcode. Not a URL or app link.",
                    openUri = null
                )
            }
        }
    }

    private fun isStoreUrl(lower: String): Boolean {
        return lower.contains("play.google.com/store") ||
            lower.contains("apps.apple.com") ||
            lower.contains("itunes.apple.com") ||
            lower.startsWith("market://")
    }

    private fun httpsUri(value: String): Uri? {
        val withScheme = if (value.startsWith("www.", ignoreCase = true)) "https://$value" else value
        return withScheme.toUriOrNull()
    }

    private fun String.toUriOrNull(): Uri? = runCatching {
        val uri = Uri.parse(this)
        if (uri.scheme.isNullOrBlank()) null else uri
    }.getOrNull()
}
