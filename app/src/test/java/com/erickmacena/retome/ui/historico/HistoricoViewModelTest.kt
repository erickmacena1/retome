package com.erickmacena.retome.ui.historico

import com.erickmacena.retome.data.sessao.ResultadoLeituraSessoes
import com.erickmacena.retome.domain.historico.PeriodoHistorico
import com.erickmacena.retome.domain.sessao.Sessao
import com.erickmacena.retome.fakes.FakeSessaoRepository
import com.erickmacena.retome.fakes.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class HistoricoViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val agora = Instant.parse("2025-12-20T15:00:00Z")
    private val fuso = ZoneId.of("America/Sao_Paulo")

    private fun sessao(
        inicio: String = "2025-12-20T12:12:00Z",
        duracao: Int = 1920,
    ): Sessao {
        val inicioInstant = Instant.parse(inicio)
        return Sessao(
            aplicativo = "App Azul",
            atividade = "Meu livro",
            inicio = inicioInstant,
            fim = inicioInstant.plusSeconds(duracao.toLong()),
            duracaoSegundos = duracao,
        )
    }

    private fun criar(repositorio: FakeSessaoRepository): HistoricoViewModel =
        HistoricoViewModel(repositorio = repositorio, agora = { agora }, fuso = fuso)

    @Test
    fun `inicia em carregando e termina vazio quando nao ha sessoes`() {
        val repositorio = FakeSessaoRepository(resultadoLeitura = ResultadoLeituraSessoes.Sucesso(emptyList(), 0))
        val viewModel = criar(repositorio)

        assertEquals(HistoricoUiState.Vazio, viewModel.estado.value)
        assertEquals(1, repositorio.leituras)
    }

    @Test
    fun `com sessoes inicia em dados no periodo dia`() {
        val repositorio =
            FakeSessaoRepository(
                resultadoLeitura = ResultadoLeituraSessoes.Sucesso(listOf(sessao()), 0),
            )
        val viewModel = criar(repositorio)

        val estado = viewModel.estado.value as HistoricoUiState.Dados
        assertEquals(PeriodoHistorico.DIA, estado.periodo)
        assertEquals(1, estado.historico.resumo.quantidadeSessoes)
        assertEquals("32 min", estado.historico.resumo.totalFormatado)
        assertFalse(estado.avisoLinhasInvalidas)
    }

    @Test
    fun `alternar periodo recalcula sem reler o csv`() {
        val repositorio =
            FakeSessaoRepository(
                resultadoLeitura =
                    ResultadoLeituraSessoes.Sucesso(
                        listOf(
                            sessao(inicio = "2025-12-20T12:12:00Z", duracao = 1920),
                            sessao(inicio = "2025-12-20T00:05:00Z", duracao = 1440),
                        ),
                        0,
                    ),
            )
        val viewModel = criar(repositorio)

        val diario = viewModel.estado.value as HistoricoUiState.Dados
        assertEquals(PeriodoHistorico.DIA, diario.periodo)
        assertEquals("32 min", diario.historico.resumo.totalFormatado)
        assertEquals(1, diario.historico.resumo.quantidadeSessoes)
        assertEquals(1, repositorio.leituras)

        viewModel.selecionarPeriodo(PeriodoHistorico.SEMANA)
        val semanal = viewModel.estado.value as HistoricoUiState.Dados
        assertEquals(PeriodoHistorico.SEMANA, semanal.periodo)
        assertEquals("56 min", semanal.historico.resumo.totalFormatado)
        assertEquals(2, semanal.historico.resumo.quantidadeSessoes)
        assertEquals(1, repositorio.leituras)

        viewModel.selecionarPeriodo(PeriodoHistorico.MES)
        val mensal = viewModel.estado.value as HistoricoUiState.Dados
        assertEquals(PeriodoHistorico.MES, mensal.periodo)
        assertEquals(1, repositorio.leituras)

        viewModel.selecionarPeriodo(PeriodoHistorico.DIA)
        val diarioNovamente = viewModel.estado.value as HistoricoUiState.Dados
        assertEquals(PeriodoHistorico.DIA, diarioNovamente.periodo)
        assertEquals(1, repositorio.leituras)
    }

    @Test
    fun `selecionar o mesmo periodo nao altera o estado`() {
        val repositorio =
            FakeSessaoRepository(
                resultadoLeitura = ResultadoLeituraSessoes.Sucesso(listOf(sessao()), 0),
            )
        val viewModel = criar(repositorio)
        val antes = viewModel.estado.value
        viewModel.selecionarPeriodo(PeriodoHistorico.DIA)
        assertEquals(antes, viewModel.estado.value)
        assertEquals(1, repositorio.leituras)
    }

    @Test
    fun `erro de leitura seguido de tentar novamente`() {
        val repositorio = FakeSessaoRepository(resultadoLeitura = ResultadoLeituraSessoes.Erro)
        val viewModel = criar(repositorio)
        assertEquals(HistoricoUiState.ErroLeitura, viewModel.estado.value)

        repositorio.resultadoLeitura = ResultadoLeituraSessoes.Sucesso(listOf(sessao()), 0)
        viewModel.tentarNovamente()

        assertEquals(2, repositorio.leituras)
        assertTrue(viewModel.estado.value is HistoricoUiState.Dados)
    }

    @Test
    fun `retomar relê csv e preserva periodo selecionado`() {
        val repositorio = FakeSessaoRepository(resultadoLeitura = ResultadoLeituraSessoes.Sucesso(emptyList(), 0))
        val viewModel = criar(repositorio)
        assertEquals(HistoricoUiState.Vazio, viewModel.estado.value)

        viewModel.selecionarPeriodo(PeriodoHistorico.SEMANA)
        repositorio.resultadoLeitura = ResultadoLeituraSessoes.Sucesso(listOf(sessao()), 0)
        viewModel.aoRetomar()

        val estado = viewModel.estado.value as HistoricoUiState.Dados
        assertEquals(PeriodoHistorico.SEMANA, estado.periodo)
        assertEquals(2, repositorio.leituras)
    }

    @Test
    fun `retomar apos erro tenta ler novamente`() {
        val repositorio = FakeSessaoRepository(resultadoLeitura = ResultadoLeituraSessoes.Erro)
        val viewModel = criar(repositorio)
        assertEquals(HistoricoUiState.ErroLeitura, viewModel.estado.value)

        repositorio.resultadoLeitura = ResultadoLeituraSessoes.Sucesso(emptyList(), 0)
        viewModel.aoRetomar()

        assertEquals(HistoricoUiState.Vazio, viewModel.estado.value)
        assertEquals(2, repositorio.leituras)
    }

    @Test
    fun `linhas invalidas acionam aviso nao bloqueante`() {
        val repositorio =
            FakeSessaoRepository(
                resultadoLeitura = ResultadoLeituraSessoes.Sucesso(listOf(sessao()), 2),
            )
        val viewModel = criar(repositorio)
        val estado = viewModel.estado.value as HistoricoUiState.Dados
        assertTrue(estado.avisoLinhasInvalidas)
        assertEquals(1, estado.historico.resumo.quantidadeSessoes)
    }

    @Test
    fun `registra e limpa erro de exportacao apenas com dados`() {
        val repositorio =
            FakeSessaoRepository(
                resultadoLeitura = ResultadoLeituraSessoes.Sucesso(listOf(sessao()), 0),
            )
        val viewModel = criar(repositorio)

        viewModel.registrarErroExportacao()
        assertTrue((viewModel.estado.value as HistoricoUiState.Dados).erroExportacao)
        viewModel.limparErroExportacao()
        assertFalse((viewModel.estado.value as HistoricoUiState.Dados).erroExportacao)
    }

    @Test
    fun `registrar erro de exportacao em vazio nao altera estado`() {
        val repositorio = FakeSessaoRepository(resultadoLeitura = ResultadoLeituraSessoes.Sucesso(emptyList(), 0))
        val viewModel = criar(repositorio)
        viewModel.registrarErroExportacao()
        viewModel.limparErroExportacao()
        assertEquals(HistoricoUiState.Vazio, viewModel.estado.value)
    }
}
