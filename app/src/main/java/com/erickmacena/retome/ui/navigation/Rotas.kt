package com.erickmacena.retome.ui.navigation

import android.net.Uri
import com.erickmacena.retome.domain.pastime.PastimeId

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

    fun editarPassatempo(id: PastimeId): String = "passatempo/editar/${Uri.encode(id.valor)}"

    const val ARG_PACOTE = "pacote"
    const val ESCOLHER_APP = "escolher-app?$ARG_PACOTE={$ARG_PACOTE}"

    fun escolherApp(pacoteAtual: String? = null): String =
        "escolher-app?$ARG_PACOTE=${Uri.encode(pacoteAtual.orEmpty())}"

    const val CHAVE_APP_PACOTE = "app_pacote"
    const val CHAVE_APP_ROTULO = "app_rotulo"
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
