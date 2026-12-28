package com.erickmacena.retome.fakes

import com.erickmacena.retome.data.sessao.ResultadoEscritaSessao
import com.erickmacena.retome.data.sessao.ResultadoLeituraSessoes
import com.erickmacena.retome.data.sessao.ResultadoOperacaoPasta
import com.erickmacena.retome.data.sessao.SessaoRepository
import com.erickmacena.retome.domain.sessao.Sessao
import java.io.File

class FakeSessaoRepository(
    private val preferencias: FakePreferenciasRepository? = null,
    var resultadoSelecao: ResultadoOperacaoPasta = ResultadoOperacaoPasta.SUCESSO,
    var resultadoSubstituicao: ResultadoOperacaoPasta = ResultadoOperacaoPasta.SUCESSO,
    var resultadoLeitura: ResultadoLeituraSessoes = ResultadoLeituraSessoes.Sucesso(emptyList(), 0),
    var resultadoEscrita: ResultadoEscritaSessao = ResultadoEscritaSessao.SUCESSO,
) : SessaoRepository {
    val selecoes = mutableListOf<String>()
    val substituicoes = mutableListOf<String>()
    val sessoesRegistradas = mutableListOf<Sessao>()
    var leituras = 0
    var ultimoDestinoCopia: File? = null
    var conteudoCopia: String? = null

    override suspend fun lerSessoes(): ResultadoLeituraSessoes {
        leituras++
        return resultadoLeitura
    }

    override suspend fun registrarSessao(sessao: Sessao): ResultadoEscritaSessao {
        if (resultadoEscrita == ResultadoEscritaSessao.SUCESSO) sessoesRegistradas += sessao
        return resultadoEscrita
    }

    override suspend fun selecionarPasta(uriDestino: String): ResultadoOperacaoPasta {
        selecoes += uriDestino
        return if (resultadoSelecao == ResultadoOperacaoPasta.SUCESSO) {
            preferencias?.definirPastaCsvUri(uriDestino)
            ResultadoOperacaoPasta.SUCESSO
        } else {
            resultadoSelecao
        }
    }

    override suspend fun substituirPasta(uriDestino: String): ResultadoOperacaoPasta {
        substituicoes += uriDestino
        return if (resultadoSubstituicao == ResultadoOperacaoPasta.SUCESSO) {
            preferencias?.definirPastaCsvUri(uriDestino)
            ResultadoOperacaoPasta.SUCESSO
        } else {
            resultadoSubstituicao
        }
    }

    override suspend fun copiarCsvAtualPara(destino: File): Boolean {
        ultimoDestinoCopia = destino
        val conteudo = conteudoCopia ?: return false
        destino.parentFile?.mkdirs()
        destino.writeText(conteudo)
        return true
    }
}
