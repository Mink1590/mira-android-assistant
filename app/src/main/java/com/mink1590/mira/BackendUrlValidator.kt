package com.mink1590.mira

import java.net.URI

/**
 * Accepts only HTTPS base URLs. Credentials and URL parameters are rejected
 * so secrets cannot accidentally be embedded in or leaked through the URL.
 */
object BackendUrlValidator {
    fun isValid(value: String): Boolean {
        if (value.isBlank()) return false
        return runCatching {
            val uri = URI(value.trim())
            uri.isAbsolute &&
                uri.scheme.equals("https", ignoreCase = true) &&
                !uri.host.isNullOrBlank() &&
                uri.rawUserInfo == null &&
                uri.rawQuery == null &&
                uri.rawFragment == null &&
                (uri.port == -1 || uri.port in 1..65535)
        }.getOrDefault(false)
    }
}
