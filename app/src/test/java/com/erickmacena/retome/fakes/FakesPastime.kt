package com.erickmacena.retome.fakes

import com.erickmacena.retome.data.pastime.EstadoPassatempos
import com.erickmacena.retome.data.pastime.LeituraPastime
import com.erickmacena.retome.data.pastime.PastimeRepository
import com.erickmacena.retome.data.pastime.ResultadoGravacao
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.domain.configuracoes.Aparencia
import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.platform.files.AppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.FileAvailabilityChecker
import com.erickmacena.retome.platform.files.FileMetadata
import com.erickmacena.retome.platform.files.FileMetadataReader
import com.erickmacena.retome.platform.files.ResultadoAceiteTipo
import com.erickmacena.retome.platform.files.UriPermissionStore
import com.erickmacena.retome.platform.pacote.AppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AppInstalado
import com.erickmacena.retome.platform.pacote.DisponibilidadeApp
import com.erickmacena.retome.platform.pacote.InstalledAppCatalog
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.platform.pacote.PastimeIconProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakePastimeRepository(
    inicial: List<Pastime> = emptyList(),
) : PastimeRepository {
    val estado = MutableStateFlow<EstadoPassatempos>(EstadoPassatempos.Carregado(inicial))
    var falhaCriacao = false
    var falhaAtualizacao = false
    var falhaRemocao = false

    val atual: List<Pastime>
        get() = (estado.value as? EstadoPassatempos.Carregado)?.passatempos.orEmpty()

    fun definirErroLeitura() {
        estado.value = EstadoPassatempos.ErroLeitura
    }

    fun definirLista(lista: List<Pastime>) {
        estado.value = EstadoPassatempos.Carregado(lista)
    }

    override fun observePastimes(): Flow<EstadoPassatempos> = estado

    override suspend fun get(id: PastimeId): LeituraPastime =
        when (val atualEstado = estado.value) {
            EstadoPassatempos.ErroLeitura -> LeituraPastime.ErroLeitura
            is EstadoPassatempos.Carregado -> {
                val encontrado = atualEstado.passatempos.firstOrNull { it.id == id }
                if (encontrado == null) LeituraPastime.NaoEncontrado else LeituraPastime.Encontrado(encontrado)
            }
        }

    override suspend fun create(pastime: Pastime): ResultadoGravacao {
        val lista = (estado.value as? EstadoPassatempos.Carregado)?.passatempos
        return when {
            lista == null -> ResultadoGravacao.ERRO_LEITURA
            falhaCriacao -> ResultadoGravacao.FALHA_GRAVACAO
            lista.any { it.id == pastime.id } -> ResultadoGravacao.NAO_ENCONTRADO
            else -> {
                estado.value = EstadoPassatempos.Carregado(lista + pastime)
                ResultadoGravacao.SUCESSO
            }
        }
    }

    override suspend fun update(pastime: Pastime): ResultadoGravacao {
        val lista = (estado.value as? EstadoPassatempos.Carregado)?.passatempos
        return when {
            lista == null -> ResultadoGravacao.ERRO_LEITURA
            falhaAtualizacao -> ResultadoGravacao.FALHA_GRAVACAO
            lista.none { it.id == pastime.id } -> ResultadoGravacao.NAO_ENCONTRADO
            else -> {
                estado.value = EstadoPassatempos.Carregado(lista.map { if (it.id == pastime.id) pastime else it })
                ResultadoGravacao.SUCESSO
            }
        }
    }

    override suspend fun delete(id: PastimeId): ResultadoGravacao {
        val lista = (estado.value as? EstadoPassatempos.Carregado)?.passatempos
        return when {
            lista == null -> ResultadoGravacao.ERRO_LEITURA
            falhaRemocao -> ResultadoGravacao.FALHA_GRAVACAO
            lista.none { it.id == id } -> ResultadoGravacao.NAO_ENCONTRADO
            else -> {
                estado.value = EstadoPassatempos.Carregado(lista.filterNot { it.id == id })
                ResultadoGravacao.SUCESSO
            }
        }
    }

    override suspend fun existeLista(): Boolean = estado.value is EstadoPassatempos.Carregado

    override suspend fun inicializarLista(pastime: Pastime?): ResultadoGravacao {
        estado.value = EstadoPassatempos.Carregado(listOfNotNull(pastime))
        return ResultadoGravacao.SUCESSO
    }
}

class FakePreferenciasRepository(
    inicial: Preferencias = Preferencias(),
) : PreferenciasRepository {
    private val estado = MutableStateFlow(inicial)
    override val preferencias: Flow<Preferencias> = estado

    val atual: Preferencias
        get() = estado.value

    override suspend fun definirIntervalo(valor: Int): Boolean {
        if (valor !in 5..120) return false
        estado.value = estado.value.copy(intervaloMinutos = valor)
        return true
    }

    override suspend fun marcarBoasVindasConcluidas() {
        estado.value = estado.value.copy(boasVindasConcluidas = true)
    }

    override suspend fun definirPastaCsvUri(uri: String?) {
        estado.value = estado.value.copy(pastaCsvUri = uri)
    }

    override suspend fun definirAparencia(aparencia: Aparencia) {
        estado.value = estado.value.copy(aparencia = aparencia)
    }
}

class FakeGerenciadorPermissoes(
    var estado: EstadoPermissoes = EstadoPermissoes(),
) : GerenciadorPermissoes {
    val acoes = mutableListOf<String>()

    override fun estadoAtual(): EstadoPermissoes = estado

    override fun solicitarAcessoUso() {
        acoes += "acesso_uso"
    }

    override fun solicitarNotificacoesNoSistema() {
        acoes += "notificacoes_sistema"
    }

    override fun registrarSolicitacaoNotificacoes() {
        acoes += "notificacoes_solicitadas"
    }

    override fun registrarResultadoNotificacoes(concedida: Boolean) {
        acoes += "notificacoes_resultado_$concedida"
    }
}

class FakeUriPermissionStore(
    iniciais: Set<String> = emptySet(),
    var capturaPermitida: Boolean = true,
) : UriPermissionStore {
    val persistidas = iniciais.toMutableSet()
    val capturas = mutableListOf<String>()
    val liberacoes = mutableListOf<String>()

    override fun permissoesLeituraPersistidas(): Set<String> = persistidas.toSet()

    override fun possuiLeitura(uri: String): Boolean = uri in persistidas

    override fun capturarLeitura(uri: String): Boolean {
        capturas += uri
        if (!capturaPermitida) return false
        persistidas += uri
        return true
    }

    override fun liberarLeitura(uri: String) {
        liberacoes += uri
        persistidas -= uri
    }
}

class FakeAppAvailabilityChecker(
    var estados: Map<String, DisponibilidadeApp> = emptyMap(),
) : AppAvailabilityChecker {
    override fun verificar(pacote: String): DisponibilidadeApp = estados[pacote] ?: DisponibilidadeApp.DISPONIVEL
}

class FakeFileAvailabilityChecker(
    var acessivel: (String) -> Boolean = { true },
) : FileAvailabilityChecker {
    override fun arquivoAcessivel(uri: String): Boolean = acessivel(uri)
}

class FakeAppFileAcceptanceChecker(
    var resultado: (String, String?) -> ResultadoAceiteTipo = { _, mime ->
        if (mime.isNullOrBlank()) ResultadoAceiteTipo.DESCONHECIDO else ResultadoAceiteTipo.ACEITO
    },
) : AppFileAcceptanceChecker {
    val consultas = mutableListOf<Pair<String, String?>>()

    override fun verificar(
        pacote: String,
        mimeType: String?,
    ): ResultadoAceiteTipo {
        consultas += pacote to mimeType
        return resultado(pacote, mimeType)
    }
}

class FakeFileMetadataReader(
    private val metadados: Map<String, FileMetadata> = emptyMap(),
) : FileMetadataReader {
    val lidos = mutableListOf<String>()

    override fun ler(uri: String): FileMetadata? {
        lidos += uri
        return metadados[uri]
    }
}

class FakeInstalledAppCatalog(
    var apps: List<AppInstalado> = emptyList(),
    private val rotulos: Map<String, String> = emptyMap(),
    var falha: Boolean = false,
) : InstalledAppCatalog {
    override fun listarAppsLancaveis(): List<AppInstalado> {
        if (falha) throw IllegalStateException("falha sintetica")
        return apps
    }

    override fun rotuloDoPacote(pacote: String): String? = rotulos[pacote]
}

class FakePastimeIconProvider : PastimeIconProvider {
    override fun iconeDe(pacote: String): PastimeIcon = PastimeIcon.Fallback
}

fun pastimeSintetico(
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

fun arquivoSintetico(
    uri: String = "content://provedor-sintetico/documentos/meu-livro",
    nome: String = "Meu livro.epub",
    mime: String? = "application/epub+zip",
) = LinkedFile(uri = uri, fileName = nome, mimeType = mime)
