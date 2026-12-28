package com.erickmacena.retome

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade
import com.erickmacena.retome.ui.inicio.InicioTela
import com.erickmacena.retome.ui.inicio.InicioUiState
import com.erickmacena.retome.ui.pastimes.ItemPastime
import com.erickmacena.retome.ui.theme.RetomeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class InicioTelaTest {
    @get:Rule
    val regra = createComposeRule()

    private fun item(
        id: String = "00000000-0000-4000-8000-000000000010",
        nomeExibido: String = "Meu livro",
        nomeAppSecundario: String? = null,
        problema: ProblemaDisponibilidade? = null,
    ) = ItemPastime(
        pastime =
            Pastime(
                id = PastimeId(id),
                targetPackage = "com.erickmacena.retome.fixture",
                appLabel = "App de teste",
                customName = nomeExibido.takeIf { it != "App de teste" },
            ),
        nomeExibido = nomeExibido,
        nomeAppSecundario = nomeAppSecundario,
        icone = PastimeIcon.Fallback,
        problema = problema,
    )

    private fun definirTela(
        estado: InicioUiState,
        onEditarPassatempos: () -> Unit = {},
        onAdicionar: () -> Unit = {},
        onConceder: () -> Unit = {},
        onEntender: () -> Unit = {},
        onAtivarNotificacoes: () -> Unit = {},
        onTentarNovamente: () -> Unit = {},
        onEditarPassatempo: (PastimeId) -> Unit = {},
        onIniciarSessao: (ItemPastime) -> Unit = {},
        falhaAbertura: ItemPastime? = null,
        onFecharFalhaAbertura: () -> Unit = {},
    ) {
        regra.setContent {
            RetomeTheme {
                InicioTela(
                    estado = estado,
                    onEditarPassatempos = onEditarPassatempos,
                    onAdicionarPassatempo = onAdicionar,
                    onAbrirHistorico = {},
                    onAbrirConfiguracoes = {},
                    onConcederAcesso = onConceder,
                    onEntenderPermissoes = onEntender,
                    onAtivarNotificacoes = onAtivarNotificacoes,
                    onTentarNovamente = onTentarNovamente,
                    onEditarPassatempo = onEditarPassatempo,
                    onIniciarSessao = onIniciarSessao,
                    falhaAbertura = falhaAbertura,
                    onFecharFalhaAbertura = onFecharFalhaAbertura,
                )
            }
        }
    }

    @Test
    fun carregandoNaoExibeEditar() {
        definirTela(InicioUiState.Carregando)
        regra.onNodeWithText("Retome").assertIsDisplayed()
        regra.onNodeWithText("Carregando passatempos...").assertIsDisplayed()
        regra.onNodeWithContentDescription("Editar passatempos").assertDoesNotExist()
    }

    @Test
    fun vazioExibeCacoTextoAdicionarEAtalhos() {
        var adicoes = 0
        definirTela(InicioUiState.Conteudo(emptyList(), EstadoPermissoes()), onAdicionar = { adicoes++ })
        regra.onNodeWithText("Nenhum passatempo ainda").assertIsDisplayed()
        regra
            .onNodeWithText("Adicione um passatempo para iniciar uma sessão em dois toques.")
            .assertIsDisplayed()
        regra
            .onNodeWithText("Adicionar passatempo")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        regra.onNodeWithText("Histórico").assertIsDisplayed()
        regra.onNodeWithText("Configurações").assertIsDisplayed()
        regra.onNodeWithContentDescription("Editar passatempos").assertDoesNotExist()
        assertEquals(1, adicoes)
    }

    @Test
    fun erroDeLeituraPermiteTentarNovamente() {
        var tentativas = 0
        definirTela(InicioUiState.ErroLeitura, onTentarNovamente = { tentativas++ })
        regra.onNodeWithText("Não foi possível ler seus passatempos").assertIsDisplayed()
        regra.onNodeWithText("Tentar novamente").performClick()
        regra.onNodeWithText("Histórico").assertIsDisplayed()
        regra.onNodeWithContentDescription("Editar passatempos").assertDoesNotExist()
        assertEquals(1, tentativas)
    }

    @Test
    fun listaDisponivelExibeNomesSecundarioECartaoIniciaSemAbrirApp() {
        var editados = 0
        var iniciados = 0
        val item =
            item(nomeExibido = "Meu livro", nomeAppSecundario = "App de teste")
        definirTela(
            InicioUiState.Conteudo(
                listOf(item),
                EstadoPermissoes(acessoUso = StatusPermissao.CONCEDIDA, notificacoes = StatusPermissao.CONCEDIDA),
            ),
            onEditarPassatempos = { editados++ },
            onIniciarSessao = { iniciados++ },
        )
        regra.onNodeWithText("PASSATEMPOS").assertIsDisplayed()
        regra.onNodeWithText("Meu livro").assertIsDisplayed()
        regra.onNodeWithText("App de teste").assertIsDisplayed()
        regra.onNodeWithContentDescription("Editar passatempos").assertIsDisplayed().performClick()
        regra.onNodeWithContentDescription("Iniciar sessão de Meu livro").assertIsDisplayed().performClick()
        assertEquals(1, editados)
        assertEquals(1, iniciados)
    }

    @Test
    fun bloqueioPorAcessoAoUsoRemoveSetasEAcoesNaoIniciam() {
        var concedidos = 0
        var entendidos = 0
        var iniciados = 0
        definirTela(
            InicioUiState.Conteudo(
                listOf(item(nomeExibido = "Meu livro")),
                EstadoPermissoes(
                    acessoUso = StatusPermissao.PENDENTE,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
            ),
            onConceder = { concedidos++ },
            onEntender = { entendidos++ },
            onIniciarSessao = { iniciados++ },
        )
        regra.onNodeWithText("Acesso ao uso pendente").assertIsDisplayed()
        regra.onNodeWithText("Conceder acesso").assertIsDisplayed().performClick()
        regra.onNodeWithText("Entender as permissões").performScrollTo().performClick()
        regra
            .onNodeWithContentDescription("Meu livro, indisponível: Acesso ao uso pendente")
            .performScrollTo()
            .assertIsDisplayed()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnClick))
            .assertHasNoClickAction()
        assertEquals(1, concedidos)
        assertEquals(1, entendidos)
        assertEquals(0, iniciados)
    }

    @Test
    fun avisoDeNotificacoesExibeAtivar() {
        var ativacoes = 0
        definirTela(
            InicioUiState.Conteudo(
                listOf(item(nomeExibido = "Meu livro")),
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.PENDENTE,
                ),
            ),
            onAtivarNotificacoes = { ativacoes++ },
        )
        regra
            .onNodeWithText("Notificações desativadas. O tempo decorrido e os avisos de bloco não serão exibidos.")
            .assertIsDisplayed()
        regra.onNodeWithText("Ativar").assertIsDisplayed().performClick()
        assertEquals(1, ativacoes)
    }

    @Test
    fun falhaDeAberturaExibeDialogoComCancelarEEditar() {
        var fechados = 0
        var idEditado: PastimeId? = null
        val item = item(nomeExibido = "Meu livro")
        definirTela(
            InicioUiState.Conteudo(
                listOf(item),
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
            ),
            onEditarPassatempo = { idEditado = it },
            falhaAbertura = item,
            onFecharFalhaAbertura = { fechados++ },
        )
        regra.onNodeWithText("Não foi possível abrir o passatempo").assertIsDisplayed()
        regra
            .onNodeWithText(
                "O app ou o arquivo não pôde ser aberto. Verifique o passatempo ou tente novamente.",
            ).assertIsDisplayed()
        regra.onNode(hasText("Cancelar") and hasAnyAncestor(isDialog())).performClick()
        assertEquals(1, fechados)
        regra.onNode(hasText("Editar") and hasAnyAncestor(isDialog())).performClick()
        assertEquals("00000000-0000-4000-8000-000000000010", idEditado?.valor)
    }

    @Test
    fun cartaoComProblemaAbreDialogoEEditarLevaAoFormulario() {
        var idEditado: PastimeId? = null
        definirTela(
            InicioUiState.Conteudo(
                listOf(item(nomeExibido = "Meu livro", problema = ProblemaDisponibilidade.APP_INDISPONIVEL)),
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
            ),
            onEditarPassatempo = { idEditado = it },
        )
        regra
            .onNodeWithContentDescription("Meu livro, indisponível: App indisponível")
            .assertIsDisplayed()
            .performClick()
        regra.onNodeWithText("Passatempo indisponível").assertIsDisplayed()
        regra.onNode(hasText("Editar") and hasAnyAncestor(isDialog())).performClick()
        assertEquals("00000000-0000-4000-8000-000000000010", idEditado?.valor)
    }
}
