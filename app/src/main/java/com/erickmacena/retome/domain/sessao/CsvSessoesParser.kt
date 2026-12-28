package com.erickmacena.retome.domain.sessao

internal data class RegistroCsv(
    val campos: List<String>?,
)

private data class RegistroBruto(
    val texto: String,
    val invalido: Boolean = false,
)

internal object CsvSessoesParser {
    fun analisar(texto: String): List<RegistroCsv> =
        LeitorRegistros().ler(texto).map { bruto ->
            val campos = if (bruto.invalido) null else LeitorCampos().separar(bruto.texto)
            RegistroCsv(campos = campos)
        }

    private class LeitorCampos {
        private val campos = mutableListOf<String>()
        private val campo = StringBuilder()
        private var entreAspas = false
        private var inicioCampo = true
        private var aposAspas = false
        private var valido = true

        fun separar(texto: String): List<String>? {
            var indice = 0
            while (indice < texto.length && valido) {
                indice += consumir(texto, indice)
            }
            if (entreAspas) valido = false
            if (valido) campos += campo.toString()
            return if (valido) campos else null
        }

        private fun consumir(
            texto: String,
            indice: Int,
        ): Int =
            if (entreAspas) {
                consumirDentroAspas(texto, indice)
            } else {
                consumirForaAspas(texto[indice])
            }

        private fun consumirDentroAspas(
            texto: String,
            indice: Int,
        ): Int {
            val caractere = texto[indice]
            val proximo = texto.getOrNull(indice + 1)
            return when {
                caractere == '"' && proximo == '"' -> {
                    campo.append('"')
                    2
                }

                caractere == '"' -> {
                    entreAspas = false
                    aposAspas = true
                    1
                }

                else -> {
                    campo.append(caractere)
                    1
                }
            }
        }

        private fun consumirForaAspas(caractere: Char): Int =
            when {
                aposAspas && caractere == ',' -> {
                    adicionarCampo()
                    aposAspas = false
                    inicioCampo = true
                    1
                }

                aposAspas -> {
                    valido = false
                    1
                }

                caractere == '"' && inicioCampo -> {
                    entreAspas = true
                    inicioCampo = false
                    1
                }

                caractere == '"' -> {
                    valido = false
                    1
                }

                caractere == ',' -> {
                    adicionarCampo()
                    inicioCampo = true
                    1
                }

                else -> {
                    campo.append(caractere)
                    inicioCampo = false
                    1
                }
            }

        private fun adicionarCampo() {
            campos += campo.toString()
            campo.setLength(0)
        }
    }

    private class LeitorRegistros {
        private val registros = mutableListOf<RegistroBruto>()
        private val atual = StringBuilder()
        private var entreAspas = false
        private var inicioCampo = true
        private var invalido = false

        fun ler(texto: String): List<RegistroBruto> {
            var indice = 0
            while (indice < texto.length) {
                indice += processar(texto, indice)
            }
            concluir()
            return registros
        }

        private fun processar(
            texto: String,
            indice: Int,
        ): Int {
            val caractere = texto[indice]
            val proximo = texto.getOrNull(indice + 1)
            return when {
                entreAspas -> processarDentroAspas(caractere, proximo)
                caractere == '"' && inicioCampo -> {
                    entreAspas = true
                    inicioCampo = false
                    atual.append(caractere)
                    1
                }

                caractere == '"' -> {
                    invalido = true
                    atual.append(caractere)
                    1
                }

                caractere == ',' -> {
                    atual.append(caractere)
                    inicioCampo = true
                    1
                }

                caractere == '\r' || caractere == '\n' -> {
                    finalizarRegistro()
                    if (caractere == '\r' && proximo == '\n') 2 else 1
                }

                else -> {
                    atual.append(caractere)
                    inicioCampo = false
                    1
                }
            }
        }

        private fun processarDentroAspas(
            caractere: Char,
            proximo: Char?,
        ): Int =
            when {
                caractere == '"' && proximo == '"' -> {
                    atual.append(caractere).append(proximo)
                    2
                }

                caractere == '"' -> {
                    entreAspas = false
                    atual.append(caractere)
                    1
                }

                else -> {
                    atual.append(caractere)
                    1
                }
            }

        private fun finalizarRegistro() {
            val texto = atual.toString()
            val vazio = texto.isEmpty() && !invalido
            if (!vazio) registros += RegistroBruto(texto, invalido)
            atual.setLength(0)
            entreAspas = false
            inicioCampo = true
            invalido = false
        }

        private fun concluir() {
            if (entreAspas) invalido = true
            if (atual.isNotEmpty() || invalido) {
                registros += RegistroBruto(atual.toString(), invalido)
            }
        }
    }
}
