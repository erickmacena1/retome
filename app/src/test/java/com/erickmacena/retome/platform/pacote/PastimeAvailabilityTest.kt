package com.erickmacena.retome.platform.pacote

import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.platform.files.AppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.FileAvailabilityChecker
import com.erickmacena.retome.platform.files.ResultadoAceiteTipo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PastimeAvailabilityTest {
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

    private fun avaliador(
        app: DisponibilidadeApp = DisponibilidadeApp.DISPONIVEL,
        arquivoAcessivel: Boolean = true,
        aceite: ResultadoAceiteTipo = ResultadoAceiteTipo.ACEITO,
    ): AvaliadorDisponibilidade =
        AvaliadorDisponibilidade(
            appChecker =
                object : AppAvailabilityChecker {
                    override fun verificar(pacote: String): DisponibilidadeApp = app
                },
            arquivoChecker =
                object : FileAvailabilityChecker {
                    override fun arquivoAcessivel(uri: String): Boolean = arquivoAcessivel
                },
            aceiteChecker =
                object : AppFileAcceptanceChecker {
                    override fun verificar(
                        pacote: String,
                        mimeType: String?,
                    ): ResultadoAceiteTipo = aceite
                },
        )

    @Test
    fun `sem arquivo depende apenas da disponibilidade do app`() {
        val disponivel = avaliador().avaliar(pastime())
        assertTrue(disponivel.disponivel)
        assertNull(disponivel.problema)
        assertEquals(DisponibilidadeApp.DISPONIVEL, disponivel.disponibilidadeApp)

        val semApp = avaliador(app = DisponibilidadeApp.DESATIVADO).avaliar(pastime())
        assertFalse(semApp.disponivel)
        assertEquals(ProblemaDisponibilidade.APP_INDISPONIVEL, semApp.problema)
        assertEquals(DisponibilidadeApp.DESATIVADO, semApp.disponibilidadeApp)
    }

    @Test
    fun `arquivo disponivel e tipo aceito deixam o passatempo disponivel`() {
        val resultado = avaliador().avaliar(pastime(arquivo()))
        assertTrue(resultado.disponivel)
        assertTrue(resultado.arquivoAcessivel)
        assertTrue(resultado.tipoAceito)
    }

    @Test
    fun `tipo desconhecido nao bloqueia a disponibilidade`() {
        val resultado =
            avaliador(aceite = ResultadoAceiteTipo.DESCONHECIDO).avaliar(pastime(arquivo(mime = null)))
        assertTrue(resultado.disponivel)
        assertNull(resultado.problema)
    }

    @Test
    fun `prioridade de problema e app depois arquivo depois tipo`() {
        val todosComProblema =
            avaliador(
                app = DisponibilidadeApp.NAO_INSTALADO,
                arquivoAcessivel = false,
                aceite = ResultadoAceiteTipo.NAO_ACEITO,
            ).avaliar(pastime(arquivo()))
        assertEquals(ProblemaDisponibilidade.APP_INDISPONIVEL, todosComProblema.problema)
        assertEquals(DisponibilidadeApp.NAO_INSTALADO, todosComProblema.disponibilidadeApp)

        val arquivoETipo =
            avaliador(
                arquivoAcessivel = false,
                aceite = ResultadoAceiteTipo.NAO_ACEITO,
            ).avaliar(pastime(arquivo()))
        assertEquals(ProblemaDisponibilidade.ARQUIVO_INDISPONIVEL, arquivoETipo.problema)

        val somenteTipo = avaliador(aceite = ResultadoAceiteTipo.NAO_ACEITO).avaliar(pastime(arquivo()))
        assertEquals(ProblemaDisponibilidade.TIPO_NAO_ACEITO, somenteTipo.problema)
        assertFalse(somenteTipo.disponivel)
    }

    @Test
    fun `app sem intent e app nao instalado sao problemas de app`() {
        for (estado in listOf(
            DisponibilidadeApp.NAO_INSTALADO,
            DisponibilidadeApp.DESATIVADO,
            DisponibilidadeApp.SEM_INTENT,
        )) {
            val resultado = avaliador(app = estado).avaliar(pastime())
            assertFalse(resultado.disponivel)
            assertEquals(ProblemaDisponibilidade.APP_INDISPONIVEL, resultado.problema)
            assertEquals(estado, resultado.disponibilidadeApp)
        }
    }
}
