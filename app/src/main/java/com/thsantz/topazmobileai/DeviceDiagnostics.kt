package com.thsantz.topazmobileai

import android.app.ActivityManager
import android.content.Context
import android.os.Build

data class DeviceDiagnostics(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdkInt: Int,
    val supportedAbis: List<String>,
    val cpuCores: Int,
    val totalRamBytes: Long,
    val availableRamBytes: Long,
    val lowMemory: Boolean,
    val vulkanFeatures: List<String>
) {
    fun toReport(): String = buildString {
        appendLine("TOPAZ MOBILE AI — DIAGNÓSTICO DO APARELHO")
        appendLine("Fabricante/modelo: $manufacturer $model")
        appendLine("Android: $androidVersion (API $sdkInt)")
        appendLine("ABIs: ${supportedAbis.joinToString()}")
        appendLine("Núcleos lógicos: $cpuCores")
        appendLine("RAM total: ${formatBytes(totalRamBytes)}")
        appendLine("RAM disponível no momento: ${formatBytes(availableRamBytes)}")
        appendLine("Low RAM: $lowMemory")
        appendLine("Recursos Vulkan anunciados pelo Android:")
        if (vulkanFeatures.isEmpty()) appendLine("- Não anunciados pelo PackageManager")
        else vulkanFeatures.forEach { appendLine("- $it") }
        appendLine()
        appendLine("A presença de recurso Vulkan não garante que o driver, o modelo ou todas as camadas NCNN sejam compatíveis.")
    }
}

fun inspectDevice(context: Context): DeviceDiagnostics {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = ActivityManager.MemoryInfo().also(manager::getMemoryInfo)
    val vulkan = context.packageManager.systemAvailableFeatures
        .filter { it.name?.startsWith("android.hardware.vulkan") == true }
        .map { feature -> "${feature.name} (versão ${feature.version})" }
        .sorted()

    return DeviceDiagnostics(
        manufacturer = Build.MANUFACTURER.orEmpty(),
        model = Build.MODEL.orEmpty(),
        androidVersion = Build.VERSION.RELEASE.orEmpty(),
        sdkInt = Build.VERSION.SDK_INT,
        supportedAbis = Build.SUPPORTED_ABIS.toList(),
        cpuCores = Runtime.getRuntime().availableProcessors(),
        totalRamBytes = memory.totalMem,
        availableRamBytes = memory.availMem,
        lowMemory = memory.lowMemory,
        vulkanFeatures = vulkan
    )
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L * 1024L -> String.format(java.util.Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024L * 1024L -> String.format(java.util.Locale.US, "%.0f MB", bytes / (1024.0 * 1024.0))
    else -> String.format(java.util.Locale.US, "%.0f KB", bytes / 1024.0)
}
