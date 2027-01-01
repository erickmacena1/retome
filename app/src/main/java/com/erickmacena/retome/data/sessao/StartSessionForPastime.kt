package com.erickmacena.retome.data.sessao

import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.sessao.Relogio
import com.erickmacena.retome.domain.sessao.RelogioSistema
import com.erickmacena.retome.domain.sessao.SessaoEmAndamento
import com.erickmacena.retome.platform.launch.MotivoFalhaAbertura
import com.erickmacena.retome.platform.launch.ResultadoAbertura
import com.erickmacena.retome.platform.launch.TargetAppLauncher
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade
import kotlinx.coroutines.flow.first
import java.time.Instant

sealed interface ResultadoInicioSessao {
    data object Iniciada : ResultadoInicioSessao

    data object SemAcessoUso : ResultadoInicioSessao

    data class Indisponivel(
        val motivo: ProblemaDisponibilidade,
    ) : ResultadoInicioSessao

    data object SessaoJaAtiva : ResultadoInicioSessao

    data class FalhaAbertura(
        val motivo: MotivoFalhaAbertura,
    ) : ResultadoInicioSessao
}

class StartSessionForPastime(
    private val gerenciadorPermissoes: GerenciadorPermissoes,
    private val avaliador: AvaliadorDisponibilidade,
    private val preferenciasRepository: PreferenciasRepository,
    private val estadoSessao: EstadoSessaoAtiva,
    private val servicoSessao: ControladorServicoSessao,
    private val launcher: TargetAppLauncher,
    private val relogio: Relogio = RelogioSistema,
) {
    suspend fun executar(pastime: Pastime): ResultadoInicioSessao =
        when {
            !gerenciadorPermissoes.estadoAtual().acessoUsoConcedido -> ResultadoInicioSessao.SemAcessoUso
            else -> {
                val motivo = avaliador.avaliar(pastime).problema
                if (motivo != null) {
                    ResultadoInicioSessao.Indisponivel(motivo)
                } else {
                    executarDisponivel(pastime)
                }
            }
        }

    private suspend fun executarDisponivel(pastime: Pastime): ResultadoInicioSessao {
        val intervalo = preferenciasRepository.preferencias.first().intervaloMinutos
        val snapshot =
            SessaoEmAndamento(
                inicio = Instant.ofEpochMilli(relogio.agora().toEpochMilli()),
                targetPackage = pastime.targetPackage,
                appLabel = pastime.appLabel,
                customName = pastime.customName?.trim()?.takeIf { it.isNotEmpty() },
                intervaloMinutos = intervalo,
            )
        return when {
            !estadoSessao.reservar(snapshot) -> ResultadoInicioSessao.SessaoJaAtiva
            !iniciarServico(snapshot) -> {
                estadoSessao.liberar(snapshot.inicio)
                ResultadoInicioSessao.FalhaAbertura(MotivoFalhaAbertura.FALHA_SERVICO)
            }

            else -> concluirAbertura(pastime, snapshot)
        }
    }

    private fun iniciarServico(snapshot: SessaoEmAndamento): Boolean =
        try {
            servicoSessao.iniciar(snapshot)
            true
        } catch (_: RuntimeException) {
            false
        }

    private fun concluirAbertura(
        pastime: Pastime,
        snapshot: SessaoEmAndamento,
    ): ResultadoInicioSessao =
        when (val abertura = launcher.abrir(pastime)) {
            ResultadoAbertura.Aberto -> ResultadoInicioSessao.Iniciada
            is ResultadoAbertura.Falha -> {
                servicoSessao.cancelar()
                estadoSessao.liberar(snapshot.inicio)
                ResultadoInicioSessao.FalhaAbertura(abertura.motivo)
            }
        }
}
