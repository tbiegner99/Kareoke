package com.tj.kareoke.utls

import com.tj.kareoke.BuildConfig

object Constants {
    const val SONGS_LOCATION = "songs"
    const val PLACEHOLDER_LOCATION = "placeholder"
    const val VIDEO_BASEPATH = "kareoke/video"

    const val SOURCE_DEFAULT = "tjbiegner.com"
    const val SOURCE_LOCAL = "local"

    /** Set at build time with -PallowedSource=...; null means the user may switch. */
    val LOCKED_SOURCE: String? = BuildConfig.ALLOWED_SOURCE.ifBlank { null }

    /** Source the app starts on. */
    val INITIAL_SOURCE: String = LOCKED_SOURCE ?: SOURCE_DEFAULT

    // Mutable so the source can be switched at runtime.
    var VIDEO_DOMAIN = "tjbiegner.com"
    var VIDEO_PROTO = "https"
    var BACKEND_SERVER = "$VIDEO_PROTO://$VIDEO_DOMAIN"
    var VIDEO_LOCATION = "$BACKEND_SERVER/$VIDEO_BASEPATH"

    init {
        selectSource(INITIAL_SOURCE)
    }

    /** Switch to a named source ("tjbiegner.com" or "local"). */
    fun selectSource(source: String) {
        updateSource(if (source == SOURCE_LOCAL) "tj-kareoke.com" else source)
    }

    /** Point the app at a domain. The local server has no TLS. */
    fun updateSource(domain: String) {
        VIDEO_DOMAIN = domain
        VIDEO_PROTO = if (domain == "tj-kareoke.com") "http" else "https"
        BACKEND_SERVER = "$VIDEO_PROTO://$VIDEO_DOMAIN"
        VIDEO_LOCATION = "$BACKEND_SERVER/$VIDEO_BASEPATH"
    }
}
