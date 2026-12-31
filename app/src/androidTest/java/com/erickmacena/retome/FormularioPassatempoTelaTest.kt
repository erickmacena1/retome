package com.erickmacena.retome

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.test.performTextReplacement
import com.erickmacena.retome.domain.pastime.NameFieldState
import com.erickmacena.retome.platform.files.ResultadoAceiteTipo
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.ui.pastimes.AppSelecionado
import com.erickmacena.retome.ui.pastimes.ArquivoFormulario
import com.erickmacena.retome.ui.pastimes.FormularioPassatempoTela
import com.erickmacena.retome.ui.pastimes.FormularioUiState
import com.erickmacena.retome.ui.pastimes.ModoFormulario
import com.erickmacena.retome.ui.theme.RetomeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FormularioPassatempoTelaTest {
    @get:Rule
    val regra = createComposeRule()

    private val app =
        AppSelecionado(
            pacote = "com.erickmacena.retome.fixture",
            rotulo = "App de teste",
            disponivel = true,
            icone = PastimeIcon.Fallback,
        )

    private val arquivo =
        ArquivoFormulario(
            uri = "content://com.erickmacena.retome.fixture.resultado/arquivo",
            fileName = "Meu livro.epub",
            mimeType = "application/epub+zip",
            tipoConhecido = true,
            aceite = null,
            permissaoOk = true,
            permissaoSolicitada = true,
            indisponivel = false,
            existente = false,
        )

    private fun definirTela(
        estadoInicial: FormularioUiState,
        onSolicitarSaida: () -> Boolean = { false },
        onConfirmarDescarte: () -> Unit = {},
        onSelecionarApp: () -> Unit = {},
        onNomeChange: (String) -> Unit = {},
        onEscolherArquivo: () -> Unit = {},
        onDesvincularArquivo: () -> Unit = {},
        onSalvar: () -> Unit = {},
        onRemover: () -> Unit = {},
        onTentarNovamente: () -> Unit = {},
    ) {
        regra.setContent {
            RetomeTheme {
                var estado by remember { mutableStateOf(estadoInicial) }
                FormularioPassatempoTela(
                    estado = estado,
                    onSolicitarSaida = onSolicitarSaida,
                    onConfirmarDescarte = onConfirmarDescarte,
                    onSelecionarApp = onSelecionarApp,
                    onNomeChange = {
                        estado = estado.copy(nome = estado.nome.copy(texto = it))
                        onNomeChange(it)
                    },
                    onEscolherArquivo = onEscolherArquivo,
                    onDesvincularArquivo = onDesvincularArquivo,
                    onSalvar = onSalvar,
                    onRemover = onRemover,
                    onTentarNovamenteCarregar = onTentarNovamente,
                )
            }
        }
    }

    @Test
    fun adicionarSemAppMostraCamposEAcoesComSalvarDesabilitado() {
        var escolhasApp = 0
        var escolhasArquivo = 0
        definirTela(
            FormularioUiState(modo = ModoFormulario.ADICIONAR),
            onSelecionarApp = { escolhasApp++ },
            onEscolherArquivo = { escolhasArquivo++ },
        )
        regra.onNodeWithText("Adicionar passatempo").assertIsDisplayed()
        regra.onNodeWithText("Aplicativo").assertIsDisplayed()
        regra.onNodeWithText("OBRIGATÓRIO").assertIsDisplayed()
        regra.onNodeWithText("Escolher app").assertIsDisplayed().performClick()
        regra.onNodeWithText("Escolha um app para continuar.").assertIsDisplayed()
        regra.onNodeWithText("Nome").assertIsDisplayed()
        regra.onAllNodesWithText("OPCIONAL").assertCountEquals(2)
        regra.onNodeWithText("Se ficar em branco, mostramos o nome do app.").assertIsDisplayed()
        regra.onNodeWithText("0/60").assertIsDisplayed()
        regra.onNodeWithText("Nenhum arquivo vinculado").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Escolher arquivo").performScrollTo().performClick()
        regra.onNodeWithText("Cancelar").assertIsDisplayed()
        regra.onNodeWithText("Salvar").assertIsNotEnabled()
        regra.onNodeWithText("Remover passatempo").assertDoesNotExist()
        assertEquals(1, escolhasApp)
        assertEquals(1, escolhasArquivo)
    }

    @Test
    fun contadorExibeLimiteDeSessentaCaracteres() {
        definirTela(
            FormularioUiState(
                modo = ModoFormulario.ADICIONAR,
                app = app,
                nome = NameFieldState(texto = "a".repeat(60)),
            ),
        )
        regra.onNodeWithText("60/60").assertIsDisplayed()
    }

    @Test
    fun preenchidoExibeAppArquivoContadorEAcoes() {
        var alteracoesNome = ""
        var trocas = 0
        var desvinculos = 0
        definirTela(
            FormularioUiState(
                modo = ModoFormulario.ADICIONAR,
                app = app,
                nome = NameFieldState(texto = "Meu livro"),
                arquivo = arquivo,
            ),
            onNomeChange = { alteracoesNome = it },
            onEscolherArquivo = { trocas++ },
            onDesvincularArquivo = { desvinculos++ },
        )
        regra.onNodeWithContentDescription("App de teste").assertIsDisplayed()
        regra.onNodeWithText("9/60").assertIsDisplayed()
        regra.onNodeWithText("Meu livro.epub").assertIsDisplayed()
        regra.onNodeWithContentDescription("Trocar arquivo Meu livro.epub").performClick()
        regra.onNodeWithContentDescription("Desvincular arquivo Meu livro.epub").performClick()
        regra.onNodeWithContentDescription("Nome").performScrollTo().performTextReplacement("Meu livro novo")
        regra.onNodeWithText("Salvar").assertIsEnabled()
        assertEquals("Meu livro novo", alteracoesNome)
        assertEquals(1, trocas)
        assertEquals(1, desvinculos)
    }

    @Test
    fun appIndisponivelEErroDeArquivoIndisponivelSaoExibidos() {
        definirTela(
            FormularioUiState(
                modo = ModoFormulario.EDITAR,
                app = app.copy(disponivel = false),
                nome = NameFieldState(texto = "Meu livro"),
                arquivo = arquivo.copy(aceite = null, indisponivel = true),
            ),
        )
        regra.onNodeWithText("Editar passatempo").assertIsDisplayed()
        regra.onNodeWithText("App indisponível").assertIsDisplayed()
        regra
            .onNodeWithText(
                "O app deste passatempo não está instalado, está desativado ou não pode ser aberto.",
                substring = true,
            ).performScrollTo()
            .assertIsDisplayed()
        regra.onNodeWithText("Arquivo indisponível").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Salvar").assertIsEnabled()
        regra.onNodeWithText("Remover passatempo").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun tipoNaoAceitoBloqueiaSalvar() {
        definirTela(
            FormularioUiState(
                modo = ModoFormulario.ADICIONAR,
                app = app,
                nome = NameFieldState(texto = "Meu livro"),
                arquivo = arquivo.copy(aceite = ResultadoAceiteTipo.NAO_ACEITO),
            ),
        )
        regra.onNodeWithText("Tipo de arquivo não aceito").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Salvar").assertIsNotEnabled()
    }

    @Test
    fun avisoDeTipoDesconhecidoPermiteSalvar() {
        definirTela(
            FormularioUiState(
                modo = ModoFormulario.ADICIONAR,
                app = app,
                nome = NameFieldState(texto = "Meu arquivo"),
                arquivo =
                    arquivo.copy(
                        fileName = "Meu arquivo.formato",
                        mimeType = null,
                        tipoConhecido = false,
                        aceite = null,
                    ),
            ),
        )
        regra.onNodeWithText("Tipo de arquivo desconhecido").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Salvar").assertIsEnabled()
    }

    @Test
    fun falhaDeSalvacaoEModoEditarRemocao() {
        var removidos = 0
        definirTela(
            FormularioUiState(
                modo = ModoFormulario.EDITAR,
                app = app,
                nome = NameFieldState(texto = "Meu livro"),
                erroSalvacao = true,
                erroRemocao = true,
            ),
            onRemover = { removidos++ },
        )
        regra.onNodeWithText("Não foi possível salvar o passatempo").assertIsDisplayed()
        regra.onNodeWithText("Não foi possível remover o passatempo").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Remover passatempo").performScrollTo().performClick()
        regra.onNodeWithText("Remover passatempo?").assertIsDisplayed()
        regra.onNodeWithText("Remover").performClick()
        assertEquals(1, removidos)
    }

    @Test
    fun descartePedeConfirmacaoAoCancelarComAlteracoes() {
        var descartes = 0
        definirTela(
            FormularioUiState(
                modo = ModoFormulario.ADICIONAR,
                app = app,
                nome = NameFieldState(texto = "Meu livro"),
            ),
            onSolicitarSaida = { true },
            onConfirmarDescarte = { descartes++ },
        )
        regra.onNodeWithText("Cancelar").performClick()
        regra.onNodeWithText("Descartar alterações?").assertIsDisplayed()
        regra.onNodeWithText("As alterações não salvas serão perdidas.").assertIsDisplayed()
        regra.onNodeWithText("Continuar editando").performClick()
        regra.onNodeWithText("Descartar alterações?").assertDoesNotExist()
        regra.onNodeWithText("Cancelar").performClick()
        regra.onNodeWithText("Descartar").performClick()
        assertEquals(1, descartes)
    }

    @Test
    fun carregandoEerroDeLeituraNaEdicao() {
        var tentativas = 0
        definirTela(
            FormularioUiState(modo = ModoFormulario.EDITAR, erroLeitura = true),
            onTentarNovamente = { tentativas++ },
        )
        regra.onNodeWithText("Não foi possível ler seus passatempos").assertIsDisplayed()
        regra.onNodeWithText("Tentar novamente").performClick()
        assertEquals(1, tentativas)
    }
}
