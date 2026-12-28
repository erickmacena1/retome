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
import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.platform.files.AndroidAppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.AndroidFileAvailabilityChecker
import com.erickmacena.retome.platform.files.AndroidFileMetadataReader
import com.erickmacena.retome.platform.files.AndroidUriPermissionStore
import com.erickmacena.retome.platform.files.FileMimeResolver
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import com.erickmacena.retome.platform.launch.AndroidResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.ResultadoAbertura
import com.erickmacena.retome.platform.launch.TargetAppLauncher
import com.erickmacena.retome.platform.pacote.AndroidAppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class DocumentosReaisTest {
    @get:Rule
    val regra = createAndroidComposeRule<ComponentActivity>()

    private val instrumentacao = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacao.targetContext

    private val pacotePadrao = "com.erickmacena.retome.fixture"
    private val pacoteSemSuporte = "com.erickmacena.retome.fixture.semsuporte"
    private val autoridadePadrao = "$pacotePadrao.resultado"
    private val nomeArquivoSintetico = "Meu livro.epub"
    private val tempoLimiteSeletorMs = 30_000L
    private var arquivoCriado: Uri? = null

    @After
    fun limpar() {
        executarShell("input keyevent KEYCODE_HOME")
        arquivoCriado?.let { contexto.contentResolver.delete(it, null, null) }
        arquivoCriado = null
    }

    private fun criarArquivoSintetico(): Uri {
        val valores =
            ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, nomeArquivoSintetico)
                put(MediaStore.Downloads.MIME_TYPE, "application/epub+zip")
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
        return uri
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

    private class AbrirDocumentoContrato(
        private val uriInicial: Uri,
    ) : ActivityResultContract<Unit, Uri?>() {
        override fun createIntent(
            context: Context,
            input: Unit,
        ): Intent =
            Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                .putExtra(DocumentsContract.EXTRA_INITIAL_URI, uriInicial)

        override fun parseResult(
            resultCode: Int,
            intent: Intent?,
        ): Uri? = if (resultCode == Activity.RESULT_OK) intent?.data else null
    }

    private fun abrirSeletorDeArquivo(): Uri {
        arquivoCriado = criarArquivoSintetico()
        val uriInicial =
            DocumentsContract.buildDocumentUri(
                "com.android.externalstorage.documents",
                "primary:Download",
            )
        val contrato = AbrirDocumentoContrato(uriInicial)
        val recebida = AtomicReference<Uri?>()
        val lancador = AtomicReference<ManagedActivityResultLauncher<Unit, Uri?>?>()
        regra.setContent {
            val l = rememberLauncherForActivityResult(contrato) { uri -> recebida.set(uri) }
            SideEffect { lancador.set(l) }
        }
        regra.waitForIdle()
        regra.runOnUiThread { lancador.get()?.launch(Unit) }

        aguardarEClicarNoArquivo()

        val limite = SystemClock.uptimeMillis() + tempoLimiteSeletorMs
        while (recebida.get() == null && SystemClock.uptimeMillis() < limite) {
            Thread.sleep(100)
        }
        val uri = recebida.get()
        assertNotNull("O seletor deveria devolver a URI do arquivo sintetico", uri)
        return uri!!
    }

    private fun aguardarEClicarNoArquivo(tempoLimiteMs: Long = tempoLimiteSeletorMs) {
        val limite = SystemClock.uptimeMillis() + tempoLimiteMs
        while (SystemClock.uptimeMillis() < limite) {
            val raiz = instrumentacao.uiAutomation.rootInActiveWindow
            val alvo = raiz?.let { procurarTexto(it, nomeArquivoSintetico) }
            if (alvo != null) {
                clicarOuTocar(alvo)
                return
            }
            Thread.sleep(200)
        }
        val raiz = instrumentacao.uiAutomation.rootInActiveWindow
        val rotulos = mutableListOf<String>()
        if (raiz != null) coletarRotulos(raiz, rotulos)
        throw AssertionError("Arquivo sintetico nao apareceu no seletor de documentos: $rotulos")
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

    private fun limparResultadoFixture() {
        executarShell("am force-stop $pacotePadrao")
        contexto.contentResolver.delete(Uri.parse("content://$autoridadePadrao/ultimo"), null, null)
    }

    private fun grantsDeUri(): String =
        executarShellSaida("dumpsys uri_grants") + executarShellSaida("dumpsys activity permissions")

    private fun lerResultadoFixture(): Map<String, String?> {
        val uri = Uri.parse("content://$autoridadePadrao/ultimo")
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

    @Test
    fun fluxoDeDocumentoRealComPermissaoPersistenteEAberturaNaFixture() {
        val uri = abrirSeletorDeArquivo()
        val uriTexto = uri.toString()

        val metadados = AndroidFileMetadataReader(contexto).ler(uriTexto)
        assertNotNull(metadados)
        assertEquals(nomeArquivoSintetico, metadados?.fileName)
        val resolvido = FileMimeResolver().resolver(metadados!!.fileName, metadados.mimeTypeProvedor)
        assertTrue(resolvido.conhecido)
        assertEquals("application/epub+zip", resolvido.mimeType)

        val store = AndroidUriPermissionStore(contexto)
        val permissoes = LinkedFilePermissionManager(store)
        val grantsAntes = grantsDeUri()
        assertFalse(permissoes.possuiPermissaoLeitura(uriTexto))
        assertTrue(permissoes.solicitarPermissaoLeitura(uriTexto))
        assertTrue(permissoes.possuiPermissaoLeitura(uriTexto))
        val grantsDepois = grantsDeUri()
        assertTrue(grantsDepois.contains(contexto.packageName))
        assertTrue(grantsDepois.contains(uriTexto))
        assertFalse(grantsAntes == grantsDepois)

        regra.activityRule.scenario.recreate()
        regra.waitForIdle()
        assertTrue(permissoes.possuiPermissaoLeitura(uriTexto))

        val linkedFile =
            LinkedFile(
                uri = uriTexto,
                fileName = nomeArquivoSintetico,
                mimeType = resolvido.mimeType,
            )
        val pastime =
            Pastime(
                id = PastimeId("00000000-0000-4000-8000-000000000001"),
                targetPackage = pacotePadrao,
                appLabel = "App de teste",
                linkedFile = linkedFile,
            )
        val arquivoChecker = AndroidFileAvailabilityChecker(contexto, permissoes)
        val avaliador =
            AvaliadorDisponibilidade(
                appChecker = AndroidAppAvailabilityChecker(contexto),
                arquivoChecker = arquivoChecker,
                aceiteChecker = AndroidAppFileAcceptanceChecker(contexto),
            )
        assertTrue(avaliador.avaliar(pastime).disponivel)
        assertEquals(
            ProblemaDisponibilidade.TIPO_NAO_ACEITO,
            avaliador.avaliar(pastime.copy(targetPackage = pacoteSemSuporte)).problema,
        )

        limparResultadoFixture()
        val launcher = TargetAppLauncher(AndroidResolvedorIntentsAbertura(contexto))
        assertEquals(ResultadoAbertura.Aberto, launcher.abrir(pastime))
        val resultado = aguardarResultadoFixture { it["acao"] == Intent.ACTION_VIEW }
        assertEquals(Intent.ACTION_VIEW, resultado["acao"])
        assertEquals(uriTexto, resultado["uri"])
        assertEquals("application/epub+zip", resultado["mime"])
        assertEquals("1", resultado["flagLeitura"])
        assertEquals("1", resultado["leituraConcedida"])

        executarShell("input keyevent KEYCODE_HOME")
        val referenciadas = LinkedFilePermissionManager.referenciadas(listOf(pastime))
        assertFalse(permissoes.liberarSeNaoReferenciada(uriTexto, referenciadas, uriPastaCsv = null))
        assertTrue(permissoes.possuiPermissaoLeitura(uriTexto))

        assertTrue(permissoes.liberarSeNaoReferenciada(uriTexto, emptySet(), uriPastaCsv = null))
        assertFalse(permissoes.possuiPermissaoLeitura(uriTexto))
        assertFalse(arquivoChecker.arquivoAcessivel(uriTexto))
        assertEquals(
            ProblemaDisponibilidade.ARQUIVO_INDISPONIVEL,
            avaliador.avaliar(pastime).problema,
        )
        assertFalse(permissoes.liberarSeNaoReferenciada(uriTexto, emptySet(), uriPastaCsv = null))
        val grantsFinais = executarShellSaida("dumpsys uri_grants")
        assertFalse(grantsFinais.contains(uriTexto))
    }
}
