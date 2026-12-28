package com.erickmacena.retome.domain.sessao

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class CsvSessoesTest {
    private fun sessao(
        aplicativo: String = "Nome do app",
        atividade: String = "Meu livro",
        inicio: String = "2026-12-20T12:00:00.123Z",
        fim: String = "2026-12-20T12:15:00.123Z",
        duracao: Int = 900,
    ) = Sessao(
        aplicativo = aplicativo,
        atividade = atividade,
        inicio = Instant.parse(inicio),
        fim = Instant.parse(fim),
        duracaoSegundos = duracao,
    )

    @Test
    fun `cabecalho e linha seguem o schema contrato`() {
        assertEquals("aplicativo,atividade,inicio,fim,duracao_segundos", CsvSessoes.CABECALHO)
        assertEquals(
            "Nome do app,Meu livro,2026-12-20T12:00:00.123Z,2026-12-20T12:15:00.123Z,900",
            CsvSessoes.formatarLinha(sessao()),
        )
        assertEquals(CsvSessoes.CABECALHO + "\n", CsvSessoes.formatarCabecalho())
    }

    @Test
    fun `escapa virgula aspas e quebra de linha em RFC 4180`() {
        val aspas = '"'
        val atividade = "Meu ${aspas}livro$aspas" + '\n' + "segunda linha"
        val original =
            sessao(
                aplicativo = "App, de teste",
                atividade = atividade,
            )
        val linha = CsvSessoes.formatarLinha(original)
        val prefixoEsperado =
            aspas + "App, de teste" + aspas + "," + aspas +
                "Meu " + aspas + aspas + "livro" + aspas + aspas + '\n' +
                "segunda linha" + aspas + ","
        assertTrue(linha.startsWith(prefixoEsperado))
        val resultado = CsvSessoes.analisar(CsvSessoes.formatarArquivo(listOf(original)) + "\n")
        val ok = resultado as ResultadoCsv.Ok
        assertEquals(listOf(original), ok.sessoes)
        assertEquals(0, ok.linhasInvalidas)
        assertEquals(atividade, ok.sessoes.single().atividade)
    }

    @Test
    fun `faz round trip preservando ordem campos e atividade vazia`() {
        val primeira = sessao()
        val segunda =
            sessao(atividade = "", inicio = "2026-12-21T10:00:00.000Z", fim = "2026-12-21T10:05:00.000Z", duracao = 300)
        val terceira = sessao(inicio = "2026-12-22T01:02:03.456Z", fim = "2026-12-22T01:03:03.456Z", duracao = 60)
        val arquivo = CsvSessoes.formatarArquivo(listOf(primeira, segunda, terceira))

        val ok = CsvSessoes.analisar(arquivo) as ResultadoCsv.Ok

        assertEquals(listOf(primeira, segunda, terceira), ok.sessoes)
        assertEquals(0, ok.linhasInvalidas)
        assertFalse(arquivo.contains("PastimeId"))
        assertFalse(arquivo.contains("content://"))
    }

    @Test
    fun `aceita BOM CRLF e arquivo apenas com cabecalho`() {
        val soCabecalho = "\uFEFF" + CsvSessoes.CABECALHO + "\r\n"
        val vazio = CsvSessoes.analisar(soCabecalho) as ResultadoCsv.Ok
        assertTrue(vazio.sessoes.isEmpty())
        assertEquals(0, vazio.linhasInvalidas)

        val comLinha =
            CsvSessoes.CABECALHO +
                "\r\n" +
                "Nome do app,Meu livro,2026-12-20T12:00:00.123Z,2026-12-20T12:15:00.123Z,900\r\n"
        val ok = CsvSessoes.analisar(comLinha) as ResultadoCsv.Ok
        assertEquals(1, ok.sessoes.size)
        assertEquals(0, ok.linhasInvalidas)
        val realmenteVazio = CsvSessoes.analisar("") as ResultadoCsv.Ok
        assertTrue(realmenteVazio.sessoes.isEmpty())
    }

    @Test
    fun `ignora linhas invalidas e duracao menor que 60 contabilizando aviso`() {
        val texto =
            listOf(
                CsvSessoes.CABECALHO,
                "Nome do app,Meu livro,2026-12-20T12:00:00.123Z,2026-12-20T12:15:00.123Z,900",
                "",
                "linha,com,poucas,colunas",
                "Nome do app,Meu livro,20-12-2026 12:00,2026-12-20T12:15:00.123Z,900",
                "Nome do app,Meu livro,2026-12-20T12:00:00.123Z,2026-12-20T12:15:00.123Z,abc",
                "Nome do app,Meu livro,2026-12-20T12:00:00.123Z,2026-12-20T12:00:59.123Z,59",
                ",Meu livro,2026-12-20T12:00:00.123Z,2026-12-20T12:15:00.123Z,900",
                "Nome do app,Meu livro,2026-12-20T12:15:00.123Z,2026-12-20T12:00:00.123Z,900",
                "Outro app,,2026-12-20T13:00:00.000Z,2026-12-20T13:01:00.000Z,60",
            ).joinToString("\n")

        val ok = CsvSessoes.analisar(texto) as ResultadoCsv.Ok

        assertEquals(2, ok.sessoes.size)
        assertEquals("Nome do app", ok.sessoes[0].aplicativo)
        assertEquals("Outro app", ok.sessoes[1].aplicativo)
        assertEquals("", ok.sessoes[1].atividade)
        assertEquals(6, ok.linhasInvalidas)
    }

    @Test
    fun `rejeita cabecalho diferente do contrato`() {
        assertEquals(ResultadoCsv.ErroFormato, CsvSessoes.analisar("x,y,z\n"))
        assertEquals(
            ResultadoCsv.ErroFormato,
            CsvSessoes.analisar("aplicativo,atividade,inicio,fim,id,duracao_segundos\n"),
        )
    }

    @Test
    fun `formata timestamps UTC com milissegundos e rejeita formatos invalidos`() {
        assertEquals("2026-12-20T12:00:00.000Z", CsvSessoes.formatarTimestamp(Instant.parse("2026-12-20T12:00:00Z")))
        assertEquals(
            "2026-12-20T12:00:00.007Z",
            CsvSessoes.formatarTimestamp(Instant.parse("2026-12-20T12:00:00.007Z")),
        )
        val semMilissegundos =
            CsvSessoes.CABECALHO + "\nNome do app,Meu livro,2026-12-20T12:00:00Z,2026-12-20T12:15:00.000Z,900\n"
        val ok = CsvSessoes.analisar(semMilissegundos) as ResultadoCsv.Ok
        assertTrue(ok.sessoes.isEmpty())
        assertEquals(1, ok.linhasInvalidas)
    }

    @Test
    fun `valida duracao aplicativo e limite de nome antes de gravar`() {
        assertTrue(CsvSessoes.linhaValidaParaGravacao(sessao()))
        assertFalse(CsvSessoes.linhaValidaParaGravacao(sessao(duracao = 59)))
        assertFalse(CsvSessoes.linhaValidaParaGravacao(sessao(aplicativo = "  ")))
        assertFalse(CsvSessoes.linhaValidaParaGravacao(sessao(atividade = "a".repeat(41))))
        assertTrue(CsvSessoes.linhaValidaParaGravacao(sessao(atividade = "a".repeat(40))))
        assertTrue(CsvSessoes.linhaValidaParaGravacao(sessao(atividade = "\uD83D\uDCD6".repeat(40))))
        assertFalse(CsvSessoes.linhaValidaParaGravacao(sessao(atividade = "\uD83D\uDCD6".repeat(41))))
        assertFalse(
            CsvSessoes.linhaValidaParaGravacao(
                sessao(inicio = "2026-12-20T12:15:00.000Z", fim = "2026-12-20T12:00:00.000Z"),
            ),
        )
    }
}
