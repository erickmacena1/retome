package com.erickmacena.retome

import android.content.ContentValues
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.MediaStore
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.erickmacena.retome.data.pastime.EstadoPassatempos
import com.erickmacena.retome.data.pastime.GerenciadorPastimes
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.data.sessao.ControladorServicoSessao
import com.erickmacena.retome.data.sessao.EstadoSessaoAtivaEmMemoria
import com.erickmacena.retome.data.sessao.ResultadoEscritaSessao
import com.erickmacena.retome.data.sessao.ResultadoLeituraSessoes
import com.erickmacena.retome.data.sessao.ResultadoOperacaoPasta
import com.erickmacena.retome.data.sessao.SessaoRepository
import com.erickmacena.retome.data.sessao.StartSessionForPastime
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.domain.sessao.Sessao
import com.erickmacena.retome.domain.sessao.SessaoEmAndamento
import com.erickmacena.retome.platform.exportacao.ExportadorCsv
import com.erickmacena.retome.platform.exportacao.ResultadoExportacaoCsv
import com.erickmacena.retome.platform.files.AndroidAppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.AndroidFileAvailabilityChecker
import com.erickmacena.retome.platform.files.AndroidFileMetadataReader
import com.erickmacena.retome.platform.files.AndroidUriPermissionStore
import com.erickmacena.retome.platform.files.ContratoAbrirDocumento
import com.erickmacena.retome.platform.files.FileMimeResolver
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import com.erickmacena.retome.platform.launch.AndroidResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.TargetAppLauncher
import com.erickmacena.retome.platform.pacote.AndroidAppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AndroidInstalledAppCatalog
import com.erickmacena.retome.platform.pacote.AndroidPastimeIconProvider
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.ui.RetomeApp
import com.erickmacena.retome.ui.RetomeDependencias
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

private class SessaoRepositorySemOperacoes : SessaoRepository {
    override suspend fun lerSessoes(): ResultadoLeituraSessoes = ResultadoLeituraSessoes.Sucesso(emptyList(), 0)

    override suspend fun registrarSessao(sessao: Sessao): ResultadoEscritaSessao = ResultadoEscritaSessao.ERRO

    override suspend fun selecionarPasta(uriDestino: String): ResultadoOperacaoPasta = ResultadoOperacaoPasta.ERRO

    override suspend fun substituirPasta(uriDestino: String): ResultadoOperacaoPasta = ResultadoOperacaoPasta.ERRO

    override suspend fun copiarCsvAtualPara(destino: File): Boolean = false
}

private class ExportadorCsvSemOperacoes : ExportadorCsv {
    override suspend fun prepararCompartilhamento(): ResultadoExportacaoCsv = ResultadoExportacaoCsv.Erro
}

@RunWith(AndroidJUnit4::class)
class FluxoPassatempoInstrumentadoTest {
    @get:Rule
    val regra = createAndroidComposeRule<ComponentActivity>()

    private val instrumentacao = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacao.targetContext
    private val pacotePadrao = "com.erickmacena.retome.fixture"
    private val nomeArquivo = "Livro sintetico.epub"
    private val nomeExercicio = "Meu exercicio.pdf"
    private val arquivosSinteticos = listOf(nomeArquivo, nomeExercicio)
    private val pastaCsvSintetica = "content://com.erickmacena.retome.fixture.resultado/csv"
    private val arquivosCriados = mutableListOf<Uri>()

    private class Ambiente(
        val prefs: FakePreferenciasRepository,
        val permissoes: FakeGerenciadorPermissoes,
        val repo: FakePastimeRepository,
        val filePerms: LinkedFilePermissionManager,
        val deps: RetomeDependencias,
    )

    @Before
    fun preparar() {
        limparArquivosSinteticos()
    }

    @After
    fun limpar() {
        executarShell("input keyevent KEYCODE_HOME")
        arquivosCriados.forEach { contexto.contentResolver.delete(it, null, null) }
        arquivosCriados.clear()
        limparArquivosSinteticos()
    }

    private fun executarShellSaida(comando: String): String {
        val descritor = instrumentacao.uiAutomation.executeShellCommand(comando)
        return ParcelFileDescriptor.AutoCloseInputStream(descritor).use {
            it.readBytes().decodeToString()
        }
    }

    private fun executarShell(comando: String) {
        executarShellSaida(comando)
    }

    private fun limparArquivosSinteticos() {
        val selecao = "${MediaStore.Downloads.DISPLAY_NAME} = ?"
        arquivosSinteticos.forEach { nome ->
            contexto.contentResolver.delete(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                selecao,
                arrayOf(nome),
            )
        }
    }

    private fun criarArquivoSintetico(
        nome: String,
        mime: String,
    ): Uri {
        val valores =
            ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, nome)
                put(MediaStore.Downloads.MIME_TYPE, mime)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
        val uri = contexto.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
        assertNotNull("Deveria criar o arquivo sintetico no Download", uri)
        contexto.contentResolver.openOutputStream(uri!!)?.use {
            it.write("conteudo sintetico".toByteArray())
        }
        valores.clear()
        valores.put(MediaStore.Downloads.IS_PENDING, 0)
        contexto.contentResolver.update(uri, valores, null, null)
        arquivosCriados += uri
        return uri
    }

    private fun arquivoSinteticoExiste(nome: String): Boolean =
        contexto.contentResolver
            .query(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Downloads._ID),
                "${MediaStore.Downloads.DISPLAY_NAME} = ?",
                arrayOf(nome),
                null,
            )?.use { it.count > 0 } == true

    private fun criarAmbiente(): Ambiente {
        val prefs =
            FakePreferenciasRepository(
                Preferencias(
                    boasVindasConcluidas = true,
                    pastaCsvUri = pastaCsvSintetica,
                ),
            )
        val permissoes =
            FakeGerenciadorPermissoes(
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
            )
        val repo = FakePastimeRepository()
        val store = AndroidUriPermissionStore(contexto)
        val filePerms = LinkedFilePermissionManager(store)
        val appChecker = AndroidAppAvailabilityChecker(contexto)
        val fileChecker = AndroidFileAvailabilityChecker(contexto, filePerms)
        val acceptance = AndroidAppFileAcceptanceChecker(contexto)
        val catalog = AndroidInstalledAppCatalog(contexto)
        val icons = AndroidPastimeIconProvider(contexto)
        val avaliador = AvaliadorDisponibilidade(appChecker, fileChecker, acceptance)
        val gerenciador = GerenciadorPastimes(repo, filePerms, prefs)
        val deps =
            RetomeDependencias(
                pastimeRepository = repo,
                iconProvider = icons,
                catalogo = catalog,
                avaliador = avaliador,
                gerenciadorPastimes = gerenciador,
                appAvailabilityChecker = appChecker,
                fileAvailabilityChecker = fileChecker,
                metadataReader = AndroidFileMetadataReader(contexto),
                mimeResolver = FileMimeResolver(),
                acceptanceChecker = acceptance,
                sessaoRepository = SessaoRepositorySemOperacoes(),
                exportadorCsv = ExportadorCsvSemOperacoes(),
                rotuloPastaCsv = { uri -> uri?.let { "Pasta sintetica" } },
                startSessionForPastime =
                    StartSessionForPastime(
                        gerenciadorPermissoes = permissoes,
                        avaliador = avaliador,
                        preferenciasRepository = prefs,
                        estadoSessao = EstadoSessaoAtivaEmMemoria(),
                        servicoSessao =
                            object : ControladorServicoSessao {
                                override fun iniciar(snapshot: SessaoEmAndamento) = Unit

                                override fun cancelar() = Unit
                            },
                        launcher = TargetAppLauncher(AndroidResolvedorIntentsAbertura(contexto)),
                    ),
            )
        return Ambiente(prefs, permissoes, repo, filePerms, deps)
    }

    private fun pacoteAtivo(): String? {
        val saida = executarShellSaida("dumpsys activity activities | grep topResumedActivity")
        val linha = saida.lineSequence().firstOrNull { it.contains("topResumedActivity") }
        return linha?.let { Regex("""u0\s+([A-Za-z0-9._]+)/""").find(it)?.groupValues?.get(1) }
    }

    private fun aguardarPacote(
        tempoLimiteMs: Long = 15_000,
        condicao: (String?) -> Boolean,
    ): Boolean {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        while (SystemClock.uptimeMillis() < limite) {
            if (condicao(pacoteAtivo())) return true
            Thread.sleep(100)
        }
        return condicao(pacoteAtivo())
    }

    private fun aguardarEClicarNoArquivo(
        nome: String,
        tempoLimiteMs: Long = 30_000,
    ) {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        while (SystemClock.uptimeMillis() < limite) {
            val raiz = instrumentacao.uiAutomation.rootInActiveWindow
            val alvo = raiz?.let { procurarTexto(it, nome) }
            if (alvo != null) {
                clicarOuTocar(alvo)
                return
            }
            Thread.sleep(200)
        }
        val raiz = instrumentacao.uiAutomation.rootInActiveWindow
        val rotulos = mutableListOf<String>()
        if (raiz != null) coletarRotulos(raiz, rotulos)
        throw AssertionError("Arquivo sintetico $nome nao apareceu no seletor de documentos: $rotulos")
    }

    private fun aguardarRetornoDoSeletor() {
        assertTrue(
            "O app deveria retomar apos o seletor",
            aguardarPacote { it == contexto.packageName },
        )
        regra.waitForIdle()
    }

    private fun procurarTexto(
        node: AccessibilityNodeInfo,
        texto: String,
    ): AccessibilityNodeInfo? {
        if (node.text?.toString() == texto || node.contentDescription?.toString() == texto) return node
        for (indice in 0 until node.childCount) {
            val filho = node.getChild(indice) ?: continue
            val encontrado = procurarTexto(filho, texto)
            if (encontrado != null) return encontrado
        }
        return null
    }

    private fun coletarRotulos(
        node: AccessibilityNodeInfo,
        destinos: MutableList<String>,
    ) {
        val texto = node.text?.toString()
        val descricao = node.contentDescription?.toString()
        if (!texto.isNullOrBlank()) destinos.add(texto)
        if (!descricao.isNullOrBlank() && descricao != texto) destinos.add(descricao)
        for (indice in 0 until node.childCount) {
            val filho = node.getChild(indice) ?: continue
            coletarRotulos(filho, destinos)
        }
    }

    private fun clicarOuTocar(node: AccessibilityNodeInfo) {
        var atual: AccessibilityNodeInfo? = node
        while (atual != null) {
            if (atual.isClickable && atual.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            atual = atual.parent
        }
        val bounds = Rect()
        node.getBoundsInScreen(bounds)
        executarShell("input tap ${bounds.centerX()} ${bounds.centerY()}")
    }

    private fun selecionarAppFixture() {
        regra.onNodeWithContentDescription("Escolher app").performClick()
        regra.waitUntil(10_000) {
            regra.onAllNodesWithText("App de teste").fetchSemanticsNodes().size >= 2
        }
        val ordem =
            AndroidInstalledAppCatalog(contexto)
                .listarAppsLancaveis()
                .filter { it.rotulo == "App de teste" }
                .map { it.pacote }
        val indice = ordem.indexOf(pacotePadrao)
        assertTrue("Fixture padrao deveria estar na lista de apps", indice >= 0)
        regra.onAllNodesWithText("App de teste")[indice].performScrollTo().performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodesWithContentDescription("App de teste").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun contratoDoSeletorUsaOpenDocumentComFlagsDeLeituraPersistente() {
        val contrato = ContratoAbrirDocumento()
        val intent = contrato.createIntent(contexto, Unit)
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, intent.action)
        assertEquals("*/*", intent.type)
        assertTrue(intent.categories?.contains(Intent.CATEGORY_OPENABLE) == true)
        assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertTrue(intent.flags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION != 0)
    }

    @Test
    fun adicionaTrocaDesvinculaERemovePreservandoArquivosECsv() {
        val ambiente = criarAmbiente()
        regra.setContent {
            RetomeApp(
                preferenciasRepository = ambiente.prefs,
                gerenciadorPermissoes = ambiente.permissoes,
                dependencias = ambiente.deps,
            )
        }
        regra.onNodeWithText("Adicionar passatempo").performClick()
        selecionarAppFixture()
        regra.onNodeWithContentDescription("App de teste").performClick()
        regra.waitUntil(10_000) {
            regra.onAllNodes(hasStateDescription("Selecionado")).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithContentDescription("Voltar").performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodesWithContentDescription("App de teste").fetchSemanticsNodes().isNotEmpty()
        }

        criarArquivoSintetico(nomeArquivo, "application/epub+zip")
        regra.onNodeWithText("Escolher arquivo").performScrollTo().performClick()
        assertTrue(
            "DocumentsUI deveria abrir",
            aguardarPacote { it == "com.google.android.documentsui" },
        )
        aguardarEClicarNoArquivo(nomeArquivo)
        aguardarRetornoDoSeletor()
        regra.waitUntil(15_000) {
            regra.onAllNodesWithText(nomeArquivo).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithText("15/40").assertIsDisplayed()
        regra.onNodeWithText("Salvar").performClick()

        regra.waitUntil(10_000) {
            regra.onAllNodesWithText("Livro sintetico").fetchSemanticsNodes().isNotEmpty()
        }
        val pastime =
            (ambiente.repo.estado as EstadoPassatempos.Carregado).passatempos.single()
        assertEquals("Livro sintetico", pastime.customName)
        assertEquals(pacotePadrao, pastime.targetPackage)
        assertEquals("App de teste", pastime.appLabel)
        assertEquals(nomeArquivo, pastime.linkedFile?.fileName)
        assertEquals("application/epub+zip", pastime.linkedFile?.mimeType)
        val uriEpub = pastime.linkedFile!!.uri
        assertTrue(ambiente.filePerms.possuiPermissaoLeitura(uriEpub))

        regra.onNodeWithContentDescription("Editar passatempos").performClick()
        regra.onNodeWithContentDescription("Editar Livro sintetico").performClick()
        regra.waitUntil(10_000) {
            regra.onAllNodesWithText(nomeArquivo).fetchSemanticsNodes().isNotEmpty()
        }
        criarArquivoSintetico(nomeExercicio, "application/pdf")
        regra.onNodeWithContentDescription("Trocar arquivo $nomeArquivo").performScrollTo().performClick()
        assertTrue(
            "DocumentsUI deveria abrir na troca",
            aguardarPacote { it == "com.google.android.documentsui" },
        )
        aguardarEClicarNoArquivo(nomeExercicio)
        aguardarRetornoDoSeletor()
        regra.waitUntil(15_000) {
            regra.onAllNodesWithText(nomeExercicio).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithText("13/40").assertIsDisplayed()
        regra.onNodeWithText("Salvar").performClick()
        regra.waitUntil(10_000) {
            regra.onAllNodesWithContentDescription("Editar Meu exercicio").fetchSemanticsNodes().isNotEmpty()
        }
        val trocado =
            (ambiente.repo.estado as EstadoPassatempos.Carregado).passatempos.single()
        assertEquals("Meu exercicio", trocado.customName)
        assertEquals(nomeExercicio, trocado.linkedFile?.fileName)
        assertEquals("application/pdf", trocado.linkedFile?.mimeType)
        val uriPdf = trocado.linkedFile!!.uri
        assertTrue(ambiente.filePerms.possuiPermissaoLeitura(uriPdf))
        assertFalse(ambiente.filePerms.possuiPermissaoLeitura(uriEpub))

        regra.onNodeWithContentDescription("Editar Meu exercicio").performClick()
        regra.waitUntil(10_000) {
            regra.onAllNodesWithText(nomeExercicio).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithContentDescription("Desvincular arquivo $nomeExercicio").performScrollTo().performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodesWithText("Nenhum arquivo vinculado").fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithText("0/40").assertIsDisplayed()
        regra.onNodeWithText("Salvar").performClick()
        regra.waitUntil(10_000) {
            regra.onAllNodesWithContentDescription("Editar App de teste").fetchSemanticsNodes().isNotEmpty()
        }
        val semArquivo =
            (ambiente.repo.estado as EstadoPassatempos.Carregado).passatempos.single()
        assertNull(semArquivo.customName)
        assertNull(semArquivo.linkedFile)
        assertFalse(ambiente.filePerms.possuiPermissaoLeitura(uriPdf))
        assertFalse(ambiente.filePerms.possuiPermissaoLeitura(uriEpub))

        regra.onNodeWithContentDescription("Remover App de teste").performClick()
        regra.onNodeWithText("Remover passatempo?").assertIsDisplayed()
        regra.onNode(hasText("Remover") and hasAnyAncestor(isDialog())).performClick()
        regra.waitUntil(10_000) {
            regra.onAllNodesWithText("Nenhum passatempo configurado").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue((ambiente.repo.estado as EstadoPassatempos.Carregado).passatempos.isEmpty())
        assertEquals(pastaCsvSintetica, ambiente.prefs.atual.pastaCsvUri)
        assertTrue(arquivoSinteticoExiste(nomeArquivo))
        assertTrue(arquivoSinteticoExiste(nomeExercicio))
    }

    @Test
    fun cancelarSeletorDeArquivoNaoAlteraFormulario() {
        val ambiente = criarAmbiente()
        regra.setContent {
            RetomeApp(
                preferenciasRepository = ambiente.prefs,
                gerenciadorPermissoes = ambiente.permissoes,
                dependencias = ambiente.deps,
            )
        }
        regra.onNodeWithText("Adicionar passatempo").performClick()
        regra.onNodeWithText("Escolher arquivo").performScrollTo().performClick()
        assertTrue(
            "DocumentsUI deveria abrir",
            aguardarPacote { it == "com.google.android.documentsui" },
        )
        Thread.sleep(500)
        var retornou = false
        repeat(3) {
            if (retornou) return@repeat
            executarShell("input keyevent KEYCODE_BACK")
            retornou = aguardarPacote(2_000) { it == contexto.packageName }
        }
        assertTrue(
            "O app deveria retomar ao cancelar o seletor, ativo=${pacoteAtivo()}",
            retornou,
        )
        regra.waitForIdle()
        regra.onNodeWithText("Nenhum arquivo vinculado").assertIsDisplayed()
        regra.onNodeWithText("0/40").assertIsDisplayed()
        assertTrue((ambiente.repo.estado as EstadoPassatempos.Carregado).passatempos.isEmpty())
    }
}
