package com.erickmacena.retome.data.permissoes

import android.Manifest
import android.app.AppOpsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Process
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.RegrasPermissoes

interface GerenciadorPermissoes {
    fun estadoAtual(): EstadoPermissoes

    fun solicitarAcessoUso()

    fun solicitarNotificacoesNoSistema()

    fun registrarSolicitacaoNotificacoes()

    fun registrarResultadoNotificacoes(concedida: Boolean)
}

class AndroidGerenciadorPermissoes(
    contexto: Context,
) : GerenciadorPermissoes {
    private val contexto = contexto.applicationContext
    private val appOps = this.contexto.getSystemService(AppOpsManager::class.java)
    private var tentativaAcessoUso = false
    private var tentativaNotificacoes = false

    override fun estadoAtual(): EstadoPermissoes {
        val modoAcesso = modoAcessoUso()
        val acessoConcedido = modoAcesso == AppOpsManager.MODE_ALLOWED
        val acessoNegado = modoAcesso == AppOpsManager.MODE_IGNORED || modoAcesso == AppOpsManager.MODE_ERRORED
        return EstadoPermissoes(
            acessoUso =
                RegrasPermissoes.statusAcessoUso(
                    concedido = acessoConcedido,
                    modoNegado = acessoNegado,
                    tentativa = tentativaAcessoUso,
                ),
            notificacoes =
                RegrasPermissoes.statusNotificacoes(
                    concedida = notificacoesConcedidas(),
                    tentativa = tentativaNotificacoes,
                ),
        )
    }

    override fun solicitarAcessoUso() {
        tentativaAcessoUso = true
        val pacote = Uri.parse("package:${contexto.packageName}")
        abrirConfiguracao(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, pacote),
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS),
        )
    }

    override fun solicitarNotificacoesNoSistema() {
        tentativaNotificacoes = true
        abrirConfiguracao(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName),
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${contexto.packageName}"),
            ),
        )
    }

    override fun registrarSolicitacaoNotificacoes() {
        tentativaNotificacoes = true
    }

    override fun registrarResultadoNotificacoes(concedida: Boolean) {
        if (!concedida) tentativaNotificacoes = true
    }

    private fun modoAcessoUso(): Int =
        try {
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                contexto.packageName,
            )
        } catch (_: SecurityException) {
            AppOpsManager.MODE_ERRORED
        }

    private fun notificacoesConcedidas(): Boolean =
        ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED

    private fun abrirConfiguracao(
        principal: Intent,
        alternativa: Intent,
    ) {
        try {
            contexto.startActivity(principal.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            try {
                contexto.startActivity(alternativa.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: ActivityNotFoundException) {
                // Sem tela de configuração disponível no aparelho.
            }
        } catch (_: SecurityException) {
            // Sem permissão para abrir a tela de configuração.
        }
    }
}
