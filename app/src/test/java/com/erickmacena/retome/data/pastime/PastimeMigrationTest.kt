package com.erickmacena.retome.data.pastime

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import com.erickmacena.retome.data.preferencias.ChavesPreferencias
import com.erickmacena.retome.data.preferencias.DataStorePreferenciasRepository
import com.erickmacena.retome.domain.pastime.PastimeId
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

class PastimeMigrationTest {
    @get:Rule
    val pasta = TemporaryFolder()

    private val pacoteAntigo = "org.readera"
    private val idFixo = "00000000-0000-4000-8000-000000000001"

    private fun criarAmbiente(escopo: CoroutineScope): Ambiente {
        val arquivo = File(pasta.root, "preferencias.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(scope = escopo, produceFile = { arquivo })
        return Ambiente(
            dataStore = dataStore,
            preferencias = DataStorePreferenciasRepository(dataStore),
            passatempos = DataStorePastimeRepository(dataStore),
            arquivo = arquivo,
        )
    }

    private fun migracao(
        ambiente: Ambiente,
        rotulo: (String) -> String? = { null },
    ) = PastimeMigration(
        preferenciasRepository = ambiente.preferencias,
        pastimeRepository = ambiente.passatempos,
        targetPackage = pacoteAntigo,
        rotuloAlvo = rotulo,
        gerarId = { PastimeId(idFixo) },
    )

    @Test
    fun `instalacao nova comeca vazia e registra a conclusao da migracao`() =
        runTest {
            val ambiente = criarAmbiente(backgroundScope)

            assertEquals(ResultadoMigracao.SEM_SINAIS, migracao(ambiente).executar())
            assertEquals(EstadoPassatempos.Carregado(emptyList()), ambiente.passatempos.observePastimes().first())
            assertTrue(ambiente.passatempos.existeLista())
            assertEquals(
                """{"schemaVersion":1,"pastimes":[]}""",
                ambiente.dataStore.data.first()[ChavesPassatempos.PASSATEMPOS],
            )
            assertEquals(ResultadoMigracao.JA_CONFIGURADO, migracao(ambiente).executar())
            assertEquals(EstadoPassatempos.Carregado(emptyList()), ambiente.passatempos.observePastimes().first())
        }

    @Test
    fun `boas-vindas concluidas migram um unico passatempo do app antigo sem arquivo`() =
        runTest {
            val ambiente = criarAmbiente(backgroundScope)
            ambiente.preferencias.marcarBoasVindasConcluidas()

            assertEquals(ResultadoMigracao.MIGRADO, migracao(ambiente).executar())

            val estado = ambiente.passatempos.observePastimes().first() as EstadoPassatempos.Carregado
            assertEquals(1, estado.passatempos.size)
            val migrado = estado.passatempos.single()
            assertEquals(PastimeId(idFixo), migrado.id)
            assertEquals(pacoteAntigo, migrado.targetPackage)
            assertEquals(pacoteAntigo, migrado.appLabel)
            assertEquals(null, migrado.customName)
            assertEquals(null, migrado.linkedFile)
        }

    @Test
    fun `pasta do csv escolhida e sinal v1 e preserva as demais preferencias`() =
        runTest {
            val ambiente = criarAmbiente(backgroundScope)
            val uriPasta = "content://com.android.externalstorage.documents/tree/primary%3ADocumentos"
            ambiente.preferencias.definirIntervalo(35)
            ambiente.preferencias.definirPastaCsvUri(uriPasta)

            assertEquals(ResultadoMigracao.MIGRADO, migracao(ambiente).executar())

            val migrado =
                (ambiente.passatempos.observePastimes().first() as EstadoPassatempos.Carregado)
                    .passatempos
                    .single()
            assertEquals(pacoteAntigo, migrado.targetPackage)
            assertNull(migrado.linkedFile)

            val prefs = ambiente.preferencias.preferencias.first()
            assertEquals(35, prefs.intervaloMinutos)
            assertEquals(uriPasta, prefs.pastaCsvUri)
            assertFalse(prefs.boasVindasConcluidas)
        }

    @Test
    fun `nome salvo e sinal v1 e preserva customName apos trim e uso do rotulo disponivel`() =
        runTest {
            val ambiente = criarAmbiente(backgroundScope)
            ambiente.dataStore.edit { prefs ->
                prefs[ChavesPreferencias.NOME_ATIVIDADE] = "  Meu livro  "
            }

            assertEquals(
                ResultadoMigracao.MIGRADO,
                migracao(ambiente) { "Nome do app" }.executar(),
            )

            val migrado =
                (ambiente.passatempos.observePastimes().first() as EstadoPassatempos.Carregado)
                    .passatempos
                    .single()
            assertEquals("Meu livro", migrado.customName)
            assertEquals("Nome do app", migrado.appLabel)
            assertEquals(
                "Meu livro",
                ambiente.preferencias.preferencias
                    .first()
                    .nomeAtividade
                    ?.trim(),
            )
        }

    @Test
    fun `migracao e idempotente e nunca sobrescreve uma lista existente`() =
        runTest {
            val ambiente = criarAmbiente(backgroundScope)
            ambiente.preferencias.marcarBoasVindasConcluidas()

            assertEquals(ResultadoMigracao.MIGRADO, migracao(ambiente).executar())
            assertEquals(ResultadoMigracao.JA_CONFIGURADO, migracao(ambiente).executar())
            assertEquals(ResultadoMigracao.JA_CONFIGURADO, migracao(ambiente).executar())

            val estado = ambiente.passatempos.observePastimes().first() as EstadoPassatempos.Carregado
            assertEquals(1, estado.passatempos.size)

            val existente =
                com.erickmacena.retome.domain.pastime.Pastime(
                    id = PastimeId("00000000-0000-4000-8000-000000000002"),
                    targetPackage = "com.exemplo.app",
                    appLabel = "Nome do app",
                )
            assertEquals(ResultadoGravacao.SUCESSO, ambiente.passatempos.create(existente))
            assertEquals(ResultadoMigracao.JA_CONFIGURADO, migracao(ambiente).executar())
            assertEquals(
                2,
                (ambiente.passatempos.observePastimes().first() as EstadoPassatempos.Carregado).passatempos.size,
            )
        }

    @Test
    fun `lista corrompida nao e sobrescrita pela migracao`() =
        runTest {
            val ambiente = criarAmbiente(backgroundScope)
            ambiente.preferencias.marcarBoasVindasConcluidas()
            ambiente.dataStore.edit { prefs ->
                prefs[ChavesPassatempos.PASSATEMPOS] = "{corrompido"
            }

            assertEquals(ResultadoMigracao.JA_CONFIGURADO, migracao(ambiente).executar())
            assertEquals(
                "{corrompido",
                ambiente.dataStore.data.first()[ChavesPassatempos.PASSATEMPOS],
            )
        }

    @Test
    fun `migracao nao cria csv nem arquivos de sessao`() =
        runTest {
            val ambiente = criarAmbiente(backgroundScope)
            ambiente.preferencias.marcarBoasVindasConcluidas()

            assertEquals(ResultadoMigracao.MIGRADO, migracao(ambiente).executar())

            val arquivos =
                pasta.root
                    .walkTopDown()
                    .filter { it.isFile }
                    .map { it.name }
                    .toList()
            assertTrue(arquivos.none { it.endsWith(".csv") })
            assertFalse(File(pasta.root, "session-store").exists())
            assertTrue(arquivos.contains("preferencias.preferences_pb"))
        }

    private data class Ambiente(
        val dataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>,
        val preferencias: DataStorePreferenciasRepository,
        val passatempos: DataStorePastimeRepository,
        val arquivo: File,
    )
}
