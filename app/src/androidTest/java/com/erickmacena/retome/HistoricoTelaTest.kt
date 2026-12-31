package com.erickmacena.retome

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.erickmacena.retome.domain.historico.HistoricoSessoes
import com.erickmacena.retome.domain.historico.PeriodoHistorico
import com.erickmacena.retome.domain.sessao.Sessao
import com.erickmacena.retome.ui.historico.HistoricoTela
import com.erickmacena.retome.ui.historico.HistoricoUiState
import com.erickmacena.retome.ui.theme.RetomeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class HistoricoTelaTest {
    @get:Rule
    val regra = createComposeRule()

    private val agora = Instant.parse("2025-12-20T15:00:00Z")
    private val fuso = ZoneId.of("America/Sao_Paulo")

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

    private fun estadoDados(periodo: PeriodoHistorico = PeriodoHistorico.SEMANA): HistoricoUiState.Dados {
        val sessoes =
            listOf(
                sessao("App Azul", "Meu livro", "2025-12-20T12:12:00Z", 1920),
                sessao("App Azul", "Meu livro", "2025-12-20T10:40:00Z", 1080),
                sessao("App Azul", "Meu livro", "2025-12-20T00:05:00Z", 1440),
                sessao("App Verde", "Caminhada", "2025-12-15T03:00:00Z", 1200),
            )
        return HistoricoUiState.Dados(
            periodo = periodo,
            historico = HistoricoSessoes.calcular(sessoes, periodo, agora, fuso),
            avisoLinhasInvalidas = false,
        )
    }

    private fun definirTela(
        estado: HistoricoUiState,
        onSelecionarPeriodo: (PeriodoHistorico) -> Unit = {},
        onExportar: () -> Unit = {},
        onTentarNovamente: () -> Unit = {},
        onAbrirConfiguracoes: () -> Unit = {},
        onVoltar: () -> Unit = {},
    ) {
        regra.setContent {
            RetomeTheme {
                HistoricoTela(
                    estado = estado,
                    onSelecionarPeriodo = onSelecionarPeriodo,
                    onExportar = onExportar,
                    onTentarNovamente = onTentarNovamente,
                    onAbrirConfiguracoes = onAbrirConfiguracoes,
                    onVoltar = onVoltar,
                )
            }
        }
    }

    @Test
    fun estadoCarregandoExibeIndicadorEExportarDesabilitado() {
        definirTela(HistoricoUiState.Carregando)

        regra.onNodeWithText("Histórico").assertIsDisplayed()
        regra.onNodeWithText("Carregando sessões...").assertIsDisplayed()
        regra.onNodeWithText("Exportar").assertIsDisplayed().assertIsNotEnabled()
    }

    @Test
    fun estadoVazioExibeCacoTextoBotaoEVoltaAoInicio() {
        var voltas = 0
        definirTela(HistoricoUiState.Vazio, onVoltar = { voltas++ })

        regra.onNodeWithText("Nenhuma sessão registrada ainda").assertIsDisplayed()
        regra
            .onNodeWithText("Quando você iniciar um passatempo pelo Retome, suas sessões aparecem aqui.")
            .assertIsDisplayed()
        regra.onNodeWithText("Exportar").assertIsNotEnabled()
        regra.onNodeWithText("Ir para o Início").assertIsDisplayed().performClick()
        regra.onNodeWithContentDescription("Voltar").performClick()
        assertEquals(2, voltas)
    }

    @Test
    fun estadoErroExibePainelEAcoes() {
        var tentativas = 0
        var configuracoes = 0
        definirTela(
            HistoricoUiState.ErroLeitura,
            onTentarNovamente = { tentativas++ },
            onAbrirConfiguracoes = { configuracoes++ },
        )

        regra.onNodeWithText("Não foi possível ler o arquivo de sessões").assertIsDisplayed()
        regra
            .onNodeWithText(
                "Não conseguimos abrir o sessoes.csv na pasta atual. Verifique se o arquivo existe ou escolha outra pasta.",
            ).assertIsDisplayed()
        regra.onNodeWithText("Exportar").assertIsNotEnabled()
        regra.onNodeWithText("Tentar novamente").assertIsDisplayed().performClick()
        regra.onNodeWithText("Abrir Configurações").assertIsDisplayed().performClick()
        assertEquals(1, tentativas)
        assertEquals(1, configuracoes)
    }

    @Test
    fun estadoDadosExibeResumoGruposESessoesEExporta() {
        var exportacoes = 0
        var periodoEscolhido: PeriodoHistorico? = null
        definirTela(
            estadoDados(),
            onSelecionarPeriodo = { periodoEscolhido = it },
            onExportar = { exportacoes++ },
        )

        regra
            .onNodeWithText("Exportar")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        assertEquals(1, exportacoes)
        regra.onNodeWithText("Dia").assertIsDisplayed()
        regra.onNodeWithText("Semana").assertIsDisplayed().assertIsSelected()
        regra.onNodeWithText("Mês").assertIsDisplayed()

        regra.onNodeWithText("Esta semana · 15–21 dez").assertIsDisplayed()
        regra.onNodeWithText("1 h 34 min").assertIsDisplayed()
        regra.onNodeWithText("4 sessões").assertIsDisplayed()

        regra.onNodeWithText("Por passatempo").assertIsDisplayed()
        regra.onNodeWithText("Meu livro").assertIsDisplayed()
        regra.onNodeWithText("App Azul").assertIsDisplayed()
        regra.onNodeWithText("1 h 14 min").assertIsDisplayed()
        regra.onNodeWithText("Caminhada").assertIsDisplayed()
        regra.onNodeWithText("App Verde").assertIsDisplayed()
        regra.onNodeWithText("20 min").assertIsDisplayed()

        regra.onNodeWithText("Sessões").assertIsDisplayed()
        regra.onNodeWithText("Hoje, 20 dez").assertIsDisplayed()
        regra.onNodeWithText("Ontem, 19 dez").assertIsDisplayed()
        regra.onNodeWithText("09:12 · Meu livro — 32 min").assertIsDisplayed()
        regra.onNodeWithText("21:05 · Meu livro — 24 min").assertIsDisplayed()
        regra.onNodeWithText("15 dez").assertIsDisplayed()
        regra.onNodeWithText("00:00 · Caminhada — 20 min").assertIsDisplayed()

        regra.onNodeWithText("Dia").performClick()
        assertEquals(PeriodoHistorico.DIA, periodoEscolhido)
    }

    @Test
    fun estadoDadosDiaFiltraSessoesDoDiaAtual() {
        definirTela(estadoDados(PeriodoHistorico.DIA))

        regra.onNodeWithText("Dia").assertIsSelected()
        regra.onNodeWithText("Semana").assertIsNotSelected()
        regra.onNodeWithText("Hoje · 20 dez").assertIsDisplayed()
        regra.onNodeWithText("2 sessões").assertIsDisplayed()
        regra.onAllNodesWithText("50 min").assertCountEquals(2)
        regra.onNodeWithText("09:12 · Meu livro — 32 min").assertIsDisplayed()
        regra.onNodeWithText("07:40 · Meu livro — 18 min").assertIsDisplayed()
        regra.onNodeWithText("21:05 · Meu livro — 24 min").assertDoesNotExist()
        regra.onNodeWithText("Caminhada").assertDoesNotExist()
    }

    @Test
    fun estadoDadosComPeriodoSemSessoesInformaAusencia() {
        val sessaoNovembro = sessao("App Azul", "Meu livro", "2025-12-01T02:00:00Z", 1200)
        val estado =
            estadoDados().copy(
                periodo = PeriodoHistorico.MES,
                historico = HistoricoSessoes.calcular(listOf(sessaoNovembro), PeriodoHistorico.MES, agora, fuso),
            )
        definirTela(estado)

        regra.onNodeWithText("Este mês · dezembro").assertIsDisplayed()
        regra.onNodeWithText("Nenhuma sessão neste período.").assertIsDisplayed()
        regra.onNodeWithText("Por passatempo").assertDoesNotExist()
    }

    @Test
    fun estadoDadosExibeAvisoDeLinhasInvalidasEErroDeExportacao() {
        definirTela(
            estadoDados().copy(
                avisoLinhasInvalidas = true,
                erroExportacao = true,
            ),
        )

        regra.onNodeWithText("Algumas linhas foram ignoradas").assertIsDisplayed()
        regra.onNodeWithText("Não foi possível exportar o sessoes.csv").assertIsDisplayed()
        regra.onNodeWithText("Meu livro").assertIsDisplayed()
    }

    @Test
    fun acoesDeVoltarETentarNovamenteSaoAcessiveis() {
        var voltas = 0
        definirTela(HistoricoUiState.Vazio, onVoltar = { voltas++ })
        regra.onNodeWithContentDescription("Voltar").assertIsDisplayed().performClick()
        assertEquals(1, voltas)
    }
}
