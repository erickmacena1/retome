package com.erickmacena.retome

import android.content.Intent
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.platform.files.AndroidAppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.AndroidFileMetadataReader
import com.erickmacena.retome.platform.files.ResultadoAceiteTipo
import com.erickmacena.retome.platform.launch.AndroidResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.MotivoFalhaAbertura
import com.erickmacena.retome.platform.launch.ResultadoAbertura
import com.erickmacena.retome.platform.launch.TargetAppLauncher
import com.erickmacena.retome.platform.pacote.AndroidAppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AndroidInstalledAppCatalog
import com.erickmacena.retome.platform.pacote.AndroidPastimeIconProvider
import com.erickmacena.retome.platform.pacote.DisponibilidadeApp
import com.erickmacena.retome.platform.pacote.PastimeIcon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IntegracoesFixtureTest {
    private val instrumentacao = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacao.targetContext

    private val pacotePadrao = "com.erickmacena.retome.fixture"
    private val pacoteSemSuporte = "com.erickmacena.retome.fixture.semsuporte"
    private val pacoteSemIntent = "com.erickmacena.retome.fixture.semintent"
    private val pacoteInexistente = "com.erickmacena.retome.fixture.inexistente"
    private val autoridadePadrao = "$pacotePadrao.resultado"

    @Before
    fun preparar() {
        executarShell("input keyevent KEYCODE_HOME")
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

    private fun limparResultadoFixture() {
        executarShell("am force-stop $pacotePadrao")
        contexto.contentResolver.delete(Uri.parse("content://$autoridadePadrao/ultimo"), null, null)
    }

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

    private fun pastime(
        pacote: String = pacotePadrao,
        arquivo: LinkedFile? = null,
    ) = Pastime(
        id = PastimeId("00000000-0000-4000-8000-000000000001"),
        targetPackage = pacote,
        appLabel = "App de teste",
        linkedFile = arquivo,
    )

    @Test
    fun catalogoListaAppsLancaveisComRotuloEIconeEmRuntime() {
        val catalogo = AndroidInstalledAppCatalog(contexto)

        val apps = catalogo.listarAppsLancaveis()
        val fixture = apps.firstOrNull { it.pacote == pacotePadrao }
        assertNotNull("Fixture padrao deveria estar instalada e visivel", fixture)
        assertEquals("App de teste", fixture?.rotulo)
        assertNotNull("Icone do app deveria ser carregado em runtime", fixture?.icone)
        assertTrue(apps.none { it.pacote == contexto.packageName })
        assertEquals("App de teste", catalogo.rotuloDoPacote(pacotePadrao))
        assertNull(catalogo.rotuloDoPacote(pacoteInexistente))

        val icones = AndroidPastimeIconProvider(contexto)
        assertTrue(icones.iconeDe(pacotePadrao) is PastimeIcon.IconeDoApp)
        assertEquals(PastimeIcon.Fallback, icones.iconeDe(pacoteInexistente))
    }

    @Test
    fun disponibilidadeDistingueInstaladoDesativadoSemIntentENaoInstalado() {
        val verificador = AndroidAppAvailabilityChecker(contexto)
        assertEquals(DisponibilidadeApp.DISPONIVEL, verificador.verificar(pacotePadrao))
        assertEquals(DisponibilidadeApp.SEM_INTENT, verificador.verificar(pacoteSemIntent))
        assertEquals(DisponibilidadeApp.NAO_INSTALADO, verificador.verificar(pacoteInexistente))

        executarShell("pm disable-user --user 0 $pacotePadrao")
        try {
            assertEquals(DisponibilidadeApp.DESATIVADO, verificador.verificar(pacotePadrao))
        } finally {
            executarShell("pm enable $pacotePadrao")
        }
        assertEquals(DisponibilidadeApp.DISPONIVEL, verificador.verificar(pacotePadrao))
    }

    @Test
    fun aceiteDeTipoAceitaSuportadosERecusaTipoNaoSuportado() {
        val verificador = AndroidAppFileAcceptanceChecker(contexto)

        assertEquals(ResultadoAceiteTipo.ACEITO, verificador.verificar(pacotePadrao, "application/epub+zip"))
        assertEquals(ResultadoAceiteTipo.ACEITO, verificador.verificar(pacotePadrao, "application/pdf"))
        assertEquals(ResultadoAceiteTipo.ACEITO, verificador.verificar(pacotePadrao, "text/plain"))

        assertEquals(ResultadoAceiteTipo.NAO_ACEITO, verificador.verificar(pacoteSemSuporte, "application/epub+zip"))
        assertEquals(ResultadoAceiteTipo.NAO_ACEITO, verificador.verificar(pacoteSemSuporte, "application/pdf"))
        assertEquals(ResultadoAceiteTipo.ACEITO, verificador.verificar(pacoteSemSuporte, "text/plain"))

        assertEquals(ResultadoAceiteTipo.DESCONHECIDO, verificador.verificar(pacotePadrao, null))
        assertEquals(ResultadoAceiteTipo.DESCONHECIDO, verificador.verificar(pacotePadrao, "  "))
        assertEquals(ResultadoAceiteTipo.DESCONHECIDO, verificador.verificar(pacotePadrao, "*/*"))
        assertEquals(ResultadoAceiteTipo.DESCONHECIDO, verificador.verificar(pacotePadrao, "application/octet-stream"))
    }

    @Test
    fun metadadosUsamFallbackDoUltimoSegmentoESoConsultamMetadados() {
        val leitor = AndroidFileMetadataReader(contexto)
        val uriPropria = "content://$autoridadePadrao/ultimo"

        val metadados = leitor.ler(uriPropria)
        assertNotNull(metadados)
        assertEquals("ultimo", metadados?.fileName)

        assertNull(leitor.ler("file:///sdcard/Download/Meu livro.epub"))
        assertNull(leitor.ler(""))
    }

    @Test
    fun targetAppLauncherAbreNormalEComActionViewNaFixture() {
        val launcher = TargetAppLauncher(AndroidResolvedorIntentsAbertura(contexto))

        limparResultadoFixture()
        assertEquals(ResultadoAbertura.Aberto, launcher.abrir(pastime(pacotePadrao)))
        val normal =
            aguardarResultadoFixture { it["acao"] == Intent.ACTION_MAIN }
        assertEquals(Intent.ACTION_MAIN, normal["acao"])
        assertNull(normal["uri"])

        val uriSintetica = "content://$autoridadePadrao/ultimo"
        limparResultadoFixture()
        val comArquivo =
            pastime(
                pacotePadrao,
                arquivo =
                    LinkedFile(
                        uri = uriSintetica,
                        fileName = "Meu livro.epub",
                        mimeType = "application/epub+zip",
                    ),
            )
        assertEquals(ResultadoAbertura.Aberto, launcher.abrir(comArquivo))
        val visualizacao =
            aguardarResultadoFixture { it["acao"] == Intent.ACTION_VIEW }
        assertEquals(Intent.ACTION_VIEW, visualizacao["acao"])
        assertEquals(uriSintetica, visualizacao["uri"])
        assertEquals("application/epub+zip", visualizacao["mime"])
        assertEquals("1", visualizacao["flagLeitura"])

        limparResultadoFixture()
        val semMime =
            pastime(
                pacotePadrao,
                arquivo = LinkedFile(uri = uriSintetica, fileName = "Meu arquivo.formato", mimeType = null),
            )
        assertEquals(ResultadoAbertura.Aberto, launcher.abrir(semMime))
        val generico = aguardarResultadoFixture { it["acao"] == Intent.ACTION_VIEW }
        assertEquals("*/*", generico["mime"])
        assertEquals("1", generico["flagLeitura"])
    }

    @Test
    fun targetAppLauncherInformaAppIndisponivelSemIntentNormal() {
        val launcher = TargetAppLauncher(AndroidResolvedorIntentsAbertura(contexto))
        assertEquals(
            ResultadoAbertura.Falha(MotivoFalhaAbertura.APP_INDISPONIVEL),
            launcher.abrir(pastime(pacoteInexistente)),
        )
        assertEquals(
            ResultadoAbertura.Falha(MotivoFalhaAbertura.APP_INDISPONIVEL),
            launcher.abrir(pastime(pacoteSemIntent)),
        )
    }
}
