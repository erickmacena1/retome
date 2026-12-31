package com.erickmacena.retome.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.platform.files.ContratoEscolherPasta
import com.erickmacena.retome.ui.RetomeDependencias
import com.erickmacena.retome.ui.boasvindas.BoasVindasRoute
import com.erickmacena.retome.ui.configuracoes.ConfiguracoesRoute
import com.erickmacena.retome.ui.configuracoes.PastaCsvViewModel
import com.erickmacena.retome.ui.historico.DestinoHistorico
import com.erickmacena.retome.ui.pastimes.ModoFormulario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun RetomeNavHost(
    preferenciasRepository: PreferenciasRepository,
    gerenciadorPermissoes: GerenciadorPermissoes,
    preferenciasIniciais: Preferencias,
    dependencias: RetomeDependencias,
) {
    val navController = rememberNavController()
    val escopo = rememberCoroutineScope()
    val rotaInicial =
        remember(preferenciasIniciais.boasVindasConcluidas) {
            if (preferenciasIniciais.boasVindasConcluidas) {
                Rotas.INICIO
            } else {
                Rotas.boasVindas(OrigemBoasVindas.PRIMEIRO_ACESSO)
            }
        }
    NavHost(
        navController = navController,
        startDestination = rotaInicial,
        modifier = Modifier.fillMaxSize(),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) {
        destinos(
            navController = navController,
            gerenciadorPermissoes = gerenciadorPermissoes,
            repositorio = preferenciasRepository,
            escopo = escopo,
            preferenciasIniciais = preferenciasIniciais,
            dependencias = dependencias,
        )
    }
}

private fun NavGraphBuilder.destinos(
    navController: NavController,
    gerenciadorPermissoes: GerenciadorPermissoes,
    repositorio: PreferenciasRepository,
    escopo: CoroutineScope,
    preferenciasIniciais: Preferencias,
    dependencias: RetomeDependencias,
) {
    destinoBoasVindas(navController, gerenciadorPermissoes, repositorio, escopo)
    destinoInicio(navController, gerenciadorPermissoes, dependencias)
    destinoConfiguracoes(navController, repositorio, gerenciadorPermissoes, escopo, preferenciasIniciais, dependencias)
    composable(Rotas.HISTORICO) {
        DestinoHistorico(navController = navController, dependencias = dependencias)
    }
    destinoPassatempos(navController, dependencias)
    destinoFormularios(navController, dependencias)
    destinoEscolherApp(navController, dependencias)
}

private fun NavGraphBuilder.destinoInicio(
    navController: NavController,
    gerenciadorPermissoes: GerenciadorPermissoes,
    dependencias: RetomeDependencias,
) {
    composable(Rotas.INICIO) {
        DestinoInicio(
            navController = navController,
            gerenciadorPermissoes = gerenciadorPermissoes,
            dependencias = dependencias,
        )
    }
}

private fun NavGraphBuilder.destinoPassatempos(
    navController: NavController,
    dependencias: RetomeDependencias,
) {
    composable(Rotas.PASSATEMPOS) {
        DestinoPassatempos(navController = navController, dependencias = dependencias)
    }
}

private fun NavGraphBuilder.destinoFormularios(
    navController: NavController,
    dependencias: RetomeDependencias,
) {
    composable(Rotas.ADICIONAR_PASSATEMPO) { entrada ->
        DestinoFormularioPassatempo(
            navController = navController,
            entrada = entrada,
            modo = ModoFormulario.ADICIONAR,
            idExistente = null,
            dependencias = dependencias,
        )
    }
    composable(
        route = Rotas.EDITAR_PASSATEMPO,
        arguments =
            listOf(
                navArgument(Rotas.ARG_ID) {
                    type = NavType.StringType
                },
            ),
    ) { entrada ->
        DestinoFormularioPassatempo(
            navController = navController,
            entrada = entrada,
            modo = ModoFormulario.EDITAR,
            idExistente = PastimeId(entrada.arguments?.getString(Rotas.ARG_ID).orEmpty()),
            dependencias = dependencias,
        )
    }
}

private fun NavGraphBuilder.destinoEscolherApp(
    navController: NavController,
    dependencias: RetomeDependencias,
) {
    composable(
        route = Rotas.ESCOLHER_APP,
        arguments =
            listOf(
                navArgument(Rotas.ARG_PACOTE) {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
    ) { entrada ->
        DestinoEscolherApp(navController = navController, entrada = entrada, dependencias = dependencias)
    }
}

private fun NavGraphBuilder.destinoBoasVindas(
    navController: NavController,
    gerenciadorPermissoes: GerenciadorPermissoes,
    repositorio: PreferenciasRepository,
    escopo: CoroutineScope,
) {
    composable(
        route = Rotas.BOAS_VINDAS,
        arguments =
            listOf(
                navArgument(Rotas.ARG_ORIGEM) {
                    type = NavType.StringType
                },
            ),
    ) { entrada ->
        DestinoBoasVindas(
            navController = navController,
            entrada = entrada,
            gerenciadorPermissoes = gerenciadorPermissoes,
            repositorio = repositorio,
            escopo = escopo,
        )
    }
}

private fun NavGraphBuilder.destinoConfiguracoes(
    navController: NavController,
    repositorio: PreferenciasRepository,
    gerenciadorPermissoes: GerenciadorPermissoes,
    escopo: CoroutineScope,
    preferenciasIniciais: Preferencias,
    dependencias: RetomeDependencias,
) {
    composable(Rotas.CONFIGURACOES) {
        DestinoConfiguracoes(
            navController = navController,
            repositorio = repositorio,
            gerenciadorPermissoes = gerenciadorPermissoes,
            escopo = escopo,
            preferenciasIniciais = preferenciasIniciais,
            dependencias = dependencias,
        )
    }
}

@Composable
private fun DestinoBoasVindas(
    navController: NavController,
    entrada: NavBackStackEntry,
    gerenciadorPermissoes: GerenciadorPermissoes,
    repositorio: PreferenciasRepository,
    escopo: CoroutineScope,
) {
    val origem = OrigemBoasVindas.de(entrada.arguments?.getString(Rotas.ARG_ORIGEM))
    BoasVindasRoute(
        origem = origem,
        gerenciadorPermissoes = gerenciadorPermissoes,
        aoVoltar = { navController.popBackStack() },
        aoConcluir = {
            escopo.launch { repositorio.marcarBoasVindasConcluidas() }
            if (origem == OrigemBoasVindas.PRIMEIRO_ACESSO) {
                navController.navigate(Rotas.INICIO) {
                    popUpTo(Rotas.BOAS_VINDAS) { inclusive = true }
                }
            } else {
                navController.popBackStack()
            }
        },
    )
}

@Composable
private fun DestinoConfiguracoes(
    navController: NavController,
    repositorio: PreferenciasRepository,
    gerenciadorPermissoes: GerenciadorPermissoes,
    escopo: CoroutineScope,
    preferenciasIniciais: Preferencias,
    dependencias: RetomeDependencias,
) {
    val prefsConfig by
        repositorio.preferencias.collectAsStateWithLifecycle(
            initialValue = preferenciasIniciais,
        )
    var intervaloExibido by remember { mutableStateOf(prefsConfig.intervaloMinutos) }
    LaunchedEffect(prefsConfig.intervaloMinutos) {
        intervaloExibido = prefsConfig.intervaloMinutos
    }
    val pastaViewModel: PastaCsvViewModel =
        viewModel(
            factory =
                viewModelFactory {
                    initializer {
                        PastaCsvViewModel(
                            preferenciasRepository = repositorio,
                            repositorio = dependencias.sessaoRepository,
                            rotuloPasta = dependencias.rotuloPastaCsv,
                        )
                    }
                },
        )
    val estadoPasta by pastaViewModel.estado.collectAsStateWithLifecycle()
    val launcherPasta =
        rememberLauncherForActivityResult(ContratoEscolherPasta()) { uri ->
            pastaViewModel.aoSelecionarPasta(uri)
        }
    ConfiguracoesRoute(
        intervaloMinutos = intervaloExibido,
        gerenciadorPermissoes = gerenciadorPermissoes,
        onSalvarIntervalo = { valor ->
            intervaloExibido = valor
            escopo.launch { repositorio.definirIntervalo(valor) }
        },
        onEntenderPermissoes = {
            navController.navigate(
                Rotas.boasVindas(OrigemBoasVindas.CONFIGURACOES),
            ) { launchSingleTop = true }
        },
        onVoltar = { navController.popBackStack() },
        aparencia = prefsConfig.aparencia,
        onSelecionarAparencia = { valor -> escopo.launch { repositorio.definirAparencia(valor) } },
        estadoPasta = estadoPasta,
        onEscolherPasta = { launcherPasta.launch(Unit) },
        onCancelarConflito = pastaViewModel::cancelarConflito,
        onSubstituirPasta = pastaViewModel::confirmarSubstituicao,
    )
}
