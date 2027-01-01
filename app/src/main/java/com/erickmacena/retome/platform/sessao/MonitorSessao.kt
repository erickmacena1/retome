package com.erickmacena.retome.platform.sessao

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import java.time.Instant

data class LeituraMonitoramento(
    val pacoteEmPrimeiroPlano: String?,
    val alvoApareceu: Boolean,
)

interface MonitorSessao {
    fun acessoUsoConcedido(): Boolean

    fun iniciar(
        desde: Instant,
        pacoteAlvo: String,
    )

    fun ler(agora: Instant): LeituraMonitoramento
}

class MonitorSessaoAndroid(
    contexto: Context,
) : MonitorSessao {
    private val appContext = contexto.applicationContext
    private val appOps = appContext.getSystemService(AppOpsManager::class.java)
    private val usageStats = appContext.getSystemService(UsageStatsManager::class.java)
    private var ultimaLeituraMs = 0L
    private var ultimoPacote: String? = null
    private var pacoteAlvo: String? = null

    override fun acessoUsoConcedido(): Boolean =
        try {
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                appContext.packageName,
            ) == AppOpsManager.MODE_ALLOWED
        } catch (_: SecurityException) {
            false
        }

    override fun iniciar(
        desde: Instant,
        pacoteAlvo: String,
    ) {
        ultimaLeituraMs = desde.toEpochMilli()
        ultimoPacote = null
        this.pacoteAlvo = pacoteAlvo
    }

    override fun ler(agora: Instant): LeituraMonitoramento {
        val fimMs = agora.toEpochMilli()
        val inicioMs = minOf(ultimaLeituraMs, fimMs)
        if (fimMs <= 0L) return LeituraMonitoramento(ultimoPacote, alvoApareceu = false)
        var alvoApareceu = false
        val eventos = usageStats.queryEvents(inicioMs, fimMs)
        val evento = UsageEvents.Event()
        while (eventos.hasNextEvent()) {
            eventos.getNextEvent(evento)
            if (evento.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                ultimoPacote = evento.packageName
                if (evento.packageName == pacoteAlvo) alvoApareceu = true
            }
        }
        ultimaLeituraMs = maxOf(inicioMs, fimMs - SOBREPOSICAO_LEITURA_MS)
        return LeituraMonitoramento(ultimoPacote, alvoApareceu)
    }

    private companion object {
        const val SOBREPOSICAO_LEITURA_MS = 1_000L
    }
}
