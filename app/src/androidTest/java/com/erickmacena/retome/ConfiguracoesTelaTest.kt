package com.erickmacena.retome

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.erickmacena.retome.domain.configuracoes.Aparencia
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.ui.configuracoes.ConfiguracoesTela
import com.erickmacena.retome.ui.theme.RetomeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ConfiguracoesTelaTest {
    @get:Rule
    val regra = createComposeRule()

    private fun definirTela(
        intervaloInicial: Int = 15,
        permissoes: EstadoPermissoes = EstadoPermissoes(),
        salvos: MutableList<Int> = mutableListOf(),
        onAcaoAcesso: () -> Unit = {},
        onAcaoNotificacoes: () -> Unit = {},
        onEntenderPermissoes: () -> Unit = {},
        onVoltar: () -> Unit = {},
        pastaCsvRotulo: String? = null,
        conflitoPasta: Boolean = false,
        erroTrocaPasta: Boolean = false,
        onEscolherPasta: () -> Unit = {},
        onCancelarConflito: () -> Unit = {},
        onSubstituirPasta: () -> Unit = {},
        aparenciaInicial: Aparencia = Aparencia.SISTEMA,
        aparenciasSelecionadas: MutableList<Aparencia> = mutableListOf(),
    ) {
        regra.setContent {
            RetomeTheme {
                var intervalo by remember { mutableStateOf(intervaloInicial) }
                var aparencia by remember { mutableStateOf(aparenciaInicial) }
                ConfiguracoesTela(
                    intervaloMinutos = intervalo,
                    permissoes = permissoes,
                    onSalvarIntervalo = { valor ->
                        intervalo = valor
                        salvos += valor
                    },
                    onAcaoAcessoUso = onAcaoAcesso,
                    onAcaoNotificacoes = onAcaoNotificacoes,
                    onEntenderPermissoes = onEntenderPermissoes,
                    onVoltar = onVoltar,
                    aparencia = aparencia,
                    onSelecionarAparencia = { valor ->
                        aparencia = valor
                        aparenciasSelecionadas.add(valor)
                    },
                    pastaCsvRotulo = pastaCsvRotulo,
                    conflitoPasta = conflitoPasta,
                    erroTrocaPasta = erroTrocaPasta,
                    onEscolherPasta = onEscolherPasta,
                    onCancelarConflito = onCancelarConflito,
                    onSubstituirPasta = onSubstituirPasta,
                )
            }
        }
    }

    @Test
    fun exibeSessoesPermissoesPendentesEAcoes() {
        var acessos = 0
        var notificacoes = 0
        var entendimentos = 0
        definirTela(
            onAcaoAcesso = { acessos++ },
            onAcaoNotificacoes = { notificacoes++ },
            onEntenderPermissoes = { entendimentos++ },
        )

        regra.onNodeWithText("Configurações").assertIsDisplayed()
        regra.onNodeWithText("SESSÃO").assertIsDisplayed()
        regra.onNodeWithText("PERMISSÕES").assertIsDisplayed()
        regra.onNodeWithText("Intervalo dos blocos").assertIsDisplayed()
        regra
            .onNodeWithContentDescription("Intervalo dos blocos em minutos")
            .assertTextContains("15")
        regra.onNodeWithText("min").assertIsDisplayed()
        regra.onAllNodesWithText("Pendente").assertCountEquals(2)
        regra
            .onNodeWithText("Sem esta permissão, a sessão não pode ser iniciada.")
            .assertIsDisplayed()
        regra
            .onNodeWithText("Conceder")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        regra
            .onNodeWithText("Ativar")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        regra.onNodeWithText("Entender as permissões").performScrollTo().performClick()
        assertEquals(1, acessos)
        assertEquals(1, notificacoes)
        assertEquals(1, entendimentos)
        regra.onNodeWithContentDescription("Diminuir intervalo").performScrollTo().assertIsDisplayed()
        regra.onNodeWithContentDescription("Aumentar intervalo").performScrollTo().assertIsDisplayed()
        regra
            .onNodeWithText("SESSÃO")
            .performScrollTo()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun exibeSecaoAparenciaComSistemaPadraoESelecionaOpcao() {
        val selecionadas = mutableListOf<Aparencia>()
        definirTela(aparenciasSelecionadas = selecionadas)

        regra.onNodeWithText("APARÊNCIA").assertIsDisplayed()
        regra.onNodeWithText("Tema").assertIsDisplayed()
        regra.onNodeWithText("Sistema").assertIsDisplayed().assertIsSelected()
        regra.onNodeWithText("Claro").assertIsNotSelected()
        regra.onNodeWithText("Escuro").assertIsNotSelected()

        regra.onNodeWithText("Claro").performScrollTo().performClick()
        regra.onNodeWithText("Claro").assertIsSelected()
        regra.onNodeWithText("Sistema").assertIsNotSelected()

        regra.onNodeWithText("Escuro").performScrollTo().performClick()
        regra.onNodeWithText("Escuro").assertIsSelected()

        regra.onNodeWithText("Sistema").performScrollTo().performClick()
        regra.onNodeWithText("Sistema").assertIsSelected()
        assertEquals(listOf(Aparencia.CLARO, Aparencia.ESCURO, Aparencia.SISTEMA), selecionadas)
    }

    @Test
    fun permissoesNegadasEConcedidasSeguemOsEstados() {
        definirTela(
            permissoes =
                EstadoPermissoes(
                    acessoUso = StatusPermissao.PENDENTE,
                    notificacoes = StatusPermissao.NEGADA,
                ),
        )

        regra.onAllNodesWithText("Pendente").assertCountEquals(1)
        regra.onAllNodesWithText("Negada").assertCountEquals(1)
        regra
            .onNodeWithText("Você pode continuar, mas não verá o tempo decorrido nem os avisos.")
            .performScrollTo()
            .assertIsDisplayed()
        regra.onNodeWithText("Conceder").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Ativar").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun permissoesConcedidasMostramGerenciar() {
        definirTela(
            permissoes =
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
        )

        regra.onAllNodesWithText("Concedida").assertCountEquals(2)
        regra.onAllNodesWithText("Gerenciar").assertCountEquals(2)
        regra.onNodeWithText("Conceder").assertDoesNotExist()
        regra.onNodeWithText("Ativar").assertDoesNotExist()
        regra
            .onNodeWithText("Sem esta permissão, a sessão não pode ser iniciada.")
            .assertDoesNotExist()
    }

    @Test
    fun validaIntervaloInlineESalvaAoSairDoCampo() {
        val salvos = mutableListOf<Int>()
        definirTela(salvos = salvos)
        val campo = regra.onNodeWithContentDescription("Intervalo dos blocos em minutos")

        campo.performTextClearance()
        campo.performTextInput("4")
        campo.performImeAction()
        regra.onNodeWithText("Use um valor entre 5 e 120 minutos.").assertIsDisplayed()
        assertTrue(salvos.isEmpty())

        campo.performTextClearance()
        campo.performTextInput("30")
        campo.performImeAction()
        regra.onNodeWithText("Use um valor entre 5 e 120 minutos.").assertDoesNotExist()
        assertEquals(listOf(30), salvos)
        campo.assertTextContains("30")
    }

    @Test
    fun botoesAlteramEmPassosDeCincoERespeitamLimites() {
        val salvos = mutableListOf<Int>()
        definirTela(salvos = salvos)

        regra.onNodeWithContentDescription("Aumentar intervalo").performClick()
        regra.onNodeWithContentDescription("Diminuir intervalo").performClick()
        assertEquals(listOf(20, 15), salvos)
    }

    @Test
    fun botaoDeMenosDesabilitaNoLimiteInferior() {
        definirTela(intervaloInicial = 5)
        regra.onNodeWithContentDescription("Diminuir intervalo").assertIsNotEnabled()
        regra.onNodeWithContentDescription("Aumentar intervalo").assertIsEnabled()
    }

    @Test
    fun botaoDeMaisDesabilitaNoLimiteSuperior() {
        definirTela(intervaloInicial = 120)
        regra.onNodeWithContentDescription("Diminuir intervalo").assertIsEnabled()
        regra.onNodeWithContentDescription("Aumentar intervalo").assertIsNotEnabled()
    }

    @Test
    fun exibeSecaoPastaCsvNoArmazenamentoInterno() {
        var escolhas = 0
        definirTela(onEscolherPasta = { escolhas++ })

        regra.onNodeWithText("ARMAZENAMENTO").assertIsDisplayed()
        regra.onNodeWithText("Pasta do CSV").assertIsDisplayed()
        regra.onNodeWithText("Armazenamento interno do app").assertIsDisplayed()
        regra.onNodeWithText("sessoes.csv").assertIsDisplayed()
        regra.onNodeWithText("Escolher pasta").assertIsDisplayed().performClick()
        assertEquals(1, escolhas)
        regra.onNodeWithText("Alterar pasta").assertDoesNotExist()
    }

    @Test
    fun pastaSelecionadaMostraRotuloEAlterarPasta() {
        var escolhas = 0
        definirTela(
            pastaCsvRotulo = "Downloads/Retome",
            onEscolherPasta = { escolhas++ },
        )

        regra.onNodeWithText("Downloads/Retome").assertIsDisplayed()
        regra.onNodeWithText("Armazenamento interno do app").assertDoesNotExist()
        regra.onNodeWithText("Alterar pasta").assertIsDisplayed().performClick()
        regra.onNodeWithText("Escolher pasta").assertDoesNotExist()
        assertEquals(1, escolhas)
    }

    @Test
    fun conflitoDePastaMostraDialogoComCancelarESubstituir() {
        var cancelamentos = 0
        var substituicoes = 0
        definirTela(
            pastaCsvRotulo = "Downloads/Retome",
            conflitoPasta = true,
            onCancelarConflito = { cancelamentos++ },
            onSubstituirPasta = { substituicoes++ },
        )

        regra.onNodeWithText("Já existe um sessoes.csv").assertIsDisplayed()
        regra
            .onNodeWithText(
                "A pasta escolhida já contém um arquivo de sessões. Substituir o arquivo existente pelo atual?",
            ).assertIsDisplayed()
        regra.onNodeWithText("Mesclar").assertDoesNotExist()
        regra.onNodeWithText("Cancelar").assertIsDisplayed().performClick()
        regra.onNodeWithText("Substituir").assertIsDisplayed().performClick()
        assertEquals(1, cancelamentos)
        assertEquals(1, substituicoes)
    }

    @Test
    fun erroAoTrocarPastaExibeErroInlineEMantemPastaAnterior() {
        definirTela(
            pastaCsvRotulo = "Downloads/Retome",
            erroTrocaPasta = true,
        )

        regra.onNodeWithText("Downloads/Retome").assertIsDisplayed()
        regra.onNodeWithText("Não foi possível alterar a pasta do CSV").assertIsDisplayed()
        regra
            .onNodeWithText(
                "Não conseguimos copiar o sessoes.csv para a pasta escolhida. A pasta anterior foi mantida.",
            ).assertIsDisplayed()
    }
}
