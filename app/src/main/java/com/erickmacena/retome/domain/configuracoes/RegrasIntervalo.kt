package com.erickmacena.retome.domain.configuracoes

sealed interface ResultadoIntervalo {
    data class Valido(
        val valor: Int,
    ) : ResultadoIntervalo

    data object Invalido : ResultadoIntervalo
}

/** Regras puras do intervalo dos blocos de sessão. */
object RegrasIntervalo {
    const val MINIMO = 5
    const val MAXIMO = 120
    const val PASSO = 5
    const val PADRAO = 15
    const val MENSAGEM_ERRO = "Use um valor entre 5 e 120 minutos."

    fun validar(texto: String): ResultadoIntervalo {
        val normalizado = texto.trim()
        val valor =
            if (normalizado.isNotEmpty() && normalizado.all { it.isDigit() }) {
                normalizado.toIntOrNull()
            } else {
                null
            }
        return if (valor != null && valido(valor)) {
            ResultadoIntervalo.Valido(valor)
        } else {
            ResultadoIntervalo.Invalido
        }
    }

    fun valido(valor: Int): Boolean = valor in MINIMO..MAXIMO

    fun normalizar(valor: Int): Int = valor.coerceIn(MINIMO, MAXIMO)

    fun incrementar(valor: Int): Int = (normalizar(valor) + PASSO).coerceAtMost(MAXIMO)

    fun diminuir(valor: Int): Int = (normalizar(valor) - PASSO).coerceAtLeast(MINIMO)
}
