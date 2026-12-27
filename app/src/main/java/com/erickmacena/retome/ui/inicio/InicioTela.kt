package com.erickmacena.retome.ui.inicio

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.ui.components.CacoSimbolo
import com.erickmacena.retome.ui.components.RetomeCartao
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.components.RetomeTopAppBar
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
fun InicioTela(
    onAbrirHistorico: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    RetomeTelaBase(modifier = modifier) { margem, _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = margem)
                        .padding(top = RetomeEspacamento.Medio, bottom = RetomeEspacamento.Pequeno),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CacoSimbolo(tamanho = 36.dp, escala = 1.5f)
                Spacer(modifier = Modifier.width(RetomeEspacamento.Pequeno))
                Text(
                    text = stringResource(R.string.app_name),
                    style = RetomeTipografia.tituloTela,
                    color = cores.text,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = margem)
                        .padding(top = RetomeEspacamento.Grande, bottom = RetomeEspacamento.ExtraGrande),
            ) {
                RetomeCartao(padding = 0.dp) {
                    LinhaNavegacao(
                        icone = R.drawable.ic_schedule,
                        titulo = stringResource(R.string.inicio_historico_titulo),
                        subtitulo = stringResource(R.string.inicio_historico_subtitulo),
                        onClick = onAbrirHistorico,
                    )
                    HorizontalDivider(
                        thickness = RetomeDimensoes.BordaFina,
                        color = cores.border,
                    )
                    LinhaNavegacao(
                        icone = R.drawable.ic_settings,
                        titulo = stringResource(R.string.inicio_configuracoes_titulo),
                        subtitulo = stringResource(R.string.inicio_configuracoes_subtitulo),
                        onClick = onAbrirConfiguracoes,
                    )
                }
            }
        }
    }
}

@Composable
private fun LinhaNavegacao(
    @DrawableRes icone: Int,
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit,
) {
    val cores = RetomeTheme.cores
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = RetomeDimensoes.LinhaLista)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = RetomeEspacamento.Grande, vertical = RetomeEspacamento.Pequeno),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            androidx.compose.foundation.layout.Arrangement
                .spacedBy(RetomeEspacamento.Medio),
    ) {
        Icon(
            painter = painterResource(icone),
            contentDescription = null,
            tint = cores.textMuted,
            modifier = Modifier.size(RetomeDimensoes.Icone),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                style = RetomeTipografia.tituloItemLista,
                color = cores.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitulo,
                style = RetomeTipografia.subtituloLista,
                color = cores.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = cores.textMuted,
            modifier = Modifier.size(RetomeDimensoes.Icone),
        )
    }
}

@Composable
fun HistoricoEstruturalTela(
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetomeTelaBase(modifier = modifier) { _, _ ->
        Column(modifier = Modifier.fillMaxHeight().fillMaxWidth()) {
            RetomeTopAppBar(
                titulo = stringResource(R.string.historico_titulo),
                onVoltar = onVoltar,
            )
        }
    }
}

@Composable
fun TelaReservada(
    titulo: String,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetomeTelaBase(modifier = modifier) { _, _ ->
        Column(modifier = Modifier.fillMaxHeight().fillMaxWidth()) {
            RetomeTopAppBar(
                titulo = titulo,
                onVoltar = onVoltar,
            )
        }
    }
}
