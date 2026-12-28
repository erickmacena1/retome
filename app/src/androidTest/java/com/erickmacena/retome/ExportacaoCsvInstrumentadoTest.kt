package com.erickmacena.retome

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.erickmacena.retome.data.sessao.AndroidPermissaoPastaCsv
import com.erickmacena.retome.data.sessao.ArmazenamentoInternoCsv
import com.erickmacena.retome.data.sessao.ArmazenamentoSafCsv
import com.erickmacena.retome.data.sessao.CsvSessaoRepository
import com.erickmacena.retome.domain.sessao.CsvSessoes
import com.erickmacena.retome.domain.sessao.Sessao
import com.erickmacena.retome.platform.exportacao.ExportadorCsvAndroid
import com.erickmacena.retome.platform.exportacao.ResultadoExportacaoCsv
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class ExportacaoCsvInstrumentadoTest {
    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun criarSessao(): Sessao {
        val inicio = Instant.parse("2025-12-20T12:00:00.123Z")
        return Sessao(
            aplicativo = "App Azul",
            atividade = "Meu livro",
            inicio = inicio,
            fim = inicio.plusSeconds(1920),
            duracaoSegundos = 1920,
        )
    }

    @Test
    fun exportarCopiaCsvParaCacheECompartilhaViaFileProvider() {
        val pastaInterna = File(contexto.cacheDir, "csv-exportacao-${System.nanoTime()}")
        val arquivoInterno = File(pastaInterna, "sessoes.csv")
        val arquivoCache =
            File(File(contexto.cacheDir, ExportadorCsvAndroid.PASTA_CACHE), ExportadorCsvAndroid.NOME_ARQUIVO)
        try {
            val prefs =
                FakePreferenciasRepository(
                    com.erickmacena.retome.data.preferencias
                        .Preferencias(),
                )
            val repositorio =
                CsvSessaoRepository(
                    armazenamentoInterno = ArmazenamentoInternoCsv(arquivoInterno),
                    abrirPasta = { uri -> ArmazenamentoSafCsv(contexto, android.net.Uri.parse(uri)) },
                    preferenciasRepository = prefs,
                    permissoesPasta = AndroidPermissaoPastaCsv(contexto),
                )
            val sessao = criarSessao()
            runBlocking { repositorio.registrarSessao(sessao) }

            val resultado = runBlocking { ExportadorCsvAndroid(contexto, repositorio).prepararCompartilhamento() }
            val pronto = resultado as ResultadoExportacaoCsv.Pronto
            val intent = pronto.intentEnvio
            assertEquals(Intent.ACTION_SEND, intent.action)
            assertEquals(ExportadorCsvAndroid.MIME_CSV, intent.type)
            assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
            val uri = intent.getParcelableExtra(Intent.EXTRA_STREAM, android.net.Uri::class.java)
            assertNotNull(uri)
            assertEquals("${contexto.packageName}.fileprovider", uri!!.authority)
            assertNotNull(intent.clipData)
            assertTrue(arquivoCache.isFile)
            val conteudoEsperado = CsvSessoes.formatarCabecalho() + CsvSessoes.formatarLinha(sessao) + "\n"
            assertEquals(conteudoEsperado, arquivoCache.readText())
            val conteudoCompartilhado =
                contexto.contentResolver.openInputStream(uri)?.use { entrada ->
                    String(entrada.readBytes(), Charsets.UTF_8)
                }
            assertEquals(conteudoEsperado, conteudoCompartilhado)
        } finally {
            pastaInterna.deleteRecursively()
            arquivoCache.delete()
        }
    }

    @Test
    fun exportarRetornaErroQuandoNaoHaCsvParaCopiar() {
        val prefs =
            FakePreferenciasRepository(
                com.erickmacena.retome.data.preferencias
                    .Preferencias(),
            )
        val arquivoInterno =
            File(contexto.cacheDir, "csv-exportacao-falha-${System.nanoTime()}.csv")
        val repositorio =
            CsvSessaoRepository(
                armazenamentoInterno =
                    object : com.erickmacena.retome.data.sessao.ArmazenamentoCsv {
                        override fun existe(): Boolean = true

                        override fun ler() =
                            com.erickmacena.retome.data.sessao.LeituraArmazenamentoCsv.Conteudo(
                                CsvSessoes.formatarCabecalho(),
                            )

                        override fun gravarCabecalho(): Boolean = true

                        override fun anexarLinha(linha: String): Boolean = false

                        override fun gravarConteudo(
                            texto: String,
                            substituir: Boolean,
                        ) = com.erickmacena.retome.data.sessao.ResultadoGravacaoConteudo.SUCESSO

                        override fun copiarPara(saida: java.io.OutputStream): Boolean = false
                    },
                abrirPasta = { uri -> ArmazenamentoSafCsv(contexto, android.net.Uri.parse(uri)) },
                preferenciasRepository = prefs,
                permissoesPasta = AndroidPermissaoPastaCsv(contexto),
            )
        try {
            val resultado = runBlocking { ExportadorCsvAndroid(contexto, repositorio).prepararCompartilhamento() }
            assertEquals(ResultadoExportacaoCsv.Erro, resultado)
        } finally {
            arquivoInterno.delete()
        }
    }
}
