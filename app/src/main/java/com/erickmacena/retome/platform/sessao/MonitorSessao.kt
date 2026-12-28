package com.erickmacena.retome.platform.sessao

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import java.time.Instant

interface MonitorSessao {
    fun acessoUsoConcedido(): Boolean

    fun iniciar(desde: Instant)

    fun pacoteEmPrimeiroPlano(agora: Instant): String?
}

class MonitorSessaoAndroid(
    contexto: Context,
) : MonitorSessao {
    private val appContext = contexto.applicationContext
    private val appOps = appContext.getSystemService(AppOpsManager::class.java)
    private val usageStats = appContext.getSystemService(UsageStatsManager::class.java)
    private var ultimaLeituraMs = 0L
    private var ultimoPacote: String? = null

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

    override fun iniciar(desde: Instant) {
        ultimaLeituraMs = desde.toEpochMilli() - JANELA_INICIAL_MS
        ultimoPacote = null
    }

    override fun pacoteEmPrimeiroPlano(agora: Instant): String? {
        val fimMs = agora.toEpochMilli()
        val inicioMs = minOf(ultimaLeituraMs, fimMs)
        if (fimMs <= 0L) return ultimoPacote
        val eventos = usageStats.queryEvents(inicioMs, fimMs)
        val evento = UsageEvents.Event()
        while (eventos.hasNextEvent()) {
            eventos.getNextEvent(evento)
            if (evento.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                ultimoPacote = evento.packageName
            }
        }
        ultimaLeituraMs = maxOf(inicioMs, fimMs - SOBREPOSICAO_LEITURA_MS)
        return ultimoPacote
    }

    private companion object {
        const val JANELA_INICIAL_MS = 1_500L
        const val SOBREPOSICAO_LEITURA_MS = 1_000L
    }
}
