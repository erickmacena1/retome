package com.erickmacena.retome.ui.pastimes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.platform.pacote.AppInstalado
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.ui.components.RetomeCartao
import com.erickmacena.retome.ui.components.RetomeIndicadorCarregando
import com.erickmacena.retome.ui.components.RetomePainelErro
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.components.RetomeTopAppBar
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
fun EscolherAppTela(
    estado: EscolherAppUiState,
    pacoteAtual: String?,
    onSelecionar: (AppInstalado) -> Unit,
    onTentarNovamente: () -> Unit,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetomeTelaBase(modifier = modifier) { margem, _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            RetomeTopAppBar(
                titulo = stringResource(R.string.escolher_app_titulo),
                onVoltar = onVoltar,
            )
            when (estado) {
                EscolherAppUiState.Carregando -> {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = margem),
                        contentAlignment = Alignment.Center,
                    ) {
                        RetomeIndicadorCarregando(texto = stringResource(R.string.escolher_app_carregando))
                    }
                }

                EscolherAppUiState.Erro -> {
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = margem)
                                .padding(top = RetomeEspacamento.Pequeno, bottom = RetomeEspacamento.ExtraGrande),
                    ) {
                        RetomePainelErro(
                            titulo = stringResource(R.string.escolher_app_erro_titulo),
                            corpo = stringResource(R.string.escolher_app_erro_corpo),
                            acaoTexto = stringResource(R.string.acao_tentar_novamente),
                            onAcao = onTentarNovamente,
                        )
                    }
                }

                EscolherAppUiState.Vazio -> {
                    EstadoVazioEscolherApp(margem = margem, modifier = Modifier.weight(1f))
                }

                is EscolherAppUiState.Lista -> {
                    ListaApps(
                        apps = estado.apps,
                        pacoteAtual = pacoteAtual,
                        onSelecionar = onSelecionar,
                        margem = margem,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun EstadoVazioEscolherApp(
    margem: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = margem)
                .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
        ) {
            Text(
                text = stringResource(R.string.escolher_app_vazio_titulo),
                style = RetomeTipografia.tituloTela,
                color = cores.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().semantics { heading() },
            )
            Text(
                text = stringResource(R.string.escolher_app_vazio_corpo),
                style = RetomeTipografia.corpo,
                color = cores.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ListaApps(
    apps: List<AppInstalado>,
    pacoteAtual: String?,
    onSelecionar: (AppInstalado) -> Unit,
    margem: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    val selecionado = stringResource(R.string.escolher_app_selecionado)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = margem)
                .padding(top = RetomeEspacamento.Pequeno, bottom = RetomeEspacamento.ExtraGrande),
    ) {
        RetomeCartao(padding = 0.dp) {
            apps.forEachIndexed { indice, app ->
                if (indice > 0) {
                    HorizontalDivider(
                        thickness = RetomeDimensoes.BordaFina,
                        color = cores.border,
                    )
                }
                val atual = app.pacote == pacoteAtual
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clickable(role = Role.Button) { onSelecionar(app) }
                            .semantics(mergeDescendants = true) {
                                if (atual) stateDescription = selecionado
                            }.padding(horizontal = RetomeEspacamento.Grande, vertical = RetomeEspacamento.Medio),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
                ) {
                    RetomeIconeApp(
                        icone = app.icone?.let { PastimeIcon.IconeDoApp(it) } ?: PastimeIcon.Fallback,
                        tamanho = 40.dp,
                    )
                    Text(
                        text = app.rotulo,
                        style = RetomeTipografia.tituloCartao,
                        color = cores.text,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (atual) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = cores.accent,
                            modifier = Modifier.size(RetomeDimensoes.Icone),
                        )
                    }
                }
            }
        }
    }
}
