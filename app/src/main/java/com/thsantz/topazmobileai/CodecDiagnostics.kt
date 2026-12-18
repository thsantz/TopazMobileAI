package com.thsantz.topazmobileai

import android.media.MediaCodecList
import android.media.MediaFormat
import android.os.Build

data class CodecReport(
    val decoderNames: List<String>,
    val encoderNames: List<String>,
    val hardwareDecoders: List<String>,
    val hardwareEncoders: List<String>
)

fun inspectCodecs(): CodecReport {
    val list = MediaCodecList(MediaCodecList.ALL_CODECS)
    val decoders = mutableListOf<String>()
    val encoders = mutableListOf<String>()
    val hwDecoders = mutableListOf<String>()
    val hwEncoders = mutableListOf<String>()

    list.codecInfos.forEach { info ->
        val types = info.supportedTypes
        if (types.any { it.equals(MediaFormat.MIMETYPE_VIDEO_AVC, true) ||
                    it.equals(MediaFormat.MIMETYPE_VIDEO_HEVC, true) ||
                    it.equals(MediaFormat.MIMETYPE_VIDEO_VP9, true) }) {
            val label = "${info.name} (${types.filter { it.startsWith("video/") }.joinToString()})"
            if (info.isEncoder) {
                encoders += label
                if (Build.VERSION.SDK_INT >= 29 && !info.isSoftwareOnly) hwEncoders += label
            } else {
                decoders += label
                if (Build.VERSION.SDK_INT >= 29 && !info.isSoftwareOnly) hwDecoders += label
            }
        }
    }
    return CodecReport(decoders.distinct(), encoders.distinct(), hwDecoders.distinct(), hwEncoders.distinct())
}
