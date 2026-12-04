package com.example.security

import java.net.URI
import java.net.URLEncoder
import java.util.Locale

object UrlHostMatcher {

  private val IPV4_REGEX = Regex("""^\d{1,3}(\.\d{1,3}){3}(:\d+)?$""")
  private val HOST_WITH_DOT_REGEX =
    Regex("""^[a-zA-Z0-9-]+(\.[a-zA-Z0-9-]+)+(:\d+)?$""")
  private val LOCALHOST_REGEX = Regex("""^localhost(:\d+)?$""", RegexOption.IGNORE_CASE)

  fun normalizeHost(rawHost: String): String {
    var host = rawHost.trim().lowercase(Locale.ROOT).trimEnd('.')
    if (host.startsWith("www.") && host.length > 4) {
      host = host.removePrefix("www.")
    }
    return host
  }

  fun extractNormalizedHost(url: String?): String? {
    if (url.isNullOrBlank()) return null
    val trimmed = url.trim()
    val uri =
      try {
        URI(trimmed)
      } catch (_: Exception) {
        return null
      }
    val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return null
    if (scheme != "http" && scheme != "https") return null
    val rawHost = uri.host ?: parseHostFallback(trimmed) ?: return null
    val normalized = normalizeHost(rawHost)
    return normalized.takeIf { it.isNotEmpty() }
  }

  private fun parseHostFallback(url: String): String? {
    val afterScheme = url.substringAfter("://", "")
    if (afterScheme.isEmpty()) return null
    val authority = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
    val hostPort = authority.substringAfterLast('@')
    return hostPort.substringBefore(':').takeIf { it.isNotBlank() }
  }

  fun isHostMatch(candidateNormalizedHost: String, lockedNormalizedHost: String): Boolean {
    if (candidateNormalizedHost.isEmpty() || lockedNormalizedHost.isEmpty()) return false
    return candidateNormalizedHost == lockedNormalizedHost ||
      candidateNormalizedHost.endsWith(".$lockedNormalizedHost")
  }

  fun findMatchingLockedHost(url: String?, lockedHosts: Set<String>): String? {
    val host = extractNormalizedHost(url) ?: return null
    // Prefer exact match first, otherwise shortest/parent locked domain that covers this host
    if (host in lockedHosts) return host
    return lockedHosts
      .filter { isHostMatch(host, it) }
      .minByOrNull { it.length }
  }

  fun findAllMatchingLockedHosts(url: String?, lockedHosts: Set<String>): Set<String> {
    val host = extractNormalizedHost(url) ?: return emptySet()
    return lockedHosts.filterTo(mutableSetOf()) { isHostMatch(host, it) }
  }

  fun resolveInputToUrl(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty() || trimmed.equals("about:blank", ignoreCase = true)) {
      return "about:blank"
    }

    if (
      trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
      val schemeEnd = trimmed.indexOf("://")
      val scheme = trimmed.substring(0, schemeEnd).lowercase(Locale.ROOT)
      return "$scheme://${trimmed.substring(schemeEnd + 3)}"
    }

    if (!trimmed.any { it.isWhitespace() }) {
      val authority =
        trimmed.substringBefore('/').substringBefore('?').substringBefore('#')
      if (
        LOCALHOST_REGEX.matches(authority) ||
          IPV4_REGEX.matches(authority) ||
          HOST_WITH_DOT_REGEX.matches(authority)
      ) {
        return "https://$trimmed"
      }
    }

    val encoded = URLEncoder.encode(trimmed, "UTF-8")
    return "https://www.google.com/search?q=$encoded"
  }
}
