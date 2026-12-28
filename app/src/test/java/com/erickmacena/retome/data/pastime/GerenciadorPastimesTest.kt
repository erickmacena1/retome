package com.erickmacena.retome.data.pastime

import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.fakes.FakePastimeRepository
import com.erickmacena.retome.fakes.FakePreferenciasRepository
import com.erickmacena.retome.fakes.FakeUriPermissionStore
import com.erickmacena.retome.fakes.arquivoSintetico
import com.erickmacena.retome.fakes.pastimeSintetico
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GerenciadorPastimesTest {
    private val uriUm = "content://provedor-sintetico/documentos/um"
    private val uriCompartilhada = "content://provedor-sintetico/documentos/compartilhada"
    private val uriPastaCsv = "content://com.android.externalstorage.documents/tree/primary%3ADownload"
    private val pacote = "com.exemplo.app"

    private fun gerenciador(
        repositorio: FakePastimeRepository,
        store: FakeUriPermissionStore,
        pastaCsv: String? = null,
    ) = GerenciadorPastimes(
        repositorio = repositorio,
        permissoesArquivo = LinkedFilePermissionManager(store),
        preferenciasRepository = FakePreferenciasRepository(Preferencias(pastaCsvUri = pastaCsv)),
    )

    @Test
    fun `remover libera uri quando nao ha outra referencia e preserva pasta do csv`() =
        runTest {
            val p1 = pastimeSintetico(id = "1", arquivo = arquivoSintetico(uri = uriUm))
            val p2 =
                pastimeSintetico(
                    id = "2",
                    arquivo = arquivoSintetico(uri = uriCompartilhada),
                )
            val p3 =
                pastimeSintetico(
                    id = "3",
                    arquivo = arquivoSintetico(uri = uriCompartilhada),
                )
            val repo = FakePastimeRepository(listOf(p1, p2, p3))
            val store = FakeUriPermissionStore(setOf(uriUm, uriCompartilhada, uriPastaCsv))
            val gestor = gerenciador(repo, store, pastaCsv = uriPastaCsv)

            assertEquals(ResultadoGravacao.SUCESSO, gestor.remover(p1.id))
            assertFalse(store.possuiLeitura(uriUm))
            assertEquals(listOf(p2, p3), repo.atual)

            assertEquals(ResultadoGravacao.SUCESSO, gestor.remover(p2.id))
            assertTrue(store.possuiLeitura(uriCompartilhada))
            assertEquals(ResultadoGravacao.SUCESSO, gestor.remover(p3.id))
            assertFalse(store.possuiLeitura(uriCompartilhada))
            assertTrue(store.possuiLeitura(uriPastaCsv))
        }

    @Test
    fun `atualizar troca arquivo libera uri antiga sem tocar na compartilhada`() =
        runTest {
            val p1 = pastimeSintetico(id = "1", arquivo = arquivoSintetico(uri = uriUm))
            val p2 = pastimeSintetico(id = "2", arquivo = arquivoSintetico(uri = uriCompartilhada))
            val p3 = pastimeSintetico(id = "3", arquivo = arquivoSintetico(uri = uriCompartilhada))
            val repo = FakePastimeRepository(listOf(p1, p2, p3))
            val store = FakeUriPermissionStore(setOf(uriUm, uriCompartilhada))
            val gestor = gerenciador(repo, store)

            val novo = p1.copy(linkedFile = arquivoSintetico(uri = "content://provedor-sintetico/documentos/novo"))
            assertEquals(ResultadoGravacao.SUCESSO, gestor.atualizar(novo, uriUm))
            assertFalse(store.possuiLeitura(uriUm))
            assertTrue(store.possuiLeitura(uriCompartilhada))
            assertFalse(store.possuiLeitura("content://provedor-sintetico/documentos/novo"))
        }

    @Test
    fun `reconciliar libera orfas e mantem referenciadas e pasta do csv`() =
        runTest {
            val referenciada = "content://provedor-sintetico/documentos/referenciada"
            val orfa = "content://provedor-sintetico/documentos/orfa"
            val repo =
                FakePastimeRepository(
                    listOf(pastimeSintetico(arquivo = arquivoSintetico(uri = referenciada))),
                )
            val store = FakeUriPermissionStore(setOf(referenciada, orfa, uriPastaCsv))
            val gestor = gerenciador(repo, store, pastaCsv = uriPastaCsv)

            assertEquals(1, LinkedFilePermissionManager(store).reconciliar(setOf(referenciada), uriPastaCsv))
            gestor.reconciliar()
            assertTrue(store.possuiLeitura(referenciada))
            assertFalse(store.possuiLeitura(orfa))
            assertTrue(store.possuiLeitura(uriPastaCsv))
        }

    @Test
    fun `erro de leitura impede remocao sem apagar dados`() =
        runTest {
            val repo = FakePastimeRepository()
            repo.definirErroLeitura()
            val store = FakeUriPermissionStore()
            val gestor = gerenciador(repo, store)

            assertEquals(ResultadoGravacao.ERRO_LEITURA, gestor.remover(pastimeSintetico().id))
        }
}
