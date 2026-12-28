package com.erickmacena.retome.fakes

import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.data.sessao.ControladorServicoSessao
import com.erickmacena.retome.data.sessao.EstadoSessaoAtiva
import com.erickmacena.retome.data.sessao.EstadoSessaoAtivaEmMemoria
import com.erickmacena.retome.data.sessao.StartSessionForPastime
import com.erickmacena.retome.domain.sessao.Relogio
import com.erickmacena.retome.domain.sessao.SessaoEmAndamento
import com.erickmacena.retome.platform.launch.AberturaAlvo
import com.erickmacena.retome.platform.launch.MotivoFalhaAbertura
import com.erickmacena.retome.platform.launch.ResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.TargetAppLauncher
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import java.time.Instant

class FakeControladorServicoSessao : ControladorServicoSessao {
    val snapshots = mutableListOf<SessaoEmAndamento>()
    var cancelamentos = 0

    override fun iniciar(snapshot: SessaoEmAndamento) {
        snapshots += snapshot
    }

    override fun cancelar() {
        cancelamentos++
    }
}

class FakeResolvedorIntentsAbertura(
    var temNormal: Boolean = true,
    var falha: MotivoFalhaAbertura? = null,
) : ResolvedorIntentsAbertura {
    val alvos = mutableListOf<AberturaAlvo>()
    var consultasNormal = 0

    override fun temIntentNormal(pacote: String): Boolean {
        consultasNormal++
        return temNormal
    }

    override fun executar(alvo: AberturaAlvo): MotivoFalhaAbertura? {
        if (falha == null) alvos += alvo
        return falha
    }
}

fun criarStartSessionForPastime(
    gerenciadorPermissoes: GerenciadorPermissoes,
    avaliador: AvaliadorDisponibilidade,
    preferenciasRepository: PreferenciasRepository = FakePreferenciasRepository(),
    estadoSessao: EstadoSessaoAtiva = EstadoSessaoAtivaEmMemoria(),
    servicoSessao: ControladorServicoSessao = FakeControladorServicoSessao(),
    resolvedor: ResolvedorIntentsAbertura = FakeResolvedorIntentsAbertura(),
    relogio: Relogio = Relogio { Instant.parse("2026-12-22T15:00:00.000Z") },
): StartSessionForPastime =
    StartSessionForPastime(
        gerenciadorPermissoes = gerenciadorPermissoes,
        avaliador = avaliador,
        preferenciasRepository = preferenciasRepository,
        estadoSessao = estadoSessao,
        servicoSessao = servicoSessao,
        launcher = TargetAppLauncher(resolvedor),
        relogio = relogio,
    )
