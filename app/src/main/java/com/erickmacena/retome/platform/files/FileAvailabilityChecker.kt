package com.erickmacena.retome.platform.files

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

interface FileAvailabilityChecker {
    fun arquivoAcessivel(uri: String): Boolean
}

class AndroidFileAvailabilityChecker(
    context: Context,
    private val permissoes: LinkedFilePermissionManager,
) : FileAvailabilityChecker {
    private val resolvedor = context.applicationContext.contentResolver

    override fun arquivoAcessivel(uri: String): Boolean {
        val podeConsultar = uri.startsWith("content://") && permissoes.possuiPermissaoLeitura(uri)
        return podeConsultar && consultaMetadados(Uri.parse(uri))
    }

    private fun consultaMetadados(uri: Uri): Boolean =
        try {
            resolvedor.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                cursor.moveToFirst()
            } ?: false
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
}
