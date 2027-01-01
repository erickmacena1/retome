package com.erickmacena.retome.data.sessao

import com.erickmacena.retome.domain.sessao.Sessao
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.Instant

class PendenciaSessaoStoreTest {
    @get:Rule
    val pasta = TemporaryFolder()

    private val inicio = Instant.parse("2026-12-22T15:04:05.123Z")

    private fun sessao(duracao: Int = 900) =
        Sessao(
            aplicativo = "Nome do app",
            atividade = "Meu livro",
            inicio = inicio,
            fim = inicio.plusSeconds(duracao.toLong()),
            duracaoSegundos = duracao,
        )

    @Test
    fun `salva pendencia em json com nome derivado do inicio`() =
        runTest {
            val diretorio = File(pasta.root, "session-store")
            val store = ArquivoPendenciaSessaoStore(diretorio)

            assertTrue(store.salvar(sessao()))

            val arquivo = File(diretorio, "2026-12-22T15-04-05.123Z.json")
            assertTrue(arquivo.isFile)
            val json = Json.parseToJsonElement(arquivo.readText()).jsonObject
            assertEquals(1, json["schemaVersao"]?.jsonPrimitive?.int)
            assertEquals("2026-12-22T15:04:05.123Z", json["inicio"]?.jsonPrimitive?.content)
            assertEquals("Nome do app", json["aplicativo"]?.jsonPrimitive?.content)
            assertEquals("Meu livro", json["atividade"]?.jsonPrimitive?.content)
            assertEquals("pendente", json["estado"]?.jsonPrimitive?.content)
            assertEquals("2026-12-22T15:19:05.123Z", json["fim"]?.jsonPrimitive?.content)
            assertEquals(900, json["duracao_segundos"]?.jsonPrimitive?.int)
            assertTrue(diretorio.listFiles().orEmpty().none { it.name.endsWith(".tmp") })
        }

    @Test
    fun `nao salva sessao com menos de 60 segundos`() =
        runTest {
            val diretorio = File(pasta.root, "session-store")
            val store = ArquivoPendenciaSessaoStore(diretorio)

            assertFalse(store.salvar(sessao(duracao = 59)))
            assertFalse(diretorio.exists())
        }

    @Test
    fun `retorna erro quando nao consegue escrever`() =
        runTest {
            val arquivoPai = File(pasta.root, "nao-e-pasta")
            arquivoPai.writeText("sintetico")
            assertTrue(arquivoPai.isFile)
            val store = ArquivoPendenciaSessaoStore(File(arquivoPai, "session-store"))

            assertFalse(store.salvar(sessao()))
        }
}
