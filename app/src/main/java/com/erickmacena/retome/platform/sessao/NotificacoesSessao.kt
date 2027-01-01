package com.erickmacena.retome.platform.sessao

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.sessao.TextosNotificacaoSessao

object CanaisSessao {
    const val ATIVA = "retome_sessao_ativa"
    const val EVENTOS = "retome_sessao_eventos"
    const val INICIAL = "retome_sessao_inicial_v2"
    const val INICIAL_LEGADO = "retome_sessao_inicial"
}

object IdsNotificacaoSessao {
    const val PERSISTENTE = 1001
    const val INICIAL = 1002
    const val FINAL = 1003
    const val BLOCO_BASE = 1100
}

class NotificadorSessaoAndroid(
    contexto: Context,
) {
    private val appContext = contexto.applicationContext
    private val gerenciador = appContext.getSystemService(NotificationManager::class.java)

    fun criarCanais() {
        if (gerenciador.getNotificationChannel(CanaisSessao.INICIAL_LEGADO) != null) {
            gerenciador.deleteNotificationChannel(CanaisSessao.INICIAL_LEGADO)
        }
        val ativa =
            NotificationChannel(
                CanaisSessao.ATIVA,
                "Sessão ativa",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Tempo decorrido da sessão ativa"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
            }
        val audio =
            AudioAttributes
                .Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        val eventos =
            NotificationChannel(
                CanaisSessao.EVENTOS,
                "Eventos da sessão",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Avisos de bloco e confirmação ao final"
                setSound(Settings.System.DEFAULT_NOTIFICATION_URI, audio)
                enableVibration(false)
                setShowBadge(false)
            }
        val inicial =
            NotificationChannel(
                CanaisSessao.INICIAL,
                "Início da sessão",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Confirmação ao iniciar a sessão"
                setSound(Settings.System.DEFAULT_NOTIFICATION_URI, audio)
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, VIBRACAO_LEVE_MS)
                setShowBadge(false)
            }
        gerenciador.createNotificationChannels(listOf(ativa, eventos, inicial))
    }

    fun construirPersistente(minutos: Int): Notification =
        NotificationCompat
            .Builder(appContext, CanaisSessao.ATIVA)
            .setSmallIcon(R.drawable.ic_schedule)
            .setContentTitle(TextosNotificacaoSessao.sessaoAtiva(minutos))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setShowWhen(false)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()

    fun notificarInicial() {
        val notificacao =
            NotificationCompat
                .Builder(appContext, CanaisSessao.INICIAL)
                .setSmallIcon(R.drawable.ic_schedule)
                .setContentTitle(TextosNotificacaoSessao.SESSAO_INICIADA)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
                .setVibrate(longArrayOf(0L, VIBRACAO_LEVE_MS))
                .build()
        notificar(IdsNotificacaoSessao.INICIAL, notificacao)
    }

    fun notificarAtualizacao(minutos: Int) {
        notificar(IdsNotificacaoSessao.PERSISTENTE, construirPersistente(minutos))
    }

    fun notificarBloco(
        intervaloMinutos: Int,
        numeroBloco: Int,
    ) {
        val notificacao =
            NotificationCompat
                .Builder(appContext, CanaisSessao.EVENTOS)
                .setSmallIcon(R.drawable.ic_schedule)
                .setContentTitle(TextosNotificacaoSessao.blocoConcluido(intervaloMinutos))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
                .build()
        notificar(IdsNotificacaoSessao.BLOCO_BASE + numeroBloco, notificacao)
    }

    fun notificarFinal(minutos: Int) {
        val notificacao =
            NotificationCompat
                .Builder(appContext, CanaisSessao.EVENTOS)
                .setSmallIcon(R.drawable.ic_schedule)
                .setContentTitle(TextosNotificacaoSessao.sessaoRegistrada(minutos))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
                .build()
        notificar(IdsNotificacaoSessao.FINAL, notificacao)
    }

    fun removerPersistente() {
        notificarRemocao(IdsNotificacaoSessao.PERSISTENTE)
    }

    fun limparSessao() {
        notificarRemocao(IdsNotificacaoSessao.PERSISTENTE)
        notificarRemocao(IdsNotificacaoSessao.INICIAL)
    }

    private fun notificar(
        id: Int,
        notificacao: Notification,
    ) {
        try {
            NotificationManagerCompat.from(appContext).notify(id, notificacao)
        } catch (_: SecurityException) {
            // Notificações negadas não impedem a sessão.
        }
    }

    private fun notificarRemocao(id: Int) {
        try {
            NotificationManagerCompat.from(appContext).cancel(id)
        } catch (_: SecurityException) {
            // Sem permissão para alterar notificações.
        }
    }

    private companion object {
        const val VIBRACAO_LEVE_MS = 100L
    }
}
