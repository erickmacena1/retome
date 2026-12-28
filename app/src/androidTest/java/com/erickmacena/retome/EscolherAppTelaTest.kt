package com.erickmacena.retome

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.erickmacena.retome.platform.pacote.AppInstalado
import com.erickmacena.retome.ui.pastimes.EscolherAppTela
import com.erickmacena.retome.ui.pastimes.EscolherAppUiState
import com.erickmacena.retome.ui.theme.RetomeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EscolherAppTelaTest {
    @get:Rule
    val regra = createComposeRule()

    private val apps =
        listOf(
            AppInstalado(
                pacote = "com.erickmacena.retome.fixture",
                rotulo = "App de teste",
                icone = null,
            ),
            AppInstalado(
                pacote = "com.erickmacena.retome.fixture.semintent",
                rotulo = "App secundário",
                icone = null,
            ),
        )

    private fun definirTela(
        estado: EscolherAppUiState,
        pacoteAtual: String? = null,
        onSelecionar: (AppInstalado) -> Unit = {},
        onTentarNovamente: () -> Unit = {},
        onVoltar: () -> Unit = {},
    ) {
        regra.setContent {
            RetomeTheme {
                EscolherAppTela(
                    estado = estado,
                    pacoteAtual = pacoteAtual,
                    onSelecionar = onSelecionar,
                    onTentarNovamente = onTentarNovamente,
                    onVoltar = onVoltar,
                )
            }
        }
    }

    @Test
    fun listaAppsMarcandoSelecionadoERetornandoEscolha() {
        var escolhido: AppInstalado? = null
        definirTela(
            EscolherAppUiState.Lista(apps),
            pacoteAtual = "com.erickmacena.retome.fixture",
            onSelecionar = { escolhido = it },
        )
        regra.onNodeWithText("Escolher app").assertIsDisplayed()
        regra
            .onNodeWithText("App de teste")
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Selecionado"))
        regra.onNodeWithText("App secundário").assertIsDisplayed().performClick()
        assertEquals("com.erickmacena.retome.fixture.semintent", escolhido?.pacote)
    }

    @Test
    fun estadosCarregandoVazioEErro() {
        definirTela(EscolherAppUiState.Carregando)
        regra.onNodeWithText("Carregando apps...").assertIsDisplayed()
    }

    @Test
    fun vazioExibeMensagem() {
        definirTela(EscolherAppUiState.Vazio)
        regra.onNodeWithText("Nenhum app disponível").assertIsDisplayed()
        regra.onNodeWithText("Não encontramos apps que possam ser abertos pelo Retome.").assertIsDisplayed()
    }

    @Test
    fun erroPermiteTentarNovamente() {
        var tentativas = 0
        definirTela(EscolherAppUiState.Erro, onTentarNovamente = { tentativas++ })
        regra.onNodeWithText("Não foi possível listar os apps").assertIsDisplayed()
        regra.onNodeWithText("Tentar novamente").performClick()
        assertEquals(1, tentativas)
    }
}
