package com.erickmacena.retome.data.preferencias

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.erickmacena.retome.domain.configuracoes.Aparencia
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PreferenciasRepositoryTest {
    @get:Rule
    val pasta = TemporaryFolder()

    private fun arquivo(nome: String = "preferencias.preferences_pb"): File = File(pasta.root, nome)

    private fun criarDataStore(
        escopo: CoroutineScope,
        arquivo: File,
    ) = PreferenceDataStoreFactory.create(
        scope = escopo,
        produceFile = { arquivo },
    )

    @Test
    fun `usa valores padrao na primeira execucao`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope, arquivo())
            val repositorio = DataStorePreferenciasRepository(dataStore)

            val prefs = repositorio.preferencias.first()

            assertEquals(Preferencias(), prefs)
            assertEquals(15, prefs.intervaloMinutos)
            assertFalse(prefs.boasVindasConcluidas)
            assertNull(prefs.pastaCsvUri)
            assertEquals(Aparencia.SISTEMA, prefs.aparencia)
        }

    @Test
    fun `faz round-trip das preferencias e preserva chaves existentes`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope, arquivo())
            val repositorio = DataStorePreferenciasRepository(dataStore)
            val uri = "content://provedor-sintetico/arvore/pasta"
            val chaveLegada = stringPreferencesKey("legado")

            assertTrue(repositorio.definirIntervalo(35))
            repositorio.marcarBoasVindasConcluidas()
            repositorio.definirPastaCsvUri(uri)
            repositorio.definirAparencia(Aparencia.ESCURO)
            dataStore.edit { prefs -> prefs[chaveLegada] = "mantido" }

            val prefs = repositorio.preferencias.first()
            assertEquals(35, prefs.intervaloMinutos)
            assertTrue(prefs.boasVindasConcluidas)
            assertEquals(uri, prefs.pastaCsvUri)
            assertEquals(Aparencia.ESCURO, prefs.aparencia)
            assertEquals("mantido", dataStore.data.first()[chaveLegada])

            assertTrue(repositorio.definirIntervalo(60))
            repositorio.definirAparencia(Aparencia.CLARO)
            val atualizadas = repositorio.preferencias.first()
            assertEquals(60, atualizadas.intervaloMinutos)
            assertTrue(atualizadas.boasVindasConcluidas)
            assertEquals(uri, atualizadas.pastaCsvUri)
            assertEquals(Aparencia.CLARO, atualizadas.aparencia)
            assertEquals("mantido", dataStore.data.first()[chaveLegada])

            repositorio.definirAparencia(Aparencia.SISTEMA)
            assertEquals(Aparencia.SISTEMA, repositorio.preferencias.first().aparencia)

            repositorio.definirPastaCsvUri(null)
            val semPasta = repositorio.preferencias.first()
            assertNull(semPasta.pastaCsvUri)
            assertTrue(semPasta.boasVindasConcluidas)
            assertEquals("mantido", dataStore.data.first()[chaveLegada])
        }

    @Test
    fun `rejeita intervalo invalido sem sobrescrever valor salvo`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope, arquivo())
            val repositorio = DataStorePreferenciasRepository(dataStore)
            assertTrue(repositorio.definirIntervalo(45))

            assertFalse(repositorio.definirIntervalo(4))
            assertFalse(repositorio.definirIntervalo(121))
            assertEquals(45, repositorio.preferencias.first().intervaloMinutos)
        }

    @Test
    fun `normaliza intervalo invalido legado para o padrao`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope, arquivo())
            dataStore.edit { prefs ->
                prefs[ChavesPreferencias.INTERVALO] = 999
                prefs[ChavesPreferencias.PASTA_CSV_URI] = "content://provedor-sintetico/arvore/pasta"
            }
            val repositorio = DataStorePreferenciasRepository(dataStore)

            val prefs = repositorio.preferencias.first()
            assertEquals(15, prefs.intervaloMinutos)
            assertEquals("content://provedor-sintetico/arvore/pasta", prefs.pastaCsvUri)
            assertEquals(Aparencia.SISTEMA, prefs.aparencia)
        }

    @Test
    fun `normaliza aparencia desconhecida para sistema`() =
        runTest {
            val dataStore = criarDataStore(backgroundScope, arquivo())
            dataStore.edit { prefs ->
                prefs[ChavesPreferencias.APARENCIA] = "desconhecido"
            }
            val repositorio = DataStorePreferenciasRepository(dataStore)

            assertEquals(Aparencia.SISTEMA, repositorio.preferencias.first().aparencia)
        }

    @Test
    fun `mantem os nomes das chaves de compatibilidade`() {
        assertEquals("intervalo", ChavesPreferencias.INTERVALO.name)
        assertEquals("boas-vindas", ChavesPreferencias.BOAS_VINDAS.name)
        assertEquals("pasta_csv_uri", ChavesPreferencias.PASTA_CSV_URI.name)
        assertEquals("nome_atividade", ChavesPreferencias.NOME_ATIVIDADE.name)
        assertEquals("aparencia", ChavesPreferencias.APARENCIA.name)
    }
}
