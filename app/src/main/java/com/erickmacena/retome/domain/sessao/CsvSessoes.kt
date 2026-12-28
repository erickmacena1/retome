package com.erickmacena.retome.domain.sessao

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale

sealed interface ResultadoCsv {
    data class Ok(
        val sessoes: List<Sessao>,
        val linhasInvalidas: Int,
    ) : ResultadoCsv

    data object ErroFormato : ResultadoCsv
}

object CsvSessoes {
    const val CABECALHO = "aplicativo,atividade,inicio,fim,duracao_segundos"
    const val NOME_ARQUIVO = "sessoes.csv"
    const val DURACAO_MINIMA_SEGUNDOS = 60

    private const val COLUNAS = 5
    private const val LIMITE_ATIVIDADE = 40
    private const val INDICE_APLICATIVO = 0
    private const val INDICE_ATIVIDADE = 1
    private const val INDICE_INICIO = 2
    private const val INDICE_FIM = 3
    private const val INDICE_DURACAO = 4
    private const val BOM = '\uFEFF'
    private val CAMPOS_CABECALHO = listOf("aplicativo", "atividade", "inicio", "fim", "duracao_segundos")

    private val formatoSaida: DateTimeFormatter =
        DateTimeFormatter.ofPattern(
            "uuuu-MM-dd'T'HH:mm:ss.SSS'Z'",
            Locale.ROOT,
        )
    private val formatoEntrada: DateTimeFormatter =
        DateTimeFormatter
            .ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT)
            .withZone(ZoneOffset.UTC)
    private val padraoTimestamp = Regex("""^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}Z$""")

    fun formatarTimestamp(instante: Instant): String = formatoSaida.format(instante.atOffset(ZoneOffset.UTC))

    fun formatarCabecalho(): String = CABECALHO + "\n"

    fun formatarLinha(sessao: Sessao): String =
        listOf(
            sessao.aplicativo,
            sessao.atividade,
            formatarTimestamp(sessao.inicio),
            formatarTimestamp(sessao.fim),
            sessao.duracaoSegundos.toString(),
        ).joinToString(",") { escaparCampo(it) }

    fun formatarArquivo(sessoes: List<Sessao>): String =
        buildString {
            append(formatarCabecalho())
            sessoes.forEach { append(formatarLinha(it)).append('\n') }
        }

    fun analisar(texto: String): ResultadoCsv {
        val registros = CsvSessoesParser.analisar(texto.removePrefix(BOM.toString()))
        val cabecalho = registros.firstOrNull()?.campos
        return when {
            registros.isEmpty() -> ResultadoCsv.Ok(emptyList(), linhasInvalidas = 0)
            cabecalho != CAMPOS_CABECALHO -> ResultadoCsv.ErroFormato
            else -> interpretarRegistros(registros)
        }
    }

    fun linhaValidaParaGravacao(sessao: Sessao): Boolean =
        sessao.aplicativo.isNotBlank() &&
            sessao.atividade.codePointCount(0, sessao.atividade.length) <= LIMITE_ATIVIDADE &&
            sessao.duracaoSegundos >= DURACAO_MINIMA_SEGUNDOS &&
            !sessao.fim.isBefore(sessao.inicio)

    private fun interpretarRegistros(registros: List<RegistroCsv>): ResultadoCsv.Ok {
        val sessoes = mutableListOf<Sessao>()
        var invalidas = 0
        for (indice in 1 until registros.size) {
            val sessao = registros[indice].campos?.let(::interpretarLinha)
            if (sessao == null) {
                invalidas++
            } else {
                sessoes += sessao
            }
        }
        return ResultadoCsv.Ok(sessoes, invalidas)
    }

    private fun interpretarLinha(campos: List<String>): Sessao? {
        val aplicativo = campos.getOrNull(INDICE_APLICATIVO)?.takeIf { it.isNotBlank() }
        val inicio = campos.getOrNull(INDICE_INICIO)?.let(::interpretarTimestamp)
        val fim = campos.getOrNull(INDICE_FIM)?.let(::interpretarTimestamp)
        val duracao =
            campos
                .getOrNull(INDICE_DURACAO)
                ?.toIntOrNull()
                ?.takeIf { it >= DURACAO_MINIMA_SEGUNDOS }
        val valido =
            campos.size == COLUNAS &&
                aplicativo != null &&
                inicio != null &&
                fim != null &&
                duracao != null &&
                !fim.isBefore(inicio)
        return if (valido) {
            Sessao(
                aplicativo = aplicativo!!,
                atividade = campos[INDICE_ATIVIDADE],
                inicio = inicio!!,
                fim = fim!!,
                duracaoSegundos = duracao!!,
            )
        } else {
            null
        }
    }

    private fun interpretarTimestamp(valor: String): Instant? {
        if (!padraoTimestamp.matches(valor)) return null
        return try {
            LocalDateTime.parse(valor, formatoEntrada).toInstant(ZoneOffset.UTC)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    private fun escaparCampo(valor: String): String {
        val precisaAspas = valor.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (!precisaAspas) valor else "\"" + valor.replace("\"", "\"\"") + "\""
    }
}
