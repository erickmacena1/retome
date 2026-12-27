package com.erickmacena.retome.ui.navigation

object Rotas {
    const val ARG_ORIGEM = "origem"
    const val BOAS_VINDAS = "boas-vindas/{$ARG_ORIGEM}"

    fun boasVindas(origem: OrigemBoasVindas): String = "boas-vindas/${origem.chave}"

    const val INICIO = "inicio"
    const val CONFIGURACOES = "configuracoes"
    const val HISTORICO = "historico"
    const val PASSATEMPOS = "passatempos"
    const val ADICIONAR_PASSATEMPO = "passatempo/adicionar"
    const val ARG_ID = "id"
    const val EDITAR_PASSATEMPO = "passatempo/editar/{$ARG_ID}"
    const val ESCOLHER_APP = "escolher-app"
}

enum class OrigemBoasVindas(
    val chave: String,
) {
    PRIMEIRO_ACESSO("primeiro_acesso"),
    CONFIGURACOES("configuracoes"),
    INICIO("inicio"),
    ;

    companion object {
        fun de(chave: String?): OrigemBoasVindas = entries.firstOrNull { it.chave == chave } ?: PRIMEIRO_ACESSO
    }
}
