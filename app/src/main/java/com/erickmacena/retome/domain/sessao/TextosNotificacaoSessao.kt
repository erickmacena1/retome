package com.erickmacena.retome.domain.sessao

object TextosNotificacaoSessao {
    const val SESSAO_INICIADA = "Sessão iniciada"

    fun sessaoAtiva(minutos: Int): String = "Sessão ativa · $minutos min"

    fun blocoConcluido(intervaloMinutos: Int): String = "Bloco de $intervaloMinutos min concluído"

    fun sessaoRegistrada(minutos: Int): String = "Sessão registrada: $minutos min"
}
