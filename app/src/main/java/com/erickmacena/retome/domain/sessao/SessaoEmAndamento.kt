package com.erickmacena.retome.domain.sessao

import java.time.Instant

data class SessaoEmAndamento(
    val inicio: Instant,
    val targetPackage: String,
    val appLabel: String,
    val customName: String?,
    val intervaloMinutos: Int,
)

enum class MotivoEncerramento {
    SAIU_DO_APP,
    TELA_DESLIGADA,
    ACESSO_USO_REVOGADO,
    ABERTURA_NAO_CONFIRMADA,
}

sealed interface EventoSessao {
    data class MinutoAtualizado(
        val minutos: Int,
    ) : EventoSessao

    data class BlocoConcluido(
        val intervaloMinutos: Int,
        val numeroBloco: Int,
    ) : EventoSessao
}

data class EncerramentoSessao(
    val fim: Instant,
    val motivo: MotivoEncerramento,
    val duracaoSegundos: Long,
)
