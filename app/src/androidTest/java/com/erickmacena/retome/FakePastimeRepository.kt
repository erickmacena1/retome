package com.erickmacena.retome

import com.erickmacena.retome.data.pastime.EstadoPassatempos
import com.erickmacena.retome.data.pastime.LeituraPastime
import com.erickmacena.retome.data.pastime.PastimeRepository
import com.erickmacena.retome.data.pastime.ResultadoGravacao
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakePastimeRepository : PastimeRepository {
    private val estadoInterno =
        MutableStateFlow<EstadoPassatempos>(EstadoPassatempos.Carregado(emptyList()))
    val estado: EstadoPassatempos
        get() = estadoInterno.value

    override fun observePastimes(): Flow<EstadoPassatempos> = estadoInterno

    override suspend fun get(id: PastimeId): LeituraPastime {
        val lista = lista()
        return lista.firstOrNull { it.id == id }?.let { LeituraPastime.Encontrado(it) }
            ?: LeituraPastime.NaoEncontrado
    }

    override suspend fun create(pastime: Pastime): ResultadoGravacao {
        estadoInterno.value = EstadoPassatempos.Carregado(lista() + pastime)
        return ResultadoGravacao.SUCESSO
    }

    override suspend fun update(pastime: Pastime): ResultadoGravacao {
        val lista = lista()
        if (lista.none { it.id == pastime.id }) return ResultadoGravacao.NAO_ENCONTRADO
        estadoInterno.value =
            EstadoPassatempos.Carregado(lista.map { if (it.id == pastime.id) pastime else it })
        return ResultadoGravacao.SUCESSO
    }

    override suspend fun delete(id: PastimeId): ResultadoGravacao {
        val lista = lista()
        if (lista.none { it.id == id }) return ResultadoGravacao.NAO_ENCONTRADO
        estadoInterno.value = EstadoPassatempos.Carregado(lista.filter { it.id != id })
        return ResultadoGravacao.SUCESSO
    }

    override suspend fun existeLista(): Boolean = (estadoInterno.value as? EstadoPassatempos.Carregado) != null

    override suspend fun inicializarLista(pastime: Pastime?): ResultadoGravacao {
        estadoInterno.value = EstadoPassatempos.Carregado(listOfNotNull(pastime))
        return ResultadoGravacao.SUCESSO
    }

    private fun lista(): List<Pastime> = (estadoInterno.value as? EstadoPassatempos.Carregado)?.passatempos.orEmpty()
}
