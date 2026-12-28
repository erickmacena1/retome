package com.erickmacena.retome.ui.configuracoes

import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.data.sessao.ResultadoOperacaoPasta
import com.erickmacena.retome.fakes.FakePreferenciasRepository
import com.erickmacena.retome.fakes.FakeSessaoRepository
import com.erickmacena.retome.fakes.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PastaCsvViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val uriInterna = "content://provedor-sintetico/arvore/downloads-retome"
    private val uriOutra = "content://provedor-sintetico/arvore/outra"

    private class Ambiente(
        val prefs: FakePreferenciasRepository,
        val repositorio: FakeSessaoRepository,
        val viewModel: PastaCsvViewModel,
    )

    private fun criar(uriInicial: String? = null): Ambiente {
        val prefs = FakePreferenciasRepository(Preferencias(pastaCsvUri = uriInicial))
        val repositorio = FakeSessaoRepository(preferencias = prefs)
        val viewModel =
            PastaCsvViewModel(
                preferenciasRepository = prefs,
                repositorio = repositorio,
                rotuloPasta = { uri ->
                    when {
                        uri == null -> null
                        uri.contains("downloads-retome") -> "Downloads/Retome"
                        else -> "Outra pasta"
                    }
                },
            )
        return Ambiente(prefs, repositorio, viewModel)
    }

    @Test
    fun `inicia com armazenamento interno quando nao ha pasta configurada`() {
        val ambiente = criar()
        val estado = ambiente.viewModel.estado.value
        assertNull(estado.uri)
        assertNull(estado.rotulo)
        assertFalse(estado.conflito)
        assertFalse(estado.erro)
    }

    @Test
    fun `cancelar seletor nao altera estado nem chama repositorio`() {
        val ambiente = criar(uriInicial = uriOutra)
        ambiente.viewModel.aoSelecionarPasta(null)

        assertTrue(ambiente.repositorio.selecoes.isEmpty())
        val estado = ambiente.viewModel.estado.value
        assertEquals(uriOutra, estado.uri)
        assertEquals("Outra pasta", estado.rotulo)
        assertFalse(estado.erro)
    }

    @Test
    fun `pasta sem conflito atualiza uri rotulo e preferencia`() {
        val ambiente = criar()
        ambiente.viewModel.aoSelecionarPasta(uriInterna)

        assertEquals(listOf(uriInterna), ambiente.repositorio.selecoes)
        val estado = ambiente.viewModel.estado.value
        assertEquals(uriInterna, estado.uri)
        assertEquals("Downloads/Retome", estado.rotulo)
        assertFalse(estado.conflito)
        assertFalse(estado.erro)
        assertEquals(uriInterna, ambiente.prefs.atual.pastaCsvUri)
    }

    @Test
    fun `conflito abre dialogo e cancelar mantem a pasta atual`() {
        val ambiente = criar(uriInicial = uriOutra)
        ambiente.repositorio.resultadoSelecao = ResultadoOperacaoPasta.CONFLITO

        ambiente.viewModel.aoSelecionarPasta(uriInterna)

        assertTrue(ambiente.viewModel.estado.value.conflito)
        assertEquals(uriInterna, ambiente.viewModel.estado.value.conflitoUri)
        assertEquals(uriOutra, ambiente.viewModel.estado.value.uri)
        assertEquals(uriOutra, ambiente.prefs.atual.pastaCsvUri)

        ambiente.viewModel.cancelarConflito()
        assertFalse(ambiente.viewModel.estado.value.conflito)
        assertEquals(uriOutra, ambiente.viewModel.estado.value.uri)
        assertTrue(ambiente.repositorio.substituicoes.isEmpty())
    }

    @Test
    fun `confirmar substituicao atualiza pasta e rotulo`() {
        val ambiente = criar(uriInicial = uriOutra)
        ambiente.repositorio.resultadoSelecao = ResultadoOperacaoPasta.CONFLITO
        ambiente.viewModel.aoSelecionarPasta(uriInterna)

        ambiente.viewModel.confirmarSubstituicao()

        assertEquals(listOf(uriInterna), ambiente.repositorio.substituicoes)
        val estado = ambiente.viewModel.estado.value
        assertFalse(estado.conflito)
        assertEquals(uriInterna, estado.uri)
        assertEquals("Downloads/Retome", estado.rotulo)
        assertFalse(estado.erro)
        assertEquals(uriInterna, ambiente.prefs.atual.pastaCsvUri)
    }

    @Test
    fun `falha na selecao mantem pasta e marca erro inline`() {
        val ambiente = criar(uriInicial = uriOutra)
        ambiente.repositorio.resultadoSelecao = ResultadoOperacaoPasta.ERRO

        ambiente.viewModel.aoSelecionarPasta(uriInterna)

        val estado = ambiente.viewModel.estado.value
        assertTrue(estado.erro)
        assertFalse(estado.conflito)
        assertEquals(uriOutra, estado.uri)
        assertEquals(uriOutra, ambiente.prefs.atual.pastaCsvUri)

        ambiente.repositorio.resultadoSelecao = ResultadoOperacaoPasta.SUCESSO
        ambiente.viewModel.aoSelecionarPasta(uriInterna)
        assertFalse(ambiente.viewModel.estado.value.erro)
    }

    @Test
    fun `falha na substituicao mostra erro e mantem a pasta anterior`() {
        val ambiente = criar(uriInicial = uriOutra)
        ambiente.repositorio.resultadoSelecao = ResultadoOperacaoPasta.CONFLITO
        ambiente.viewModel.aoSelecionarPasta(uriInterna)
        ambiente.repositorio.resultadoSubstituicao = ResultadoOperacaoPasta.ERRO

        ambiente.viewModel.confirmarSubstituicao()

        val estado = ambiente.viewModel.estado.value
        assertFalse(estado.conflito)
        assertTrue(estado.erro)
        assertEquals(uriOutra, estado.uri)
        assertEquals(uriOutra, ambiente.prefs.atual.pastaCsvUri)
    }

    @Test
    fun `limpar erro apenas remove o estado de erro`() {
        val ambiente = criar(uriInicial = uriOutra)
        ambiente.repositorio.resultadoSelecao = ResultadoOperacaoPasta.ERRO
        ambiente.viewModel.aoSelecionarPasta(uriInterna)
        assertTrue(ambiente.viewModel.estado.value.erro)
        ambiente.viewModel.limparErro()
        assertFalse(ambiente.viewModel.estado.value.erro)
        assertEquals(uriOutra, ambiente.viewModel.estado.value.uri)
    }
}
