package com.erickmacena.retome

import android.app.Notification
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.erickmacena.retome.data.permissoes.AndroidGerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.DataStorePreferenciasRepository
import com.erickmacena.retome.data.preferencias.dataStorePreferencias
import com.erickmacena.retome.data.sessao.ControladorServicoSessao
import com.erickmacena.retome.data.sessao.EstadoSessaoAtivaProcesso
import com.erickmacena.retome.data.sessao.ResultadoInicioSessao
import com.erickmacena.retome.data.sessao.StartSessionForPastime
import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.domain.sessao.CsvSessoes
import com.erickmacena.retome.domain.sessao.Relogio
import com.erickmacena.retome.domain.sessao.ResultadoCsv
import com.erickmacena.retome.domain.sessao.Sessao
import com.erickmacena.retome.domain.sessao.SessaoEmAndamento
import com.erickmacena.retome.platform.files.AndroidAppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.AndroidFileAvailabilityChecker
import com.erickmacena.retome.platform.files.AndroidUriPermissionStore
import com.erickmacena.retome.platform.files.FileAvailabilityChecker
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import com.erickmacena.retome.platform.launch.AberturaAlvo
import com.erickmacena.retome.platform.launch.AndroidResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.MotivoFalhaAbertura
import com.erickmacena.retome.platform.launch.ResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.TargetAppLauncher
import com.erickmacena.retome.platform.pacote.AndroidAppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.sessao.CanaisSessao
import com.erickmacena.retome.platform.sessao.ControladorServicoSessaoAndroid
import com.erickmacena.retome.platform.sessao.IdsNotificacaoSessao
import com.erickmacena.retome.platform.sessao.ServicoSessao
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertArrayEquals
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

private class ResolvedorContador : ResolvedorIntentsAbertura {
    val alvos = mutableListOf<AberturaAlvo>()

    override fun temIntentNormal(pacote: String): Boolean = true

    override fun executar(alvo: AberturaAlvo): MotivoFalhaAbertura? {
        alvos += alvo
        return null
    }
}

@RunWith(AndroidJUnit4::class)
class SessaoInstrumentadoTest {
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
    private val powerManager = app.getSystemService(PowerManager::class.java)
    private val prefs by lazy { DataStorePreferenciasRepository(app.dataStorePreferencias) }
    private val permissoes by lazy { AndroidGerenciadorPermissoes(app) }

    @Before
    fun preparar() {
        executarShell("appops set ${app.packageName} GET_USAGE_STATS allow")
        executarShell("pm grant ${app.packageName} android.permission.POST_NOTIFICATIONS")
        executarShell("pm enable $pacoteFixture")
        executarShell("input keyevent KEYCODE_WAKEUP")
        executarShell("wm dismiss-keyguard")
        runBlocking {
            prefs.definirPastaCsvUri(null)
            prefs.definirIntervalo(5)
        }
        limparArtefatos()
    }

    @After
    fun limpar() {
        executarShell("input keyevent KEYCODE_WAKEUP")
        executarShell("wm dismiss-keyguard")
        executarShell("input keyevent KEYCODE_HOME")
        executarShell("appops set ${app.packageName} GET_USAGE_STATS allow")
        executarShell("pm grant ${app.packageName} android.permission.POST_NOTIFICATIONS")
        executarShell("pm enable $pacoteFixture")
        pararServico()
        limparArtefatos()
        runBlocking {
            prefs.definirPastaCsvUri(null)
            prefs.definirIntervalo(15)
        }
    }

    private fun limparArtefatos() {
        pararServico()
        runCatching { gerenciadorNotificacoes.cancelAll() }
        arquivoCsv.delete()
        diretorioSessionStore.deleteRecursively()
        runCatching {
            contexto.contentResolver.delete(
                Uri.parse("content://$autoridadeFixture/ultimo"),
                null,
                null,
            )
        }
    }

    private fun pararServico() {
        app.stopService(Intent(app, ServicoSessao::class.java))
        EstadoSessaoAtivaProcesso.limpar()
        val limite = SystemClock.uptimeMillis() + 2_000
        while (EstadoSessaoAtivaProcesso.atual() != null && SystemClock.uptimeMillis() < limite) {
            Thread.sleep(50)
        }
        Thread.sleep(100)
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

    private fun trazerAppParaFrente() {
        executarShell("am start -n ${app.packageName}/.MainActivity")
        assertTrue("Retome deveria ficar em primeiro plano", aguardarPacote { it == app.packageName })
    }

    private fun pastime(
        id: String = "00000000-0000-4000-8000-000000000060",
        pacote: String = pacoteFixture,
        rotulo: String = "App de teste",
        nome: String? = "Meu livro",
        arquivo: LinkedFile? = null,
    ) = Pastime(
        id = PastimeId(id),
        targetPackage = pacote,
        appLabel = rotulo,
        customName = nome,
        linkedFile = arquivo,
    )

    private fun avaliadorReal(): AvaliadorDisponibilidade =
        AvaliadorDisponibilidade(
            AndroidAppAvailabilityChecker(app),
            AndroidFileAvailabilityChecker(app, LinkedFilePermissionManager(AndroidUriPermissionStore(app))),
            AndroidAppFileAcceptanceChecker(app),
        )

    private fun casoDeUso(
        avaliador: AvaliadorDisponibilidade = avaliadorReal(),
        relogio: Relogio = Relogio { Instant.now() },
        resolvedor: ResolvedorIntentsAbertura = AndroidResolvedorIntentsAbertura(app),
        servico: ControladorServicoSessao = ControladorServicoSessaoAndroid(app),
    ) = StartSessionForPastime(
        gerenciadorPermissoes = permissoes,
        avaliador = avaliador,
        preferenciasRepository = prefs,
        estadoSessao = EstadoSessaoAtivaProcesso,
        servicoSessao = servico,
        launcher = TargetAppLauncher(resolvedor),
        relogio = relogio,
    )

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
            if (EstadoSessaoAtivaProcesso.atual() == null) {
                Thread.sleep(150)
                return true
            }
            Thread.sleep(100)
        }
        return EstadoSessaoAtivaProcesso.atual() == null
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

    private fun lerResultadoFixture(): Map<String, String?> {
        val uri = Uri.parse("content://$autoridadeFixture/ultimo")
        return contexto.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (!cursor.moveToFirst()) return@use emptyMap()
            val resultado = mutableMapOf<String, String?>()
            for (indice in 0 until cursor.columnCount) {
                resultado[cursor.getColumnName(indice)] = if (cursor.isNull(indice)) null else cursor.getString(indice)
            }
            resultado
        } ?: emptyMap()
    }

    private fun aguardarResultadoFixture(
        tempoLimiteMs: Long = 6_000,
        condicao: (Map<String, String?>) -> Boolean,
    ): Map<String, String?> {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        var resultado = lerResultadoFixture()
        while (!condicao(resultado) && SystemClock.uptimeMillis() < limite) {
            Thread.sleep(100)
            resultado = lerResultadoFixture()
        }
        return resultado
    }

    private fun afirmarCanaisPadrao() {
        val ativa = gerenciadorNotificacoes.getNotificationChannel(CanaisSessao.ATIVA)
        assertNotNull(ativa)
        assertEquals(NotificationManager.IMPORTANCE_LOW, ativa.importance)
        assertNull(ativa.sound)
        assertFalse(ativa.shouldVibrate())

        val eventos = gerenciadorNotificacoes.getNotificationChannel(CanaisSessao.EVENTOS)
        assertNotNull(eventos)
        assertEquals(Settings.System.DEFAULT_NOTIFICATION_URI, eventos.sound)
        assertFalse(eventos.shouldVibrate())
        assertNull(eventos.vibrationPattern)

        val inicial = gerenciadorNotificacoes.getNotificationChannel(CanaisSessao.INICIAL)
        assertNotNull(inicial)
        assertEquals(Settings.System.DEFAULT_NOTIFICATION_URI, inicial.sound)
        assertTrue(inicial.shouldVibrate())
        assertArrayEquals(longArrayOf(0L, 100L), inicial.vibrationPattern)
    }

    @Test
    fun toqueAbreFixtureEmAteDoisSegundosComNotificacoesEIniciaSemBotao() {
        trazerAppParaFrente()
        val tempoInicio = SystemClock.uptimeMillis()
        val resultado = runBlocking { casoDeUso().executar(pastime()) }
        assertEquals(ResultadoInicioSessao.Iniciada, resultado)
        assertTrue("Fixture deveria abrir", aguardarPacote { it == pacoteFixture })
        val tempoAbertura = SystemClock.uptimeMillis() - tempoInicio
        assertTrue("Abertura levou ${tempoAbertura}ms (limite 2000ms)", tempoAbertura <= 2_000)

        val inicial =
            aguardarNotificacao(IdsNotificacaoSessao.INICIAL) {
                titulo(it) == "Sessão iniciada"
            }
        assertNotNull("Notificação inicial deveria existir", inicial)
        val persistente =
            aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE) {
                titulo(it) == "Sessão ativa · 0 min"
            }
        assertNotNull("Notificação persistente deveria existir", persistente)
        assertTrue(persistente!!.actions.isNullOrEmpty())
        assertEquals(CanaisSessao.ATIVA, persistente.channelId)
        afirmarCanaisPadrao()

        val tempoSaida = SystemClock.uptimeMillis()
        executarShell("input keyevent KEYCODE_HOME")
        assertTrue("Sessão deveria encerrar em ate 5s", aguardarSemSessao(5_000))
        val tempoEncerramento = SystemClock.uptimeMillis() - tempoSaida
        assertTrue("Encerramento levou ${tempoEncerramento}ms", tempoEncerramento <= 5_000)
        assertTrue(
            "Notificação persistente deveria sumir",
            aguardarCondicao(3_000) { notificacaoAtiva(IdsNotificacaoSessao.PERSISTENTE) == null },
        )
        assertNull("Sessao abaixo de 60s nao gera notificacao final", notificacaoAtiva(IdsNotificacaoSessao.FINAL))
        assertTrue("Sessao abaixo de 60s nao grava CSV", sessoesCsv().isEmpty())
    }

    @Test
    fun sessaoComBlocoRegistraNoCsvESoNotificaFinalComTextoEscapado() {
        trazerAppParaFrente()
        val nomeComCaracteres = "Leitura, \"teste\""
        val base = Instant.now().minusSeconds(305)
        val resultado =
            runBlocking {
                casoDeUso(relogio = Relogio { base })
                    .executar(pastime(nome = nomeComCaracteres))
            }
        assertEquals(ResultadoInicioSessao.Iniciada, resultado)
        assertTrue(aguardarPacote { it == pacoteFixture })

        val bloco =
            aguardarNotificacao(IdsNotificacaoSessao.BLOCO_BASE + 1) {
                titulo(it) == "Bloco de 5 min concluído"
            }
        assertNotNull("Aviso de bloco deveria existir", bloco)
        assertEquals(CanaisSessao.EVENTOS, bloco!!.channelId)
        val persistente =
            aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE) {
                titulo(it) == "Sessão ativa · 5 min"
            }
        assertNotNull("Persistente deveria atualizar para 5 min", persistente)
        assertTrue(persistente!!.actions.isNullOrEmpty())

        val tempoSaida = SystemClock.uptimeMillis()
        executarShell("input keyevent KEYCODE_HOME")
        val final =
            aguardarNotificacao(IdsNotificacaoSessao.FINAL, 5_000) {
                titulo(it) == "Sessão registrada: 5 min"
            }
        val tempoFinal = SystemClock.uptimeMillis() - tempoSaida
        assertNotNull("Notificação final deveria existir", final)
        assertTrue("Notificação final levou ${tempoFinal}ms", tempoFinal <= 5_000)
        assertEquals(CanaisSessao.EVENTOS, final!!.channelId)
        assertTrue(aguardarSemSessao(5_000))
        assertTrue(
            "Persistente deveria sumir",
            aguardarCondicao(3_000) { notificacaoAtiva(IdsNotificacaoSessao.PERSISTENTE) == null },
        )

        val sessoes = aguardarSessoesCsv(1)
        assertEquals(1, sessoes.size)
        val sessao = sessoes.single()
        assertEquals("App de teste", sessao.aplicativo)
        assertEquals(nomeComCaracteres, sessao.atividade)
        assertEquals(base.toEpochMilli(), sessao.inicio.toEpochMilli())
        assertTrue(sessao.duracaoSegundos >= 300)
        assertTrue(sessao.duracaoSegundos < 420)
        val bruto = arquivoCsv.readText()
        assertFalse(bruto.contains("content://"))
        assertFalse(bruto.contains("Meu livro.epub"))
        assertFalse(bruto.contains("00000000-0000-4000-8000-000000000060"))
        assertTrue(bruto.startsWith(CsvSessoes.CABECALHO))
    }

    @Test
    fun sessaoComArquivoAbreActionViewComUriMimeEGrantESemUriNoCsv() {
        trazerAppParaFrente()
        val uriSintetica = "content://$autoridadeFixture/ultimo"
        val arquivo =
            LinkedFile(
                uri = uriSintetica,
                fileName = "Meu livro.epub",
                mimeType = "application/epub+zip",
            )
        val avaliador =
            AvaliadorDisponibilidade(
                AndroidAppAvailabilityChecker(app),
                object : FileAvailabilityChecker {
                    override fun arquivoAcessivel(uri: String): Boolean = true
                },
                AndroidAppFileAcceptanceChecker(app),
            )
        val base = Instant.now().minusSeconds(305)
        val resultado =
            runBlocking {
                casoDeUso(avaliador = avaliador, relogio = Relogio { base })
                    .executar(pastime(arquivo = arquivo))
            }
        assertEquals(ResultadoInicioSessao.Iniciada, resultado)
        assertTrue(aguardarPacote { it == pacoteFixture })

        val recebido =
            aguardarResultadoFixture {
                it["acao"] == Intent.ACTION_VIEW && it["uri"] == uriSintetica
            }
        assertEquals(Intent.ACTION_VIEW, recebido["acao"])
        assertEquals(uriSintetica, recebido["uri"])
        assertEquals("application/epub+zip", recebido["mime"])
        assertEquals("1", recebido["flagLeitura"])

        assertNotNull(
            aguardarNotificacao(IdsNotificacaoSessao.BLOCO_BASE + 1) {
                titulo(it) == "Bloco de 5 min concluído"
            },
        )
        executarShell("input keyevent KEYCODE_HOME")
        val final =
            aguardarNotificacao(IdsNotificacaoSessao.FINAL, 5_000) {
                titulo(it) == "Sessão registrada: 5 min"
            }
        assertNotNull(final)
        assertTrue(aguardarSemSessao(5_000))

        val sessao = aguardarSessoesCsv(1).single()
        assertEquals("App de teste", sessao.aplicativo)
        assertEquals("Meu livro", sessao.atividade)
        assertTrue(sessao.duracaoSegundos >= 300)
        val bruto = arquivoCsv.readText()
        assertFalse(bruto.contains(uriSintetica))
        assertFalse(bruto.contains("Meu livro.epub"))
        assertFalse(bruto.contains("content://"))
    }

    @Test
    fun bloquearTelaEncerraSessaoSemFinalNemCsvAbaixoDe60s() {
        trazerAppParaFrente()
        val resultado = runBlocking { casoDeUso().executar(pastime()) }
        assertEquals(ResultadoInicioSessao.Iniciada, resultado)
        assertTrue(aguardarPacote { it == pacoteFixture })
        assertNotNull(
            aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE) {
                titulo(it) == "Sessão ativa · 0 min"
            },
        )
        try {
            executarShell("input keyevent KEYCODE_SLEEP")
            assertTrue("Sessao deveria encerrar com tela desligada", aguardarSemSessao(5_000))
            assertFalse("Tela deveria ter desligado", powerManager.isInteractive)
        } finally {
            executarShell("input keyevent KEYCODE_WAKEUP")
            executarShell("wm dismiss-keyguard")
        }
        assertTrue(
            "Persistente deveria sumir",
            aguardarCondicao(3_000) { notificacaoAtiva(IdsNotificacaoSessao.PERSISTENTE) == null },
        )
        assertNull(notificacaoAtiva(IdsNotificacaoSessao.FINAL))
        assertTrue(sessoesCsv().isEmpty())
    }

    @Test
    fun trocarDeAppEncerraSessaoSemRegistroAbaixoDe60s() {
        trazerAppParaFrente()
        val resultado = runBlocking { casoDeUso().executar(pastime()) }
        assertEquals(ResultadoInicioSessao.Iniciada, resultado)
        assertTrue(aguardarPacote { it == pacoteFixture })
        assertNotNull(
            aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE) {
                titulo(it) == "Sessão ativa · 0 min"
            },
        )
        executarShell("am start -a android.settings.SETTINGS")
        assertTrue("Sessao deveria encerrar ao trocar de app", aguardarSemSessao(5_000))
        assertTrue(
            "Persistente deveria sumir",
            aguardarCondicao(3_000) { notificacaoAtiva(IdsNotificacaoSessao.PERSISTENTE) == null },
        )
        assertNull(notificacaoAtiva(IdsNotificacaoSessao.FINAL))
        assertTrue(sessoesCsv().isEmpty())
    }

    @Test
    fun revogacaoDoAcessoUsoEncerraComUltimoInstanteValido() {
        trazerAppParaFrente()
        val base = Instant.now().minusSeconds(305)
        val resultado =
            runBlocking {
                casoDeUso(relogio = Relogio { base }).executar(pastime())
            }
        assertEquals(ResultadoInicioSessao.Iniciada, resultado)
        assertTrue(aguardarPacote { it == pacoteFixture })
        assertNotNull(
            aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE) {
                titulo(it) == "Sessão ativa · 5 min"
            },
        )
        try {
            val instanteRevogacao = Instant.now()
            executarShell("appops set ${app.packageName} GET_USAGE_STATS ignore")
            assertTrue("Sessao deveria encerrar apos revogacao", aguardarSemSessao(5_000))
            val sessao = aguardarSessoesCsv(1).single()
            assertEquals("App de teste", sessao.aplicativo)
            assertTrue(sessao.duracaoSegundos >= 300)
            assertFalse(
                "Fim deve ser o ultimo instante valido",
                sessao.fim.isAfter(instanteRevogacao.plusSeconds(1)),
            )
        } finally {
            executarShell("appops set ${app.packageName} GET_USAGE_STATS allow")
        }
        assertNotNull(
            aguardarNotificacao(IdsNotificacaoSessao.FINAL, 3_000) {
                titulo(it) == "Sessão registrada: 5 min"
            },
        )
    }

    @Test
    fun segundaSessaoEhBloqueadaEnquantoPrimeiraAtiva() {
        trazerAppParaFrente()
        val resultado = runBlocking { casoDeUso().executar(pastime(nome = "Primeiro")) }
        assertEquals(ResultadoInicioSessao.Iniciada, resultado)
        assertTrue(aguardarPacote { it == pacoteFixture })
        assertNotNull(
            aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE) {
                titulo(it) == "Sessão ativa · 0 min"
            },
        )

        val resolvedor = ResolvedorContador()
        val segunda =
            runBlocking {
                casoDeUso(resolvedor = resolvedor)
                    .executar(pastime(id = "00000000-0000-4000-8000-000000000061", nome = "Segundo"))
            }
        assertEquals(ResultadoInicioSessao.SessaoJaAtiva, segunda)
        assertTrue(resolvedor.alvos.isEmpty())
        assertEquals("Primeiro", EstadoSessaoAtivaProcesso.atual()?.customName)
        assertEquals(CanaisSessao.ATIVA, notificacaoAtiva(IdsNotificacaoSessao.PERSISTENTE)?.channelId)

        executarShell("input keyevent KEYCODE_HOME")
        assertTrue(aguardarSemSessao(5_000))
    }

    @Test
    fun falhaDeEscritaDoCsvGuardaPendenciaSemBloquearNovaSessao() {
        trazerAppParaFrente()
        runBlocking { prefs.definirPastaCsvUri("content://com.erickmacena.retome.provedor-inexistente/pasta") }
        val base = Instant.now().minusSeconds(305)
        val resultado =
            runBlocking {
                casoDeUso(relogio = Relogio { base }).executar(pastime())
            }
        assertEquals(ResultadoInicioSessao.Iniciada, resultado)
        assertTrue(aguardarPacote { it == pacoteFixture })
        assertNotNull(
            aguardarNotificacao(IdsNotificacaoSessao.BLOCO_BASE + 1) {
                titulo(it) == "Bloco de 5 min concluído"
            },
        )
        executarShell("input keyevent KEYCODE_HOME")
        assertTrue(aguardarSemSessao(5_000))

        val limite = SystemClock.uptimeMillis() + 5_000
        var pendentes = diretorioSessionStore.listFiles().orEmpty().filter { it.name.endsWith(".json") }
        while (pendentes.isEmpty() && SystemClock.uptimeMillis() < limite) {
            Thread.sleep(100)
            pendentes = diretorioSessionStore.listFiles().orEmpty().filter { it.name.endsWith(".json") }
        }
        assertEquals(1, pendentes.size)
        val json = Json.parseToJsonElement(pendentes.single().readText()).jsonObject
        assertEquals("pendente", json["estado"]?.jsonPrimitive?.content)
        assertEquals("App de teste", json["aplicativo"]?.jsonPrimitive?.content)
        assertEquals("Meu livro", json["atividade"]?.jsonPrimitive?.content)
        assertTrue((json["duracao_segundos"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0) >= 300)
        assertTrue(sessoesCsv().isEmpty())
        assertNull(EstadoSessaoAtivaProcesso.atual())

        runBlocking { prefs.definirPastaCsvUri(null) }
        trazerAppParaFrente()
        val nova = runBlocking { casoDeUso().executar(pastime(nome = "Nova")) }
        assertEquals(ResultadoInicioSessao.Iniciada, nova)
        assertTrue(aguardarPacote { it == pacoteFixture })
        executarShell("input keyevent KEYCODE_HOME")
        assertTrue(aguardarSemSessao(5_000))
    }

    @Test
    fun appDesativadoOuArquivoSemPermissaoNaoIniciaSessao() {
        trazerAppParaFrente()
        executarShell("pm disable-user --user 0 $pacoteFixture")
        try {
            val desativado = runBlocking { casoDeUso().executar(pastime()) }
            assertEquals(
                ResultadoInicioSessao.Indisponivel(
                    com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade.APP_INDISPONIVEL,
                ),
                desativado,
            )
            assertNull(EstadoSessaoAtivaProcesso.atual())
            assertTrue(sessoesCsv().isEmpty())
        } finally {
            executarShell("pm enable $pacoteFixture")
        }

        val naoInstalado =
            runBlocking {
                casoDeUso().executar(pastime(nome = "Inexistente", pacote = "$pacoteFixture.inexistente"))
            }
        assertEquals(
            ResultadoInicioSessao.Indisponivel(
                com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade.APP_INDISPONIVEL,
            ),
            naoInstalado,
        )
        assertNull(EstadoSessaoAtivaProcesso.atual())

        val arquivoSemPermissao =
            LinkedFile(
                uri = "content://$autoridadeFixture/ultimo",
                fileName = "Meu livro.epub",
                mimeType = "application/epub+zip",
            )
        val indisponivelArquivo =
            runBlocking {
                casoDeUso().executar(pastime(nome = "Outro", arquivo = arquivoSemPermissao))
            }
        assertEquals(
            ResultadoInicioSessao.Indisponivel(
                com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade.ARQUIVO_INDISPONIVEL,
            ),
            indisponivelArquivo,
        )
        assertNull(EstadoSessaoAtivaProcesso.atual())
        assertNull(aguardarNotificacao(IdsNotificacaoSessao.PERSISTENTE, 500) { true })
    }

    @Test
    fun snapshotDoServicoExigeCamposValidos() {
        val valido =
            SessaoEmAndamento(
                inicio = Instant.parse("2026-12-22T15:00:00.000Z"),
                targetPackage = pacoteFixture,
                appLabel = "App de teste",
                customName = "Meu livro",
                intervaloMinutos = 5,
            )
        val extraido = ServicoSessao.extrairSnapshot(ServicoSessao.intent(app, valido))
        assertEquals(valido, extraido)
        assertNull(ServicoSessao.extrairSnapshot(null))
        assertNull(ServicoSessao.extrairSnapshot(Intent(app, ServicoSessao::class.java)))
    }

    private fun aguardarCondicao(
        tempoLimiteMs: Long,
        condicao: () -> Boolean,
    ): Boolean {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        while (SystemClock.uptimeMillis() < limite) {
            if (condicao()) return true
            Thread.sleep(100)
        }
        return condicao()
    }
}
