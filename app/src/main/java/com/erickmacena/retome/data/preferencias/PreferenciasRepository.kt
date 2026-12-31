package com.erickmacena.retome.data.preferencias

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.erickmacena.retome.domain.configuracoes.Aparencia
import com.erickmacena.retome.domain.configuracoes.RegrasIntervalo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

object ChavesPreferencias {
    val INTERVALO = intPreferencesKey("intervalo")
    val BOAS_VINDAS = booleanPreferencesKey("boas-vindas")
    val PASTA_CSV_URI = stringPreferencesKey("pasta_csv_uri")
    val NOME_ATIVIDADE = stringPreferencesKey("nome_atividade")
    val APARENCIA = stringPreferencesKey("aparencia")
}

data class Preferencias(
    val intervaloMinutos: Int = RegrasIntervalo.PADRAO,
    val boasVindasConcluidas: Boolean = false,
    val pastaCsvUri: String? = null,
    val nomeAtividade: String? = null,
    val aparencia: Aparencia = Aparencia.PADRAO,
)

interface PreferenciasRepository {
    val preferencias: Flow<Preferencias>

    suspend fun definirIntervalo(valor: Int): Boolean

    suspend fun marcarBoasVindasConcluidas()

    suspend fun definirPastaCsvUri(uri: String?)

    suspend fun definirAparencia(aparencia: Aparencia)
}

class DataStorePreferenciasRepository(
    private val dataStore: DataStore<Preferences>,
) : PreferenciasRepository {
    override val preferencias: Flow<Preferencias> =
        dataStore.data
            .catch { erro ->
                if (erro is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw erro
                }
            }.map { prefs ->
                val intervaloBruto = prefs[ChavesPreferencias.INTERVALO] ?: RegrasIntervalo.PADRAO
                Preferencias(
                    intervaloMinutos =
                        if (RegrasIntervalo.valido(intervaloBruto)) {
                            intervaloBruto
                        } else {
                            RegrasIntervalo.PADRAO
                        },
                    boasVindasConcluidas = prefs[ChavesPreferencias.BOAS_VINDAS] ?: false,
                    pastaCsvUri = prefs[ChavesPreferencias.PASTA_CSV_URI],
                    nomeAtividade = prefs[ChavesPreferencias.NOME_ATIVIDADE],
                    aparencia = Aparencia.de(prefs[ChavesPreferencias.APARENCIA]),
                )
            }

    override suspend fun definirIntervalo(valor: Int): Boolean {
        if (!RegrasIntervalo.valido(valor)) return false
        dataStore.edit { prefs -> prefs[ChavesPreferencias.INTERVALO] = valor }
        return true
    }

    override suspend fun marcarBoasVindasConcluidas() {
        dataStore.edit { prefs -> prefs[ChavesPreferencias.BOAS_VINDAS] = true }
    }

    override suspend fun definirPastaCsvUri(uri: String?) {
        dataStore.edit { prefs ->
            if (uri == null) {
                prefs.remove(ChavesPreferencias.PASTA_CSV_URI)
            } else {
                prefs[ChavesPreferencias.PASTA_CSV_URI] = uri
            }
        }
    }

    override suspend fun definirAparencia(aparencia: Aparencia) {
        dataStore.edit { prefs -> prefs[ChavesPreferencias.APARENCIA] = aparencia.chave }
    }
}
