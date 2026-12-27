package com.erickmacena.retome.domain.permissoes

enum class StatusPermissao {
    PENDENTE,
    NEGADA,
    CONCEDIDA,
}

data class EstadoPermissoes(
    val acessoUso: StatusPermissao = StatusPermissao.PENDENTE,
    val notificacoes: StatusPermissao = StatusPermissao.PENDENTE,
) {
    val acessoUsoConcedido: Boolean
        get() = acessoUso == StatusPermissao.CONCEDIDA

    val notificacoesConcedidas: Boolean
        get() = notificacoes == StatusPermissao.CONCEDIDA

    val tudoConcedido: Boolean
        get() = acessoUsoConcedido && notificacoesConcedidas

    val continuarHabilitado: Boolean
        get() = acessoUsoConcedido
}

object RegrasPermissoes {
    fun statusAcessoUso(
        concedido: Boolean,
        modoNegado: Boolean,
        tentativa: Boolean,
    ): StatusPermissao =
        when {
            concedido -> StatusPermissao.CONCEDIDA
            modoNegado || tentativa -> StatusPermissao.NEGADA
            else -> StatusPermissao.PENDENTE
        }

    fun statusNotificacoes(
        concedida: Boolean,
        tentativa: Boolean,
    ): StatusPermissao =
        when {
            concedida -> StatusPermissao.CONCEDIDA
            tentativa -> StatusPermissao.NEGADA
            else -> StatusPermissao.PENDENTE
        }
}
