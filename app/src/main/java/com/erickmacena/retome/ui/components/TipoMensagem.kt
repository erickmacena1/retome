package com.erickmacena.retome.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeFormaChip
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

enum class TipoMensagem {
    ERRO,
    AVISO,
}

@Composable
fun RetomeIndicadorCarregando(
    texto: String,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
    ) {
        CircularProgressIndicator(
            color = cores.accent,
            strokeWidth = 3.dp,
            modifier = Modifier.size(RetomeDimensoes.Spinner),
        )
        Text(
            text = texto,
            style = RetomeTipografia.corpoSecundario,
            color = cores.textMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun RetomePainelErro(
    titulo: String,
    corpo: String,
    modifier: Modifier = Modifier,
    acaoTexto: String? = null,
    onAcao: (() -> Unit)? = null,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Cartao)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(forma)
                .background(cores.dangerTint)
                .border(RetomeDimensoes.BordaContorno, cores.danger, forma)
                .padding(RetomeEspacamento.Grande),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_error),
                contentDescription = null,
                tint = cores.onDangerTint,
                modifier = Modifier.size(RetomeDimensoes.IconeErro),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
            ) {
                Text(
                    text = titulo,
                    style = RetomeTipografia.tituloCartao,
                    color = cores.onDangerTint,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = corpo,
                    style = RetomeTipografia.corpoSecundario,
                    color = cores.onDangerTint,
                )
            }
        }
        if (acaoTexto != null && onAcao != null) {
            RetomeBotaoPrimario(
                texto = acaoTexto,
                onClick = onAcao,
                modifier = Modifier.fillMaxWidth().padding(top = RetomeEspacamento.Pequeno),
            )
        }
    }
}

@Composable
fun RetomeMensagemInline(
    tipo: TipoMensagem,
    titulo: String,
    corpo: String,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    val fundo = if (tipo == TipoMensagem.ERRO) cores.dangerTint else cores.warningTint
    val conteudo = if (tipo == TipoMensagem.ERRO) cores.onDangerTint else cores.onWarningTint

    @DrawableRes val icone = if (tipo == TipoMensagem.ERRO) R.drawable.ic_error else R.drawable.ic_warning
    val regiao = if (tipo == TipoMensagem.ERRO) LiveRegionMode.Assertive else LiveRegionMode.Polite
    val forma = RoundedCornerShape(RetomeRaios.Botao)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(forma)
                .background(fundo)
                .padding(RetomeEspacamento.Medio)
                .semantics { liveRegion = regiao },
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(icone),
            contentDescription = null,
            tint = conteudo,
            modifier = Modifier.size(RetomeDimensoes.IconeAviso),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
        ) {
            Text(
                text = titulo,
                style = RetomeTipografia.corpoSecundarioMedio,
                color = conteudo,
            )
            Text(
                text = corpo,
                style = RetomeTipografia.corpoSecundario,
                color = conteudo,
            )
        }
    }
}

@Composable
fun RetomeChipMotivo(
    texto: String,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    Row(
        modifier =
            modifier
                .clip(RetomeFormaChip)
                .background(cores.dangerTint)
                .padding(horizontal = RetomeEspacamento.Pequeno, vertical = RetomeEspacamento.Xs),
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_error),
            contentDescription = null,
            tint = cores.onDangerTint,
            modifier = Modifier.size(RetomeDimensoes.IconePequeno),
        )
        Text(
            text = texto,
            style = RetomeTipografia.rotuloStatus,
            color = cores.onDangerTint,
        )
    }
}

@Composable
fun RetomeAcaoTextoDestrutiva(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.padding(top = RetomeEspacamento.Pequeno)) {
        RetomeBotaoTexto(
            texto = texto,
            onClick = onClick,
            cor = RetomeTheme.cores.danger,
        )
    }
}
