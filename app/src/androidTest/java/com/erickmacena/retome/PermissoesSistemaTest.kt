package com.erickmacena.retome

import android.Manifest
import android.accessibilityservice.AccessibilityService
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.erickmacena.retome.data.permissoes.AndroidGerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.ui.RetomeApp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PermissoesSistemaTest {
    @get:Rule
    val regra = createAndroidComposeRule<ComponentActivity>()

    private val pacote = "com.erickmacena.retome"

    private fun executarShellSaida(comando: String): String {
        val descritor =
            InstrumentationRegistry
                .getInstrumentation()
                .uiAutomation
                .executeShellCommand(comando)
        return ParcelFileDescriptor.AutoCloseInputStream(descritor).use {
            it.readBytes().decodeToString()
        }
    }

    private fun executarShell(comando: String) {
        executarShellSaida(comando)
    }

    private fun criarConteudo(gerenciador: AndroidGerenciadorPermissoes) {
        regra.setContent {
            RetomeApp(
                preferenciasRepository = FakePreferenciasRepository(Preferencias()),
                gerenciadorPermissoes = gerenciador,
            )
        }
    }

    private fun pacoteAtivo(): String? {
        val saida = executarShellSaida("dumpsys activity activities | grep topResumedActivity")
        val linha = saida.lineSequence().firstOrNull { it.contains("topResumedActivity") }
        if (linha == null) return null
        return Regex("""u0\s+([A-Za-z0-9._]+)/""").find(linha)?.groupValues?.get(1)
    }

    private fun aguardarPacote(
        tempoLimiteMs: Long = 8_000,
        condicao: (String?) -> Boolean,
    ): Boolean {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        while (SystemClock.uptimeMillis() < limite) {
            if (condicao(pacoteAtivo())) return true
            Thread.sleep(100)
        }
        return condicao(pacoteAtivo())
    }

    private fun sairParaSistema(mensagem: String) {
        assertTrue(mensagem, aguardarPacote { it != null && it != pacote })
    }

    private fun voltarParaOApp() {
        InstrumentationRegistry
            .getInstrumentation()
            .uiAutomation
            .performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
        assertTrue(aguardarPacote { it == pacote })
        regra.waitForIdle()
    }

    private fun verificarEstadoInicial(notificacoesConcedidas: Boolean) {
        if (notificacoesConcedidas) {
            regra.onAllNodesWithText("Pendente").assertCountEquals(1)
            regra.onAllNodesWithText("Concedida").assertCountEquals(1)
        } else {
            regra.onAllNodesWithText("Pendente").assertCountEquals(2)
        }
        regra.onNodeWithText("Continuar").assertIsNotEnabled()
    }

    private fun abrirEAvaliarAcessoUsoNegado(notificacoesConcedidas: Boolean) {
        regra.onNodeWithText("Conceder acesso").performScrollTo().performClick()
        sairParaSistema("Configurações do Android deveriam abrir")
        voltarParaOApp()

        regra.onAllNodesWithText("Negada").assertCountEquals(1)
        if (notificacoesConcedidas) {
            regra.onAllNodesWithText("Concedida").assertCountEquals(1)
        } else {
            regra.onAllNodesWithText("Pendente").assertCountEquals(1)
        }
        regra
            .onNodeWithText("Sem o Acesso ao uso, a sessão não pode ser iniciada.")
            .performScrollTo()
            .assertIsDisplayed()
        regra.onNodeWithText("Continuar").assertIsNotEnabled()
    }

    private fun negarNotificacoes() {
        regra.onNodeWithText("Ativar notificações").performScrollTo().performClick()
        sairParaSistema("Solicitação de notificações do Android deveria abrir")
        voltarParaOApp()

        regra.onAllNodesWithText("Negada").assertCountEquals(2)
        regra
            .onNodeWithText("Você pode continuar, mas não verá o tempo decorrido nem os avisos.")
            .performScrollTo()
            .assertIsDisplayed()
    }

    private fun abrirConfiguracoesDeNotificacoesNegadas() {
        regra.onNodeWithText("Ativar notificações").performScrollTo().performClick()
        sairParaSistema("Configurações de notificações do Android deveriam abrir")
        voltarParaOApp()

        regra.onAllNodesWithText("Negada").assertCountEquals(2)
    }

    @Test
    fun fluxoDePermissoesAbreTelasDoSistemaEAtualizaAoRetomar() {
        val contexto = regra.activity.applicationContext
        val gerenciador = AndroidGerenciadorPermissoes(contexto)
        val notificacoesConcedidas =
            gerenciador.estadoAtual().notificacoes == StatusPermissao.CONCEDIDA
        executarShell("appops set $pacote GET_USAGE_STATS default")

        criarConteudo(gerenciador)
        verificarEstadoInicial(notificacoesConcedidas)
        abrirEAvaliarAcessoUsoNegado(notificacoesConcedidas)
        if (!notificacoesConcedidas) {
            negarNotificacoes()
            abrirConfiguracoesDeNotificacoesNegadas()
        }

        executarShell("appops set $pacote GET_USAGE_STATS allow")
        InstrumentationRegistry
            .getInstrumentation()
            .uiAutomation
            .grantRuntimePermission(pacote, Manifest.permission.POST_NOTIFICATIONS)
        regra.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        regra.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        regra.waitForIdle()

        regra.onNodeWithText("Tudo pronto").assertIsDisplayed()
        regra.onAllNodesWithText("Concedida").assertCountEquals(2)
        regra.onNodeWithText("Começar").assertIsEnabled()
    }
}
