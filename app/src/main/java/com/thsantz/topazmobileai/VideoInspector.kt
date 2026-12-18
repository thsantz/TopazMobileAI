package com.thsantz.topazmobileai

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import java.util.Locale

data class VideoInfo(
    val title: String,
    val mimeType: String,
    val width: Int,
    val height: Int,
    val durationMs: Long,
    val rotation: Int,
    val bitrate: Long?
) {
    val displayWidth: Int get() = if (rotation == 90 || rotation == 270) height else width
    val displayHeight: Int get() = if (rotation == 90 || rotation == 270) width else height
    val durationText: String get() {
        val totalSeconds = durationMs / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        else String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
    val bitrateText: String get() = bitrate?.let { "${it / 1000} kb/s" } ?: "Não informado"
}

fun inspectVideo(context: Context, uri: Uri): VideoInfo {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(context, uri)
        fun number(key: Int, default: Int = 0): Int =
            retriever.extractMetadata(key)?.toIntOrNull() ?: default

        val width = number(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
        val height = number(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
        val duration = number(MediaMetadataRetriever.METADATA_KEY_DURATION).toLong()
        val rotation = number(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
        val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toLongOrNull()
        val mime = context.contentResolver.getType(uri) ?: "Tipo não identificado"
        val name = uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: "Vídeo selecionado"

        require(width > 0 && height > 0) { "O Android não conseguiu identificar as dimensões deste vídeo." }
        return VideoInfo(name, mime, width, height, duration, rotation, bitrate)
    } finally {
        retriever.release()
    }
}
