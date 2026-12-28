package com.erickmacena.retome.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.ui.theme.RetomeCores
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeFormaChip
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia
import com.erickmacena.retome.ui.theme.margemLateralDp

@Composable
fun RetomeTelaBase(
    modifier: Modifier = Modifier,
    content: @Composable (margem: Dp, cores: RetomeCores) -> Unit,
) {
    val cores = RetomeTheme.cores
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(cores.bg)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val largura = minOf(maxWidth, RetomeDimensoes.LarguraMaximaConteudo)
            val margem = margemLateralDp(largura.value.toInt())
            Column(
                modifier = Modifier.width(largura).fillMaxHeight(),
            ) {
                content(margem, cores)
            }
        }
    }
}

@Composable
fun RetomeBotaoPrimario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Botao)
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = forma,
        interactionSource = fonte,
        border = BorderStroke(RetomeDimensoes.BordaFina, if (enabled) Color.Transparent else cores.border),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = cores.primary,
                contentColor = cores.onPrimary,
                disabledContainerColor = cores.surfaceMuted,
                disabledContentColor = cores.textMuted,
            ),
        contentPadding = PaddingValues(horizontal = RetomeEspacamento.ExtraGrande),
        modifier =
            modifier
                .heightIn(min = RetomeDimensoes.AlturaBotao)
                .then(if (focado) Modifier.border(RetomeDimensoes.BordaFoco, cores.accent, forma) else Modifier),
    ) {
        Text(
            text = texto,
            style = RetomeTipografia.botao,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun RetomeBotaoSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Botao)
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    OutlinedButton(
        onClick = onClick,
        shape = forma,
        interactionSource = fonte,
        border = BorderStroke(RetomeDimensoes.BordaContorno, cores.outline),
        colors =
            ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = cores.text,
            ),
        contentPadding = PaddingValues(horizontal = RetomeEspacamento.Grande, vertical = 8.dp),
        modifier =
            modifier
                .heightIn(min = RetomeDimensoes.ToqueMinimo)
                .then(if (focado) Modifier.border(RetomeDimensoes.BordaFoco, cores.accent, forma) else Modifier),
    ) {
        Text(
            text = texto,
            style = RetomeTipografia.botao,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun RetomeBotaoTexto(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alinhamento: Alignment = Alignment.CenterStart,
    cor: Color? = null,
    descricao: String? = null,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Botao)
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    val corTexto = cor ?: cores.accent
    Box(
        modifier =
            modifier
                .heightIn(min = RetomeDimensoes.ToqueMinimo)
                .widthIn(min = RetomeDimensoes.ToqueMinimo)
                .clip(forma)
                .then(if (focado) Modifier.border(RetomeDimensoes.BordaFoco, cores.accent, forma) else Modifier)
                .clickable(
                    interactionSource = fonte,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ).then(if (descricao != null) Modifier.semantics { contentDescription = descricao } else Modifier)
                .padding(horizontal = RetomeEspacamento.Medio),
        contentAlignment = alinhamento,
    ) {
        Text(
            text = texto,
            style = RetomeTipografia.botao,
            color = corTexto,
            textAlign = if (alinhamento == Alignment.Center) TextAlign.Center else TextAlign.Start,
        )
    }
}

@Composable
fun RetomeBotaoDestrutivo(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Botao)
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    Button(
        onClick = onClick,
        shape = forma,
        interactionSource = fonte,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = cores.danger,
                contentColor = cores.onDanger,
            ),
        contentPadding = PaddingValues(horizontal = RetomeEspacamento.Grande),
        modifier =
            modifier
                .heightIn(min = RetomeDimensoes.ToqueMinimo)
                .then(if (focado) Modifier.border(RetomeDimensoes.BordaFoco, cores.accent, forma) else Modifier),
    ) {
        Text(
            text = texto,
            style = RetomeTipografia.botao,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun RetomeBotaoIcone(
    @DrawableRes icone: Int,
    descricao: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    forma: Shape = CircleShape,
    comBorda: Boolean = false,
    enabled: Boolean = true,
) {
    val cores = RetomeTheme.cores
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    Box(
        modifier =
            modifier
                .size(RetomeDimensoes.ToqueMinimo)
                .clip(forma)
                .background(if (comBorda) cores.surface else Color.Transparent)
                .then(
                    if (comBorda) {
                        Modifier.border(RetomeDimensoes.BordaFina, cores.outline, forma)
                    } else {
                        Modifier
                    },
                ).then(
                    if (focado) {
                        Modifier.border(RetomeDimensoes.BordaFoco, cores.accent, forma)
                    } else {
                        Modifier
                    },
                ).clickable(
                    enabled = enabled,
                    interactionSource = fonte,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ).semantics { contentDescription = descricao },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icone),
            contentDescription = null,
            tint = if (enabled) cores.text else cores.textMuted,
            modifier = Modifier.size(RetomeDimensoes.Icone),
        )
    }
}

@Composable
fun RetomeTopAppBar(
    titulo: String,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier,
    acaoTexto: String? = null,
    @DrawableRes acaoIcone: Int? = null,
    acaoHabilitada: Boolean = true,
    onAcao: (() -> Unit)? = null,
) {
    val cores = RetomeTheme.cores
    val voltar = stringResource(R.string.acao_voltar)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = RetomeDimensoes.TopAppBar)
                .padding(horizontal = RetomeEspacamento.Pequeno, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RetomeBotaoIcone(
            icone = R.drawable.ic_arrow_back,
            descricao = voltar,
            onClick = onVoltar,
        )
        Row(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(start = RetomeEspacamento.Xs, end = RetomeEspacamento.Xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = titulo,
                style = RetomeTipografia.tituloTela,
                color = cores.text,
                modifier = Modifier.semantics { heading() },
            )
        }
        if (acaoTexto != null && onAcao != null) {
            RetomeAcaoTopAppBar(
                texto = acaoTexto,
                icone = acaoIcone,
                habilitada = acaoHabilitada,
                onClick = onAcao,
            )
        }
    }
}

@Composable
fun RetomeCartao(
    modifier: Modifier = Modifier,
    padding: Dp = RetomeDimensoes.PaddingCartao,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Cartao)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(forma)
                .background(cores.surface)
                .border(RetomeDimensoes.BordaFina, cores.border, forma)
                .padding(padding),
        content = content,
    )
}

@Composable
fun RetomeRotuloSecao(
    texto: String,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    Text(
        text = texto,
        style = RetomeTipografia.rotuloSecao,
        color = cores.textMuted,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
fun RetomeChipStatus(
    status: StatusPermissao,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    val rotulo =
        when (status) {
            StatusPermissao.CONCEDIDA -> stringResource(R.string.status_concedida)
            StatusPermissao.PENDENTE -> stringResource(R.string.status_pendente)
            StatusPermissao.NEGADA -> stringResource(R.string.status_negada)
        }
    val fundo =
        when (status) {
            StatusPermissao.CONCEDIDA -> cores.accentTint
            StatusPermissao.PENDENTE -> cores.warningTint
            StatusPermissao.NEGADA -> cores.dangerTint
        }
    val conteudo =
        when (status) {
            StatusPermissao.CONCEDIDA -> cores.onAccentTint
            StatusPermissao.PENDENTE -> cores.onWarningTint
            StatusPermissao.NEGADA -> cores.onDangerTint
        }
    val icone =
        when (status) {
            StatusPermissao.CONCEDIDA -> R.drawable.ic_check_circle
            StatusPermissao.PENDENTE -> R.drawable.ic_hourglass_empty
            StatusPermissao.NEGADA -> R.drawable.ic_error
        }
    Row(
        modifier =
            modifier
                .heightIn(min = RetomeDimensoes.AlturaChipMin)
                .clip(RetomeFormaChip)
                .background(fundo)
                .semantics { stateDescription = rotulo }
                .padding(horizontal = RetomeEspacamento.Medio, vertical = RetomeEspacamento.Xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
    ) {
        Icon(
            painter = painterResource(icone),
            contentDescription = null,
            tint = conteudo,
            modifier = Modifier.size(RetomeDimensoes.IconePequeno),
        )
        Text(
            text = rotulo,
            style = RetomeTipografia.rotuloStatus,
            color = conteudo,
        )
    }
}

@Composable
fun RetomeApoio(
    texto: String,
    modifier: Modifier = Modifier,
    cor: Color = RetomeTheme.cores.textMuted,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign = TextAlign.Start,
) {
    Text(
        text = texto,
        style = RetomeTipografia.subtituloLista.copy(fontWeight = fontWeight),
        color = cor,
        textAlign = textAlign,
        modifier = modifier,
    )
}
