package com.erickmacena.retome.domain.pastime

enum class NameOrigin {
    INICIAL,
    ARQUIVO,
    MANUAL,
}

data class NameFieldState(
    val texto: String = "",
    val origem: NameOrigin = NameOrigin.INICIAL,
)

sealed interface ResultadoNome {
    data class Valido(
        val customName: String?,
    ) : ResultadoNome

    data object AcimaDoLimite : ResultadoNome
}

object PastimeRules {
    const val LIMITE_NOME = 60

    fun normalizarNome(texto: String): String = texto.trim()

    fun excedeLimite(texto: String): Boolean {
        val normalizado = normalizarNome(texto)
        return normalizado.codePointCount(0, normalizado.length) > LIMITE_NOME
    }

    fun limitarNome(texto: String): String {
        val normalizado = normalizarNome(texto)
        if (normalizado.codePointCount(0, normalizado.length) <= LIMITE_NOME) return normalizado
        val fim = normalizado.offsetByCodePoints(0, LIMITE_NOME)
        return normalizado.substring(0, fim)
    }

    fun nomeParaSalvar(texto: String): ResultadoNome {
        val normalizado = normalizarNome(texto)
        return when {
            normalizado.isEmpty() -> ResultadoNome.Valido(null)
            normalizado.codePointCount(0, normalizado.length) > LIMITE_NOME -> ResultadoNome.AcimaDoLimite
            else -> ResultadoNome.Valido(normalizado)
        }
    }

    fun displayName(
        customName: String?,
        appLabel: String,
    ): String = customName?.trim()?.takeIf { it.isNotEmpty() } ?: appLabel

    fun nomeDoArquivo(fileName: String): String {
        val base = fileName.trim()
        val ponto = base.lastIndexOf('.')
        val semExtensao = if (ponto <= 0) base else base.substring(0, ponto)
        return limitarNome(semExtensao)
    }

    fun aoReabrir(customName: String?): NameFieldState =
        NameFieldState(texto = customName?.trim().orEmpty(), origem = NameOrigin.INICIAL)

    fun aoDigitarNome(
        atual: NameFieldState,
        texto: String,
    ): NameFieldState = atual.copy(texto = texto, origem = NameOrigin.MANUAL)

    fun aoSelecionarArquivo(
        atual: NameFieldState,
        fileName: String,
    ): NameFieldState =
        if (atual.origem == NameOrigin.MANUAL) {
            atual
        } else {
            NameFieldState(texto = nomeDoArquivo(fileName), origem = NameOrigin.ARQUIVO)
        }

    fun aoDesvincular(): NameFieldState = NameFieldState(texto = "", origem = NameOrigin.INICIAL)

    fun comRotuloDisponivel(
        pastime: Pastime,
        appLabelDisponivel: String?,
    ): Pastime {
        val rotulo = appLabelDisponivel?.trim()?.takeIf { it.isNotEmpty() } ?: return pastime
        return pastime.copy(appLabel = rotulo)
    }
}
