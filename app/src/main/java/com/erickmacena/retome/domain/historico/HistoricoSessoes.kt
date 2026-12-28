package com.erickmacena.retome.domain.historico

import com.erickmacena.retome.domain.sessao.Sessao
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class PeriodoHistorico {
    DIA,
    SEMANA,
    MES,
}

data class ResumoPeriodo(
    val periodo: PeriodoHistorico,
    val rotulo: String,
    val totalSegundos: Long,
    val quantidadeSessoes: Int,
) {
    val totalFormatado: String
        get() = HistoricoSessoes.formatarDuracao(totalSegundos)
}

data class GrupoPassatempo(
    val aplicativo: String,
    val atividade: String,
    val nomeExibido: String,
    val nomeAppSecundario: String?,
    val totalSegundos: Long,
    val quantidadeSessoes: Int,
) {
    val totalFormatado: String
        get() = HistoricoSessoes.formatarDuracao(totalSegundos)
}

data class SessaoExibida(
    val inicio: Instant,
    val nomeExibido: String,
    val duracaoSegundos: Int,
    val horaFormatada: String,
    val duracaoFormatada: String,
)

data class DiaSessoes(
    val data: LocalDate,
    val rotulo: String,
    val sessoes: List<SessaoExibida>,
)

data class HistoricoPeriodo(
    val resumo: ResumoPeriodo,
    val grupos: List<GrupoPassatempo>,
    val dias: List<DiaSessoes>,
)

object HistoricoSessoes {
    private const val SEGUNDOS_POR_MINUTO = 60L
    private const val MINUTOS_POR_HORA = 60L
    private const val DIAS_POR_SEMANA = 6L
    private val FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

    fun calcular(
        sessoes: List<Sessao>,
        periodo: PeriodoHistorico,
        agora: Instant,
        fuso: ZoneId,
    ): HistoricoPeriodo {
        val filtradas = filtrarPeriodo(sessoes, periodo, agora, fuso)
        val resumo =
            ResumoPeriodo(
                periodo = periodo,
                rotulo = RotulosPeriodo.rotulo(periodo, agora, fuso),
                totalSegundos = filtradas.sumOf { it.duracaoSegundos.toLong() },
                quantidadeSessoes = filtradas.size,
            )
        return HistoricoPeriodo(
            resumo = resumo,
            grupos = agruparPorPassatempo(filtradas),
            dias = agruparPorDia(filtradas, agora, fuso),
        )
    }

    fun filtrarPeriodo(
        sessoes: List<Sessao>,
        periodo: PeriodoHistorico,
        agora: Instant,
        fuso: ZoneId,
    ): List<Sessao> {
        val hoje = agora.atZone(fuso).toLocalDate()
        return sessoes.filter { sessao ->
            val data = sessao.inicio.atZone(fuso).toLocalDate()
            RotulosPeriodo.contem(data, hoje, periodo)
        }
    }

    fun formatarDuracao(segundos: Long): String {
        val minutos = segundos.coerceAtLeast(0) / SEGUNDOS_POR_MINUTO
        return if (minutos < MINUTOS_POR_HORA) {
            "$minutos min"
        } else {
            "${minutos / MINUTOS_POR_HORA} h ${minutos % MINUTOS_POR_HORA} min"
        }
    }

    private fun agruparPorPassatempo(filtradas: List<Sessao>): List<GrupoPassatempo> {
        val totais = linkedMapOf<Pair<String, String>, MutableList<Long>>()
        for (sessao in filtradas) {
            val chave = sessao.aplicativo to sessao.atividade
            val acumulado = totais.getOrPut(chave) { mutableListOf(0L, 0L) }
            acumulado[0] = acumulado[0] + sessao.duracaoSegundos
            acumulado[1] = acumulado[1] + 1
        }
        return totais
            .map { (chave, valores) ->
                val aplicativo = chave.first
                val atividade = chave.second
                val personalizado = atividade.isNotBlank()
                GrupoPassatempo(
                    aplicativo = aplicativo,
                    atividade = atividade,
                    nomeExibido = if (personalizado) atividade else aplicativo,
                    nomeAppSecundario = if (personalizado) aplicativo else null,
                    totalSegundos = valores[0],
                    quantidadeSessoes = valores[1].toInt(),
                )
            }.sortedWith(
                compareByDescending<GrupoPassatempo> { it.totalSegundos }
                    .thenBy { it.nomeExibido }
                    .thenBy { it.aplicativo },
            )
    }

    private fun agruparPorDia(
        filtradas: List<Sessao>,
        agora: Instant,
        fuso: ZoneId,
    ): List<DiaSessoes> {
        val hoje = agora.atZone(fuso).toLocalDate()
        return filtradas
            .groupBy { it.inicio.atZone(fuso).toLocalDate() }
            .toSortedMap(compareByDescending { it })
            .map { (data, sessoesDoDia) ->
                DiaSessoes(
                    data = data,
                    rotulo = RotulosPeriodo.rotuloDia(data, hoje),
                    sessoes =
                        sessoesDoDia
                            .sortedByDescending { it.inicio }
                            .map { sessao ->
                                val local = sessao.inicio.atZone(fuso)
                                SessaoExibida(
                                    inicio = sessao.inicio,
                                    nomeExibido = sessao.nomeExibido,
                                    duracaoSegundos = sessao.duracaoSegundos,
                                    horaFormatada = FORMATO_HORA.format(local),
                                    duracaoFormatada = formatarDuracao(sessao.duracaoSegundos.toLong()),
                                )
                            },
                )
            }
    }
}

internal object RotulosPeriodo {
    private const val DIAS_ATE_FIM_DA_SEMANA = 6L
    private val MESES_ABREVIADOS =
        listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")
    private val MESES =
        listOf(
            "janeiro",
            "fevereiro",
            "março",
            "abril",
            "maio",
            "junho",
            "julho",
            "agosto",
            "setembro",
            "outubro",
            "novembro",
            "dezembro",
        )

    fun contem(
        data: LocalDate,
        hoje: LocalDate,
        periodo: PeriodoHistorico,
    ): Boolean =
        when (periodo) {
            PeriodoHistorico.DIA -> data == hoje
            PeriodoHistorico.SEMANA -> {
                val inicio = inicioSemana(hoje)
                val fim = inicio.plusDays(DIAS_ATE_FIM_DA_SEMANA)
                !data.isBefore(inicio) && !data.isAfter(fim)
            }

            PeriodoHistorico.MES -> data.year == hoje.year && data.month == hoje.month
        }

    fun rotulo(
        periodo: PeriodoHistorico,
        agora: Instant,
        fuso: ZoneId,
    ): String {
        val hoje = agora.atZone(fuso).toLocalDate()
        return when (periodo) {
            PeriodoHistorico.DIA -> "Hoje · ${dataCurta(hoje)}"
            PeriodoHistorico.SEMANA -> {
                val inicio = inicioSemana(hoje)
                "Esta semana · ${intervaloSemana(inicio, inicio.plusDays(DIAS_ATE_FIM_DA_SEMANA))}"
            }

            PeriodoHistorico.MES -> "Este mês · ${MESES[hoje.monthValue - 1]}"
        }
    }

    fun rotuloDia(
        data: LocalDate,
        hoje: LocalDate,
    ): String {
        val texto = if (data.year == hoje.year) dataCurta(data) else "${dataCurta(data)} ${data.year}"
        return when (data) {
            hoje -> "Hoje, $texto"
            hoje.minusDays(1) -> "Ontem, $texto"
            else -> texto
        }
    }

    private fun inicioSemana(hoje: LocalDate): LocalDate = hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    private fun intervaloSemana(
        inicio: LocalDate,
        fim: LocalDate,
    ): String =
        when {
            inicio.year == fim.year && inicio.month == fim.month ->
                "${inicio.dayOfMonth}–${fim.dayOfMonth} ${mesAbreviado(fim.monthValue)}"

            inicio.year == fim.year ->
                "${inicio.dayOfMonth} ${mesAbreviado(inicio.monthValue)}–" +
                    "${fim.dayOfMonth} ${mesAbreviado(fim.monthValue)}"

            else ->
                "${inicio.dayOfMonth} ${mesAbreviado(inicio.monthValue)} ${inicio.year}–" +
                    "${fim.dayOfMonth} ${mesAbreviado(fim.monthValue)} ${fim.year}"
        }

    private fun dataCurta(data: LocalDate): String = "${data.dayOfMonth} ${mesAbreviado(data.monthValue)}"

    private fun mesAbreviado(mes: Int): String = MESES_ABREVIADOS[mes - 1]
}
