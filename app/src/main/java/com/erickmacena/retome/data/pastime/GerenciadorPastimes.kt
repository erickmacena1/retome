package com.erickmacena.retome.data.pastime

import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import kotlinx.coroutines.flow.first

class GerenciadorPastimes(
    private val repositorio: PastimeRepository,
    private val permissoesArquivo: LinkedFilePermissionManager,
    private val preferenciasRepository: PreferenciasRepository,
) {
    fun solicitarPermissaoLeitura(uri: String): Boolean = permissoesArquivo.solicitarPermissaoLeitura(uri)

    suspend fun criar(pastime: Pastime): ResultadoGravacao = repositorio.create(pastime)

    suspend fun atualizar(
        novo: Pastime,
        uriAnterior: String?,
    ): ResultadoGravacao {
        val lista = listaAtual() ?: return ResultadoGravacao.ERRO_LEITURA
        val resultado = repositorio.update(novo)
        if (resultado == ResultadoGravacao.SUCESSO && uriAnterior != null && uriAnterior != novo.linkedFile?.uri) {
            val atualizada = lista.map { if (it.id == novo.id) novo else it }
            liberarSeNaoReferenciada(uriAnterior, atualizada)
        }
        return resultado
    }

    suspend fun remover(id: PastimeId): ResultadoGravacao {
        val lista = listaAtual() ?: return ResultadoGravacao.ERRO_LEITURA
        val alvo = lista.firstOrNull { it.id == id }
        val resultado = if (alvo == null) ResultadoGravacao.NAO_ENCONTRADO else repositorio.delete(id)
        if (resultado == ResultadoGravacao.SUCESSO && alvo != null) {
            val restantes = lista.filterNot { it.id == id }
            val uri = alvo.linkedFile?.uri
            if (uri != null) liberarSeNaoReferenciada(uri, restantes)
        }
        return resultado
    }

    suspend fun liberarUriSeNaoReferenciada(uri: String?) {
        if (uri.isNullOrBlank()) return
        val lista = listaAtual() ?: return
        liberarSeNaoReferenciada(uri, lista)
    }

    suspend fun reconciliar() {
        val lista = listaAtual() ?: return
        val pastaCsvUri = preferenciasRepository.preferencias.first().pastaCsvUri
        permissoesArquivo.reconciliar(
            urisReferenciadas = LinkedFilePermissionManager.referenciadas(lista),
            uriPastaCsv = pastaCsvUri,
        )
    }

    private suspend fun listaAtual(): List<Pastime>? =
        when (val estado = repositorio.listar()) {
            is EstadoPassatempos.Carregado -> estado.passatempos
            EstadoPassatempos.ErroLeitura -> null
        }

    private suspend fun liberarSeNaoReferenciada(
        uri: String,
        lista: List<Pastime>,
    ) {
        if (uri.isBlank()) return
        val pastaCsvUri = preferenciasRepository.preferencias.first().pastaCsvUri
        permissoesArquivo.liberarSeNaoReferenciada(
            uri = uri,
            urisReferenciadas = LinkedFilePermissionManager.referenciadas(lista),
            uriPastaCsv = pastaCsvUri,
        )
    }
}
