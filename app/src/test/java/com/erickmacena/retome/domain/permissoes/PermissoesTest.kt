package com.erickmacena.retome.domain.permissoes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissoesTest {
    @Test
    fun `acesso ao uso distingue concedida negada e pendente`() {
        assertEquals(
            StatusPermissao.CONCEDIDA,
            RegrasPermissoes.statusAcessoUso(concedido = true, modoNegado = false, tentativa = false),
        )
        assertEquals(
            StatusPermissao.NEGADA,
            RegrasPermissoes.statusAcessoUso(concedido = false, modoNegado = true, tentativa = false),
        )
        assertEquals(
            StatusPermissao.NEGADA,
            RegrasPermissoes.statusAcessoUso(concedido = false, modoNegado = false, tentativa = true),
        )
        assertEquals(
            StatusPermissao.PENDENTE,
            RegrasPermissoes.statusAcessoUso(concedido = false, modoNegado = false, tentativa = false),
        )
    }

    @Test
    fun `notificacoes distinguem concedida negada e pendente`() {
        assertEquals(
            StatusPermissao.CONCEDIDA,
            RegrasPermissoes.statusNotificacoes(concedida = true, tentativa = false),
        )
        assertEquals(
            StatusPermissao.NEGADA,
            RegrasPermissoes.statusNotificacoes(concedida = false, tentativa = true),
        )
        assertEquals(
            StatusPermissao.PENDENTE,
            RegrasPermissoes.statusNotificacoes(concedida = false, tentativa = false),
        )
    }

    @Test
    fun `notificacoes negadas nao bloqueiam continuar`() {
        val usoConcedidoNotificacoesNegadas =
            EstadoPermissoes(
                acessoUso = StatusPermissao.CONCEDIDA,
                notificacoes = StatusPermissao.NEGADA,
            )
        assertTrue(usoConcedidoNotificacoesNegadas.continuarHabilitado)
        assertFalse(usoConcedidoNotificacoesNegadas.tudoConcedido)
        assertFalse(usoConcedidoNotificacoesNegadas.notificacoesConcedidas)

        val pendente = EstadoPermissoes()
        assertFalse(pendente.continuarHabilitado)
        assertFalse(pendente.tudoConcedido)

        val tudoConcedido =
            EstadoPermissoes(
                acessoUso = StatusPermissao.CONCEDIDA,
                notificacoes = StatusPermissao.CONCEDIDA,
            )
        assertTrue(tudoConcedido.continuarHabilitado)
        assertTrue(tudoConcedido.tudoConcedido)
    }
}
