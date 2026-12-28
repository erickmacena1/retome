package com.erickmacena.retome.ui.pastimes

import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeRules
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.platform.pacote.PastimeIconProvider
import com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade

data class ItemPastime(
    val pastime: Pastime,
    val nomeExibido: String,
    val nomeAppSecundario: String?,
    val icone: PastimeIcon,
    val problema: ProblemaDisponibilidade?,
)

fun montarItemPastime(
    pastime: Pastime,
    avaliador: AvaliadorDisponibilidade,
    iconeProvider: PastimeIconProvider,
): ItemPastime {
    val nomePersonalizado = pastime.customName?.trim()?.takeIf { it.isNotEmpty() }
    return ItemPastime(
        pastime = pastime,
        nomeExibido = PastimeRules.displayName(pastime.customName, pastime.appLabel),
        nomeAppSecundario = if (nomePersonalizado != null) pastime.appLabel else null,
        icone = iconeProvider.iconeDe(pastime.targetPackage),
        problema = avaliador.avaliar(pastime).problema,
    )
}

enum class ModoFormulario {
    ADICIONAR,
    EDITAR,
}
