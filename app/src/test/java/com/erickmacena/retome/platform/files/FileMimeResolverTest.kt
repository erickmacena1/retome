package com.erickmacena.retome.platform.files

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FileMimeResolverTest {
    private val resolvedor = FileMimeResolver()

    @Test
    fun `usa o mime do provedor quando especifico`() {
        val resultado = resolvedor.resolver("Meu livro.epub", "application/epub+zip")
        assertEquals(MimeResolvido("application/epub+zip", conhecido = true), resultado)

        val outro = resolvedor.resolver("Meu arquivo.bin", "application/x-formato-especifico")
        assertEquals(MimeResolvido("application/x-formato-especifico", conhecido = true), outro)
    }

    @Test
    fun `resolve tipos locais quando o provedor devolve nulo ou generico`() {
        val casos =
            mapOf(
                "Meu livro.epub" to "application/epub+zip",
                "Meu livro.mobi" to "application/x-mobipocket-ebook",
                "Meu livro.azw3" to "application/vnd.amazon.mobi8-ebook",
                "Meu arquivo.pdf" to "application/pdf",
                "Meu arquivo.txt" to "text/plain",
                "Meu quadrinho.cbz" to "application/vnd.comicbook+zip",
                "Meu quadrinho.cbr" to "application/vnd.comicbook-rar",
            )
        for ((arquivo, esperado) in casos) {
            for (provedor in listOf(null, "", "  ", "*/*", "application/octet-stream", "APPLICATION/OCTET-STREAM")) {
                val resultado = resolvedor.resolver(arquivo, provedor)
                assertTrue("$arquivo com provedor $provedor", resultado.conhecido)
                assertEquals(esperado, resultado.mimeType)
            }
        }
    }

    @Test
    fun `extensao resolve sem diferenciar maiusculas`() {
        assertEquals("application/epub+zip", resolvedor.resolver("MEU LIVRO.EPUB", null).mimeType)
        assertEquals("application/pdf", resolvedor.resolver("Meu arquivo.Pdf", "*/*").mimeType)
    }

    @Test
    fun `tipo desconhecido devolve mime nulo e nao conhecido`() {
        for (provedor in listOf(null, "*/*", "application/octet-stream")) {
            val resultado = resolvedor.resolver("Meu arquivo.formato-novo", provedor)
            assertFalse(resultado.conhecido)
            assertNull(resultado.mimeType)
        }
        assertNull(resolvedor.resolver("sem-extensao", null).mimeType)
        assertNull(resolvedor.resolver(".epub", null).mimeType)
    }

    @Test
    fun `extrai extensao final`() {
        assertEquals("epub", FileMimeResolver.extensao("Meu.livro.EPUB"))
        assertNull(FileMimeResolver.extensao("Meu.livro."))
        assertNull(FileMimeResolver.extensao("Meu livro"))
    }
}
