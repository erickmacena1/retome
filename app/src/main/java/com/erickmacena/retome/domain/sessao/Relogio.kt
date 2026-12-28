package com.erickmacena.retome.domain.sessao

import java.time.Instant

fun interface Relogio {
    fun agora(): Instant
}

object RelogioSistema : Relogio {
    override fun agora(): Instant = Instant.now()
}
