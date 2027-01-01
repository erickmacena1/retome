package com.erickmacena.retome.domain.configuracoes

enum class Aparencia(
    val chave: String,
) {
    SISTEMA("sistema"),
    CLARO("claro"),
    ESCURO("escuro"),
    ;

    fun temaEscuro(sistemaEscuro: Boolean): Boolean =
        when (this) {
            SISTEMA -> sistemaEscuro
            CLARO -> false
            ESCURO -> true
        }

    companion object {
        val PADRAO = SISTEMA

        fun de(chave: String?): Aparencia = entries.firstOrNull { it.chave == chave?.trim()?.lowercase() } ?: PADRAO
    }
}
