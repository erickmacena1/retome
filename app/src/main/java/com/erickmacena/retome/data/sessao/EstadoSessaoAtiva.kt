package com.erickmacena.retome.data.sessao

import com.erickmacena.retome.domain.sessao.SessaoEmAndamento
import java.time.Instant
import java.util.concurrent.atomic.AtomicReference

interface EstadoSessaoAtiva {
    fun reservar(snapshot: SessaoEmAndamento): Boolean

    fun atual(): SessaoEmAndamento?

    fun liberar(inicio: Instant? = null): Boolean
}

class EstadoSessaoAtivaEmMemoria : EstadoSessaoAtiva {
    private val atualRef = AtomicReference<SessaoEmAndamento?>(null)

    override fun reservar(snapshot: SessaoEmAndamento): Boolean = atualRef.compareAndSet(null, snapshot)

    override fun atual(): SessaoEmAndamento? = atualRef.get()

    override fun liberar(inicio: Instant?): Boolean {
        val atual = atualRef.get()
        return when {
            inicio == null -> {
                atualRef.set(null)
                true
            }

            atual == null || atual.inicio.toEpochMilli() != inicio.toEpochMilli() -> false
            else -> atualRef.compareAndSet(atual, null)
        }
    }
}

object EstadoSessaoAtivaProcesso : EstadoSessaoAtiva {
    private val delegate = EstadoSessaoAtivaEmMemoria()

    override fun reservar(snapshot: SessaoEmAndamento): Boolean = delegate.reservar(snapshot)

    override fun atual(): SessaoEmAndamento? = delegate.atual()

    override fun liberar(inicio: Instant?): Boolean = delegate.liberar(inicio)

    fun limpar() {
        delegate.liberar(null)
    }
}
