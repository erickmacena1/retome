package com.erickmacena.retome.ui.configuracoes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.ui.components.RetomeApoio
import com.erickmacena.retome.ui.components.RetomeBotaoTexto
import com.erickmacena.retome.ui.components.RetomeChipStatus
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
internal fun CampoIntervalo(
    texto: String,
    onTextoChange: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onConcluirEdicao: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Campo)
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    val descricaoCampo = stringResource(R.string.configuracoes_intervalo_campo)
    Box(
        modifier =
            modifier
                .heightIn(min = RetomeDimensoes.AlturaCampo)
                .clip(forma)
                .background(cores.surface)
                .border(
                    width = if (focado) RetomeDimensoes.BordaFoco else RetomeDimensoes.BordaContorno,
                    color = if (focado) cores.accent else cores.outline,
                    shape = forma,
                ).padding(horizontal = RetomeEspacamento.Medio),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            BasicTextField(
                value = texto,
                onValueChange = onTextoChange,
                singleLine = true,
                textStyle =
                    RetomeTipografia.tituloCartao.copy(
                        color = cores.text,
                        textAlign = TextAlign.Center,
                        fontFeatureSettings = "tnum",
                    ),
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions = KeyboardActions(onDone = { onConcluirEdicao() }),
                cursorBrush = SolidColor(cores.accent),
                interactionSource = fonte,
                modifier =
                    Modifier
                        .width(IntrinsicSize.Min)
                        .widthIn(min = 24.dp)
                        .onFocusChanged { estado -> onFocusChange(estado.isFocused) }
                        .semantics { contentDescription = descricaoCampo },
            )
            Spacer(modifier = Modifier.width(RetomeEspacamento.Xs))
            Text(
                text = stringResource(R.string.configuracoes_intervalo_sufixo),
                style = RetomeTipografia.tituloCartao,
                color = cores.textMuted,
            )
        }
    }
}

@Composable
internal fun LinhaPermissaoConfiguracoes(
    titulo: String,
    descricao: String,
    status: StatusPermissao,
    apoio: String?,
    rotuloAcao: String,
    onAcao: () -> Unit,
) {
    val cores = RetomeTheme.cores
    Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = titulo,
                style = RetomeTipografia.tituloCartao,
                color = cores.text,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            RetomeChipStatus(status = status)
        }
        Text(
            text = descricao,
            style = RetomeTipografia.corpo,
            color = cores.textMuted,
        )
        if (apoio != null) {
            RetomeApoio(
                texto = apoio,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        RetomeBotaoTexto(
            texto = rotuloAcao,
            onClick = onAcao,
            modifier = Modifier.padding(top = RetomeEspacamento.Xs),
        )
    }
}
