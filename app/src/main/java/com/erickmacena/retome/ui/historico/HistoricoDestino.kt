package com.erickmacena.retome.ui.historico

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import com.erickmacena.retome.R
import com.erickmacena.retome.platform.exportacao.ResultadoExportacaoCsv
import com.erickmacena.retome.ui.RetomeDependencias
import com.erickmacena.retome.ui.navigation.Rotas
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

@Composable
internal fun DestinoHistorico(
    navController: NavController,
    dependencias: RetomeDependencias,
) {
    val viewModel: HistoricoViewModel =
        viewModel(
            factory =
                viewModelFactory {
                    initializer {
                        HistoricoViewModel(
                            repositorio = dependencias.sessaoRepository,
                            agora = { Instant.now() },
                            fuso = ZoneId.systemDefault(),
                        )
                    }
                },
        )
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val tituloCompartilhamento = stringResource(R.string.historico_exportar_chooser)
    val escopo = rememberCoroutineScope()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.aoRetomar()
    }

    HistoricoTela(
        estado = estado,
        onSelecionarPeriodo = viewModel::selecionarPeriodo,
        onExportar = {
            viewModel.limparErroExportacao()
            escopo.launch {
                when (val resultado = dependencias.exportadorCsv.prepararCompartilhamento()) {
                    is ResultadoExportacaoCsv.Pronto -> {
                        val chooser =
                            Intent
                                .createChooser(
                                    resultado.intentEnvio,
                                    tituloCompartilhamento,
                                ).apply {
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                        contexto.startActivity(chooser)
                    }

                    ResultadoExportacaoCsv.Erro -> viewModel.registrarErroExportacao()
                }
            }
        },
        onTentarNovamente = viewModel::tentarNovamente,
        onAbrirConfiguracoes = {
            navController.navigate(Rotas.CONFIGURACOES) { launchSingleTop = true }
        },
        onVoltar = { navController.popBackStack() },
    )
}
