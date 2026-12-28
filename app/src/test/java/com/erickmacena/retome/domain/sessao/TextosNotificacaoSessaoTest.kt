package com.erickmacena.retome.domain.sessao

import org.junit.Assert.assertEquals
import org.junit.Test

class TextosNotificacaoSessaoTest {
    @Test
    fun `textos seguem o contrato de notificacoes`() {
        assertEquals("Sessão iniciada", TextosNotificacaoSessao.SESSAO_INICIADA)
        assertEquals("Sessão ativa · 0 min", TextosNotificacaoSessao.sessaoAtiva(0))
        assertEquals("Sessão ativa · 15 min", TextosNotificacaoSessao.sessaoAtiva(15))
        assertEquals("Bloco de 5 min concluído", TextosNotificacaoSessao.blocoConcluido(5))
        assertEquals("Bloco de 15 min concluído", TextosNotificacaoSessao.blocoConcluido(15))
        assertEquals("Sessão registrada: 1 min", TextosNotificacaoSessao.sessaoRegistrada(1))
        assertEquals("Sessão registrada: 62 min", TextosNotificacaoSessao.sessaoRegistrada(62))
    }
}
