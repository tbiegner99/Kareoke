package com.tj.kareoke.utls

object Constants {
    const val SONGS_LOCATION = "songs"
    const val PLACEHOLDER_LOCATION = "placeholder"
    const val VIDEO_BASEPATH = "kareoke/video"

    // Default source. Switchable at runtime via updateSource().
    var VIDEO_DOMAIN = "tjbiegner.com"
    var VIDEO_PROTO = "https"
    var BACKEND_SERVER = "$VIDEO_PROTO://$VIDEO_DOMAIN"
    var VIDEO_LOCATION = "$BACKEND_SERVER/$VIDEO_BASEPATH"

    /** Point the app at a different backend. The local server has no TLS. */
    fun updateSource(source: String) {
        VIDEO_DOMAIN = source
        VIDEO_PROTO = if (source == "tj-kareoke.com") "http" else "https"
        BACKEND_SERVER = "$VIDEO_PROTO://$VIDEO_DOMAIN"
        VIDEO_LOCATION = "$BACKEND_SERVER/$VIDEO_BASEPATH"
    }
}
