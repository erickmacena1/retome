package com.erickmacena.retome.data.pastime

import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.domain.pastime.PastimeRules
import com.erickmacena.retome.domain.pastime.ResultadoNome
import kotlinx.coroutines.flow.first

enum class ResultadoMigracao {
    MIGRADO,
    SEM_SINAIS,
    JA_CONFIGURADO,
    FALHA_GRAVACAO,
}

class PastimeMigration(
    private val preferenciasRepository: PreferenciasRepository,
    private val pastimeRepository: PastimeRepository,
    private val targetPackage: String,
    private val rotuloAlvo: (String) -> String? = { null },
    private val gerarId: () -> PastimeId = { PastimeId.novo() },
) {
    suspend fun executar(): ResultadoMigracao {
        if (pastimeRepository.existeLista()) return ResultadoMigracao.JA_CONFIGURADO
        val preferencias = preferenciasRepository.preferencias.first()
        val nomeSalvo = preferencias.nomeAtividade?.let { nomeParaSalvar(it) }
        val temSinal =
            preferencias.boasVindasConcluidas ||
                !preferencias.pastaCsvUri.isNullOrBlank() ||
                nomeSalvo != null
        val pastime =
            if (temSinal) {
                Pastime(
                    id = gerarId(),
                    targetPackage = targetPackage,
                    appLabel = rotuloAlvo(targetPackage)?.trim()?.takeIf { it.isNotEmpty() } ?: targetPackage,
                    customName = nomeSalvo,
                )
            } else {
                null
            }
        return when (pastimeRepository.inicializarLista(pastime)) {
            ResultadoGravacao.SUCESSO ->
                if (pastime ==
                    null
                ) {
                    ResultadoMigracao.SEM_SINAIS
                } else {
                    ResultadoMigracao.MIGRADO
                }
            ResultadoGravacao.ERRO_LEITURA -> ResultadoMigracao.JA_CONFIGURADO
            ResultadoGravacao.NAO_ENCONTRADO -> ResultadoMigracao.FALHA_GRAVACAO
            ResultadoGravacao.FALHA_GRAVACAO -> ResultadoMigracao.FALHA_GRAVACAO
        }
    }

    private fun nomeParaSalvar(texto: String): String? =
        when (val resultado = PastimeRules.nomeParaSalvar(texto)) {
            is ResultadoNome.Valido -> resultado.customName
            ResultadoNome.AcimaDoLimite -> PastimeRules.limitarNome(texto).takeIf { it.isNotEmpty() }
        }
}
