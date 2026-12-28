package com.erickmacena.retome.data.sessao

import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.domain.sessao.CsvSessoes
import com.erickmacena.retome.domain.sessao.Sessao
import com.erickmacena.retome.fakes.FakePreferenciasRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.OutputStream
import java.time.Instant

private class FakeArmazenamento(
    var texto: String? = null,
) : ArmazenamentoCsv {
    var falhaLeitura = false
    var falhaEscrita = false
    var falhaCabecalho = false
    var atrasoEscritaMs = 0L
    var ativos = 0
    var maximoSimultaneos = 0

    override fun existe(): Boolean = texto != null

    override fun ler(): LeituraArmazenamentoCsv =
        when {
            falhaLeitura -> LeituraArmazenamentoCsv.Erro
            texto == null -> LeituraArmazenamentoCsv.Ausente
            else -> LeituraArmazenamentoCsv.Conteudo(texto!!)
        }

    override fun gravarCabecalho(): Boolean {
        if (falhaCabecalho || falhaEscrita) return false
        if (texto == null) texto = CsvSessoes.formatarCabecalho()
        return true
    }

    override fun anexarLinha(linha: String): Boolean {
        if (falhaEscrita) return false
        ativos++
        maximoSimultaneos = maxOf(maximoSimultaneos, ativos)
        try {
            if (atrasoEscritaMs > 0) Thread.sleep(atrasoEscritaMs)
            if (texto == null) texto = CsvSessoes.formatarCabecalho()
            texto = texto + linha + "\n"
            return true
        } finally {
            ativos--
        }
    }

    override fun gravarConteudo(
        texto: String,
        substituir: Boolean,
    ): ResultadoGravacaoConteudo =
        when {
            !substituir && this.texto != null -> ResultadoGravacaoConteudo.JA_EXISTE
            falhaEscrita -> ResultadoGravacaoConteudo.ERRO
            else -> {
                this.texto = texto
                ResultadoGravacaoConteudo.SUCESSO
            }
        }

    override fun copiarPara(saida: OutputStream): Boolean =
        if (falhaLeitura || texto == null) {
            false
        } else {
            saida.write(texto!!.toByteArray(Charsets.UTF_8))
            true
        }
}

private class PermissaoPastaFake(
    var permitir: Boolean = true,
) : PermissaoPastaCsv {
    val capturas = mutableListOf<String>()

    override fun capturar(uri: String): Boolean {
        capturas += uri
        return permitir
    }
}

class CsvSessaoRepositoryTest {
    @get:Rule
    val pasta = TemporaryFolder()

    private val uriDestino = "content://provedor-sintetico/arvore/downloads-retome"
    private val uriOutra = "content://provedor-sintetico/arvore/outra"

    private fun sessao(
        inicio: String = "2026-12-20T12:00:00.000Z",
        duracao: Int = 600,
        atividade: String = "Meu livro",
    ): Sessao {
        val inicioInstant = Instant.parse(inicio)
        return Sessao(
            aplicativo = "Nome do app",
            atividade = atividade,
            inicio = inicioInstant,
            fim = inicioInstant.plusSeconds(duracao.toLong()),
            duracaoSegundos = duracao,
        )
    }

    private class Ambiente(
        val interno: FakeArmazenamento,
        val pastas: MutableMap<String, FakeArmazenamento>,
        val prefs: FakePreferenciasRepository,
        val permissoes: PermissaoPastaFake,
        val repositorio: CsvSessaoRepository,
    )

    private fun criar(
        interno: FakeArmazenamento = FakeArmazenamento(),
        pastas: MutableMap<String, FakeArmazenamento> = mutableMapOf(),
        prefs: FakePreferenciasRepository = FakePreferenciasRepository(Preferencias()),
        permissoes: PermissaoPastaFake = PermissaoPastaFake(),
    ): Ambiente {
        val repositorio =
            CsvSessaoRepository(
                armazenamentoInterno = interno,
                abrirPasta = { uri -> pastas.getOrPut(uri) { FakeArmazenamento() } },
                preferenciasRepository = prefs,
                permissoesPasta = permissoes,
            )
        return Ambiente(interno, pastas, prefs, permissoes, repositorio)
    }

    @Test
    fun `primeira leitura cria arquivo interno com cabecalho`() =
        runTest {
            val ambiente = criar()
            assertNull(ambiente.interno.texto)

            val resultado = ambiente.repositorio.lerSessoes()

            assertEquals(ResultadoLeituraSessoes.Sucesso(emptyList(), 0), resultado)
            assertEquals(CsvSessoes.CABECALHO + "\n", ambiente.interno.texto)
        }

    @Test
    fun `registra linhas append only sem reordenar e le de volta`() =
        runTest {
            val ambiente = criar()
            val primeira = sessao(inicio = "2026-12-20T12:00:00.000Z")
            val segunda = sessao(inicio = "2026-12-20T11:00:00.000Z", atividade = "")

            assertEquals(ResultadoEscritaSessao.SUCESSO, ambiente.repositorio.registrarSessao(primeira))
            assertEquals(ResultadoEscritaSessao.SUCESSO, ambiente.repositorio.registrarSessao(segunda))

            assertEquals(
                CsvSessoes.formatarArquivo(listOf(primeira, segunda)),
                ambiente.interno.texto,
            )
            val leitura = ambiente.repositorio.lerSessoes() as ResultadoLeituraSessoes.Sucesso
            assertEquals(listOf(primeira, segunda), leitura.sessoes)
            assertEquals(0, leitura.linhasInvalidas)
        }

    @Test
    fun `recusa gravacao invalida sem alterar arquivo`() =
        runTest {
            val ambiente = criar()
            assertEquals(ResultadoEscritaSessao.ERRO, ambiente.repositorio.registrarSessao(sessao(duracao = 59)))
            assertNull(ambiente.interno.texto)

            ambiente.repositorio.registrarSessao(sessao())
            val conteudo = ambiente.interno.texto
            assertEquals(
                ResultadoEscritaSessao.ERRO,
                ambiente.repositorio.registrarSessao(sessao(atividade = "a".repeat(41))),
            )
            assertEquals(conteudo, ambiente.interno.texto)
        }

    @Test
    fun `trata erros de leitura e escrita`() =
        runTest {
            val interno = FakeArmazenamento()
            interno.falhaLeitura = true
            val ambiente = criar(interno = interno)
            assertEquals(ResultadoLeituraSessoes.Erro, ambiente.repositorio.lerSessoes())

            interno.falhaLeitura = false
            interno.falhaEscrita = true
            assertEquals(ResultadoEscritaSessao.ERRO, ambiente.repositorio.registrarSessao(sessao()))
        }

    @Test
    fun `escritas concorrentes sao serializadas`() =
        runTest {
            val interno = FakeArmazenamento()
            interno.atrasoEscritaMs = 10
            val ambiente = criar(interno = interno)

            withContext(Dispatchers.Default) {
                (1..8)
                    .map { indice ->
                        async {
                            ambiente.repositorio.registrarSessao(
                                sessao(
                                    inicio = "2026-12-20T12:0$indice:00.000Z",
                                    duracao = 60 + indice,
                                    atividade = "Atividade $indice",
                                ),
                            )
                        }
                    }.awaitAll()
            }

            assertEquals(1, interno.maximoSimultaneos)
            val leitura = ambiente.repositorio.lerSessoes() as ResultadoLeituraSessoes.Sucesso
            assertEquals(8, leitura.sessoes.size)
            assertEquals(
                8,
                leitura.sessoes
                    .map { it.atividade }
                    .toSet()
                    .size,
            )
        }

    @Test
    fun `troca sem conflito copia conteudo persiste permissao e passa a usar destino`() =
        runTest {
            val ambiente = criar()
            val existente = sessao()
            ambiente.repositorio.registrarSessao(existente)
            val conteudoInterno = ambiente.interno.texto

            val resultado = ambiente.repositorio.selecionarPasta(uriDestino)

            assertEquals(ResultadoOperacaoPasta.SUCESSO, resultado)
            assertEquals(conteudoInterno, ambiente.pastas.getValue(uriDestino).texto)
            assertEquals(uriDestino, ambiente.prefs.atual.pastaCsvUri)
            assertEquals(listOf(uriDestino), ambiente.permissoes.capturas)

            val nova = sessao(inicio = "2026-12-21T12:00:00.000Z", atividade = "Meus exercicios")
            assertEquals(ResultadoEscritaSessao.SUCESSO, ambiente.repositorio.registrarSessao(nova))
            assertEquals(conteudoInterno, ambiente.interno.texto)
            val leitura = ambiente.repositorio.lerSessoes() as ResultadoLeituraSessoes.Sucesso
            assertEquals(listOf(existente, nova), leitura.sessoes)
        }

    @Test
    fun `conflito nao escreve nem altera a pasta atual`() =
        runTest {
            val destino = FakeArmazenamento("conteudo sintetico anterior")
            val pastas = mutableMapOf(uriDestino to destino)
            val ambiente = criar(pastas = pastas)

            val resultado = ambiente.repositorio.selecionarPasta(uriDestino)

            assertEquals(ResultadoOperacaoPasta.CONFLITO, resultado)
            assertEquals("conteudo sintetico anterior", destino.texto)
            assertNull(ambiente.prefs.atual.pastaCsvUri)
            assertTrue(ambiente.permissoes.capturas.isEmpty())
        }

    @Test
    fun `substituir sobrescreve sem mesclar e atualiza pasta`() =
        runTest {
            val destino = FakeArmazenamento("sessao antiga de outro arquivo")
            val pastas = mutableMapOf(uriDestino to destino)
            val ambiente = criar(pastas = pastas)
            val atual = sessao()
            ambiente.repositorio.registrarSessao(atual)

            val resultado = ambiente.repositorio.substituirPasta(uriDestino)

            assertEquals(ResultadoOperacaoPasta.SUCESSO, resultado)
            assertEquals(ambiente.interno.texto, destino.texto)
            assertFalse(destino.texto!!.contains("sessao antiga"))
            assertEquals(uriDestino, ambiente.prefs.atual.pastaCsvUri)
            assertEquals(listOf(uriDestino), ambiente.permissoes.capturas)
        }

    @Test
    fun `falha de escrita ou permissao mantem pasta anterior e configuracao`() =
        runTest {
            val destino = FakeArmazenamento()
            destino.falhaEscrita = true
            val pastas = mutableMapOf(uriDestino to destino)
            val prefs = FakePreferenciasRepository(Preferencias(pastaCsvUri = uriOutra))
            val permissoes = PermissaoPastaFake()
            val ambiente = criar(pastas = pastas, prefs = prefs, permissoes = permissoes)
            ambiente.repositorio.registrarSessao(sessao())

            assertEquals(ResultadoOperacaoPasta.ERRO, ambiente.repositorio.selecionarPasta(uriDestino))
            assertEquals(uriOutra, prefs.atual.pastaCsvUri)
            assertTrue(permissoes.capturas.isEmpty())

            val outroDestino = FakeArmazenamento()
            pastas[uriOutra] = outroDestino
            permissoes.permitir = false
            assertEquals(ResultadoOperacaoPasta.ERRO, ambiente.repositorio.substituirPasta(uriOutra))
            assertEquals(uriOutra, prefs.atual.pastaCsvUri)
            assertEquals(listOf(uriOutra), permissoes.capturas)
        }

    @Test
    fun `falha ao ler arquivo atual impede copia e preserva configuracao`() =
        runTest {
            val interno = FakeArmazenamento()
            val ambiente = criar(interno = interno)
            ambiente.repositorio.registrarSessao(sessao())
            interno.falhaLeitura = true

            assertEquals(ResultadoOperacaoPasta.ERRO, ambiente.repositorio.selecionarPasta(uriDestino))

            assertNull(ambiente.prefs.atual.pastaCsvUri)
            assertTrue(ambiente.permissoes.capturas.isEmpty())
        }

    @Test
    fun `usa pasta selecionada para leitura e rejeita uri invalida`() =
        runTest {
            val destino = FakeArmazenamento(CsvSessoes.formatarArquivo(listOf(sessao())))
            val pastas = mutableMapOf(uriDestino to destino)
            val prefs = FakePreferenciasRepository(Preferencias(pastaCsvUri = uriDestino))
            val ambiente = criar(pastas = pastas, prefs = prefs)

            val leitura = ambiente.repositorio.lerSessoes() as ResultadoLeituraSessoes.Sucesso
            assertEquals(1, leitura.sessoes.size)
            assertEquals(ResultadoOperacaoPasta.ERRO, ambiente.repositorio.selecionarPasta("file:///pasta"))
            assertEquals(uriDestino, prefs.atual.pastaCsvUri)
        }

    @Test
    fun `copia csv atual para arquivo de cache com conteudo identico`() =
        runTest {
            val ambiente = criar()
            val sessaoSintetica = sessao()
            ambiente.repositorio.registrarSessao(sessaoSintetica)
            val destino = File(pasta.root, "exportacao/sessoes.csv")

            assertTrue(ambiente.repositorio.copiarCsvAtualPara(destino))

            assertEquals(CsvSessoes.formatarArquivo(listOf(sessaoSintetica)), destino.readText())
            assertEquals(ambiente.interno.texto, destino.readText())
        }

    @Test
    fun `erro ao copiar para cache retorna falha`() =
        runTest {
            val interno = FakeArmazenamento(CsvSessoes.formatarCabecalho())
            interno.falhaLeitura = true
            val ambiente = criar(interno = interno)
            assertFalse(ambiente.repositorio.copiarCsvAtualPara(File(pasta.root, "sessoes.csv")))
        }
}
