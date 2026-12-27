package com.erickmacena.retome.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.erickmacena.retome.R
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.ui.boasvindas.BoasVindasRoute
import com.erickmacena.retome.ui.configuracoes.ConfiguracoesRoute
import com.erickmacena.retome.ui.inicio.HistoricoEstruturalTela
import com.erickmacena.retome.ui.inicio.InicioTela
import com.erickmacena.retome.ui.inicio.TelaReservada
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun RetomeNavHost(
    preferenciasRepository: PreferenciasRepository,
    gerenciadorPermissoes: GerenciadorPermissoes,
    preferenciasIniciais: Preferencias,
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
    ) {
        destinoBoasVindas(navController, gerenciadorPermissoes, preferenciasRepository, escopo)
        composable(Rotas.INICIO) {
            DestinoInicio(navController)
        }
        destinoConfiguracoes(
            navController = navController,
            repositorio = preferenciasRepository,
            gerenciadorPermissoes = gerenciadorPermissoes,
            escopo = escopo,
            preferenciasIniciais = preferenciasIniciais,
        )
        composable(Rotas.HISTORICO) {
            HistoricoEstruturalTela(onVoltar = { navController.popBackStack() })
        }
        composable(Rotas.PASSATEMPOS) {
            DestinoReservado(navController, R.string.passatempos_titulo)
        }
        composable(Rotas.ADICIONAR_PASSATEMPO) {
            DestinoReservado(navController, R.string.adicionar_passatempo_titulo)
        }
        composable(
            route = Rotas.EDITAR_PASSATEMPO,
            arguments =
                listOf(
                    navArgument(Rotas.ARG_ID) {
                        type = NavType.StringType
                    },
                ),
        ) {
            DestinoReservado(navController, R.string.editar_passatempo_titulo)
        }
        composable(Rotas.ESCOLHER_APP) {
            DestinoReservado(navController, R.string.escolher_app_titulo)
        }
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
) {
    composable(Rotas.CONFIGURACOES) {
        DestinoConfiguracoes(
            navController = navController,
            repositorio = repositorio,
            gerenciadorPermissoes = gerenciadorPermissoes,
            escopo = escopo,
            preferenciasIniciais = preferenciasIniciais,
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
private fun DestinoInicio(navController: NavController) {
    InicioTela(
        onAbrirHistorico = {
            navController.navigate(Rotas.HISTORICO) { launchSingleTop = true }
        },
        onAbrirConfiguracoes = {
            navController.navigate(Rotas.CONFIGURACOES) { launchSingleTop = true }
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
) {
    val prefsConfig by
        repositorio.preferencias.collectAsStateWithLifecycle(
            initialValue = preferenciasIniciais,
        )
    var intervaloExibido by remember { mutableStateOf(prefsConfig.intervaloMinutos) }
    LaunchedEffect(prefsConfig.intervaloMinutos) {
        intervaloExibido = prefsConfig.intervaloMinutos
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
    )
}

@Composable
private fun DestinoReservado(
    navController: NavController,
    @StringRes titulo: Int,
) {
    TelaReservada(
        titulo = stringResource(titulo),
        onVoltar = { navController.popBackStack() },
    )
}
