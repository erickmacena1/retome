package com.erickmacena.retome

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.ui.boasvindas.BoasVindasTela
import com.erickmacena.retome.ui.theme.RetomeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BoasVindasTelaTest {
    @get:Rule
    val regra = createComposeRule()

    private fun definirTela(
        permissoes: EstadoPermissoes,
        reaberta: Boolean = false,
        onVoltar: (() -> Unit)? = null,
        onConcederAcesso: () -> Unit = {},
        onAtivarNotificacoes: () -> Unit = {},
        onPrincipal: () -> Unit = {},
    ) {
        regra.setContent {
            RetomeTheme {
                BoasVindasTela(
                    permissoes = permissoes,
                    reaberta = reaberta,
                    onVoltar = onVoltar,
                    onConcederAcesso = onConcederAcesso,
                    onAtivarNotificacoes = onAtivarNotificacoes,
                    onPrincipal = onPrincipal,
                )
            }
        }
    }

    @Test
    fun estadoPendenteSegueOContrato() {
        definirTela(permissoes = EstadoPermissoes())

        regra.onNodeWithText("Vamos preparar suas sessões").assertIsDisplayed()
        regra.onNodeWithText("Acesso ao uso").assertIsDisplayed()
        regra.onNodeWithText("OBRIGATÓRIA").assertIsDisplayed()
        regra.onNodeWithText("Notificações").assertIsDisplayed()
        regra.onAllNodesWithText("Pendente").assertCountEquals(2)
        regra
            .onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Pendente"))
            .assertCountEquals(2)
        regra.onNodeWithText("Conceder acesso").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Ativar notificações").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Continuar").assertIsNotEnabled()
        regra.onNodeWithText("Conceda o Acesso ao uso para continuar.").assertIsDisplayed()
        regra.onNodeWithContentDescription("Voltar").assertDoesNotExist()
        regra
            .onNodeWithText("Vamos preparar suas sessões")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun estadoNegadoMantemAcoesEContinuarDesabilitado() {
        definirTela(
            permissoes =
                EstadoPermissoes(
                    acessoUso = StatusPermissao.NEGADA,
                    notificacoes = StatusPermissao.NEGADA,
                ),
        )

        regra.onAllNodesWithText("Negada").assertCountEquals(2)
        regra
            .onNodeWithText("Sem o Acesso ao uso, a sessão não pode ser iniciada.")
            .performScrollTo()
            .assertIsDisplayed()
        regra
            .onNodeWithText("Você pode continuar, mas não verá o tempo decorrido nem os avisos.")
            .performScrollTo()
            .assertIsDisplayed()
        regra.onNodeWithText("Conceder acesso").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Ativar notificações").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Continuar").assertIsNotEnabled()
    }

    @Test
    fun estadoConcedidoMostraTudoProntoESemAcoesPorCartao() {
        definirTela(
            permissoes =
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
        )

        regra.onNodeWithText("Tudo pronto").assertIsDisplayed()
        regra
            .onNodeWithText("As permissões estão concedidas. Você já pode começar.")
            .assertIsDisplayed()
        regra.onAllNodesWithText("Concedida").assertCountEquals(2)
        regra.onNodeWithText("Conceder acesso").assertDoesNotExist()
        regra.onNodeWithText("Ativar notificações").assertDoesNotExist()
        regra.onNodeWithText("Começar").assertIsEnabled()
        regra.onNodeWithText("Conceda o Acesso ao uso para continuar.").assertDoesNotExist()
    }

    @Test
    fun notificacoesNegadasNaoBloqueiamComecar() {
        definirTela(
            permissoes =
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.NEGADA,
                ),
        )

        regra.onNodeWithText("Vamos preparar suas sessões").assertIsDisplayed()
        regra.onAllNodesWithText("Concedida").assertCountEquals(1)
        regra.onAllNodesWithText("Negada").assertCountEquals(1)
        regra
            .onNodeWithText("Você pode continuar, mas não verá o tempo decorrido nem os avisos.")
            .assertIsDisplayed()
        regra.onNodeWithText("Conceder acesso").assertDoesNotExist()
        regra.onNodeWithText("Ativar notificações").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Começar").assertIsEnabled()
    }

    @Test
    fun reaberturaMostraVoltarEConcluir() {
        var voltas = 0
        var concluido = 0
        definirTela(
            permissoes =
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
            reaberta = true,
            onVoltar = { voltas++ },
            onPrincipal = { concluido++ },
        )

        regra.onNodeWithContentDescription("Voltar").assertIsDisplayed().performClick()
        regra.onNodeWithText("Concluir").assertIsEnabled().performClick()
        assertEquals(1, voltas)
        assertEquals(1, concluido)
    }
}
