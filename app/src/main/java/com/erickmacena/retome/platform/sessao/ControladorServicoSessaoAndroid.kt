package com.erickmacena.retome.platform.sessao

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.erickmacena.retome.data.sessao.ControladorServicoSessao
import com.erickmacena.retome.domain.sessao.SessaoEmAndamento

class ControladorServicoSessaoAndroid(
    contexto: Context,
) : ControladorServicoSessao {
    private val appContext = contexto.applicationContext

    override fun iniciar(snapshot: SessaoEmAndamento) {
        ContextCompat.startForegroundService(appContext, ServicoSessao.intent(appContext, snapshot))
    }

    override fun cancelar() {
        appContext.stopService(Intent(appContext, ServicoSessao::class.java))
        NotificadorSessaoAndroid(appContext).limparSessao()
    }
}
