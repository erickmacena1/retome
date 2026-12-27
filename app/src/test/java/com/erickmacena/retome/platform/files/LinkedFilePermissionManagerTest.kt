package com.erickmacena.retome.platform.files

import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkedFilePermissionManagerTest {
    private class FakeStore(
        persistidas: Set<String> = emptySet(),
        var aceitaCaptura: Boolean = true,
        var registraCaptura: Boolean = true,
    ) : UriPermissionStore {
        val permissoes = persistidas.toMutableSet()
        val capturadas = mutableListOf<String>()
        val liberadas = mutableListOf<String>()

        override fun permissoesLeituraPersistidas(): Set<String> = permissoes.toSet()

        override fun possuiLeitura(uri: String): Boolean = uri in permissoes

        override fun capturarLeitura(uri: String): Boolean {
            capturadas += uri
            if (aceitaCaptura && registraCaptura) permissoes += uri
            return aceitaCaptura
        }

        override fun liberarLeitura(uri: String) {
            liberadas += uri
            permissoes -= uri
        }
    }

    private val uriArquivo = "content://provedor-sintetico/documentos/meu-livro"
    private val outroArquivo = "content://provedor-sintetico/documentos/meu-exercicio"
    private val uriPastaCsv = "content://com.android.externalstorage.documents/tree/primary%3ADocumentos"

    private fun pastime(
        id: String,
        uri: String?,
    ) = Pastime(
        id = PastimeId(id),
        targetPackage = "com.exemplo.app",
        appLabel = "Nome do app",
        linkedFile = uri?.let { LinkedFile(uri = it, fileName = "Meu livro.epub", mimeType = "application/epub+zip") },
    )

    @Test
    fun `solicita permissao persistente de leitura e recusa provedor sem suporte`() {
        val store = FakeStore()
        val gerente = LinkedFilePermissionManager(store)

        assertFalse(gerente.possuiPermissaoLeitura(uriArquivo))
        assertTrue(gerente.solicitarPermissaoLeitura(uriArquivo))
        assertTrue(gerente.possuiPermissaoLeitura(uriArquivo))
        assertEquals(listOf(uriArquivo), store.capturadas)

        assertTrue(gerente.solicitarPermissaoLeitura(uriArquivo))
        assertEquals(listOf(uriArquivo), store.capturadas)

        val semSuporte = FakeStore(aceitaCaptura = false)
        val gerenteSemSuporte = LinkedFilePermissionManager(semSuporte)
        assertFalse(gerenteSemSuporte.solicitarPermissaoLeitura(uriArquivo))
        assertFalse(gerenteSemSuporte.possuiPermissaoLeitura(uriArquivo))

        val naoPersistida = FakeStore(registraCaptura = false)
        assertFalse(LinkedFilePermissionManager(naoPersistida).solicitarPermissaoLeitura(uriArquivo))
        assertFalse(LinkedFilePermissionManager(store).solicitarPermissaoLeitura("file:///arquivo"))
    }

    @Test
    fun `libera uri apenas quando nao ha mais referencia`() {
        val store = FakeStore(persistidas = setOf(uriArquivo))
        val gerente = LinkedFilePermissionManager(store)

        val dois = listOf(pastime("1", uriArquivo), pastime("2", uriArquivo))
        assertFalse(
            gerente.liberarSeNaoReferenciada(
                uri = uriArquivo,
                urisReferenciadas = LinkedFilePermissionManager.referenciadas(dois),
                uriPastaCsv = uriPastaCsv,
            ),
        )
        assertTrue(gerente.possuiPermissaoLeitura(uriArquivo))
        assertTrue(store.liberadas.isEmpty())

        val restante = listOf(pastime("2", uriArquivo))
        assertFalse(
            gerente.liberarSeNaoReferenciada(
                uri = uriArquivo,
                urisReferenciadas = LinkedFilePermissionManager.referenciadas(restante),
                uriPastaCsv = uriPastaCsv,
            ),
        )
        assertTrue(gerente.possuiPermissaoLeitura(uriArquivo))

        val vazio = emptyList<Pastime>()
        assertTrue(
            gerente.liberarSeNaoReferenciada(
                uri = uriArquivo,
                urisReferenciadas = LinkedFilePermissionManager.referenciadas(vazio),
                uriPastaCsv = uriPastaCsv,
            ),
        )
        assertFalse(gerente.possuiPermissaoLeitura(uriArquivo))
        assertEquals(listOf(uriArquivo), store.liberadas)
    }

    @Test
    fun `nunca libera a uri de arvore da pasta do csv`() {
        val store = FakeStore(persistidas = setOf(uriPastaCsv, uriArquivo))
        val gerente = LinkedFilePermissionManager(store)

        assertFalse(
            gerente.liberarSeNaoReferenciada(
                uri = uriPastaCsv,
                urisReferenciadas = emptySet(),
                uriPastaCsv = uriPastaCsv,
            ),
        )
        assertTrue(gerente.possuiPermissaoLeitura(uriPastaCsv))
        assertTrue(store.liberadas.isEmpty())

        val liberadas = gerente.reconciliar(emptySet(), uriPastaCsv)
        assertEquals(1, liberadas)
        assertTrue(gerente.possuiPermissaoLeitura(uriPastaCsv))
        assertFalse(gerente.possuiPermissaoLeitura(uriArquivo))
    }

    @Test
    fun `reconciliacao libera apenas orfas e preserva referenciadas`() {
        val orfa = "content://provedor-sintetico/documentos/orfa"
        val referenciadaCompartilhada = "content://provedor-sintetico/documentos/compartilhada"
        val store = FakeStore(persistidas = setOf(orfa, uriPastaCsv, referenciadaCompartilhada, outroArquivo))
        val gerente = LinkedFilePermissionManager(store)
        val referenciadas =
            LinkedFilePermissionManager.referenciadas(
                listOf(
                    pastime("1", referenciadaCompartilhada),
                    pastime("2", referenciadaCompartilhada),
                    pastime("3", outroArquivo),
                    pastime("4", uriArquivo),
                ),
            )

        val liberadas = gerente.reconciliar(referenciadas, uriPastaCsv)

        assertEquals(1, liberadas)
        assertEquals(listOf(orfa), store.liberadas)
        assertEquals(setOf(uriPastaCsv, referenciadaCompartilhada, outroArquivo), store.permissoes)
    }

    @Test
    fun `referenciadas ignora uri em branco e nulo`() {
        val referenciadas =
            LinkedFilePermissionManager.referenciadas(
                listOf(pastime("1", uriArquivo), pastime("2", null), pastime("3", "   ")),
            )
        assertEquals(setOf(uriArquivo), referenciadas)
    }
}
