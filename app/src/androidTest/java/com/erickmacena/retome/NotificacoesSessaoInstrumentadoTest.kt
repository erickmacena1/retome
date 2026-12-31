package com.erickmacena.retome

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.SystemClock
import android.provider.Settings
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.erickmacena.retome.platform.sessao.CanaisSessao
import com.erickmacena.retome.platform.sessao.IdsNotificacaoSessao
import com.erickmacena.retome.platform.sessao.NotificadorSessaoAndroid
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificacoesSessaoInstrumentadoTest {
    private val instrumentacao = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacao.targetContext.applicationContext
    private val gerenciador = contexto.getSystemService(NotificationManager::class.java)
    private val notificador = NotificadorSessaoAndroid(contexto)

    @Before
    fun preparar() {
        executarShell("pm grant ${contexto.packageName} android.permission.POST_NOTIFICATIONS")
        runCatching { gerenciador.cancelAll() }
        limparCanais()
    }

    @After
    fun limpar() {
        runCatching { gerenciador.cancelAll() }
        limparCanais()
        executarShell("pm grant ${contexto.packageName} android.permission.POST_NOTIFICATIONS")
    }

    @Test
    fun canaisInicialEventosEAtivaSeguemConfiguracaoDeSomEVibracao() {
        gerenciador.createNotificationChannel(
            NotificationChannel(
                CanaisSessao.INICIAL_LEGADO,
                "Início da sessão",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                enableVibration(false)
            },
        )

        notificador.criarCanais()

        assertNull(
            "Canal legado com configuração antiga deve ser removido",
            gerenciador.getNotificationChannel(CanaisSessao.INICIAL_LEGADO),
        )
        val ativa = gerenciador.getNotificationChannel(CanaisSessao.ATIVA)
        assertNotNull(ativa)
        assertEquals(NotificationManager.IMPORTANCE_LOW, ativa!!.importance)
        assertNull(ativa.sound)
        assertFalse(ativa.shouldVibrate())
        assertNull(ativa.vibrationPattern)

        val eventos = gerenciador.getNotificationChannel(CanaisSessao.EVENTOS)
        assertNotNull(eventos)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, eventos!!.importance)
        assertEquals(Settings.System.DEFAULT_NOTIFICATION_URI, eventos.sound)
        assertFalse(eventos.shouldVibrate())
        assertNull(eventos.vibrationPattern)

        val inicial = gerenciador.getNotificationChannel(CanaisSessao.INICIAL)
        assertNotNull(inicial)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, inicial!!.importance)
        assertEquals(Settings.System.DEFAULT_NOTIFICATION_URI, inicial.sound)
        assertTrue(inicial.shouldVibrate())
        assertArrayEquals(longArrayOf(0L, 100L), inicial.vibrationPattern)
    }

    @Test
    fun notificacaoInicialUsaCanalComSomPadraoEVibracaoLeve() {
        notificador.criarCanais()
        notificador.notificarInicial()

        val ativa =
            aguardarNotificacao(IdsNotificacaoSessao.INICIAL) {
                it.notification.channelId == CanaisSessao.INICIAL
            }
        assertNotNull("Notificação inicial deveria estar ativa", ativa)
        val notificacao = ativa!!.notification
        assertEquals(CanaisSessao.INICIAL, notificacao.channelId)
        assertEquals("Sessão iniciada", notificacao.extras.getCharSequence("android.title")?.toString())
        assertTrue(notificacao.actions.isNullOrEmpty())

        val canal = gerenciador.getNotificationChannel(CanaisSessao.INICIAL)
        assertNotNull(canal)
        assertEquals(Settings.System.DEFAULT_NOTIFICATION_URI, canal!!.sound)
        assertTrue(canal.shouldVibrate())
        assertArrayEquals(longArrayOf(0L, 100L), canal.vibrationPattern)
    }

    private fun limparCanais() {
        listOf(CanaisSessao.ATIVA, CanaisSessao.EVENTOS, CanaisSessao.INICIAL, CanaisSessao.INICIAL_LEGADO)
            .forEach(gerenciador::deleteNotificationChannel)
    }

    private fun aguardarNotificacao(
        id: Int,
        condicao: (android.service.notification.StatusBarNotification) -> Boolean,
    ): android.service.notification.StatusBarNotification? {
        val limite = SystemClock.uptimeMillis() + 5_000
        var encontrada: android.service.notification.StatusBarNotification? =
            gerenciador.activeNotifications.firstOrNull { it.id == id && condicao(it) }
        while (encontrada == null && SystemClock.uptimeMillis() < limite) {
            Thread.sleep(50)
            encontrada = gerenciador.activeNotifications.firstOrNull { it.id == id && condicao(it) }
        }
        return encontrada
    }

    private fun executarShell(comando: String) {
        val pfd = instrumentacao.uiAutomation.executeShellCommand(comando)
        try {
            java.io
                .FileInputStream(pfd.fileDescriptor)
                .bufferedReader()
                .use { it.readText() }
        } finally {
            pfd.close()
        }
    }
}
