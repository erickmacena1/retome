package com.erickmacena.retome.domain.sessao

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class RegrasSessaoTest {
    private val inicio = Instant.parse("2026-12-22T15:00:00.000Z")

    private fun snapshot(
        intervalo: Int = 15,
        customName: String? = "Meu livro",
    ) = SessaoEmAndamento(
        inicio = inicio,
        targetPackage = "com.exemplo.app",
        appLabel = "Nome do app",
        customName = customName,
        intervaloMinutos = intervalo,
    )

    @Test
    fun `duracao usa segundos inteiros arredondados para baixo`() {
        assertEquals(0L, RegrasSessao.duracaoSegundos(inicio, inicio.plusMillis(999)))
        assertEquals(1L, RegrasSessao.duracaoSegundos(inicio, inicio.plusMillis(1000)))
        assertEquals(59L, RegrasSessao.duracaoSegundos(inicio, inicio.plusSeconds(59).plusMillis(999)))
        assertEquals(60L, RegrasSessao.duracaoSegundos(inicio, inicio.plusSeconds(60)))
        assertEquals(0L, RegrasSessao.duracaoSegundos(inicio, inicio.minusSeconds(5)))
    }

    @Test
    fun `minutos sao arredondados para baixo`() {
        assertEquals(0, RegrasSessao.minutosInteiros(0))
        assertEquals(0, RegrasSessao.minutosInteiros(59))
        assertEquals(1, RegrasSessao.minutosInteiros(60))
        assertEquals(1, RegrasSessao.minutosInteiros(119))
        assertEquals(2, RegrasSessao.minutosInteiros(120))
        assertEquals(5, RegrasSessao.minutosInteiros(359))
    }

    @Test
    fun `apenas sessoes com pelo menos 60 segundos sao registraveis`() {
        assertFalse(RegrasSessao.registravel(0))
        assertFalse(RegrasSessao.registravel(59))
        assertTrue(RegrasSessao.registravel(60))
        assertTrue(RegrasSessao.registravel(3600))
    }

    @Test
    fun `blocos concluidos usam os multiplos do intervalo salvo`() {
        assertEquals(0, RegrasSessao.blocosConcluidos(299, 5))
        assertEquals(1, RegrasSessao.blocosConcluidos(300, 5))
        assertEquals(1, RegrasSessao.blocosConcluidos(599, 5))
        assertEquals(2, RegrasSessao.blocosConcluidos(600, 5))
        assertEquals(0, RegrasSessao.blocosConcluidos(300, 15))
        assertEquals(1, RegrasSessao.blocosConcluidos(900, 15))
        assertEquals(0, RegrasSessao.blocosConcluidos(900, 0))
    }

    @Test
    fun `sessao registrada usa o snapshot de aplicativo e nome personalizado`() {
        val fim = inicio.plusSeconds(90)
        val sessao = RegrasSessao.paraSessao(snapshot(customName = "  Meu livro  "), fim)

        assertEquals("Nome do app", sessao.aplicativo)
        assertEquals("Meu livro", sessao.atividade)
        assertEquals(inicio, sessao.inicio)
        assertEquals(fim, sessao.fim)
        assertEquals(90, sessao.duracaoSegundos)
        assertTrue(sessao.possuiNomePersonalizado)
    }

    @Test
    fun `sessao sem nome personalizado grava atividade vazia`() {
        val sessao = RegrasSessao.paraSessao(snapshot(customName = null), inicio.plusSeconds(61))
        assertEquals("", sessao.atividade)
        assertEquals("Nome do app", sessao.nomeExibido)
        assertEquals(61, sessao.duracaoSegundos)

        val nomeEmBranco = RegrasSessao.paraSessao(snapshot(customName = "   "), inicio.plusSeconds(61))
        assertEquals("", nomeEmBranco.atividade)
    }
}
