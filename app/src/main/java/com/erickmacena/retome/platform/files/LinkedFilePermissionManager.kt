package com.erickmacena.retome.platform.files

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.erickmacena.retome.domain.pastime.Pastime

interface UriPermissionStore {
    fun permissoesLeituraPersistidas(): Set<String>

    fun possuiLeitura(uri: String): Boolean

    fun capturarLeitura(uri: String): Boolean

    fun liberarLeitura(uri: String)
}

class AndroidUriPermissionStore(
    context: Context,
) : UriPermissionStore {
    private val resolvedor = context.applicationContext.contentResolver

    override fun permissoesLeituraPersistidas(): Set<String> =
        resolvedor.persistedUriPermissions
            .filter { it.isReadPermission }
            .map { it.uri.toString() }
            .toSet()

    override fun possuiLeitura(uri: String): Boolean =
        resolvedor.persistedUriPermissions.any {
            it.isReadPermission && it.uri.toString() == uri
        }

    override fun capturarLeitura(uri: String): Boolean =
        try {
            val parsed = Uri.parse(uri)
            resolvedor.takePersistableUriPermission(parsed, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }

    override fun liberarLeitura(uri: String) {
        try {
            val parsed = Uri.parse(uri)
            resolvedor.releasePersistableUriPermission(parsed, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: SecurityException) {
            // Permissão já liberada ou inexistente.
        } catch (_: IllegalArgumentException) {
            // URI inválida não precisa de liberação.
        }
    }
}

class LinkedFilePermissionManager(
    private val store: UriPermissionStore,
) {
    fun possuiPermissaoLeitura(uri: String): Boolean = uriValida(uri) && store.possuiLeitura(uri)

    fun solicitarPermissaoLeitura(uri: String): Boolean {
        val valida = uriValida(uri)
        val resultado =
            when {
                !valida -> false
                store.possuiLeitura(uri) -> true
                else -> store.capturarLeitura(uri) && store.possuiLeitura(uri)
            }
        return resultado
    }

    fun liberarSeNaoReferenciada(
        uri: String,
        urisReferenciadas: Set<String>,
        uriPastaCsv: String?,
    ): Boolean {
        val protegida = !uriValida(uri) || uri == uriPastaCsv || uri in urisReferenciadas
        val liberar = !protegida && store.possuiLeitura(uri)
        if (liberar) store.liberarLeitura(uri)
        return liberar
    }

    fun reconciliar(
        urisReferenciadas: Set<String>,
        uriPastaCsv: String?,
    ): Int {
        val protegidas = urisReferenciadas + listOfNotNull(uriPastaCsv?.takeIf { it.isNotBlank() })
        var liberadas = 0
        for (uri in store.permissoesLeituraPersistidas()) {
            if (uri in protegidas) continue
            store.liberarLeitura(uri)
            liberadas++
        }
        return liberadas
    }

    companion object {
        fun referenciadas(pastimes: List<Pastime>): Set<String> =
            pastimes.mapNotNull { it.linkedFile?.uri?.takeIf { uri -> uri.isNotBlank() } }.toSet()

        private fun uriValida(uri: String): Boolean = uri.startsWith("content://")
    }
}
