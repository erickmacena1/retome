package com.erickmacena.retome.ui.configuracoes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.configuracoes.Aparencia
import com.erickmacena.retome.ui.components.RetomeCartao
import com.erickmacena.retome.ui.components.RetomeRotuloSecao
import com.erickmacena.retome.ui.theme.RetomeCores
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
internal fun SecaoAparencia(
    aparencia: Aparencia,
    onSelecionar: (Aparencia) -> Unit,
) {
    val cores = RetomeTheme.cores
    Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno)) {
        RetomeRotuloSecao(texto = stringResource(R.string.configuracoes_secao_aparencia))
        RetomeCartao(padding = 20.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio)) {
                Text(
                    text = stringResource(R.string.configuracoes_tema_titulo),
                    style = RetomeTipografia.tituloCartao,
                    color = cores.text,
                    modifier = Modifier.semantics { heading() },
                )
                ControleAparencia(
                    aparencia = aparencia,
                    onSelecionar = onSelecionar,
                )
            }
        }
    }
}

@Composable
private fun ControleAparencia(
    aparencia: Aparencia,
    onSelecionar: (Aparencia) -> Unit,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Segmentado)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(RetomeDimensoes.ToqueMinimo)
                .clip(forma)
                .background(cores.surfaceMuted)
                .border(RetomeDimensoes.BordaFina, cores.border, forma)
                .padding(RetomeEspacamento.Xs)
                .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
    ) {
        Aparencia.entries.forEach { opcao ->
            SegmentoAparencia(
                aparencia = opcao,
                selecionado = opcao == aparencia,
                cores = cores,
                onSelecionar = onSelecionar,
            )
        }
    }
}

@Composable
private fun RowScope.SegmentoAparencia(
    aparencia: Aparencia,
    selecionado: Boolean,
    cores: RetomeCores,
    onSelecionar: (Aparencia) -> Unit,
) {
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    val forma = RoundedCornerShape(RetomeRaios.SegmentoInterno)
    val rotulo =
        when (aparencia) {
            Aparencia.SISTEMA -> stringResource(R.string.configuracoes_tema_sistema)
            Aparencia.CLARO -> stringResource(R.string.configuracoes_tema_claro)
            Aparencia.ESCURO -> stringResource(R.string.configuracoes_tema_escuro)
        }
    Box(
        modifier =
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(forma)
                .background(if (selecionado) cores.primary else Color.Transparent)
                .then(if (focado) Modifier.border(RetomeDimensoes.BordaFoco, cores.accent, forma) else Modifier)
                .selectable(
                    selected = selecionado,
                    interactionSource = fonte,
                    indication = null,
                    role = Role.RadioButton,
                    onClick = { onSelecionar(aparencia) },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = rotulo,
            style = RetomeTipografia.corpoSecundarioMedio.copy(fontWeight = FontWeight.SemiBold),
            color = if (selecionado) cores.onPrimary else cores.textMuted,
            maxLines = 1,
        )
    }
}
