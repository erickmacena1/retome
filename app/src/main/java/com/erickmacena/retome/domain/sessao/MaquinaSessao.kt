package com.erickmacena.retome.domain.sessao

import java.time.Duration
import java.time.Instant

data class ResultadoTickSessao(
    val eventos: List<EventoSessao> = emptyList(),
    val encerramento: EncerramentoSessao? = null,
)

class MaquinaSessao(
    private val snapshot: SessaoEmAndamento,
    private val tempoMaximoAlcance: Duration = Duration.ofSeconds(TEMPO_MAXIMO_ALCANCE_PADRAO_SEGUNDOS),
    private val inicioAlcance: Instant = snapshot.inicio,
) {
    private var alvoAlcancado = false
    private var ultimoInstanteValido: Instant = snapshot.inicio
    private var ultimoMinutoNotificado = 0
    private var ultimoBlocoNotificado = 0
    private var encerrada = false

    val intervaloMinutos: Int
        get() = snapshot.intervaloMinutos

    fun tick(
        agora: Instant,
        acessoUsoConcedido: Boolean,
        pacoteEmPrimeiroPlano: String?,
        telaDesligada: Boolean,
        alvoDetectado: Boolean = false,
    ): ResultadoTickSessao =
        when {
            encerrada -> ResultadoTickSessao()
            !acessoUsoConcedido -> encerrar(ultimoInstanteValido, MotivoEncerramento.ACESSO_USO_REVOGADO)
            else -> {
                ultimoInstanteValido = maxOf(ultimoInstanteValido, agora)
                if (alvoDetectado) alvoAlcancado = true
                tickValido(agora, pacoteEmPrimeiroPlano, telaDesligada)
            }
        }

    private fun tickValido(
        agora: Instant,
        pacoteEmPrimeiroPlano: String?,
        telaDesligada: Boolean,
    ): ResultadoTickSessao =
        when {
            telaDesligada -> encerrar(agora, MotivoEncerramento.TELA_DESLIGADA)
            pacoteEmPrimeiroPlano == snapshot.targetPackage -> {
                alvoAlcancado = true
                ResultadoTickSessao(eventos = eventosDevidos(agora))
            }

            alvoAlcancado && pacoteEmPrimeiroPlano != null -> encerrar(agora, MotivoEncerramento.SAIU_DO_APP)
            !alvoAlcancado && Duration.between(inicioAlcance, agora) >= tempoMaximoAlcance ->
                encerrar(agora, MotivoEncerramento.ABERTURA_NAO_CONFIRMADA)

            else -> ResultadoTickSessao(eventos = eventosDevidos(agora))
        }

    private fun eventosDevidos(agora: Instant): List<EventoSessao> {
        val duracao = RegrasSessao.duracaoSegundos(snapshot.inicio, agora)
        val minutos = RegrasSessao.minutosInteiros(duracao)
        val eventos = mutableListOf<EventoSessao>()
        if (minutos > ultimoMinutoNotificado) {
            ultimoMinutoNotificado = minutos
            eventos += EventoSessao.MinutoAtualizado(minutos)
        }
        val blocos = RegrasSessao.blocosConcluidos(duracao, snapshot.intervaloMinutos)
        while (ultimoBlocoNotificado < blocos) {
            ultimoBlocoNotificado++
            eventos +=
                EventoSessao.BlocoConcluido(
                    intervaloMinutos = snapshot.intervaloMinutos,
                    numeroBloco = ultimoBlocoNotificado,
                )
        }
        return eventos
    }

    private fun encerrar(
        fim: Instant,
        motivo: MotivoEncerramento,
    ): ResultadoTickSessao {
        encerrada = true
        val fimAjustado = if (fim.isBefore(snapshot.inicio)) snapshot.inicio else fim
        val duracao = RegrasSessao.duracaoSegundos(snapshot.inicio, fimAjustado)
        return ResultadoTickSessao(
            encerramento =
                EncerramentoSessao(
                    fim = fimAjustado,
                    motivo = motivo,
                    duracaoSegundos = duracao,
                ),
        )
    }
}

private const val TEMPO_MAXIMO_ALCANCE_PADRAO_SEGUNDOS = 10L
