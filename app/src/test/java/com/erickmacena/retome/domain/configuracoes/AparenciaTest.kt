package com.erickmacena.retome.domain.configuracoes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AparenciaTest {
    @Test
    fun `padrao e sistema e leitura tolera ausente ou desconhecido`() {
        assertEquals(Aparencia.SISTEMA, Aparencia.PADRAO)
        assertEquals(Aparencia.SISTEMA, Aparencia.de(null))
        assertEquals(Aparencia.SISTEMA, Aparencia.de("  "))
        assertEquals(Aparencia.SISTEMA, Aparencia.de("outro"))
        assertEquals(Aparencia.CLARO, Aparencia.de("claro"))
        assertEquals(Aparencia.ESCURO, Aparencia.de(" ESCURO "))
    }

    @Test
    fun `sistema segue o tema do android e claro e escuro fixam o tema`() {
        assertTrue(Aparencia.SISTEMA.temaEscuro(sistemaEscuro = true))
        assertFalse(Aparencia.SISTEMA.temaEscuro(sistemaEscuro = false))
        assertFalse(Aparencia.CLARO.temaEscuro(sistemaEscuro = true))
        assertTrue(Aparencia.ESCURO.temaEscuro(sistemaEscuro = false))
    }

    @Test
    fun `chaves persistidas correspondem ao contrato`() {
        assertEquals("sistema", Aparencia.SISTEMA.chave)
        assertEquals("claro", Aparencia.CLARO.chave)
        assertEquals("escuro", Aparencia.ESCURO.chave)
    }
}
