package com.erickmacena.retome.platform.files

import java.util.Locale

data class MimeResolvido(
    val mimeType: String?,
    val conhecido: Boolean,
)

class FileMimeResolver(
    private val tabela: Map<String, String> = TABELA_MIME_LOCAL,
) {
    fun resolver(
        fileName: String,
        mimeProvedor: String?,
    ): MimeResolvido {
        val provedor = mimeProvedor?.trim()?.lowercase(Locale.ROOT)
        val provedorUtil = !provedor.isNullOrEmpty() && provedor != "*/*" && provedor != APPLICATION_OCTET_STREAM
        if (provedorUtil) return MimeResolvido(mimeType = provedor, conhecido = true)
        val extensao = extensao(fileName)
        val daTabela = extensao?.let { tabela[it] }
        return if (daTabela == null) {
            MimeResolvido(mimeType = null, conhecido = false)
        } else {
            MimeResolvido(mimeType = daTabela, conhecido = true)
        }
    }

    companion object {
        const val APPLICATION_OCTET_STREAM = "application/octet-stream"

        val TABELA_MIME_LOCAL: Map<String, String> =
            mapOf(
                "epub" to "application/epub+zip",
                "mobi" to "application/x-mobipocket-ebook",
                "azw3" to "application/vnd.amazon.mobi8-ebook",
                "pdf" to "application/pdf",
                "txt" to "text/plain",
                "cbz" to "application/vnd.comicbook+zip",
                "cbr" to "application/vnd.comicbook-rar",
            )

        fun extensao(fileName: String): String? {
            val base = fileName.trim()
            val ponto = base.lastIndexOf('.')
            return if (ponto <= 0 || ponto == base.lastIndex) {
                null
            } else {
                base.substring(ponto + 1).lowercase(Locale.ROOT)
            }
        }
    }
}
