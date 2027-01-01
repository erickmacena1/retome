package com.erickmacena.retome.ui.inicio

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.erickmacena.retome.ui.theme.RetomeEspacamento

@Composable
internal fun AreaCentralInicio(
    margem: Dp,
    modifier: Modifier = Modifier,
    alertas: (@Composable () -> Unit)? = null,
    conteudo: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val alturaDisponivel = maxHeight
        val rolagem = rememberScrollState()
        Layout(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = margem)
                    .verticalScroll(rolagem)
                    .heightIn(min = alturaDisponivel),
            content = {
                if (alertas != null) alertas()
                conteudo()
            },
        ) { measurables, constraints ->
            val largura = constraints.maxWidth
            val medidaAlertas = alertas?.let { measurables.first().measure(Constraints(maxWidth = largura)) }
            val indiceConteudo = if (medidaAlertas != null) 1 else 0
            val medidaConteudo = measurables[indiceConteudo].measure(Constraints(maxWidth = largura))
            val intervalo = RetomeEspacamento.ExtraGrande.roundToPx()
            val margemVertical = RetomeEspacamento.Pequeno.roundToPx()
            val alturaAlerta = medidaAlertas?.height ?: 0
            val alturaConteudo = medidaConteudo.height
            val alturaMinima = constraints.minHeight
            val cabeSemRolagem =
                if (medidaAlertas != null) {
                    alturaAlerta + intervalo + alturaConteudo <= alturaMinima
                } else {
                    alturaConteudo <= alturaMinima
                }
            if (cabeSemRolagem) {
                val sobra = alturaMinima - alturaAlerta - alturaConteudo
                val posicaoConteudo =
                    if (medidaAlertas != null) alturaAlerta + sobra / 2 else (alturaMinima - alturaConteudo) / 2
                layout(largura, alturaMinima) {
                    medidaAlertas?.placeRelative(0, 0)
                    medidaConteudo.placeRelative(0, posicaoConteudo)
                }
            } else {
                val posicaoConteudo =
                    if (medidaAlertas != null) margemVertical + alturaAlerta + intervalo else margemVertical
                val alturaTotal = posicaoConteudo + alturaConteudo + margemVertical
                layout(largura, alturaTotal) {
                    medidaAlertas?.placeRelative(0, margemVertical)
                    medidaConteudo.placeRelative(0, posicaoConteudo)
                }
            }
        }
    }
}

@Composable
internal fun RodapeInicio(
    margem: Dp,
    onAbrirHistorico: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = margem)
                .padding(bottom = RetomeEspacamento.ExtraGrande),
    ) {
        Box(modifier = Modifier.fillMaxWidth().testTag("inicio_rodape")) {
            CartaoAgrupado(
                onAbrirHistorico = onAbrirHistorico,
                onAbrirConfiguracoes = onAbrirConfiguracoes,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
