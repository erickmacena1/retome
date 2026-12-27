package com.erickmacena.retome.domain.configuracoes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegrasIntervaloTest {
    @Test
    fun `aceita inteiros entre 5 e 120 e normaliza espacos`() {
        assertEquals(ResultadoIntervalo.Valido(5), RegrasIntervalo.validar("5"))
        assertEquals(ResultadoIntervalo.Valido(15), RegrasIntervalo.validar(" 15 "))
        assertEquals(ResultadoIntervalo.Valido(15), RegrasIntervalo.validar("015"))
        assertEquals(ResultadoIntervalo.Valido(120), RegrasIntervalo.validar("120"))
        assertTrue(RegrasIntervalo.valido(15))
    }

    @Test
    fun `rejeita valores fora do intervalo e textos nao inteiros`() {
        val invalidos = listOf("", "  ", "4", "121", "0", "-5", "+15", "15,5", "15.0", "15 min", "abc")
        invalidos.forEach { texto ->
            assertEquals(
                "texto deveria ser invalido: '$texto'",
                ResultadoIntervalo.Invalido,
                RegrasIntervalo.validar(texto),
            )
        }
        assertFalse(RegrasIntervalo.valido(4))
        assertFalse(RegrasIntervalo.valido(121))
    }

    @Test
    fun `passos de cinco respeitam os limites`() {
        assertEquals(20, RegrasIntervalo.incrementar(15))
        assertEquals(10, RegrasIntervalo.diminuir(15))
        assertEquals(120, RegrasIntervalo.incrementar(120))
        assertEquals(120, RegrasIntervalo.incrementar(119))
        assertEquals(5, RegrasIntervalo.diminuir(5))
        assertEquals(5, RegrasIntervalo.diminuir(6))
        assertEquals(RegrasIntervalo.MINIMO, RegrasIntervalo.normalizar(1))
        assertEquals(RegrasIntervalo.MAXIMO, RegrasIntervalo.normalizar(999))
    }
}
