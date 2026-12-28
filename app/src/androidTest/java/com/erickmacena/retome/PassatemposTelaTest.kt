package com.erickmacena.retome

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.ui.passatempos.PassatemposTela
import com.erickmacena.retome.ui.passatempos.PassatemposUiState
import com.erickmacena.retome.ui.pastimes.ItemPastime
import com.erickmacena.retome.ui.theme.RetomeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PassatemposTelaTest {
    @get:Rule
    val regra = createComposeRule()

    private fun item(nome: String = "Meu livro") =
        ItemPastime(
            pastime =
                Pastime(
                    id = PastimeId("00000000-0000-4000-8000-000000000020"),
                    targetPackage = "com.erickmacena.retome.fixture",
                    appLabel = "App de teste",
                    customName = nome,
                ),
            nomeExibido = nome,
            nomeAppSecundario = "App de teste",
            icone = PastimeIcon.Fallback,
            problema = null,
        )

    private fun definirTela(
        estado: PassatemposUiState,
        erroRemocao: Boolean = false,
        onEditar: (PastimeId) -> Unit = {},
        onRemoverConfirmado: (PastimeId) -> Unit = {},
        onAdicionar: () -> Unit = {},
        onTentarNovamente: () -> Unit = {},
        onVoltar: () -> Unit = {},
    ) {
        regra.setContent {
            RetomeTheme {
                PassatemposTela(
                    estado = estado,
                    erroRemocao = erroRemocao,
                    onEditar = onEditar,
                    onRemoverConfirmado = onRemoverConfirmado,
                    onAdicionar = onAdicionar,
                    onTentarNovamente = onTentarNovamente,
                    onVoltar = onVoltar,
                )
            }
        }
    }

    @Test
    fun listaExibeCartoesEAcoesDeGerenciamento() {
        var editado: PastimeId? = null
        definirTela(
            PassatemposUiState.Carregado(listOf(item())),
            onEditar = { editado = it },
        )
        regra.onNodeWithText("Passatempos").assertIsDisplayed()
        regra.onNodeWithText("Meu livro").assertIsDisplayed()
        regra.onNodeWithText("App de teste").assertIsDisplayed()
        regra.onNodeWithText("Adicionar passatempo").assertIsDisplayed()
        regra.onNodeWithContentDescription("Editar Meu livro").performClick()
        assertEquals("00000000-0000-4000-8000-000000000020", editado?.valor)
        regra.onNodeWithContentDescription("Remover Meu livro").assertIsDisplayed()
    }

    @Test
    fun remocaoPedeConfirmacaoEPodeCancelar() {
        var removidos = 0
        definirTela(
            PassatemposUiState.Carregado(listOf(item())),
            onRemoverConfirmado = { removidos++ },
        )
        regra.onNodeWithContentDescription("Remover Meu livro").performClick()
        regra.onNodeWithText("Remover passatempo?").assertIsDisplayed()
        regra
            .onNodeWithText(
                "O passatempo será removido da lista. O arquivo do usuário, o CSV e o histórico de sessões não serão apagados.",
            ).assertIsDisplayed()
        regra.onNodeWithText("Cancelar").performClick()
        regra.onNodeWithText("Remover passatempo?").assertDoesNotExist()
        assertEquals(0, removidos)
    }

    @Test
    fun confirmarRemocaoInformaId() {
        var removido: PastimeId? = null
        definirTela(
            PassatemposUiState.Carregado(listOf(item())),
            onRemoverConfirmado = { removido = it },
        )
        regra.onNodeWithContentDescription("Remover Meu livro").performClick()
        val botoes = regra.onAllNodesWithText("Remover")
        botoes[botoes.fetchSemanticsNodes().lastIndex].performClick()
        assertEquals("00000000-0000-4000-8000-000000000020", removido?.valor)
    }

    @Test
    fun estadosVazioCarregandoEErroSeguemContrato() {
        var adicoes = 0
        definirTela(PassatemposUiState.Carregado(emptyList()), onAdicionar = { adicoes++ })
        regra.onNodeWithText("Nenhum passatempo configurado").assertIsDisplayed()
        regra.onNodeWithText("Adicione um passatempo para começar.").assertIsDisplayed()
        regra.onNodeWithText("Adicionar passatempo").performClick()
        assertEquals(1, adicoes)
    }

    @Test
    fun carregandoErroEFalhaDeRemocao() {
        definirTela(PassatemposUiState.Carregando)
        regra.onNodeWithText("Carregando passatempos...").assertIsDisplayed()
    }

    @Test
    fun erroDeLeituraTentaNovamente() {
        var tentativas = 0
        definirTela(PassatemposUiState.ErroLeitura, onTentarNovamente = { tentativas++ })
        regra.onNodeWithText("Não foi possível ler seus passatempos").assertIsDisplayed()
        regra.onNodeWithText("Tentar novamente").performClick()
        assertEquals(1, tentativas)
    }

    @Test
    fun erroDeRemocaoExibeMensagemInline() {
        definirTela(PassatemposUiState.Carregado(listOf(item())), erroRemocao = true)
        regra.onNodeWithText("Não foi possível remover o passatempo").assertIsDisplayed()
        regra.onNodeWithText("Tente novamente.").assertIsDisplayed()
    }
}
