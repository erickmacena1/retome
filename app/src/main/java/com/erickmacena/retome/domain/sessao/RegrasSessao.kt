package com.erickmacena.retome.domain.sessao

import java.time.Duration
import java.time.Instant

object RegrasSessao {
    const val DURACAO_MINIMA_SEGUNDOS: Long = 60L
    private const val SEGUNDOS_POR_MINUTO = 60L
    private const val MILISSEGUNDOS_POR_SEGUNDO = 1000L

    fun duracaoSegundos(
        inicio: Instant,
        fim: Instant,
    ): Long {
        val milissegundos = Duration.between(inicio, fim).toMillis()
        return if (milissegundos <= 0L) 0L else milissegundos / MILISSEGUNDOS_POR_SEGUNDO
    }

    fun minutosInteiros(duracaoSegundos: Long): Int =
        if (duracaoSegundos <= 0L) 0 else (duracaoSegundos / SEGUNDOS_POR_MINUTO).toInt()

    fun registravel(duracaoSegundos: Long): Boolean = duracaoSegundos >= DURACAO_MINIMA_SEGUNDOS

    fun blocosConcluidos(
        duracaoSegundos: Long,
        intervaloMinutos: Int,
    ): Int {
        if (intervaloMinutos <= 0) return 0
        return minutosInteiros(duracaoSegundos) / intervaloMinutos
    }

    fun paraSessao(
        snapshot: SessaoEmAndamento,
        fim: Instant,
    ): Sessao {
        val duracao = duracaoSegundos(snapshot.inicio, fim)
        return Sessao(
            aplicativo = snapshot.appLabel,
            atividade = snapshot.customName?.trim().orEmpty(),
            inicio = snapshot.inicio,
            fim = fim,
            duracaoSegundos = duracao.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        )
    }
}
