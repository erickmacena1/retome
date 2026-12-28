package com.erickmacena.retome.platform.exportacao

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.erickmacena.retome.data.sessao.SessaoRepository
import java.io.File

sealed interface ResultadoExportacaoCsv {
    data class Pronto(
        val intentEnvio: Intent,
    ) : ResultadoExportacaoCsv

    data object Erro : ResultadoExportacaoCsv
}

interface ExportadorCsv {
    suspend fun prepararCompartilhamento(): ResultadoExportacaoCsv
}

class ExportadorCsvAndroid(
    context: Context,
    private val repositorio: SessaoRepository,
) : ExportadorCsv {
    private val aplicacao = context.applicationContext

    override suspend fun prepararCompartilhamento(): ResultadoExportacaoCsv =
        try {
            preparar()
        } catch (_: IllegalArgumentException) {
            ResultadoExportacaoCsv.Erro
        } catch (_: SecurityException) {
            ResultadoExportacaoCsv.Erro
        }

    private suspend fun preparar(): ResultadoExportacaoCsv {
        val pastaCache = File(aplicacao.cacheDir, PASTA_CACHE)
        val arquivo = File(pastaCache, NOME_ARQUIVO)
        return when {
            !(pastaCache.exists() || pastaCache.mkdirs()) -> ResultadoExportacaoCsv.Erro
            arquivo.exists() && !arquivo.delete() -> ResultadoExportacaoCsv.Erro
            !repositorio.copiarCsvAtualPara(arquivo) -> ResultadoExportacaoCsv.Erro
            else -> criarPronto(arquivo)
        }
    }

    private fun criarPronto(arquivo: File): ResultadoExportacaoCsv {
        val uri = FileProvider.getUriForFile(aplicacao, "${aplicacao.packageName}.fileprovider", arquivo)
        val envio =
            Intent(Intent.ACTION_SEND).apply {
                type = MIME_CSV
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newUri(aplicacao.contentResolver, NOME_ARQUIVO, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        return ResultadoExportacaoCsv.Pronto(envio)
    }

    companion object {
        const val PASTA_CACHE = "exportacao"
        const val NOME_ARQUIVO = "sessoes.csv"
        const val MIME_CSV = "text/csv"
    }
}
