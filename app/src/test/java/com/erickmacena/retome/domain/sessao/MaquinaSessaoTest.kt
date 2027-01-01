package com.erickmacena.retome.domain.sessao

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

class MaquinaSessaoTest {
    private val inicio = Instant.parse("2026-12-22T15:00:00.000Z")

    private fun snapshot(
        pacote: String = "com.exemplo.app",
        intervalo: Int = 5,
    ) = SessaoEmAndamento(
        inicio = inicio,
        targetPackage = pacote,
        appLabel = "Nome do app",
        customName = "Meu livro",
        intervaloMinutos = intervalo,
    )

    private fun tick(
        maquina: MaquinaSessao,
        segundos: Long,
        pacote: String? = maquinaPacote,
        acesso: Boolean = true,
        telaDesligada: Boolean = false,
    ): ResultadoTickSessao =
        maquina.tick(
            agora = inicio.plusSeconds(segundos),
            acessoUsoConcedido = acesso,
            pacoteEmPrimeiroPlano = pacote,
            telaDesligada = telaDesligada,
        )

    private val maquinaPacote = "com.exemplo.app"

    @Test
    fun `atualiza o minuto completo e mantem zero no primeiro minuto`() {
        val maquina = MaquinaSessao(snapshot())

        val primeiro = maquina.tick(inicio, true, maquinaPacote, false)
        assertTrue(primeiro.eventos.isEmpty())
        assertNull(primeiro.encerramento)

        assertTrue(tick(maquina, 59).eventos.isEmpty())
        assertEquals(
            listOf(EventoSessao.MinutoAtualizado(1)),
            tick(maquina, 60).eventos,
        )
        assertTrue(tick(maquina, 119).eventos.isEmpty())
        assertEquals(
            listOf(EventoSessao.MinutoAtualizado(2)),
            tick(maquina, 120).eventos,
        )
    }

    @Test
    fun `emite bloco nos multiplos do intervalo salvo no inicio`() {
        val maquina = MaquinaSessao(snapshot(intervalo = 5))

        assertTrue(tick(maquina, 299).eventos.none { it is EventoSessao.BlocoConcluido })
        val cinco = tick(maquina, 300).eventos
        assertEquals(listOf(EventoSessao.MinutoAtualizado(5), EventoSessao.BlocoConcluido(5, 1)), cinco)
        assertTrue(tick(maquina, 599).eventos.none { it is EventoSessao.BlocoConcluido })
        val dez = tick(maquina, 600).eventos
        assertEquals(listOf(EventoSessao.MinutoAtualizado(10), EventoSessao.BlocoConcluido(5, 2)), dez)
    }

    @Test
    fun `intervalo de 15 minutos nao emite bloco de 5`() {
        val maquina = MaquinaSessao(snapshot(intervalo = 15))
        assertTrue(tick(maquina, 300).eventos.none { it is EventoSessao.BlocoConcluido })
        assertEquals(
            listOf(EventoSessao.MinutoAtualizado(15), EventoSessao.BlocoConcluido(15, 1)),
            tick(maquina, 900).eventos,
        )
    }

    @Test
    fun `encerra ao sair do pacote alvo depois de alcanca-lo`() {
        val maquina = MaquinaSessao(snapshot())
        assertNull(tick(maquina, 0, pacote = "com.erickmacena.retome").encerramento)
        assertNull(tick(maquina, 2, pacote = maquinaPacote).encerramento)

        val resultado = tick(maquina, 65, pacote = "com.android.launcher3")
        val encerramento = resultado.encerramento
        assertEquals(MotivoEncerramento.SAIU_DO_APP, encerramento?.motivo)
        assertEquals(inicio.plusSeconds(65), encerramento?.fim)
        assertEquals(65L, encerramento?.duracaoSegundos)
    }

    @Test
    fun `encerra ao voltar para a tela inicial ou abrir outro app`() {
        for (pacote in listOf("com.android.launcher3", "com.outro.app")) {
            val maquina = MaquinaSessao(snapshot())
            tick(maquina, 0, pacote = maquinaPacote)
            val resultado = tick(maquina, 30, pacote = pacote)
            assertEquals(MotivoEncerramento.SAIU_DO_APP, resultado.encerramento?.motivo)
            assertEquals(30L, resultado.encerramento?.duracaoSegundos)
        }
    }

    @Test
    fun `alvo detectado e saida entre leituras encerra ao sair`() {
        val maquina = MaquinaSessao(snapshot())
        val resultado =
            maquina.tick(
                agora = inicio.plusSeconds(30),
                acessoUsoConcedido = true,
                pacoteEmPrimeiroPlano = "com.android.launcher3",
                telaDesligada = false,
                alvoDetectado = true,
            )
        assertEquals(MotivoEncerramento.SAIU_DO_APP, resultado.encerramento?.motivo)
        assertEquals(inicio.plusSeconds(30), resultado.encerramento?.fim)
        assertEquals(30L, resultado.encerramento?.duracaoSegundos)
    }

    @Test
    fun `encerra ao bloquear a tela mesmo antes de alcancar o app`() {
        val maquina = MaquinaSessao(snapshot())
        val resultado = tick(maquina, 10, pacote = maquinaPacote, telaDesligada = true)
        assertEquals(MotivoEncerramento.TELA_DESLIGADA, resultado.encerramento?.motivo)
        assertEquals(inicio.plusSeconds(10), resultado.encerramento?.fim)
    }

    @Test
    fun `revogacao do acesso ao uso usa o ultimo instante valido`() {
        val maquina = MaquinaSessao(snapshot())
        tick(maquina, 0, pacote = maquinaPacote)
        tick(maquina, 30, pacote = maquinaPacote)

        val revogado = tick(maquina, 45, acesso = false, pacote = null)
        assertEquals(MotivoEncerramento.ACESSO_USO_REVOGADO, revogado.encerramento?.motivo)
        assertEquals(inicio.plusSeconds(30), revogado.encerramento?.fim)
        assertEquals(30L, revogado.encerramento?.duracaoSegundos)
    }

    @Test
    fun `revogacao imediata resulta em duracao zero`() {
        val maquina = MaquinaSessao(snapshot())
        val resultado = tick(maquina, 5, acesso = false, pacote = null)
        assertEquals(MotivoEncerramento.ACESSO_USO_REVOGADO, resultado.encerramento?.motivo)
        assertEquals(inicio, resultado.encerramento?.fim)
        assertEquals(0L, resultado.encerramento?.duracaoSegundos)
    }

    @Test
    fun `espera o app alvo dentro da tolerancia e encerra se ele nao aparece`() {
        val maquina = MaquinaSessao(snapshot(), tempoMaximoAlcance = Duration.ofSeconds(10))
        assertNull(tick(maquina, 5, pacote = "com.erickmacena.retome").encerramento)
        val resultado = tick(maquina, 10, pacote = "com.erickmacena.retome")
        assertEquals(MotivoEncerramento.ABERTURA_NAO_CONFIRMADA, resultado.encerramento?.motivo)
    }

    @Test
    fun `eventos posteriores ao encerramento sao ignorados`() {
        val maquina = MaquinaSessao(snapshot())
        tick(maquina, 0, pacote = maquinaPacote)
        val primeiro = tick(maquina, 30, pacote = "com.android.launcher3")
        assertTrue(primeiro.encerramento != null)
        val depois = tick(maquina, 40, pacote = maquinaPacote)
        assertTrue(depois.eventos.isEmpty())
        assertNull(depois.encerramento)
    }

    @Test
    fun `dois passatempos do mesmo pacote monitoram o pacote capturado`() {
        val maquina = MaquinaSessao(snapshot(pacote = "com.exemplo.app"))
        tick(maquina, 0, pacote = "com.exemplo.app")
        assertNull(tick(maquina, 20, pacote = "com.exemplo.app").encerramento)
        assertEquals(
            MotivoEncerramento.SAIU_DO_APP,
            tick(maquina, 21, pacote = "com.outro.exemplo").encerramento?.motivo,
        )
    }
}
