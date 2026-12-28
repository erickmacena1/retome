package com.erickmacena.retome.data.pastime

import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeRules
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.pacote.DisponibilidadeApp
import com.erickmacena.retome.platform.pacote.InstalledAppCatalog

suspend fun sincronizarRotulosDisponiveis(
    repositorio: PastimeRepository,
    catalogo: InstalledAppCatalog,
    avaliador: AvaliadorDisponibilidade,
    lista: List<Pastime>,
): List<Pastime> {
    val disponiveis = lista.filter { avaliador.avaliar(it).disponibilidadeApp == DisponibilidadeApp.DISPONIVEL }
    var resultado = lista
    for (pastime in disponiveis) {
        val rotulo = catalogo.rotuloDoPacote(pastime.targetPackage) ?: continue
        val atualizado = PastimeRules.comRotuloDisponivel(pastime, rotulo)
        if (atualizado != pastime) {
            repositorio.update(atualizado)
            resultado = resultado.map { if (it.id == pastime.id) atualizado else it }
        }
    }
    return resultado
}
