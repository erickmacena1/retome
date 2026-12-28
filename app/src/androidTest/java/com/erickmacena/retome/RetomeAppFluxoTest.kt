package com.erickmacena.retome

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.ui.RetomeApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RetomeAppFluxoTest {
    @get:Rule
    val regra = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun primeiroAcessoAtualizaNoRetornoNavegaEReabreBoasVindas() {
        val repositorio = FakePreferenciasRepository(Preferencias())
        val gerenciador =
            FakeGerenciadorPermissoes(
                EstadoPermissoes(
                    acessoUso = StatusPermissao.PENDENTE,
                    notificacoes = StatusPermissao.PENDENTE,
                ),
            )
        regra.setContent {
            RetomeApp(
                preferenciasRepository = repositorio,
                gerenciadorPermissoes = gerenciador,
            )
        }

        regra.onNodeWithText("Vamos preparar suas sessões").assertIsDisplayed()
        regra.onNodeWithText("Continuar").assertIsNotEnabled()
        regra.onNodeWithText("Conceder acesso").performClick()
        assertTrue(gerenciador.acoes.contains("acesso_uso"))

        regra.runOnUiThread {
            gerenciador.atualizar(
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.PENDENTE,
                ),
            )
        }
        regra.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        regra.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        regra.waitForIdle()

        regra.onNodeWithText("Começar").assertIsEnabled().performClick()
        regra.waitForIdle()
        assertTrue(repositorio.atual.boasVindasConcluidas)
        regra.onNodeWithText("Histórico").assertIsDisplayed()
        regra.onNodeWithText("Configurações").assertIsDisplayed().performClick()
        regra.onNodeWithText("Intervalo dos blocos").assertIsDisplayed()

        regra.onNodeWithText("Entender as permissões").performScrollTo().performClick()
        regra.onNodeWithText("Concluir").assertIsDisplayed()
        regra.onNodeWithContentDescription("Voltar").performClick()
        regra.onNodeWithText("Intervalo dos blocos").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun configuracoesPersistemIntervaloValidoENaoSalvamInvalido() {
        val repositorio =
            FakePreferenciasRepository(
                Preferencias(
                    intervaloMinutos = 15,
                    boasVindasConcluidas = true,
                ),
            )
        val gerenciador =
            FakeGerenciadorPermissoes(
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
            )
        regra.setContent {
            RetomeApp(
                preferenciasRepository = repositorio,
                gerenciadorPermissoes = gerenciador,
            )
        }

        regra.onNodeWithText("Configurações").performClick()
        val campo = regra.onNodeWithContentDescription("Intervalo dos blocos em minutos")
        campo.performTextClearance()
        campo.performTextInput("30")
        campo.performImeAction()
        regra.waitForIdle()
        assertEquals(30, repositorio.atual.intervaloMinutos)
        campo.assertTextContains("30")

        campo.performTextClearance()
        campo.performTextInput("4")
        campo.performImeAction()
        regra.onNodeWithText("Use um valor entre 5 e 120 minutos.").assertIsDisplayed()
        assertEquals(30, repositorio.atual.intervaloMinutos)
    }

    @Test
    fun inicioLevaAoHistoricoEstruturalEVolta() {
        val repositorio = FakePreferenciasRepository(Preferencias(boasVindasConcluidas = true))
        val gerenciador = FakeGerenciadorPermissoes(EstadoPermissoes())
        regra.setContent {
            RetomeApp(
                preferenciasRepository = repositorio,
                gerenciadorPermissoes = gerenciador,
            )
        }

        regra.onNodeWithText("Histórico").performClick()
        regra.onNodeWithText("Histórico").assertIsDisplayed()
        regra.onNodeWithContentDescription("Voltar").performClick()
        regra.onNodeWithText("Configurações").assertIsDisplayed()
    }
}
