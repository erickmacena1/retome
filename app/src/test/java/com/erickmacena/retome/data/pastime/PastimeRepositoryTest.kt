package com.erickmacena.retome.data.pastime

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class PastimeRepositoryTest {
    @get:Rule
    val pasta = TemporaryFolder()

    private fun criarDataStore(
        escopo: CoroutineScope,
        arquivo: File = File(pasta.root, "preferencias.preferences_pb"),
    ) = PreferenceDataStoreFactory.create(
        scope = escopo,
        produceFile = { arquivo },
    )

    private fun pastime(
        id: String = "00000000-0000-4000-8000-000000000001",
        pacote: String = "com.exemplo.app",
        rotulo: String = "Nome do app",
        nome: String? = "Meu livro",
        arquivo: LinkedFile? = null,
    ) = Pastime(
        id = PastimeId(id),
        targetPackage = pacote,
        appLabel = rotulo,
        customName = nome,
        linkedFile = arquivo,
    )

    private fun arquivoSintetico() =
        LinkedFile(
            uri = "content://provedor-sintetico/documentos/meu-livro",
            fileName = "Meu livro.epub",
            mimeType = "application/epub+zip",
        )

    @Test
    fun `lista comeca vazia e get retorna nao encontrado`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope)
            val repositorio = DataStorePastimeRepository(dataStore)

            assertEquals(EstadoPassatempos.Carregado(emptyList()), repositorio.observePastimes().first())
            assertEquals(
                LeituraPastime.NaoEncontrado,
                repositorio.get(PastimeId("00000000-0000-4000-8000-000000000009")),
            )
        }

    @Test
    fun `faz round-trip do JSON versionado preservando ordem e arquivo vinculado`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope)
            val repositorio = DataStorePastimeRepository(dataStore)
            val primeiro = pastime(arquivo = arquivoSintetico())
            val segundo = pastime(id = "00000000-0000-4000-8000-000000000002", nome = null)
            val terceiro = pastime(id = "00000000-0000-4000-8000-000000000003", nome = "Meus exercicios")

            assertEquals(ResultadoGravacao.SUCESSO, repositorio.create(primeiro))
            assertEquals(ResultadoGravacao.SUCESSO, repositorio.create(segundo))
            assertEquals(ResultadoGravacao.SUCESSO, repositorio.create(terceiro))

            val estado = repositorio.observePastimes().first()
            assertEquals(EstadoPassatempos.Carregado(listOf(primeiro, segundo, terceiro)), estado)
            assertEquals(
                LeituraPastime.Encontrado(segundo),
                repositorio.get(segundo.id),
            )

            val bruto = dataStore.data.first()[ChavesPassatempos.PASSATEMPOS].orEmpty()
            assertTrue(bruto.contains(""""schemaVersion":1"""))
            assertTrue(bruto.contains(""""pastimes":["""))
            assertTrue(bruto.contains(""""targetPackage":"com.exemplo.app""""))
            assertTrue(bruto.contains(""""uri":"content://provedor-sintetico/documentos/meu-livro""""))
            assertTrue(bruto.contains(""""fileName":"Meu livro.epub""""))
            assertTrue(bruto.contains(""""mimeType":"application/epub+zip""""))
            assertFalse(bruto.contains("origem", ignoreCase = true))
            assertFalse(bruto.contains("nameOrigin", ignoreCase = true))
        }

    @Test
    fun `permite mesmo pacote e nomes duplicados`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope)
            val repositorio = DataStorePastimeRepository(dataStore)
            val primeiro = pastime(id = "00000000-0000-4000-8000-000000000001")
            val segundo = pastime(id = "00000000-0000-4000-8000-000000000002")

            assertEquals(ResultadoGravacao.SUCESSO, repositorio.create(primeiro))
            assertEquals(ResultadoGravacao.SUCESSO, repositorio.create(segundo))

            assertEquals(
                EstadoPassatempos.Carregado(listOf(primeiro, segundo)),
                repositorio.observePastimes().first(),
            )
            assertEquals(ResultadoGravacao.NAO_ENCONTRADO, repositorio.create(primeiro))
        }

    @Test
    fun `update substitui no lugar e delete preserva os demais`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope)
            val repositorio = DataStorePastimeRepository(dataStore)
            val primeiro = pastime(id = "00000000-0000-4000-8000-000000000001")
            val segundo = pastime(id = "00000000-0000-4000-8000-000000000002")
            val terceiro = pastime(id = "00000000-0000-4000-8000-000000000003")
            repositorio.create(primeiro)
            repositorio.create(segundo)
            repositorio.create(terceiro)

            val atualizado = segundo.copy(customName = "Nome atualizado", linkedFile = arquivoSintetico())
            assertEquals(ResultadoGravacao.SUCESSO, repositorio.update(atualizado))
            assertEquals(
                EstadoPassatempos.Carregado(listOf(primeiro, atualizado, terceiro)),
                repositorio.observePastimes().first(),
            )
            assertEquals(
                ResultadoGravacao.NAO_ENCONTRADO,
                repositorio.update(pastime(id = "00000000-0000-4000-8000-000000000099")),
            )

            assertEquals(ResultadoGravacao.SUCESSO, repositorio.delete(segundo.id))
            assertEquals(
                EstadoPassatempos.Carregado(listOf(primeiro, terceiro)),
                repositorio.observePastimes().first(),
            )
            assertEquals(ResultadoGravacao.NAO_ENCONTRADO, repositorio.delete(segundo.id))
        }

    @Test
    fun `expõe JSON corrompido como erro de leitura sem sobrescrever`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope)
            dataStore.edit { prefs -> prefs[ChavesPassatempos.PASSATEMPOS] = "{corrompido" }
            val repositorio = DataStorePastimeRepository(dataStore)

            assertEquals(EstadoPassatempos.ErroLeitura, repositorio.observePastimes().first())
            assertEquals(
                LeituraPastime.ErroLeitura,
                repositorio.get(PastimeId("00000000-0000-4000-8000-000000000001")),
            )
            assertEquals(ResultadoGravacao.ERRO_LEITURA, repositorio.create(pastime()))
            assertEquals(ResultadoGravacao.ERRO_LEITURA, repositorio.update(pastime()))
            assertEquals(
                ResultadoGravacao.ERRO_LEITURA,
                repositorio.delete(PastimeId("00000000-0000-4000-8000-000000000001")),
            )
            assertEquals("{corrompido", dataStore.data.first()[ChavesPassatempos.PASSATEMPOS])
        }

    @Test
    fun `expõe versao desconhecida e passatempo invalido como erro de leitura`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope)
            val repositorio = DataStorePastimeRepository(dataStore)

            dataStore.edit { prefs ->
                prefs[ChavesPassatempos.PASSATEMPOS] = """{"schemaVersion":2,"pastimes":[]}"""
            }
            assertEquals(EstadoPassatempos.ErroLeitura, repositorio.observePastimes().first())
            assertEquals(ResultadoGravacao.ERRO_LEITURA, repositorio.create(pastime()))

            dataStore.edit { prefs ->
                prefs[ChavesPassatempos.PASSATEMPOS] =
                    """{"schemaVersion":1,"pastimes":[{"id":"","targetPackage":"com.exemplo.app","appLabel":"App"}]}"""
            }
            assertEquals(EstadoPassatempos.ErroLeitura, repositorio.observePastimes().first())
            assertEquals(
                """{"schemaVersion":1,"pastimes":[{"id":"","targetPackage":"com.exemplo.app","appLabel":"App"}]}""",
                dataStore.data.first()[ChavesPassatempos.PASSATEMPOS],
            )
        }

    @Test
    fun `falha de gravacao mantem os dados anteriores`() =
        runTest {
            val base = criarDataStore(backgroundScope)
            val falha = DataStoreComFalhaNaEscrita(base)
            val repositorio = DataStorePastimeRepository(falha)
            val primeiro = pastime()
            assertEquals(ResultadoGravacao.SUCESSO, repositorio.create(primeiro))

            falha.falhar = true
            assertEquals(ResultadoGravacao.FALHA_GRAVACAO, repositorio.create(pastime(id = "x")))
            assertEquals(ResultadoGravacao.FALHA_GRAVACAO, repositorio.update(primeiro.copy(customName = "Outro")))
            assertEquals(ResultadoGravacao.FALHA_GRAVACAO, repositorio.delete(primeiro.id))

            assertEquals(EstadoPassatempos.Carregado(listOf(primeiro)), repositorio.observePastimes().first())
        }

    @Test
    fun `preserva outras chaves do DataStore`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope)
            val repositorio = DataStorePastimeRepository(dataStore)
            val chaveLegada = stringPreferencesKey("legado")
            dataStore.edit { prefs -> prefs[chaveLegada] = "mantido" }

            assertEquals(ResultadoGravacao.SUCESSO, repositorio.create(pastime()))

            assertEquals("mantido", dataStore.data.first()[chaveLegada])
        }

    private class DataStoreComFalhaNaEscrita(
        private val base: DataStore<Preferences>,
    ) : DataStore<Preferences> {
        var falhar: Boolean = false

        override val data: Flow<Preferences> = base.data

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
            if (falhar) throw IOException("falha sintetica")
            return base.updateData(transform)
        }
    }
}
