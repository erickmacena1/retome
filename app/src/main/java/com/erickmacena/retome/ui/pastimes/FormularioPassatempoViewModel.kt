package com.erickmacena.retome.ui.pastimes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.erickmacena.retome.data.pastime.GerenciadorPastimes
import com.erickmacena.retome.data.pastime.LeituraPastime
import com.erickmacena.retome.data.pastime.PastimeRepository
import com.erickmacena.retome.data.pastime.ResultadoGravacao
import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.NameFieldState
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.domain.pastime.PastimeRules
import com.erickmacena.retome.domain.pastime.ResultadoNome
import com.erickmacena.retome.platform.files.AppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.FileAvailabilityChecker
import com.erickmacena.retome.platform.files.FileMetadataReader
import com.erickmacena.retome.platform.files.FileMimeResolver
import com.erickmacena.retome.platform.files.ResultadoAceiteTipo
import com.erickmacena.retome.platform.pacote.AppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.DisponibilidadeApp
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.platform.pacote.PastimeIconProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ErroArquivo {
    TIPO_NAO_ACEITO,
    SEM_PERMISSAO,
    ARQUIVO_INDISPONIVEL,
}

enum class AvisoArquivo {
    TIPO_DESCONHECIDO,
}

data class AppSelecionado(
    val pacote: String,
    val rotulo: String,
    val disponivel: Boolean,
    val icone: PastimeIcon,
)

data class ArquivoFormulario(
    val uri: String,
    val fileName: String,
    val mimeType: String?,
    val tipoConhecido: Boolean,
    val aceite: ResultadoAceiteTipo?,
    val permissaoOk: Boolean,
    val permissaoSolicitada: Boolean,
    val indisponivel: Boolean,
    val existente: Boolean,
)

data class FormularioUiState(
    val modo: ModoFormulario,
    val carregando: Boolean = false,
    val erroLeitura: Boolean = false,
    val app: AppSelecionado? = null,
    val nome: NameFieldState = NameFieldState(),
    val arquivo: ArquivoFormulario? = null,
    val salvando: Boolean = false,
    val erroSalvacao: Boolean = false,
    val erroRemocao: Boolean = false,
    val finalizado: Boolean = false,
) {
    val erroArquivo: ErroArquivo?
        get() {
            val atual = arquivo ?: return null
            return when {
                atual.indisponivel -> ErroArquivo.ARQUIVO_INDISPONIVEL
                atual.aceite == ResultadoAceiteTipo.NAO_ACEITO -> ErroArquivo.TIPO_NAO_ACEITO
                atual.permissaoSolicitada && !atual.permissaoOk -> ErroArquivo.SEM_PERMISSAO
                else -> null
            }
        }

    val avisoArquivo: AvisoArquivo?
        get() {
            val atual = arquivo ?: return null
            return if (erroArquivo == null && !atual.tipoConhecido) AvisoArquivo.TIPO_DESCONHECIDO else null
        }

    val bloqueiaSalvar: Boolean
        get() =
            app == null ||
                salvando ||
                erroArquivo == ErroArquivo.TIPO_NAO_ACEITO ||
                erroArquivo == ErroArquivo.SEM_PERMISSAO

    val ocupado: Boolean
        get() = carregando || salvando || finalizado
}

class FormularioPassatempoViewModel(
    val modo: ModoFormulario,
    private val idExistente: PastimeId?,
    private val repositorio: PastimeRepository,
    private val gerenciador: GerenciadorPastimes,
    private val appAvailabilityChecker: AppAvailabilityChecker,
    private val fileAvailabilityChecker: FileAvailabilityChecker,
    private val metadataReader: FileMetadataReader,
    private val mimeResolver: FileMimeResolver,
    private val acceptanceChecker: AppFileAcceptanceChecker,
    private val iconeProvider: PastimeIconProvider,
    private val gerarId: () -> PastimeId = { PastimeId.novo() },
) : ViewModel() {
    private val _estado = MutableStateFlow(FormularioUiState(modo = modo))
    val estado: StateFlow<FormularioUiState> = _estado.asStateFlow()

    private var original: Pastime? = null
    private var originalApp: String? = null
    private var originalNome: String = ""
    private var originalUri: String? = null

    init {
        if (modo == ModoFormulario.EDITAR) {
            carregar()
        }
    }

    fun tentarNovamenteCarregar() {
        if (modo == ModoFormulario.EDITAR) carregar()
    }

    fun aoSelecionarApp(
        pacote: String,
        rotulo: String,
    ) {
        val atual = _estado.value
        if (atual.ocupado) return
        val disponivel = appAvailabilityChecker.verificar(pacote) == DisponibilidadeApp.DISPONIVEL
        val app =
            AppSelecionado(
                pacote = pacote,
                rotulo = rotulo.trim().ifEmpty { pacote },
                disponivel = disponivel,
                icone = iconeProvider.iconeDe(pacote),
            )
        val arquivo =
            atual.arquivo?.let {
                validarArquivo(
                    arquivo = it,
                    pacote = pacote,
                    acceptanceChecker = acceptanceChecker,
                    gerenciador = gerenciador,
                )
            }
        _estado.update { it.copy(app = app, arquivo = arquivo, erroSalvacao = false) }
    }

    fun aoDigitarNome(texto: String) {
        val atual = _estado.value
        if (atual.ocupado) return
        val normalizado = PastimeRules.normalizarNome(texto)
        val limitado =
            if (normalizado.codePointCount(0, normalizado.length) > PastimeRules.LIMITE_NOME) {
                PastimeRules.limitarNome(texto)
            } else {
                texto
            }
        _estado.update { it.copy(nome = PastimeRules.aoDigitarNome(it.nome, limitado), erroSalvacao = false) }
    }

    fun aoSelecionarArquivo(uri: String?) {
        val atual = _estado.value
        if (uri.isNullOrBlank() || atual.ocupado) return
        val metadados = metadataReader.ler(uri) ?: return
        val resolvido = mimeResolver.resolver(metadados.fileName, metadados.mimeTypeProvedor)
        val candidato =
            ArquivoFormulario(
                uri = uri,
                fileName = metadados.fileName,
                mimeType = resolvido.mimeType,
                tipoConhecido = resolvido.conhecido,
                aceite = ResultadoAceiteTipo.DESCONHECIDO,
                permissaoOk = false,
                permissaoSolicitada = false,
                indisponivel = false,
                existente = false,
            )
        val validado =
            atual.app?.let {
                validarArquivo(
                    arquivo = candidato,
                    pacote = it.pacote,
                    acceptanceChecker = acceptanceChecker,
                    gerenciador = gerenciador,
                )
            } ?: candidato
        val nomeAtualizado = PastimeRules.aoSelecionarArquivo(atual.nome, metadados.fileName)
        liberarEphemeral(
            escopo = viewModelScope,
            gerenciador = gerenciador,
            arquivo = atual.arquivo?.takeIf { it.uri != uri },
            originalUri = originalUri,
        )
        _estado.update {
            it.copy(
                arquivo = validado,
                nome = nomeAtualizado,
                erroSalvacao = false,
            )
        }
    }

    fun aoDesvincularArquivo() {
        val atual = _estado.value
        if (atual.ocupado) return
        liberarEphemeral(
            escopo = viewModelScope,
            gerenciador = gerenciador,
            arquivo = atual.arquivo,
            originalUri = originalUri,
        )
        _estado.update {
            it.copy(
                arquivo = null,
                nome = PastimeRules.aoDesvincular(),
                erroSalvacao = false,
            )
        }
    }

    fun temAlteracoes(): Boolean {
        val atual = _estado.value
        return atual.app?.pacote != originalApp ||
            PastimeRules.normalizarNome(atual.nome.texto) != originalNome ||
            atual.arquivo?.uri != originalUri
    }

    fun aoSolicitarSaida(): Boolean {
        if (_estado.value.finalizado || _estado.value.salvando) return false
        val alterou = temAlteracoes()
        if (!alterou) {
            liberarEphemeral(
                escopo = viewModelScope,
                gerenciador = gerenciador,
                arquivo = _estado.value.arquivo,
                originalUri = originalUri,
            )
            _estado.update { it.copy(finalizado = true) }
        }
        return alterou
    }

    fun aoConfirmarDescarte() {
        if (_estado.value.finalizado) return
        liberarEphemeral(
            escopo = viewModelScope,
            gerenciador = gerenciador,
            arquivo = _estado.value.arquivo,
            originalUri = originalUri,
        )
        _estado.update { it.copy(finalizado = true) }
    }

    fun aoSalvar() {
        val atual = _estado.value
        if (atual.ocupado || atual.bloqueiaSalvar) return
        val app = atual.app
        val nomeResultado = PastimeRules.nomeParaSalvar(atual.nome.texto)
        if (app == null || nomeResultado !is ResultadoNome.Valido) return
        val arquivo = atual.arquivo
        val linkedFile =
            if (arquivo == null || arquivo.indisponivel) {
                null
            } else {
                LinkedFile(
                    uri = arquivo.uri,
                    fileName = arquivo.fileName,
                    mimeType = arquivo.mimeType,
                )
            }
        val pastime =
            Pastime(
                id = original?.id ?: gerarId(),
                targetPackage = app.pacote,
                appLabel = app.rotulo,
                customName = nomeResultado.customName,
                linkedFile = linkedFile,
            )
        _estado.update { it.copy(salvando = true, erroSalvacao = false, erroRemocao = false) }
        viewModelScope.launch {
            val resultado =
                if (modo == ModoFormulario.ADICIONAR) {
                    gerenciador.criar(pastime)
                } else {
                    gerenciador.atualizar(pastime, originalUri)
                }
            _estado.update {
                if (resultado == ResultadoGravacao.SUCESSO) {
                    it.copy(salvando = false, erroSalvacao = false, finalizado = true)
                } else {
                    it.copy(salvando = false, erroSalvacao = true)
                }
            }
        }
    }

    fun aoRemover() {
        val id = idExistente ?: original?.id ?: return
        val atual = _estado.value
        if (atual.salvando || atual.finalizado) return
        liberarEphemeral(
            escopo = viewModelScope,
            gerenciador = gerenciador,
            arquivo = atual.arquivo,
            originalUri = originalUri,
        )
        _estado.update { it.copy(salvando = true, erroSalvacao = false, erroRemocao = false) }
        viewModelScope.launch {
            val resultado = gerenciador.remover(id)
            _estado.update {
                if (resultado == ResultadoGravacao.SUCESSO) {
                    it.copy(salvando = false, finalizado = true)
                } else {
                    it.copy(salvando = false, erroRemocao = true)
                }
            }
        }
    }

    private fun carregar() {
        val id = idExistente ?: return
        _estado.update { it.copy(carregando = true, erroLeitura = false) }
        viewModelScope.launch {
            when (val leitura = repositorio.get(id)) {
                is LeituraPastime.Encontrado -> {
                    original = leitura.pastime
                    originalApp = leitura.pastime.targetPackage
                    originalNome =
                        leitura.pastime.customName
                            ?.trim()
                            .orEmpty()
                    originalUri = leitura.pastime.linkedFile?.uri
                    _estado.value =
                        estadoCarregado(
                            pastime = leitura.pastime,
                            appAvailabilityChecker = appAvailabilityChecker,
                            fileAvailabilityChecker = fileAvailabilityChecker,
                            acceptanceChecker = acceptanceChecker,
                            iconeProvider = iconeProvider,
                        )
                }

                LeituraPastime.NaoEncontrado,
                LeituraPastime.ErroLeitura,
                -> _estado.update { it.copy(carregando = false, erroLeitura = true) }
            }
        }
    }
}

private fun liberarEphemeral(
    escopo: CoroutineScope,
    gerenciador: GerenciadorPastimes,
    arquivo: ArquivoFormulario?,
    originalUri: String?,
) {
    if (arquivo == null || arquivo.existente || arquivo.uri == originalUri) return
    escopo.launch { gerenciador.liberarUriSeNaoReferenciada(arquivo.uri) }
}

private fun estadoCarregado(
    pastime: Pastime,
    appAvailabilityChecker: AppAvailabilityChecker,
    fileAvailabilityChecker: FileAvailabilityChecker,
    acceptanceChecker: AppFileAcceptanceChecker,
    iconeProvider: PastimeIconProvider,
): FormularioUiState {
    val disponivel = appAvailabilityChecker.verificar(pastime.targetPackage) == DisponibilidadeApp.DISPONIVEL
    val app =
        AppSelecionado(
            pacote = pastime.targetPackage,
            rotulo = pastime.appLabel,
            disponivel = disponivel,
            icone = iconeProvider.iconeDe(pastime.targetPackage),
        )
    val arquivo =
        pastime.linkedFile?.let {
            montarArquivoExistente(
                pacote = pastime.targetPackage,
                arquivo = it,
                fileAvailabilityChecker = fileAvailabilityChecker,
                acceptanceChecker = acceptanceChecker,
            )
        }
    return FormularioUiState(
        modo = ModoFormulario.EDITAR,
        app = app,
        nome = PastimeRules.aoReabrir(pastime.customName),
        arquivo = arquivo,
    )
}

private fun montarArquivoExistente(
    pacote: String,
    arquivo: LinkedFile,
    fileAvailabilityChecker: FileAvailabilityChecker,
    acceptanceChecker: AppFileAcceptanceChecker,
): ArquivoFormulario {
    val acessivel = fileAvailabilityChecker.arquivoAcessivel(arquivo.uri)
    val mime = arquivo.mimeType?.trim()?.takeIf { it.isNotEmpty() }
    val conhecido =
        mime != null &&
            mime != "*/*" &&
            mime != FileMimeResolver.APPLICATION_OCTET_STREAM
    val aceite =
        if (acessivel && conhecido) {
            acceptanceChecker.verificar(pacote, mime)
        } else {
            ResultadoAceiteTipo.DESCONHECIDO
        }
    return ArquivoFormulario(
        uri = arquivo.uri,
        fileName = arquivo.fileName,
        mimeType = mime,
        tipoConhecido = conhecido,
        aceite = aceite,
        permissaoOk = acessivel,
        permissaoSolicitada = true,
        indisponivel = !acessivel,
        existente = true,
    )
}

private fun validarArquivo(
    arquivo: ArquivoFormulario,
    pacote: String,
    acceptanceChecker: AppFileAcceptanceChecker,
    gerenciador: GerenciadorPastimes,
): ArquivoFormulario {
    if (arquivo.indisponivel) return arquivo
    val aceite =
        if (arquivo.tipoConhecido) {
            acceptanceChecker.verificar(pacote, arquivo.mimeType)
        } else {
            ResultadoAceiteTipo.DESCONHECIDO
        }
    return when {
        aceite == ResultadoAceiteTipo.NAO_ACEITO -> arquivo.copy(aceite = aceite)
        arquivo.permissaoOk -> arquivo.copy(aceite = aceite, permissaoSolicitada = true)
        else -> {
            val permissao = gerenciador.solicitarPermissaoLeitura(arquivo.uri)
            arquivo.copy(aceite = aceite, permissaoOk = permissao, permissaoSolicitada = true)
        }
    }
}
