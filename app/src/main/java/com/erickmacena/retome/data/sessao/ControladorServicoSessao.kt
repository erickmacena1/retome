package com.erickmacena.retome.data.sessao

import com.erickmacena.retome.domain.sessao.SessaoEmAndamento

interface ControladorServicoSessao {
    fun iniciar(snapshot: SessaoEmAndamento)

    fun cancelar()
}
