package com.erickmacena.retome.platform.files

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.util.Locale

enum class ResultadoAceiteTipo {
    ACEITO,
    NAO_ACEITO,
    DESCONHECIDO,
}

interface AppFileAcceptanceChecker {
    fun verificar(
        pacote: String,
        mimeType: String?,
    ): ResultadoAceiteTipo
}

class AndroidAppFileAcceptanceChecker(
    context: Context,
) : AppFileAcceptanceChecker {
    private val pacoteManager = context.applicationContext.packageManager

    override fun verificar(
        pacote: String,
        mimeType: String?,
    ): ResultadoAceiteTipo {
        val tipo = mimeType?.trim()?.lowercase(Locale.ROOT)
        val util =
            !tipo.isNullOrEmpty() &&
                tipo != "*/*" &&
                tipo != FileMimeResolver.APPLICATION_OCTET_STREAM
        if (!util) return ResultadoAceiteTipo.DESCONHECIDO
        val intent =
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(Uri.parse(URI_SINTETICA_CONSULTA), tipo)
                .setPackage(pacote)
        val resolvidas = pacoteManager.queryIntentActivities(intent, 0)
        val aceita = resolvidas.any { it.activityInfo?.packageName == pacote }
        return if (aceita) ResultadoAceiteTipo.ACEITO else ResultadoAceiteTipo.NAO_ACEITO
    }

    private companion object {
        const val URI_SINTETICA_CONSULTA = "content://provedor-sintetico/documento"
    }
}
