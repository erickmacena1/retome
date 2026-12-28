package com.erickmacena.retome.ui.navigation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.platform.files.ContratoAbrirDocumento
import com.erickmacena.retome.ui.RetomeDependencias
import com.erickmacena.retome.ui.inicio.InicioTela
import com.erickmacena.retome.ui.inicio.InicioUiState
import com.erickmacena.retome.ui.inicio.InicioViewModel
import com.erickmacena.retome.ui.passatempos.PassatemposTela
import com.erickmacena.retome.ui.passatempos.PassatemposViewModel
import com.erickmacena.retome.ui.pastimes.EscolherAppTela
import com.erickmacena.retome.ui.pastimes.EscolherAppViewModel
import com.erickmacena.retome.ui.pastimes.FormularioPassatempoTela
import com.erickmacena.retome.ui.pastimes.FormularioPassatempoViewModel
import com.erickmacena.retome.ui.pastimes.ModoFormulario

internal fun fabricaInicio(
    dependencias: RetomeDependencias,
    gerenciadorPermissoes: GerenciadorPermissoes,
) = viewModelFactory {
    initializer {
        InicioViewModel(
            repositorio = dependencias.pastimeRepository,
            gerenciadorPermissoes = gerenciadorPermissoes,
            avaliador = dependencias.avaliador,
            iconeProvider = dependencias.iconProvider,
            catalogo = dependencias.catalogo,
            startSessionForPastime = dependencias.startSessionForPastime,
        )
    }
}

internal fun fabricaPassatempos(dependencias: RetomeDependencias) =
    viewModelFactory {
        initializer {
            PassatemposViewModel(
                repositorio = dependencias.pastimeRepository,
                gerenciador = dependencias.gerenciadorPastimes,
                avaliador = dependencias.avaliador,
                iconeProvider = dependencias.iconProvider,
                catalogo = dependencias.catalogo,
            )
        }
    }

internal fun fabricaFormulario(
    dependencias: RetomeDependencias,
    modo: ModoFormulario,
    idExistente: PastimeId?,
) = viewModelFactory {
    initializer {
        FormularioPassatempoViewModel(
            modo = modo,
            idExistente = idExistente,
            repositorio = dependencias.pastimeRepository,
            gerenciador = dependencias.gerenciadorPastimes,
            appAvailabilityChecker = dependencias.appAvailabilityChecker,
            fileAvailabilityChecker = dependencias.fileAvailabilityChecker,
            metadataReader = dependencias.metadataReader,
            mimeResolver = dependencias.mimeResolver,
            acceptanceChecker = dependencias.acceptanceChecker,
            iconeProvider = dependencias.iconProvider,
        )
    }
}

internal fun fabricaEscolherApp(dependencias: RetomeDependencias) =
    viewModelFactory {
        initializer {
            EscolherAppViewModel(catalogo = dependencias.catalogo)
        }
    }

@Composable
internal fun DestinoInicio(
    navController: NavController,
    gerenciadorPermissoes: GerenciadorPermissoes,
    dependencias: RetomeDependencias,
) {
    val viewModel: InicioViewModel =
        viewModel(factory = fabricaInicio(dependencias, gerenciadorPermissoes))
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val falhaAbertura by viewModel.falhaAbertura.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.aoRetomar() }
    val launcherNotificacoes =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
            gerenciadorPermissoes.registrarResultadoNotificacoes(concedida)
            viewModel.atualizarPermissoes()
        }
    InicioTela(
        estado = estado,
        onEditarPassatempos = {
            navController.navigate(Rotas.PASSATEMPOS) { launchSingleTop = true }
        },
        onAdicionarPassatempo = {
            navController.navigate(Rotas.ADICIONAR_PASSATEMPO) { launchSingleTop = true }
        },
        onAbrirHistorico = {
            navController.navigate(Rotas.HISTORICO) { launchSingleTop = true }
        },
        onAbrirConfiguracoes = {
            navController.navigate(Rotas.CONFIGURACOES) { launchSingleTop = true }
        },
        onConcederAcesso = {
            gerenciadorPermissoes.solicitarAcessoUso()
            viewModel.atualizarPermissoes()
        },
        onEntenderPermissoes = {
            navController.navigate(Rotas.boasVindas(OrigemBoasVindas.INICIO)) { launchSingleTop = true }
        },
        onAtivarNotificacoes = {
            val permissoes = (viewModel.estado.value as? InicioUiState.Conteudo)?.permissoes
            if (permissoes?.notificacoes == StatusPermissao.PENDENTE) {
                gerenciadorPermissoes.registrarSolicitacaoNotificacoes()
                launcherNotificacoes.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                gerenciadorPermissoes.solicitarNotificacoesNoSistema()
                viewModel.atualizarPermissoes()
            }
        },
        onTentarNovamente = viewModel::tentarNovamente,
        onEditarPassatempo = { id ->
            navController.navigate(Rotas.editarPassatempo(id)) { launchSingleTop = true }
        },
        onIniciarSessao = viewModel::iniciarSessao,
        falhaAbertura = falhaAbertura,
        onFecharFalhaAbertura = viewModel::fecharFalhaAbertura,
    )
}

@Composable
internal fun DestinoPassatempos(
    navController: NavController,
    dependencias: RetomeDependencias,
) {
    val viewModel: PassatemposViewModel =
        viewModel(factory = fabricaPassatempos(dependencias))
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val erroRemocao by viewModel.erroRemocao.collectAsStateWithLifecycle()
    PassatemposTela(
        estado = estado,
        erroRemocao = erroRemocao,
        onEditar = { id -> navController.navigate(Rotas.editarPassatempo(id)) { launchSingleTop = true } },
        onRemoverConfirmado = viewModel::remover,
        onAdicionar = {
            navController.navigate(Rotas.ADICIONAR_PASSATEMPO) { launchSingleTop = true }
        },
        onTentarNovamente = viewModel::tentarNovamente,
        onVoltar = { navController.popBackStack() },
    )
}

@Composable
internal fun DestinoFormularioPassatempo(
    navController: NavController,
    entrada: NavBackStackEntry,
    modo: ModoFormulario,
    idExistente: PastimeId?,
    dependencias: RetomeDependencias,
) {
    val viewModel: FormularioPassatempoViewModel =
        viewModel(factory = fabricaFormulario(dependencias, modo, idExistente))
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val pacoteSelecionado by
        entrada.savedStateHandle
            .getStateFlow<String?>(Rotas.CHAVE_APP_PACOTE, null)
            .collectAsStateWithLifecycle()
    val rotuloSelecionado by
        entrada.savedStateHandle
            .getStateFlow<String?>(Rotas.CHAVE_APP_ROTULO, null)
            .collectAsStateWithLifecycle()
    LaunchedEffect(pacoteSelecionado, rotuloSelecionado) {
        val pacote = pacoteSelecionado
        val rotulo = rotuloSelecionado
        if (pacote != null && rotulo != null) {
            viewModel.aoSelecionarApp(pacote, rotulo)
            entrada.savedStateHandle.remove<String>(Rotas.CHAVE_APP_PACOTE)
            entrada.savedStateHandle.remove<String>(Rotas.CHAVE_APP_ROTULO)
        }
    }
    LaunchedEffect(estado.finalizado) {
        if (estado.finalizado) navController.popBackStack()
    }
    val launcherArquivo =
        rememberLauncherForActivityResult(ContratoAbrirDocumento()) { uri ->
            viewModel.aoSelecionarArquivo(uri)
        }
    FormularioPassatempoTela(
        estado = estado,
        onSolicitarSaida = viewModel::aoSolicitarSaida,
        onConfirmarDescarte = viewModel::aoConfirmarDescarte,
        onSelecionarApp = {
            navController.navigate(Rotas.escolherApp(estado.app?.pacote)) { launchSingleTop = true }
        },
        onNomeChange = viewModel::aoDigitarNome,
        onEscolherArquivo = { launcherArquivo.launch(Unit) },
        onDesvincularArquivo = viewModel::aoDesvincularArquivo,
        onSalvar = viewModel::aoSalvar,
        onRemover = viewModel::aoRemover,
        onTentarNovamenteCarregar = viewModel::tentarNovamenteCarregar,
    )
}

@Composable
internal fun DestinoEscolherApp(
    navController: NavController,
    entrada: NavBackStackEntry,
    dependencias: RetomeDependencias,
) {
    val viewModel: EscolherAppViewModel = viewModel(factory = fabricaEscolherApp(dependencias))
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val pacoteAtual =
        remember(entrada.arguments?.getString(Rotas.ARG_PACOTE)) {
            entrada.arguments?.getString(Rotas.ARG_PACOTE)?.takeIf { it.isNotBlank() }
        }
    EscolherAppTela(
        estado = estado,
        pacoteAtual = pacoteAtual,
        onSelecionar = { app ->
            navController.previousBackStackEntry?.savedStateHandle?.apply {
                set(Rotas.CHAVE_APP_PACOTE, app.pacote)
                set(Rotas.CHAVE_APP_ROTULO, app.rotulo)
            }
            navController.popBackStack()
        },
        onTentarNovamente = viewModel::tentarNovamente,
        onVoltar = { navController.popBackStack() },
    )
}
