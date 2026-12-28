package com.erickmacena.retome.domain.historico

import com.erickmacena.retome.domain.sessao.Sessao
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class HistoricoSessoesTest {
    private val fuso = ZoneId.of("America/Sao_Paulo")
    private val agora = Instant.parse("2025-12-20T15:00:00Z")

    private fun sessao(
        aplicativo: String,
        atividade: String,
        inicio: String,
        duracaoSegundos: Int,
    ): Sessao {
        val inicioInstant = Instant.parse(inicio)
        return Sessao(
            aplicativo = aplicativo,
            atividade = atividade,
            inicio = inicioInstant,
            fim = inicioInstant.plusSeconds(duracaoSegundos.toLong()),
            duracaoSegundos = duracaoSegundos,
        )
    }

    private fun sessoes(): List<Sessao> =
        listOf(
            sessao("App Azul", "Meu livro", "2025-12-20T12:12:00Z", 1920),
            sessao("App Azul", "Meu livro", "2025-12-20T10:40:00Z", 1080),
            sessao("App Azul", "Meu livro", "2025-12-20T00:05:00Z", 1440),
            sessao("App Azul", "", "2025-12-20T01:00:00Z", 600),
            sessao("App Azul", "Caminhada", "2025-12-15T00:30:00Z", 900),
            sessao("App Verde", "", "2025-12-15T03:00:00Z", 1200),
            sessao("App Verde", "Caminhada", "2025-12-22T02:59:00Z", 660),
            sessao("App Verde", "Caminhada", "2025-12-22T03:00:00Z", 720),
            sessao("App Azul", "Caminhada", "2025-12-01T02:00:00Z", 300),
            sessao("App Azul", "Meu livro", "2025-12-01T03:00:00Z", 480),
            sessao("App Azul", "Meu livro", "2026-01-01T02:00:00Z", 540),
            sessao("App Azul", "Meu livro", "2026-01-01T03:00:00Z", 600),
        )

    @Test
    fun `filtra dia atual no fuso local`() {
        val filtradas = HistoricoSessoes.filtrarPeriodo(sessoes(), PeriodoHistorico.DIA, agora, fuso)
        assertEquals(listOf(1920, 1080), filtradas.map { it.duracaoSegundos })
    }

    @Test
    fun `filtra semana de segunda a domingo no fuso local`() {
        val filtradas = HistoricoSessoes.filtrarPeriodo(sessoes(), PeriodoHistorico.SEMANA, agora, fuso)
        assertEquals(listOf(1920, 1080, 1440, 600, 1200, 660), filtradas.map { it.duracaoSegundos })
    }

    @Test
    fun `filtra mes atual no fuso local incluindo viradas de dia`() {
        val filtradas = HistoricoSessoes.filtrarPeriodo(sessoes(), PeriodoHistorico.MES, agora, fuso)
        assertEquals(
            listOf(1920, 1080, 1440, 600, 900, 1200, 660, 720, 480, 540),
            filtradas.map { it.duracaoSegundos },
        )
    }

    @Test
    fun `resumo agrupa por nomes gravados e ordena dias e sessoes`() {
        val historico = HistoricoSessoes.calcular(sessoes(), PeriodoHistorico.SEMANA, agora, fuso)
        assertEquals(6900L, historico.resumo.totalSegundos)
        assertEquals(6, historico.resumo.quantidadeSessoes)
        assertEquals("Esta semana · 15–21 dez", historico.resumo.rotulo)
        assertEquals("1 h 55 min", historico.resumo.totalFormatado)

        assertEquals(
            listOf("Meu livro", "App Verde", "Caminhada", "App Azul"),
            historico.grupos.map { it.nomeExibido },
        )
        assertEquals(
            listOf("App Azul", null, "App Verde", null),
            historico.grupos.map { it.nomeAppSecundario },
        )
        assertEquals(listOf(4440L, 1200L, 660L, 600L), historico.grupos.map { it.totalSegundos })
        assertEquals(listOf(3, 1, 1, 1), historico.grupos.map { it.quantidadeSessoes })
        assertEquals("1 h 14 min", historico.grupos.first().totalFormatado)

        assertEquals(
            listOf("21 dez", "Hoje, 20 dez", "Ontem, 19 dez", "15 dez"),
            historico.dias.map { it.rotulo },
        )
        assertEquals(listOf("09:12", "07:40"), historico.dias[1].sessoes.map { it.horaFormatada })
        assertEquals(listOf("32 min", "18 min"), historico.dias[1].sessoes.map { it.duracaoFormatada })
        assertEquals(
            listOf("22:00", "21:05"),
            historico.dias[2].sessoes.map { it.horaFormatada },
        )
    }

    @Test
    fun `agrupa dois passatempos do mesmo app com o mesmo nome`() {
        val lista =
            listOf(
                sessao("App Azul", "Meu livro", "2025-12-20T12:12:00Z", 1200),
                sessao("App Azul", "Meu livro", "2025-12-20T10:40:00Z", 1800),
            )
        val historico = HistoricoSessoes.calcular(lista, PeriodoHistorico.DIA, agora, fuso)
        assertEquals(1, historico.grupos.size)
        assertEquals(3000L, historico.grupos.single().totalSegundos)
        assertEquals(2, historico.grupos.single().quantidadeSessoes)
        assertEquals("App Azul", historico.grupos.single().nomeAppSecundario)
    }

    @Test
    fun `periodo sem sessoes retorna resumo zerado e listas vazias`() {
        val historico =
            HistoricoSessoes.calcular(emptyList(), PeriodoHistorico.DIA, agora, fuso)
        assertEquals("0 min", historico.resumo.totalFormatado)
        assertEquals(0, historico.resumo.quantidadeSessoes)
        assertTrue(historico.grupos.isEmpty())
        assertTrue(historico.dias.isEmpty())
    }

    @Test
    fun `rotulos dos periodos correntes e viradas de semana`() {
        assertEquals(
            "Hoje · 20 dez",
            HistoricoSessoes.calcular(emptyList(), PeriodoHistorico.DIA, agora, fuso).resumo.rotulo,
        )
        assertEquals(
            "Este mês · dezembro",
            HistoricoSessoes.calcular(emptyList(), PeriodoHistorico.MES, agora, fuso).resumo.rotulo,
        )
        val outubro = Instant.parse("2025-10-01T15:00:00Z")
        assertEquals(
            "Esta semana · 29 set–5 out",
            HistoricoSessoes.calcular(emptyList(), PeriodoHistorico.SEMANA, outubro, fuso).resumo.rotulo,
        )
        val viradaAno = Instant.parse("2025-12-31T15:00:00Z")
        assertEquals(
            "Esta semana · 29 dez 2025–4 jan 2026",
            HistoricoSessoes.calcular(emptyList(), PeriodoHistorico.SEMANA, viradaAno, fuso).resumo.rotulo,
        )
    }

    @Test
    fun `rotulo de dia distingue hoje ontem e outro ano`() {
        val hoje = LocalDate.of(2025, 12, 20)
        assertEquals("Hoje, 20 dez", RotulosPeriodo.rotuloDia(hoje, hoje))
        assertEquals("Ontem, 19 dez", RotulosPeriodo.rotuloDia(LocalDate.of(2025, 12, 19), hoje))
        assertEquals("18 dez", RotulosPeriodo.rotuloDia(LocalDate.of(2025, 12, 18), hoje))
        assertEquals("31 dez 2024", RotulosPeriodo.rotuloDia(LocalDate.of(2024, 12, 31), hoje))
    }

    @Test
    fun `formata duracao arredondando para baixo em minutos inteiros`() {
        assertEquals("0 min", HistoricoSessoes.formatarDuracao(0))
        assertEquals("0 min", HistoricoSessoes.formatarDuracao(59))
        assertEquals("1 min", HistoricoSessoes.formatarDuracao(60))
        assertEquals("1 min", HistoricoSessoes.formatarDuracao(119))
        assertEquals("59 min", HistoricoSessoes.formatarDuracao(3599))
        assertEquals("1 h 0 min", HistoricoSessoes.formatarDuracao(3600))
        assertEquals("2 h 10 min", HistoricoSessoes.formatarDuracao(7800))
        assertEquals("0 min", HistoricoSessoes.formatarDuracao(-60))
    }

    @Test
    fun `mesmo instante em fusos diferentes muda o dia e o periodo`() {
        val sessao = sessao("App Azul", "", "2025-12-20T02:00:00Z", 1200)
        val emSaoPaulo =
            HistoricoSessoes.calcular(listOf(sessao), PeriodoHistorico.DIA, agora, fuso)
        val emUtc =
            HistoricoSessoes.calcular(listOf(sessao), PeriodoHistorico.DIA, agora, ZoneId.of("UTC"))
        assertEquals(0, emSaoPaulo.resumo.quantidadeSessoes)
        assertEquals(1, emUtc.resumo.quantidadeSessoes)
        assertEquals(
            "02:00",
            emUtc.dias
                .single()
                .sessoes
                .single()
                .horaFormatada,
        )
    }

    @Test
    fun `agrupamento usa nome do app quando nome personalizado esta vazio`() {
        val lista = listOf(sessao("App Azul", "", "2025-12-20T12:12:00Z", 1200))
        val grupo = HistoricoSessoes.calcular(lista, PeriodoHistorico.DIA, agora, fuso).grupos.single()
        assertEquals("App Azul", grupo.nomeExibido)
        assertNull(grupo.nomeAppSecundario)
    }
}
