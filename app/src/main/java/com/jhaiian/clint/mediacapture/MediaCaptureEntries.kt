package com.jhaiian.clint.mediacapture

import android.net.Uri
import com.jhaiian.clint.util.get
import com.jhaiian.clint.util.set

data class MediaCaptureEntry(
    val media: DetectedMedia,
    val audio: DetectedMedia?,
    val estimatedBytes: Long?,
    val containerExtension: String?
)

internal fun mediaCaptureEntry(media: DetectedMedia, audio: DetectedMedia? = null) = MediaCaptureEntry(
    media,
    audio,
    if (audio != null) optionEstimatedBytes(MediaCaptureOption(media, audio)) else media.estimate?.estimatedBytes,
    media.estimate?.containerExtension
)

fun mediaCaptureEntryBytes(entry: MediaCaptureEntry): Long? =
    optionEstimatedBytes(MediaCaptureOption(entry.media, entry.audio))

fun pickPairedAudio(media: DetectedMedia, all: List<DetectedMedia>): DetectedMedia? =
    compatibleAudioTracks(media, all).firstOrNull()

fun pickSoleSubtitle(media: DetectedMedia, all: List<DetectedMedia>): DetectedMedia? {
    val group = media.groupUrl ?: return null
    val subtitles = all.filter { it.kind == MediaKind.SUBTITLE && it.groupUrl == group }
    return subtitles.singleOrNull()
}

private val GENERIC_MEDIA_STEMS = setOf(
    "video", "stream", "media", "playback", "master", "index", "playlist",
    "manifest", "chunk", "segment", "file", "download", "movie", "clip",
    "watch", "source", "hd", "sd", "raw", "output"
)

private val NUMERIC_OR_HEX_STEM_REGEX = Regex(
    "^(?:[0-9a-f]{6,}|\\d+)(?:[-_.]?(?:\\d{3,4}p|4k|hd|sd|h264|h265|avc|hevc|vp9|av1|aac|mp4|webm))*$"
)

private val RESOLUTION_ONLY_STEM_REGEX = Regex("^(?:\\d{3,4}p|4k)$")

private val UUID_STEM_REGEX = Regex(
    "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"
)

private val RESOLUTION_TAG_REGEX = Regex(
    "\\b(2160|1440|1080|720|540|480|360|240|144)p\\b",
    RegexOption.IGNORE_CASE
)

private fun isGenericMediaFilenameStem(stem: String): Boolean {
    val s = stem.trim().lowercase()
    if (s.isEmpty() || s in GENERIC_MEDIA_STEMS) return true
    if (RESOLUTION_ONLY_STEM_REGEX.matches(s)) return true
    if (NUMERIC_OR_HEX_STEM_REGEX.matches(s)) return true
    if (UUID_STEM_REGEX.matches(s)) return true
    return false
}

fun suggestMediaCaptureFilename(media: DetectedMedia, pageTitle: String, containerExtension: String? = null): String {
    val fromUrl = runCatching {
        Uri.parse(media.url).lastPathSegment?.substringBefore('?')?.let(Uri::decode)?.trim()
    }.getOrNull()
    val hasDirectUrlExt = !fromUrl.isNullOrBlank() &&
        fromUrl.contains('.') &&
        !fromUrl.endsWith(".m3u8", ignoreCase = true) &&
        !fromUrl.endsWith(".mpd", ignoreCase = true)
    val urlExt = if (hasDirectUrlExt) {
        fromUrl!!.substringAfterLast('.').lowercase().takeIf { it.length in 2..5 && it.all(Char::isLetterOrDigit) }
    } else null
    val ext = urlExt ?: when {
        media.kind == MediaKind.SUBTITLE && (media.isHlsPlaylist || media.format.equals("HLS", true)) -> "vtt"
        media.format.equals("HLS", true) || media.format.equals("DASH", true) -> containerExtension ?: "mp4"
        else -> media.format.lowercase()
    }
    val cleanTitle = pageTitle.trim().takeIf {
        it.isNotBlank() && !it.startsWith("http://", ignoreCase = true) && !it.startsWith("https://", ignoreCase = true)
    }
    if (hasDirectUrlExt) {
        val stem = fromUrl!!.substringBeforeLast('.')
        if (!isGenericMediaFilenameStem(stem) || cleanTitle == null) {
            return fromUrl
        }
    }
    val base = sanitizeMediaCaptureFilenameBase(cleanTitle ?: pageTitle)
    val resTag = media.height?.takeIf { it > 0 }?.let { "${it}p" }
        ?: RESOLUTION_TAG_REGEX.find(fromUrl.orEmpty())?.value?.lowercase()
        ?: RESOLUTION_TAG_REGEX.find(media.label.orEmpty())?.value?.lowercase()
    val finalBase = if (resTag != null && !base.contains(resTag, ignoreCase = true)) {
        "$base ($resTag)"
    } else {
        base
    }
    return "$finalBase.$ext"
}

private fun sanitizeMediaCaptureFilenameBase(title: String): String {
    val cleaned = title.replace(Regex("[/\\\\:*?\"<>|]"), "_").trim().take(80).trim()
    return cleaned.ifBlank { "media" }
}

fun isMediaCaptureManifestBased(media: DetectedMedia): Boolean =
    media.kind != MediaKind.SUBTITLE && media.groupUrl != null &&
        (media.format.equals("HLS", true) || media.format.equals("DASH", true))
