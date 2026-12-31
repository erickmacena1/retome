package com.erickmacena.retome

import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.domain.configuracoes.Aparencia
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakePreferenciasRepository(
    inicial: Preferencias,
) : PreferenciasRepository {
    private val estado = MutableStateFlow(inicial)
    override val preferencias: Flow<Preferencias> = estado

    val atual: Preferencias
        get() = estado.value

    override suspend fun definirIntervalo(valor: Int): Boolean {
        if (valor !in 5..120) return false
        estado.value = estado.value.copy(intervaloMinutos = valor)
        return true
    }

    override suspend fun marcarBoasVindasConcluidas() {
        estado.value = estado.value.copy(boasVindasConcluidas = true)
    }

    override suspend fun definirPastaCsvUri(uri: String?) {
        estado.value = estado.value.copy(pastaCsvUri = uri)
    }

    override suspend fun definirAparencia(aparencia: Aparencia) {
        estado.value = estado.value.copy(aparencia = aparencia)
    }
}

internal class FakeGerenciadorPermissoes(
    inicial: EstadoPermissoes,
) : GerenciadorPermissoes {
    private var estado = inicial
    val acoes = mutableListOf<String>()

    override fun estadoAtual(): EstadoPermissoes = estado

    fun atualizar(novo: EstadoPermissoes) {
        estado = novo
    }

    override fun solicitarAcessoUso() {
        acoes += "acesso_uso"
    }

    override fun solicitarNotificacoesNoSistema() {
        acoes += "notificacoes_sistema"
    }

    override fun registrarSolicitacaoNotificacoes() {
        acoes += "notificacoes_solicitadas"
    }

    override fun registrarResultadoNotificacoes(concedida: Boolean) {
        acoes += "notificacoes_resultado_$concedida"
    }
}
