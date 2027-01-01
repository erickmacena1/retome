package com.erickmacena.retome

import android.app.Notification
import android.app.NotificationManager
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.erickmacena.retome.data.pastime.DataStorePastimeRepository
import com.erickmacena.retome.data.pastime.EstadoPassatempos
import com.erickmacena.retome.data.pastime.GerenciadorPastimes
import com.erickmacena.retome.data.preferencias.DataStorePreferenciasRepository
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.data.preferencias.dataStorePreferencias
import com.erickmacena.retome.data.sessao.ControladorServicoSessao
import com.erickmacena.retome.data.sessao.EstadoSessaoAtivaEmMemoria
import com.erickmacena.retome.data.sessao.EstadoSessaoAtivaProcesso
import com.erickmacena.retome.data.sessao.ResultadoEscritaSessao
import com.erickmacena.retome.data.sessao.ResultadoLeituraSessoes
import com.erickmacena.retome.data.sessao.ResultadoOperacaoPasta
import com.erickmacena.retome.data.sessao.SessaoRepository
import com.erickmacena.retome.data.sessao.StartSessionForPastime
import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.domain.sessao.CsvSessoes
import com.erickmacena.retome.domain.sessao.Relogio
import com.erickmacena.retome.domain.sessao.ResultadoCsv
import com.erickmacena.retome.domain.sessao.Sessao
import com.erickmacena.retome.domain.sessao.SessaoEmAndamento
import com.erickmacena.retome.platform.exportacao.ExportadorCsv
import com.erickmacena.retome.platform.exportacao.ResultadoExportacaoCsv
import com.erickmacena.retome.platform.files.AndroidAppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.AndroidFileAvailabilityChecker
import com.erickmacena.retome.platform.files.AndroidFileMetadataReader
import com.erickmacena.retome.platform.files.AndroidUriPermissionStore
import com.erickmacena.retome.platform.files.FileMimeResolver
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import com.erickmacena.retome.platform.launch.AberturaAlvo
import com.erickmacena.retome.platform.launch.AndroidResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.MotivoFalhaAbertura
import com.erickmacena.retome.platform.launch.ResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.TargetAppLauncher
import com.erickmacena.retome.platform.pacote.AndroidAppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AndroidInstalledAppCatalog
import com.erickmacena.retome.platform.pacote.AndroidPastimeIconProvider
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.sessao.IdsNotificacaoSessao
import com.erickmacena.retome.platform.sessao.ServicoSessao
import com.erickmacena.retome.ui.RetomeApp
import com.erickmacena.retome.ui.RetomeDependencias
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
import java.time.Instant

private class ServicoSessaoContador : ControladorServicoSessao {
    var iniciados = 0
    var cancelamentos = 0
    val snapshots = mutableListOf<SessaoEmAndamento>()

    override fun iniciar(snapshot: SessaoEmAndamento) {
        iniciados++
        snapshots += snapshot
    }

    override fun cancelar() {
        cancelamentos++
    }
}

private class SessaoRepositorioRegistro : SessaoRepository {
    val registradas = mutableListOf<Sessao>()

    override suspend fun lerSessoes(): ResultadoLeituraSessoes = ResultadoLeituraSessoes.Sucesso(emptyList(), 0)

    override suspend fun registrarSessao(sessao: Sessao): ResultadoEscritaSessao {
        registradas += sessao
        return ResultadoEscritaSessao.SUCESSO
    }

    override suspend fun selecionarPasta(uriDestino: String): ResultadoOperacaoPasta = ResultadoOperacaoPasta.ERRO

    override suspend fun substituirPasta(uriDestino: String): ResultadoOperacaoPasta = ResultadoOperacaoPasta.ERRO

    override suspend fun copiarCsvAtualPara(destino: File): Boolean = false
}

private class ExportadorSemOperacao : ExportadorCsv {
    override suspend fun prepararCompartilhamento(): ResultadoExportacaoCsv = ResultadoExportacaoCsv.Erro
}

private class ResolvedorComFalha(
    private val motivo: MotivoFalhaAbertura = MotivoFalhaAbertura.APP_INDISPONIVEL,
) : ResolvedorIntentsAbertura {
    var execucoes = 0

    override fun temIntentNormal(pacote: String): Boolean = false

    override fun executar(alvo: AberturaAlvo): MotivoFalhaAbertura {
        execucoes++
        return motivo
    }
}

@RunWith(AndroidJUnit4::class)
class InicioSessaoUiInstrumentadoTest {
    @get:Rule
    val regra = createAndroidComposeRule<ComponentActivity>()

    private val instrumentacao = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacao.targetContext
    private val app = contexto.applicationContext
    private val pacoteFixture = "com.erickmacena.retome.fixture"
    private val autoridadeFixture = "$pacoteFixture.resultado"
    private val arquivoCsv = File(app.filesDir, CsvSessoes.NOME_ARQUIVO)
    private val diretorioSessionStore = File(app.filesDir, "session-store")
    private val gerenciadorNotificacoes = app.getSystemService(NotificationManager::class.java)
    private val prefsReais by lazy { DataStorePreferenciasRepository(app.dataStorePreferencias) }
    private val pastimesReais by lazy { DataStorePastimeRepository(app.dataStorePreferencias) }

    private class AmbienteUi(
        val prefs: FakePreferenciasRepository,
        val permissoes: FakeGerenciadorPermissoes,
        val repo: FakePastimeRepository,
        val servico: ServicoSessaoContador,
        val sessoes: SessaoRepositorioRegistro,
        val estado: EstadoSessaoAtivaEmMemoria,
        val deps: RetomeDependencias,
    )

    @Before
    fun preparar() {
        executarShell("appops set ${app.packageName} GET_USAGE_STATS allow")
        executarShell("pm grant ${app.packageName} android.permission.POST_NOTIFICATIONS")
        executarShell("pm enable $pacoteFixture")
        executarShell("input keyevent KEYCODE_WAKEUP")
        executarShell("wm dismiss-keyguard")
        runBlocking {
            prefsReais.definirPastaCsvUri(null)
            prefsReais.definirIntervalo(15)
            prefsReais.marcarBoasVindasConcluidas()
            definirPastimesReais()
        }
        pararServico()
        runCatching { gerenciadorNotificacoes.cancelAll() }
        arquivoCsv.delete()
        diretorioSessionStore.deleteRecursively()
    }

    @After
    fun limpar() {
        executarShell("input keyevent KEYCODE_WAKEUP")
        executarShell("wm dismiss-keyguard")
        executarShell("input keyevent KEYCODE_HOME")
        executarShell("pm enable $pacoteFixture")
        pararServico()
        runCatching { gerenciadorNotificacoes.cancelAll() }
        arquivoCsv.delete()
        diretorioSessionStore.deleteRecursively()
        runBlocking {
            prefsReais.definirPastaCsvUri(null)
            prefsReais.definirIntervalo(15)
            definirPastimesReais()
        }
    }

    private fun pararServico() {
        app.stopService(android.content.Intent(app, ServicoSessao::class.java))
        EstadoSessaoAtivaEmMemoria()
        com.erickmacena.retome.data.sessao.EstadoSessaoAtivaProcesso
            .limpar()
        Thread.sleep(150)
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

    private fun pacoteAtivo(): String? {
        val saida = executarShellSaida("dumpsys activity activities | grep topResumedActivity")
        val linha = saida.lineSequence().firstOrNull { it.contains("topResumedActivity") }
        return linha?.let { Regex("""u0\s+([A-Za-z0-9._]+)/""").find(it)?.groupValues?.get(1) }
    }

    private fun aguardarPacote(
        tempoLimiteMs: Long = 10_000,
        condicao: (String?) -> Boolean,
    ): Boolean {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        while (SystemClock.uptimeMillis() < limite) {
            if (condicao(pacoteAtivo())) return true
            Thread.sleep(100)
        }
        return condicao(pacoteAtivo())
    }

    private fun notificacaoAtiva(id: Int): Notification? =
        gerenciadorNotificacoes.activeNotifications.firstOrNull { it.id == id }?.notification

    private fun titulo(notificacao: Notification?): String? =
        notificacao?.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()

    private fun aguardarNotificacao(
        id: Int,
        tempoLimiteMs: Long = 6_000,
        condicao: (Notification) -> Boolean,
    ): Notification? {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        while (SystemClock.uptimeMillis() < limite) {
            val notificacao = notificacaoAtiva(id)
            if (notificacao != null && condicao(notificacao)) return notificacao
            Thread.sleep(100)
        }
        return notificacaoAtiva(id)?.takeIf(condicao)
    }

    private fun aguardarSemSessao(tempoLimiteMs: Long = 6_000): Boolean {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        while (SystemClock.uptimeMillis() < limite) {
            if (com.erickmacena.retome.data.sessao.EstadoSessaoAtivaProcesso
                    .atual() == null
            ) {
                Thread.sleep(150)
                return true
            }
            Thread.sleep(100)
        }
        return com.erickmacena.retome.data.sessao.EstadoSessaoAtivaProcesso
            .atual() == null
    }

    private fun sessoesCsv(): List<Sessao> {
        if (!arquivoCsv.isFile) return emptyList()
        val resultado = CsvSessoes.analisar(arquivoCsv.readText())
        return (resultado as? ResultadoCsv.Ok)?.sessoes.orEmpty()
    }

    private fun aguardarSessoesCsv(
        quantidade: Int,
        tempoLimiteMs: Long = 6_000,
    ): List<Sessao> {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        var sessoes = sessoesCsv()
        while (sessoes.size < quantidade && SystemClock.uptimeMillis() < limite) {
            Thread.sleep(100)
            sessoes = sessoesCsv()
        }
        return sessoes
    }

    private fun pastimeFixture(
        nome: String = "Meu livro",
        arquivo: LinkedFile? = null,
    ) = Pastime(
        id = PastimeId("00000000-0000-4000-8000-000000000070"),
        targetPackage = pacoteFixture,
        appLabel = "App de teste",
        customName = nome,
        linkedFile = arquivo,
    )

    private suspend fun definirPastimesReais(vararg pastimes: Pastime) {
        val atuais =
            (pastimesReais.observePastimes().first() as? EstadoPassatempos.Carregado)
                ?.passatempos
                .orEmpty()
        atuais.forEach { pastimesReais.delete(it.id) }
        pastimes.forEach { pastimesReais.create(it) }
    }

    private fun iniciarRealComPastime(nome: String = "Meu livro") {
        runBlocking { definirPastimesReais(pastimeFixture(nome = nome)) }
        regra.setContent { RetomeApp() }
        regra.waitUntil(10_000) {
            regra.onAllNodesWithContentDescription("Iniciar sessão de $nome").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun criarAmbiente(
        pastime: Pastime,
        resolvedor: ResolvedorIntentsAbertura = AndroidResolvedorIntentsAbertura(contexto),
    ): AmbienteUi {
        val prefs = FakePreferenciasRepository(Preferencias(boasVindasConcluidas = true))
        val permissoes =
            FakeGerenciadorPermissoes(
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
            )
        val repo = FakePastimeRepository()
        runBlocking { repo.inicializarLista(pastime) }
        val store = AndroidUriPermissionStore(contexto)
        val filePerms = LinkedFilePermissionManager(store)
        val appChecker = AndroidAppAvailabilityChecker(contexto)
        val fileChecker = AndroidFileAvailabilityChecker(contexto, filePerms)
        val acceptance = AndroidAppFileAcceptanceChecker(contexto)
        val avaliador = AvaliadorDisponibilidade(appChecker, fileChecker, acceptance)
        val servico = ServicoSessaoContador()
        val estado = EstadoSessaoAtivaEmMemoria()
        val sessoes = SessaoRepositorioRegistro()
        val deps =
            RetomeDependencias(
                pastimeRepository = repo,
                iconProvider = AndroidPastimeIconProvider(contexto),
                catalogo = AndroidInstalledAppCatalog(contexto),
                avaliador = avaliador,
                gerenciadorPastimes = GerenciadorPastimes(repo, filePerms, prefs),
                appAvailabilityChecker = appChecker,
                fileAvailabilityChecker = fileChecker,
                metadataReader = AndroidFileMetadataReader(contexto),
                mimeResolver = FileMimeResolver(),
                acceptanceChecker = acceptance,
                sessaoRepository = sessoes,
                exportadorCsv = ExportadorSemOperacao(),
                rotuloPastaCsv = { null },
                startSessionForPastime =
                    StartSessionForPastime(
                        gerenciadorPermissoes = permissoes,
                        avaliador = avaliador,
                        preferenciasRepository = prefs,
                        estadoSessao = estado,
                        servicoSessao = servico,
                        launcher = TargetAppLauncher(resolvedor),
                        relogio = Relogio { Instant.parse("2026-12-22T15:00:00.000Z") },
                    ),
            )
        return AmbienteUi(prefs, permissoes, repo, servico, sessoes, estado, deps)
    }

    private fun exibirAmbiente(ambiente: AmbienteUi) {
        regra.setContent {
            RetomeApp(
                preferenciasRepository = ambiente.prefs,
                gerenciadorPermissoes = ambiente.permissoes,
                dependencias = ambiente.deps,
            )
        }
    }

    @Test
    fun toqueNaInicioAbreFixtureEmAte2sEDescartaSessaoCurta() {
        iniciarRealComPastime()
        val tempoInicio = SystemClock.uptimeMillis()
        regra.onNodeWithContentDescription("Iniciar sessão de Meu livro").performClick()
        assertTrue("Fixture deveria abrir pela Inicio", aguardarPacote { it == pacoteFixture })
        val tempoAbertura = SystemClock.uptimeMillis() - tempoInicio
        assertTrue("Abertura pela Inicio levou ${tempoAbertura}ms (limite 2000ms)", tempoAbertura <= 2_000)
        val persistente =
            aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE) {
                titulo(it) == "Sessão ativa · 0 min"
            }
        val ativas = gerenciadorNotificacoes.activeNotifications.map { "${it.id}:${titulo(it.notification)}" }
        assertNotNull("Persistente ausente; ativas=$ativas", persistente)

        executarShell("input keyevent KEYCODE_HOME")
        assertTrue("Sessao curta deveria encerrar em ate 5s", aguardarSemSessao(5_000))
        assertNull("Sessao abaixo de 60s nao gera final", notificacaoAtiva(IdsNotificacaoSessao.FINAL))
        assertTrue("Sessao abaixo de 60s nao grava CSV", sessoesCsv().isEmpty())
    }

    @Test
    fun sessaoDeUmMinutoAtualizaNotificacaoFinalizaEGravaCsv() {
        iniciarRealComPastime()
        regra.onNodeWithContentDescription("Iniciar sessão de Meu livro").performClick()
        assertTrue(aguardarPacote { it == pacoteFixture })
        assertNotNull(
            aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE) {
                titulo(it) == "Sessão ativa · 0 min"
            },
        )
        val umMinuto =
            aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE, 70_000) {
                titulo(it) == "Sessão ativa · 1 min"
            }
        assertNotNull("Persistente deveria atualizar para 1 min", umMinuto)

        val tempoSaida = SystemClock.uptimeMillis()
        executarShell("input keyevent KEYCODE_HOME")
        val final =
            aguardarNotificacao(IdsNotificacaoSessao.FINAL, 5_000) {
                titulo(it) == "Sessão registrada: 1 min"
            }
        val tempoFinal = SystemClock.uptimeMillis() - tempoSaida
        assertNotNull("Notificação final deveria existir", final)
        assertTrue("Notificação final levou ${tempoFinal}ms", tempoFinal <= 5_000)
        assertTrue(aguardarSemSessao(5_000))

        val sessao = aguardarSessoesCsv(1).single()
        assertEquals("App de teste", sessao.aplicativo)
        assertEquals("Meu livro", sessao.atividade)
        assertTrue(sessao.duracaoSegundos >= 60)
        assertTrue(sessao.duracaoSegundos < 120)
        assertFalse(arquivoCsv.readText().contains("content://"))
    }

    @Test
    fun falhaDeAberturaExibeDialogoCancelarEEditarSemCriarSessao() {
        val ambiente = criarAmbiente(pastimeFixture(), resolvedor = ResolvedorComFalha())
        exibirAmbiente(ambiente)
        regra.waitUntil(10_000) {
            regra.onAllNodesWithContentDescription("Iniciar sessão de Meu livro").fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithContentDescription("Iniciar sessão de Meu livro").performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodesWithText("Não foi possível abrir o passatempo").fetchSemanticsNodes().isNotEmpty()
        }
        regra
            .onNodeWithText(
                "O app ou o arquivo não pôde ser aberto. Verifique o passatempo ou tente novamente.",
            ).assertIsDisplayed()
        assertEquals(1, ambiente.servico.iniciados)
        assertEquals(1, ambiente.servico.cancelamentos)
        assertNull(ambiente.estado.atual())
        assertTrue(ambiente.sessoes.registradas.isEmpty())

        regra.onNode(hasText("Cancelar") and hasAnyAncestor(isDialog())).performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodesWithText("Não foi possível abrir o passatempo").fetchSemanticsNodes().isEmpty()
        }
        regra.onNodeWithContentDescription("Iniciar sessão de Meu livro").performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodesWithText("Não foi possível abrir o passatempo").fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNode(hasText("Editar") and hasAnyAncestor(isDialog())).performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodesWithText("Editar passatempo").fetchSemanticsNodes().isNotEmpty()
        }
        assertNull(ambiente.estado.atual())
        assertTrue(ambiente.sessoes.registradas.isEmpty())
    }

    @Test
    fun appDesativadoExibeIndisponivelSemIniciarSessao() {
        executarShell("pm disable-user --user 0 $pacoteFixture")
        try {
            val ambiente = criarAmbiente(pastimeFixture())
            exibirAmbiente(ambiente)
            regra.waitUntil(10_000) {
                regra
                    .onAllNodesWithContentDescription("Meu livro, indisponível: App indisponível")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            regra
                .onNodeWithContentDescription("Meu livro, indisponível: App indisponível")
                .assertIsDisplayed()
                .performClick()
            regra.onNodeWithText("Passatempo indisponível").assertIsDisplayed()
            regra
                .onNodeWithText("O app deste passatempo não está instalado, está desativado ou não pode ser aberto.")
                .assertIsDisplayed()
            regra.onNode(hasText("Cancelar") and hasAnyAncestor(isDialog())).performClick()
            assertEquals(0, ambiente.servico.iniciados)
            assertTrue(ambiente.sessoes.registradas.isEmpty())
        } finally {
            executarShell("pm enable $pacoteFixture")
        }
    }

    @Test
    fun arquivoSemPermissaoExibeIndisponivelSemIniciarSessao() {
        val arquivo =
            LinkedFile(
                uri = "content://$autoridadeFixture/ultimo",
                fileName = "Meu livro.epub",
                mimeType = "application/epub+zip",
            )
        val ambiente = criarAmbiente(pastimeFixture(arquivo = arquivo))
        exibirAmbiente(ambiente)
        regra.waitUntil(10_000) {
            regra
                .onAllNodesWithContentDescription("Meu livro, indisponível: Arquivo indisponível")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        regra
            .onNodeWithContentDescription("Meu livro, indisponível: Arquivo indisponível")
            .assertIsDisplayed()
            .performClick()
        regra.onNodeWithText("Passatempo indisponível").assertIsDisplayed()
        regra
            .onNodeWithText("O arquivo vinculado foi movido, apagado ou está sem permissão de leitura.")
            .assertIsDisplayed()
        regra.onNode(hasText("Cancelar") and hasAnyAncestor(isDialog())).performClick()
        assertEquals(0, ambiente.servico.iniciados)
        assertTrue(ambiente.sessoes.registradas.isEmpty())
    }
}
