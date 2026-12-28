package com.erickmacena.retome.data.sessao

import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.domain.sessao.CsvSessoes
import com.erickmacena.retome.domain.sessao.ResultadoCsv
import com.erickmacena.retome.domain.sessao.Sessao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

sealed interface ResultadoLeituraSessoes {
    data class Sucesso(
        val sessoes: List<Sessao>,
        val linhasInvalidas: Int,
    ) : ResultadoLeituraSessoes

    data object Erro : ResultadoLeituraSessoes
}

enum class ResultadoEscritaSessao {
    SUCESSO,
    ERRO,
}

enum class ResultadoOperacaoPasta {
    SUCESSO,
    CONFLITO,
    ERRO,
}

interface PermissaoPastaCsv {
    fun capturar(uri: String): Boolean
}

interface SessaoRepository {
    suspend fun lerSessoes(): ResultadoLeituraSessoes

    suspend fun registrarSessao(sessao: Sessao): ResultadoEscritaSessao

    suspend fun selecionarPasta(uriDestino: String): ResultadoOperacaoPasta

    suspend fun substituirPasta(uriDestino: String): ResultadoOperacaoPasta

    suspend fun copiarCsvAtualPara(destino: File): Boolean
}

class CsvSessaoRepository(
    private val armazenamentoInterno: ArmazenamentoCsv,
    private val abrirPasta: (String) -> ArmazenamentoCsv,
    private val preferenciasRepository: PreferenciasRepository,
    private val permissoesPasta: PermissaoPastaCsv,
) : SessaoRepository {
    private val mutex = Mutex()

    override suspend fun lerSessoes(): ResultadoLeituraSessoes =
        mutex.withLock {
            val atual = armazenamentoAtual()
            if (atual === armazenamentoInterno && !atual.existe() && !atual.gravarCabecalho()) {
                return@withLock ResultadoLeituraSessoes.Erro
            }
            when (val leitura = atual.ler()) {
                LeituraArmazenamentoCsv.Ausente -> ResultadoLeituraSessoes.Sucesso(emptyList(), linhasInvalidas = 0)
                LeituraArmazenamentoCsv.Erro -> ResultadoLeituraSessoes.Erro
                is LeituraArmazenamentoCsv.Conteudo -> interpretar(leitura.texto)
            }
        }

    override suspend fun registrarSessao(sessao: Sessao): ResultadoEscritaSessao =
        mutex.withLock {
            if (!CsvSessoes.linhaValidaParaGravacao(sessao)) return@withLock ResultadoEscritaSessao.ERRO
            val atual = armazenamentoAtual()
            val linha = CsvSessoes.formatarLinha(sessao)
            if (atual.anexarLinha(linha)) {
                ResultadoEscritaSessao.SUCESSO
            } else {
                ResultadoEscritaSessao.ERRO
            }
        }

    override suspend fun selecionarPasta(uriDestino: String): ResultadoOperacaoPasta =
        mutex.withLock {
            when {
                !uriDestino.startsWith("content://") -> ResultadoOperacaoPasta.ERRO
                abrirPasta(uriDestino).existe() -> ResultadoOperacaoPasta.CONFLITO
                else -> copiarEPersistir(uriDestino, substituir = false)
            }
        }

    override suspend fun substituirPasta(uriDestino: String): ResultadoOperacaoPasta =
        mutex.withLock {
            if (uriDestino.startsWith("content://")) {
                copiarEPersistir(uriDestino, substituir = true)
            } else {
                ResultadoOperacaoPasta.ERRO
            }
        }

    override suspend fun copiarCsvAtualPara(destino: File): Boolean =
        mutex.withLock {
            val atual = armazenamentoAtual()
            if (atual === armazenamentoInterno && !atual.existe() && !atual.gravarCabecalho()) {
                return@withLock false
            }
            tentarCopiar(atual, destino)
        }

    private suspend fun copiarEPersistir(
        uriDestino: String,
        substituir: Boolean,
    ): ResultadoOperacaoPasta {
        val atual = armazenamentoAtual()
        val textoAtual = prepararConteudoAtual(atual)
        return if (textoAtual == null) {
            ResultadoOperacaoPasta.ERRO
        } else {
            gravarEPersistir(uriDestino, abrirPasta(uriDestino), substituir, textoAtual)
        }
    }

    private suspend fun prepararConteudoAtual(atual: ArmazenamentoCsv): String? {
        val interno = atual === armazenamentoInterno
        if (interno && !atual.existe() && !atual.gravarCabecalho()) return null
        return when (val leitura = atual.ler()) {
            is LeituraArmazenamentoCsv.Conteudo -> leitura.texto
            LeituraArmazenamentoCsv.Ausente -> if (interno) null else CsvSessoes.formatarCabecalho()
            LeituraArmazenamentoCsv.Erro -> null
        }
    }

    private suspend fun gravarEPersistir(
        uriDestino: String,
        destino: ArmazenamentoCsv,
        substituir: Boolean,
        textoAtual: String,
    ): ResultadoOperacaoPasta {
        val gravacao = destino.gravarConteudo(textoAtual, substituir)
        return when {
            gravacao == ResultadoGravacaoConteudo.JA_EXISTE -> ResultadoOperacaoPasta.CONFLITO
            gravacao == ResultadoGravacaoConteudo.ERRO -> ResultadoOperacaoPasta.ERRO
            !permissoesPasta.capturar(uriDestino) -> ResultadoOperacaoPasta.ERRO
            else ->
                try {
                    preferenciasRepository.definirPastaCsvUri(uriDestino)
                    ResultadoOperacaoPasta.SUCESSO
                } catch (_: IOException) {
                    ResultadoOperacaoPasta.ERRO
                }
        }
    }

    private suspend fun armazenamentoAtual(): ArmazenamentoCsv {
        val uri = preferenciasRepository.preferencias.first().pastaCsvUri
        return if (uri.isNullOrBlank()) armazenamentoInterno else abrirPasta(uri)
    }

    private fun interpretar(texto: String): ResultadoLeituraSessoes =
        when (val resultado = CsvSessoes.analisar(texto)) {
            is ResultadoCsv.Ok -> ResultadoLeituraSessoes.Sucesso(resultado.sessoes, resultado.linhasInvalidas)
            ResultadoCsv.ErroFormato -> ResultadoLeituraSessoes.Erro
        }

    private fun tentarCopiar(
        armazenamento: ArmazenamentoCsv,
        destino: File,
    ): Boolean {
        if (destino.parentFile?.exists() == false) destino.parentFile?.mkdirs()
        return try {
            FileOutputStream(destino, false).use { saida -> armazenamento.copiarPara(saida) }
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
