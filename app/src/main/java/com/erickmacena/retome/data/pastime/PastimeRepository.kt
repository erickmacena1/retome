package com.erickmacena.retome.data.pastime

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException

object ChavesPassatempos {
    val PASSATEMPOS = stringPreferencesKey("passatempos")
}

sealed interface EstadoPassatempos {
    data class Carregado(
        val passatempos: List<Pastime>,
    ) : EstadoPassatempos

    data object ErroLeitura : EstadoPassatempos
}

sealed interface LeituraPastime {
    data class Encontrado(
        val pastime: Pastime,
    ) : LeituraPastime

    data object NaoEncontrado : LeituraPastime

    data object ErroLeitura : LeituraPastime
}

enum class ResultadoGravacao {
    SUCESSO,
    NAO_ENCONTRADO,
    ERRO_LEITURA,
    FALHA_GRAVACAO,
}

interface PastimeRepository {
    fun observePastimes(): Flow<EstadoPassatempos>

    suspend fun get(id: PastimeId): LeituraPastime

    suspend fun listar(): EstadoPassatempos = observePastimes().first()

    suspend fun create(pastime: Pastime): ResultadoGravacao

    suspend fun update(pastime: Pastime): ResultadoGravacao

    suspend fun delete(id: PastimeId): ResultadoGravacao

    suspend fun existeLista(): Boolean

    suspend fun inicializarLista(pastime: Pastime?): ResultadoGravacao
}

@Serializable
internal data class PassatemposPersistidos(
    val schemaVersion: Int,
    val pastimes: List<PastimePersistido>,
)

@Serializable
internal data class PastimePersistido(
    val id: String,
    val targetPackage: String,
    val appLabel: String,
    val customName: String? = null,
    val linkedFile: LinkedFilePersistido? = null,
)

@Serializable
internal data class LinkedFilePersistido(
    val uri: String,
    val fileName: String,
    val mimeType: String? = null,
)

internal const val VERSAO_ESQUEMA_PASSATEMPOS = 1

internal sealed interface Decodificacao {
    data class Ok(
        val passatempos: List<Pastime>,
    ) : Decodificacao

    data object Erro : Decodificacao
}

internal object CodecPassatempos {
    private val json =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

    fun decodificar(bruto: String?): Decodificacao {
        if (bruto == null) return Decodificacao.Ok(emptyList())
        val persistidos = decodificarPersistidos(bruto)
        val passatempos =
            persistidos
                ?.takeIf {
                    it.schemaVersion == VERSAO_ESQUEMA_PASSATEMPOS
                }?.pastimes
                ?.map { it.paraDominio() }
        return if (passatempos == null || passatempos.any { it == null }) {
            Decodificacao.Erro
        } else {
            Decodificacao.Ok(passatempos.filterNotNull())
        }
    }

    fun serializar(lista: List<Pastime>): String =
        json.encodeToString(
            PassatemposPersistidos(
                schemaVersion = VERSAO_ESQUEMA_PASSATEMPOS,
                pastimes = lista.map { it.paraPersistido() },
            ),
        )

    private fun decodificarPersistidos(bruto: String): PassatemposPersistidos? =
        try {
            json.decodeFromString<PassatemposPersistidos>(bruto)
        } catch (_: SerializationException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }

    private fun Pastime.paraPersistido(): PastimePersistido =
        PastimePersistido(
            id = id.valor,
            targetPackage = targetPackage,
            appLabel = appLabel,
            customName = customName,
            linkedFile =
                linkedFile?.let {
                    LinkedFilePersistido(
                        uri = it.uri,
                        fileName = it.fileName,
                        mimeType = it.mimeType,
                    )
                },
        )

    private fun PastimePersistido.paraDominio(): Pastime? {
        val arquivo =
            linkedFile?.let {
                if (it.uri.isBlank() || it.fileName.isBlank()) {
                    null
                } else {
                    LinkedFile(uri = it.uri, fileName = it.fileName, mimeType = it.mimeType)
                }
            }
        val arquivoInvalido = linkedFile != null && arquivo == null
        val valido = id.isNotBlank() && targetPackage.isNotBlank() && appLabel.isNotBlank() && !arquivoInvalido
        return if (valido) {
            Pastime(
                id = PastimeId(id),
                targetPackage = targetPackage,
                appLabel = appLabel,
                customName = customName?.trim()?.takeIf { it.isNotEmpty() },
                linkedFile = arquivo,
            )
        } else {
            null
        }
    }
}

class DataStorePastimeRepository(
    private val dataStore: DataStore<Preferences>,
) : PastimeRepository {
    override fun observePastimes(): Flow<EstadoPassatempos> =
        dataStore.data
            .map { prefs -> estado(prefs[ChavesPassatempos.PASSATEMPOS]) }
            .catch { erro ->
                if (erro is IOException) {
                    emit(EstadoPassatempos.ErroLeitura)
                } else {
                    throw erro
                }
            }

    override suspend fun get(id: PastimeId): LeituraPastime {
        val bruto = lerBruto() ?: return LeituraPastime.NaoEncontrado
        return when (val decodificacao = CodecPassatempos.decodificar(bruto)) {
            Decodificacao.Erro -> LeituraPastime.ErroLeitura
            is Decodificacao.Ok -> {
                val encontrado = decodificacao.passatempos.firstOrNull { it.id == id }
                if (encontrado == null) LeituraPastime.NaoEncontrado else LeituraPastime.Encontrado(encontrado)
            }
        }
    }

    override suspend fun create(pastime: Pastime): ResultadoGravacao =
        mutarLista { lista ->
            if (lista.any { it.id == pastime.id }) {
                null
            } else {
                lista + pastime
            }
        }

    override suspend fun update(pastime: Pastime): ResultadoGravacao =
        mutarLista { lista ->
            if (lista.none { it.id == pastime.id }) {
                null
            } else {
                lista.map { if (it.id == pastime.id) pastime else it }
            }
        }

    override suspend fun delete(id: PastimeId): ResultadoGravacao =
        mutarLista { lista ->
            if (lista.none { it.id == id }) {
                null
            } else {
                lista.filterNot { it.id == id }
            }
        }

    override suspend fun existeLista(): Boolean =
        try {
            dataStore.data.first()[ChavesPassatempos.PASSATEMPOS] != null
        } catch (_: IOException) {
            true
        }

    override suspend fun inicializarLista(pastime: Pastime?): ResultadoGravacao {
        var resultado = ResultadoGravacao.FALHA_GRAVACAO
        try {
            dataStore.edit { prefs ->
                if (prefs[ChavesPassatempos.PASSATEMPOS] != null) {
                    resultado = ResultadoGravacao.SUCESSO
                    return@edit
                }
                val lista = if (pastime == null) emptyList() else listOf(pastime)
                prefs[ChavesPassatempos.PASSATEMPOS] = CodecPassatempos.serializar(lista)
                resultado = ResultadoGravacao.SUCESSO
            }
        } catch (_: IOException) {
            resultado = ResultadoGravacao.FALHA_GRAVACAO
        }
        return resultado
    }

    private suspend fun lerBruto(): String? =
        try {
            dataStore.data.first()[ChavesPassatempos.PASSATEMPOS]
        } catch (_: IOException) {
            ""
        }

    private suspend fun mutarLista(transformacao: (List<Pastime>) -> List<Pastime>?): ResultadoGravacao {
        var resultado = ResultadoGravacao.FALHA_GRAVACAO
        try {
            dataStore.edit { prefs ->
                val bruto = prefs[ChavesPassatempos.PASSATEMPOS]
                val lista =
                    when (val decodificacao = CodecPassatempos.decodificar(bruto)) {
                        Decodificacao.Erro -> {
                            resultado = ResultadoGravacao.ERRO_LEITURA
                            return@edit
                        }

                        is Decodificacao.Ok -> decodificacao.passatempos
                    }
                val nova = transformacao(lista)
                if (nova == null) {
                    resultado = ResultadoGravacao.NAO_ENCONTRADO
                    return@edit
                }
                prefs[ChavesPassatempos.PASSATEMPOS] = CodecPassatempos.serializar(nova)
                resultado = ResultadoGravacao.SUCESSO
            }
        } catch (_: IOException) {
            resultado = ResultadoGravacao.FALHA_GRAVACAO
        }
        return resultado
    }

    private fun estado(bruto: String?): EstadoPassatempos =
        when (val decodificacao = CodecPassatempos.decodificar(bruto)) {
            Decodificacao.Erro -> EstadoPassatempos.ErroLeitura
            is Decodificacao.Ok -> EstadoPassatempos.Carregado(decodificacao.passatempos)
        }
}
