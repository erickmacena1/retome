package com.erickmacena.retome.platform.files

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

data class FileMetadata(
    val fileName: String,
    val mimeTypeProvedor: String?,
)

interface FileMetadataReader {
    fun ler(uri: String): FileMetadata?
}

class AndroidFileMetadataReader(
    context: Context,
) : FileMetadataReader {
    private val resolvedor = context.applicationContext.contentResolver

    override fun ler(uri: String): FileMetadata? {
        val parsed = if (uri.startsWith("content://")) Uri.parse(uri) else null
        val nome = parsed?.let { lerNome(it) }
        return if (parsed == null || nome == null) {
            null
        } else {
            FileMetadata(fileName = nome, mimeTypeProvedor = lerMime(parsed))
        }
    }

    private fun lerNome(uri: Uri): String? {
        val nome = lerNomeProvedor(uri) ?: fallbackUltimoSegmento(uri)
        return nome.takeIf { it.isNotBlank() }
    }

    private fun lerNomeProvedor(uri: Uri): String? =
        try {
            resolvedor.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                val indice = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (indice < 0 || cursor.isNull(indice)) {
                    null
                } else {
                    cursor.getString(indice)?.trim()?.takeIf { it.isNotEmpty() }
                }
            }
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }

    private fun lerMime(uri: Uri): String? =
        try {
            resolvedor.getType(uri)
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }

    private fun fallbackUltimoSegmento(uri: Uri): String {
        val segmento = uri.lastPathSegment ?: return ""
        return segmento.substringAfterLast('/').trim()
    }
}
