package com.thsantz.topazmobileai

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.security.MessageDigest

data class InstalledModel(
    val id: String,
    val displayName: String,
    val paramFile: File,
    val weightsFile: File,
    val paramBytes: Long,
    val weightsBytes: Long,
    val sha256Param: String,
    val sha256Weights: String
) {
    val totalBytes: Long get() = paramBytes + weightsBytes
}

object ModelStore {
    private const val DIRECTORY = "ai-models"
    private const val MAX_FILE_BYTES = 1024L * 1024L * 1024L

    fun list(context: Context): List<InstalledModel> {
        val root = File(context.filesDir, DIRECTORY)
        if (!root.exists()) return emptyList()
        return root.listFiles()?.filter { it.isDirectory }?.mapNotNull { folder ->
            val param = File(folder, "${folder.name}.param")
            val weights = File(folder, "${folder.name}.bin")
            if (!param.isFile || !weights.isFile || param.length() <= 0 || weights.length() <= 0) {
                null
            } else {
                val checksumFile = File(folder, "checksums.sha256")
                val checksums = if (checksumFile.isFile) checksumFile.readLines() else emptyList()
                val validChecksums = checksums.size >= 2 &&
                    checksums[0].matches(Regex("[a-fA-F0-9]{64}")) &&
                    checksums[1].matches(Regex("[a-fA-F0-9]{64}"))
                val paramHash = if (validChecksums) checksums[0] else sha256(param)
                val weightsHash = if (validChecksums) checksums[1] else sha256(weights)
                if (!validChecksums) {
                    checksumFile.writeText("$paramHash\\n$weightsHash\\n")
                }
                InstalledModel(
                    id = folder.name,
                    displayName = folder.name,
                    paramFile = param,
                    weightsFile = weights,
                    paramBytes = param.length(),
                    weightsBytes = weights.length(),
                    sha256Param = paramHash,
                    sha256Weights = weightsHash
                )
            }
        }?.sortedBy { it.displayName.lowercase() } ?: emptyList()
    }

    fun importPair(context: Context, uris: List<Uri>): InstalledModel {
        require(uris.size == 2) { "Selecione exatamente dois arquivos: .param e .bin." }

        val named = uris.map { uri -> uri to queryDisplayName(context, uri) }
        val paramEntry = named.singleOrNull { it.second.endsWith(".param", true) }
            ?: throw IllegalArgumentException("Não encontrei exatamente um arquivo .param.")
        val binEntry = named.singleOrNull { it.second.endsWith(".bin", true) }
            ?: throw IllegalArgumentException("Não encontrei exatamente um arquivo .bin.")

        val paramBase = paramEntry.second.substringBeforeLast('.', "").trim()
        val binBase = binEntry.second.substringBeforeLast('.', "").trim()
        require(paramBase.isNotBlank() && paramBase.equals(binBase, ignoreCase = true)) {
            "Os dois arquivos precisam ter o mesmo nome-base. Exemplo: modelo.param e modelo.bin."
        }

        val id = paramBase
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('.', '_', '-')
            .take(80)
        require(id.isNotBlank()) { "O nome do modelo não é válido." }

        val root = File(context.filesDir, DIRECTORY).apply { mkdirs() }
        val target = File(root, id)
        require(!target.exists()) { "Já existe um modelo instalado com esse nome. Remova ou renomeie o arquivo antes." }

        val staging = File(root, ".$id-${System.nanoTime()}.importing")
        require(staging.mkdirs()) { "Não foi possível criar a pasta temporária do modelo." }

        try {
            val paramOut = File(staging, "$id.param")
            val binOut = File(staging, "$id.bin")
            copyUri(context, paramEntry.first, paramOut)
            copyUri(context, binEntry.first, binOut)
            require(paramOut.length() > 0 && binOut.length() > 0) { "Um dos arquivos importados está vazio." }
            val paramHash = sha256(paramOut)
            val weightsHash = sha256(binOut)
            File(staging, "checksums.sha256").writeText("$paramHash\\n$weightsHash\\n")
            require(staging.renameTo(target)) { "Não foi possível instalar o modelo no armazenamento interno." }
        } catch (error: Exception) {
            staging.deleteRecursively()
            throw error
        }

        return list(context).firstOrNull { it.id == id }
            ?: throw IllegalStateException("Os arquivos foram copiados, mas a validação final falhou.")
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index)?.takeIf { it.isNotBlank() }?.let { return it }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: throw IllegalArgumentException("Não consegui identificar o nome de um dos arquivos.")
    }

    private fun copyUri(context: Context, uri: Uri, destination: File) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Não foi possível abrir um dos arquivos selecionados.")
        input.use { source ->
            destination.outputStream().buffered().use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0L
                while (true) {
                    val count = source.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= MAX_FILE_BYTES) { "Cada arquivo de modelo deve ter no máximo 1 GB." }
                    output.write(buffer, 0, count)
                }
            }
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
