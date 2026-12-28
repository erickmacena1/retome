package com.erickmacena.retome.domain.sessao

import java.time.Instant

data class Sessao(
    val aplicativo: String,
    val atividade: String,
    val inicio: Instant,
    val fim: Instant,
    val duracaoSegundos: Int,
) {
    val possuiNomePersonalizado: Boolean
        get() = atividade.isNotBlank()

    val nomeExibido: String
        get() = if (possuiNomePersonalizado) atividade else aplicativo
}
