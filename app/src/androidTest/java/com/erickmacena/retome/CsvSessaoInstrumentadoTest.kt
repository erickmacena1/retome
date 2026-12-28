package com.erickmacena.retome

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.data.sessao.AndroidPermissaoPastaCsv
import com.erickmacena.retome.data.sessao.ArmazenamentoInternoCsv
import com.erickmacena.retome.data.sessao.ArmazenamentoSafCsv
import com.erickmacena.retome.data.sessao.CsvSessaoRepository
import com.erickmacena.retome.data.sessao.DocumentoCsvSaf
import com.erickmacena.retome.data.sessao.ResultadoEscritaSessao
import com.erickmacena.retome.data.sessao.ResultadoLeituraSessoes
import com.erickmacena.retome.data.sessao.ResultadoOperacaoPasta
import com.erickmacena.retome.domain.sessao.CsvSessoes
import com.erickmacena.retome.domain.sessao.Sessao
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Instant
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class CsvSessaoInstrumentadoTest {
    @get:Rule
    val regra = createAndroidComposeRule<ComponentActivity>()

    private val instrumentacao = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacao.targetContext
    private val nomePasta = "RetomeSafTeste${System.currentTimeMillis()}"
    private val tempoLimiteMs = 30_000L
    private var marcador: Uri? = null
    private var arvoreSelecionada: Uri? = null

    @After
    fun limpar() {
        executarShell("input keyevent KEYCODE_HOME")
        arvoreSelecionada?.let { uri ->
            runCatching {
                contexto.contentResolver.releasePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
        }
        marcador?.let { uri -> runCatching { contexto.contentResolver.delete(uri, null, null) } }
        executarShell("rm -rf '/storage/emulated/0/Download/$nomePasta'")
    }

    private fun sessao(
        inicio: String,
        duracao: Int,
        atividade: String = "Meu livro",
        aplicativo: String = "App Azul",
    ): Sessao {
        val inicioInstant = Instant.parse(inicio)
        return Sessao(
            aplicativo = aplicativo,
            atividade = atividade,
            inicio = inicioInstant,
            fim = inicioInstant.plusSeconds(duracao.toLong()),
            duracaoSegundos = duracao,
        )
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

    private fun criarPastaSintetica(): String {
        val valores =
            ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, "marcador.txt")
                put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$nomePasta")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
        val uri = contexto.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
        assertNotNull("Deveria criar marcador sintetico no Download", uri)
        marcador = uri
        contexto.contentResolver.openOutputStream(uri!!)?.use { it.write("sintetico".toByteArray()) }
        valores.clear()
        valores.put(MediaStore.Downloads.IS_PENDING, 0)
        contexto.contentResolver.update(uri, valores, null, null)
        return "primary:${Environment.DIRECTORY_DOWNLOADS}/$nomePasta"
    }

    private class EscolherPastaContrato(
        private val uriInicial: Uri,
    ) : ActivityResultContract<Unit, Uri?>() {
        override fun createIntent(
            context: Context,
            input: Unit,
        ): Intent =
            Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                .addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION,
                ).putExtra(DocumentsContract.EXTRA_INITIAL_URI, uriInicial)

        override fun parseResult(
            resultCode: Int,
            intent: Intent?,
        ): Uri? = if (resultCode == Activity.RESULT_OK) intent?.data else null
    }

    private fun procurarBotao(
        node: AccessibilityNodeInfo,
        rotulos: List<String>,
    ): AccessibilityNodeInfo? {
        val texto = node.text?.toString().orEmpty()
        val descricao = node.contentDescription?.toString().orEmpty()
        val combina =
            rotulos.any {
                texto.equals(it, ignoreCase = true) ||
                    descricao.equals(it, ignoreCase = true) ||
                    texto.contains(it, ignoreCase = true)
            }
        if (combina && node.isClickable) return node
        for (indice in 0 until node.childCount) {
            val filho = node.getChild(indice) ?: continue
            val encontrado = procurarBotao(filho, rotulos)
            if (encontrado != null) return encontrado
        }
        return null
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

    private fun aguardarEClicar(
        rotulos: List<String>,
        tempoLimite: Long = tempoLimiteMs,
    ) {
        val limite = SystemClock.uptimeMillis() + tempoLimite
        while (SystemClock.uptimeMillis() < limite) {
            val raiz = instrumentacao.uiAutomation.rootInActiveWindow
            val alvo = raiz?.let { procurarBotao(it, rotulos) }
            if (alvo != null) {
                clicarOuTocar(alvo)
                return
            }
            Thread.sleep(200)
        }
        val raiz = instrumentacao.uiAutomation.rootInActiveWindow
        val rotulosTela = mutableListOf<String>()
        if (raiz != null) coletarRotulos(raiz, rotulosTela)
        throw AssertionError("Botao esperado nao apareceu: $rotulos; tela: $rotulosTela")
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

    private fun escolherPasta(): Uri {
        val idDocumento = criarPastaSintetica()
        val uriInicial = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", idDocumento)
        val contrato = EscolherPastaContrato(uriInicial)
        val recebida = AtomicReference<Uri?>()
        val lancador = AtomicReference<ManagedActivityResultLauncher<Unit, Uri?>?>()
        regra.setContent {
            val l = rememberLauncherForActivityResult(contrato) { uri -> recebida.set(uri) }
            SideEffect { lancador.set(l) }
        }
        regra.waitForIdle()
        regra.runOnUiThread { lancador.get()?.launch(Unit) }

        aguardarEClicar(listOf("Use this folder", "Usar esta pasta"))
        aguardarEClicar(listOf("Allow", "Permitir"))

        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        while (recebida.get() == null && SystemClock.uptimeMillis() < limite) {
            Thread.sleep(100)
        }
        val uri = recebida.get()
        assertNotNull("O seletor deveria devolver a arvore da pasta sintetica", uri)
        arvoreSelecionada = uri
        return uri!!
    }

    private fun criarRepositorio(
        prefs: FakePreferenciasRepository,
        arquivoInterno: File,
    ): CsvSessaoRepository =
        CsvSessaoRepository(
            armazenamentoInterno = ArmazenamentoInternoCsv(arquivoInterno),
            abrirPasta = { uri -> ArmazenamentoSafCsv(contexto, Uri.parse(uri)) },
            preferenciasRepository = prefs,
            permissoesPasta = AndroidPermissaoPastaCsv(contexto),
        )

    @Test
    fun armazenamentoInternoGravaCabecalhoAnexaELeSessaoReal() {
        val pasta = File(contexto.cacheDir, "csv-interno-${System.nanoTime()}")
        val arquivo = File(pasta, "sessoes.csv")
        try {
            val prefs = FakePreferenciasRepository(Preferencias())
            val repositorio = criarRepositorio(prefs, arquivo)
            val primeira =
                sessao(
                    inicio = "2025-12-20T12:00:00.123Z",
                    duracao = 1920,
                    atividade = "Meu livro, \"especial\"",
                    aplicativo = "App Azul",
                )

            val leituraInicial = runBlocking { repositorio.lerSessoes() }
            assertTrue(leituraInicial is ResultadoLeituraSessoes.Sucesso)
            assertTrue(arquivo.isFile)
            assertEquals(CsvSessoes.formatarCabecalho(), arquivo.readText())

            assertEquals(ResultadoEscritaSessao.SUCESSO, runBlocking { repositorio.registrarSessao(primeira) })
            assertEquals(
                CsvSessoes.formatarCabecalho() + CsvSessoes.formatarLinha(primeira) + "\n",
                arquivo.readText(),
            )
            val segunda = sessao(inicio = "2025-12-20T13:00:00.000Z", duracao = 1200)
            assertEquals(ResultadoEscritaSessao.SUCESSO, runBlocking { repositorio.registrarSessao(segunda) })
            assertEquals(3, arquivo.readLines().size)

            arquivo.appendText("linha invalida sem campos\n")
            val lido = runBlocking { repositorio.lerSessoes() } as ResultadoLeituraSessoes.Sucesso
            assertEquals(listOf(primeira, segunda), lido.sessoes)
            assertEquals(1, lido.linhasInvalidas)
        } finally {
            pasta.deleteRecursively()
        }
    }

    @Test
    fun safRealCopiaComConflitoSubstituiMantemPermissaoELeSessao() {
        val interno = File(contexto.filesDir, "csv-saf-${System.nanoTime()}.csv")
        try {
            val prefs = FakePreferenciasRepository(Preferencias())
            val repositorio = criarRepositorio(prefs, interno)
            val primeira = sessao(inicio = "2025-12-20T12:00:00.000Z", duracao = 1920)
            assertEquals(ResultadoEscritaSessao.SUCESSO, runBlocking { repositorio.registrarSessao(primeira) })

            val arvore = escolherPasta()
            val documento = DocumentoCsvSaf(contexto, arvore)
            val existente = documento.criar()
            assertNotNull("Deveria criar sessoes.csv na pasta sintetica", existente)
            documento.escrever(
                existente!!,
                CsvSessoes.formatarCabecalho() +
                    "Outro app,Registro antigo,2025-01-01T00:00:00.000Z," +
                    "2025-01-01T00:05:00.000Z,300\n",
                "wt",
            )

            assertEquals(
                ResultadoOperacaoPasta.CONFLITO,
                runBlocking { repositorio.selecionarPasta(arvore.toString()) },
            )
            assertNull(prefs.atual.pastaCsvUri)
            assertTrue(documento.ler(existente)!!.contains("Registro antigo"))

            assertEquals(
                ResultadoOperacaoPasta.SUCESSO,
                runBlocking { repositorio.substituirPasta(arvore.toString()) },
            )
            assertEquals(arvore.toString(), prefs.atual.pastaCsvUri)
            val persistida =
                contexto.contentResolver.persistedUriPermissions.any {
                    it.uri == arvore && it.isReadPermission && it.isWritePermission
                }
            assertTrue("Permissao persistente da pasta deveria ser mantida", persistida)
            val aposSubstituir = documento.ler(existente)!!
            assertTrue(aposSubstituir.contains("Meu livro"))
            assertFalse(aposSubstituir.contains("Registro antigo"))

            val segunda =
                sessao(
                    inicio = "2025-12-20T13:00:00.000Z",
                    duracao = 1200,
                    atividade = "Caminhada",
                )
            assertEquals(ResultadoEscritaSessao.SUCESSO, runBlocking { repositorio.registrarSessao(segunda) })
            val lido = runBlocking { repositorio.lerSessoes() } as ResultadoLeituraSessoes.Sucesso
            assertEquals(listOf(primeira, segunda), lido.sessoes)
            assertTrue(documento.ler(existente)!!.lines().size >= 4)
        } finally {
            interno.delete()
        }
    }
}
