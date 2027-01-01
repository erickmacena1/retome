package com.erickmacena.retome.data.sessao

import com.erickmacena.retome.domain.sessao.CsvSessoes
import com.erickmacena.retome.domain.sessao.RegrasSessao
import com.erickmacena.retome.domain.sessao.Sessao
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

interface PendenciaSessaoStore {
    suspend fun salvar(sessao: Sessao): Boolean
}

@Serializable
data class ArquivoSessaoPendente(
    val schemaVersao: Int = 1,
    val inicio: String,
    val aplicativo: String,
    val atividade: String,
    val estado: String = ESTADO_PENDENTE,
    val fim: String,
    @SerialName("duracao_segundos")
    val duracaoSegundos: Int,
) {
    companion object {
        const val ESTADO_PENDENTE = "pendente"
    }
}

class ArquivoPendenciaSessaoStore(
    private val diretorio: File,
) : PendenciaSessaoStore {
    private val json =
        Json {
            prettyPrint = true
            encodeDefaults = true
        }

    override suspend fun salvar(sessao: Sessao): Boolean =
        if (!RegrasSessao.registravel(sessao.duracaoSegundos.toLong())) {
            false
        } else {
            salvarArquivo(sessao)
        }

    private fun salvarArquivo(sessao: Sessao): Boolean {
        val arquivo = File(diretorio, nomeArquivo(sessao))
        val temporario = File(diretorio, "${arquivo.name}.tmp")
        return try {
            if (!diretorio.exists() && !diretorio.mkdirs()) {
                false
            } else {
                val pendente =
                    ArquivoSessaoPendente(
                        inicio = CsvSessoes.formatarTimestamp(sessao.inicio),
                        aplicativo = sessao.aplicativo,
                        atividade = sessao.atividade,
                        fim = CsvSessoes.formatarTimestamp(sessao.fim),
                        duracaoSegundos = sessao.duracaoSegundos,
                    )
                temporario.writeText(json.encodeToString(pendente), Charsets.UTF_8)
                if (!temporario.renameTo(arquivo)) {
                    temporario.delete()
                    false
                } else {
                    true
                }
            }
        } catch (_: IOException) {
            temporario.delete()
            false
        } catch (_: SecurityException) {
            temporario.delete()
            false
        }
    }

    private fun nomeArquivo(sessao: Sessao): String =
        CsvSessoes.formatarTimestamp(sessao.inicio).replace(':', '-') + ".json"
}
