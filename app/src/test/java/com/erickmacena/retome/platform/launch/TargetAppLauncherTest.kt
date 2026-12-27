package com.erickmacena.retome.platform.launch

import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TargetAppLauncherTest {
    private fun pastime(arquivo: LinkedFile? = null) =
        Pastime(
            id = PastimeId("00000000-0000-4000-8000-000000000001"),
            targetPackage = "com.exemplo.app",
            appLabel = "Nome do app",
            linkedFile = arquivo,
        )

    private fun arquivo(mime: String? = "application/epub+zip") =
        LinkedFile(
            uri = "content://provedor-sintetico/documentos/meu-livro",
            fileName = "Meu livro.epub",
            mimeType = mime,
        )

    private class FakeResolvedor(
        var temNormal: Boolean = true,
        var falha: MotivoFalhaAbertura? = null,
    ) : ResolvedorIntentsAbertura {
        val alvos = mutableListOf<AberturaAlvo>()

        override fun temIntentNormal(pacote: String): Boolean = temNormal

        override fun executar(alvo: AberturaAlvo): MotivoFalhaAbertura? {
            if (falha == null) alvos += alvo
            return falha
        }
    }

    @Test
    fun `monta intent normal sem arquivo`() {
        val alvo = montarAlvo(pastime())
        assertEquals(AcaoAbertura.LANCAR_APP, alvo.acao)
        assertEquals("com.exemplo.app", alvo.pacote)
        assertNull(alvo.uri)
        assertNull(alvo.mimeType)
        assertFalse(alvo.concederLeitura)
    }

    @Test
    fun `monta ACTION_VIEW com uri mime pacote e concessao de leitura`() {
        val alvo = montarAlvo(pastime(arquivo()))
        assertEquals(AcaoAbertura.VISUALIZAR, alvo.acao)
        assertEquals("com.exemplo.app", alvo.pacote)
        assertEquals("content://provedor-sintetico/documentos/meu-livro", alvo.uri)
        assertEquals("application/epub+zip", alvo.mimeType)
        assertTrue(alvo.concederLeitura)
    }

    @Test
    fun `usa mime generico quando o tipo do arquivo e desconhecido`() {
        assertEquals("*/*", montarAlvo(pastime(arquivo(mime = null))).mimeType)
        assertEquals("*/*", montarAlvo(pastime(arquivo(mime = "  "))).mimeType)
    }

    @Test
    fun `executa o alvo e retorna aberto`() {
        val resolvedor = FakeResolvedor()
        val launcher = TargetAppLauncher(resolvedor)

        assertEquals(ResultadoAbertura.Aberto, launcher.abrir(pastime()))
        assertEquals(listOf(AcaoAbertura.LANCAR_APP), resolvedor.alvos.map { it.acao })
    }

    @Test
    fun `mapeia app sem intent normal`() {
        val resolvedor = FakeResolvedor(temNormal = false)
        val launcher = TargetAppLauncher(resolvedor)

        assertEquals(
            ResultadoAbertura.Falha(MotivoFalhaAbertura.APP_INDISPONIVEL),
            launcher.abrir(pastime()),
        )
        assertTrue(resolvedor.alvos.isEmpty())
    }

    @Test
    fun `mapeia falhas lancadas pelo resolvedor`() {
        for (motivo in MotivoFalhaAbertura.entries) {
            val resolvedor = FakeResolvedor(falha = motivo)
            val resultado = TargetAppLauncher(resolvedor).abrir(pastime(arquivo()))
            assertEquals(ResultadoAbertura.Falha(motivo), resultado)
        }
    }
}
