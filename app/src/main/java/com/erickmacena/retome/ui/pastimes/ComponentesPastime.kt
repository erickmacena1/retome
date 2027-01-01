package com.erickmacena.retome.ui.pastimes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade
import com.erickmacena.retome.ui.components.RetomeBotaoTexto
import com.erickmacena.retome.ui.components.RetomeChipMotivo
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

private const val FATOR_ICONE_GENERICO = 0.5f

@Composable
fun RetomeIconeApp(
    icone: PastimeIcon,
    modifier: Modifier = Modifier,
    tamanho: Dp = 40.dp,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(8.dp)
    when (icone) {
        is PastimeIcon.IconeDoApp ->
            Image(
                bitmap = icone.icone,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = modifier.size(tamanho).clip(forma),
            )

        PastimeIcon.Fallback ->
            Box(
                modifier =
                    modifier
                        .size(tamanho)
                        .clip(forma)
                        .background(cores.surfaceMuted)
                        .border(RetomeDimensoes.BordaFina, cores.border, forma),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_app_generico),
                    contentDescription = null,
                    tint = cores.outline,
                    modifier = Modifier.size(tamanho * FATOR_ICONE_GENERICO),
                )
            }
    }
}

@Composable
fun IdentificacaoPastime(
    item: ItemPastime,
    modifier: Modifier = Modifier,
    alinhamentoIcone: Alignment.Vertical = Alignment.CenterVertically,
) {
    val cores = RetomeTheme.cores
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
        verticalAlignment = alinhamentoIcone,
    ) {
        RetomeIconeApp(icone = item.icone)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
        ) {
            Text(
                text = item.nomeExibido,
                style = RetomeTipografia.tituloCartao,
                color = cores.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.nomeAppSecundario != null) {
                Text(
                    text = item.nomeAppSecundario,
                    style = RetomeTipografia.subtituloLista,
                    color = cores.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (item.problema != null) {
                ChipMotivoProblema(problema = item.problema)
            }
        }
    }
}

@Composable
private fun textoProblema(problema: ProblemaDisponibilidade): String =
    when (problema) {
        ProblemaDisponibilidade.APP_INDISPONIVEL -> stringResource(R.string.motivo_app_indisponivel)
        ProblemaDisponibilidade.ARQUIVO_INDISPONIVEL -> stringResource(R.string.motivo_arquivo_indisponivel)
        ProblemaDisponibilidade.TIPO_NAO_ACEITO -> stringResource(R.string.motivo_tipo_nao_aceito)
    }

@Composable
private fun ChipMotivoProblema(
    problema: ProblemaDisponibilidade,
    modifier: Modifier = Modifier,
) {
    RetomeChipMotivo(
        texto = textoProblema(problema),
        modifier = modifier.heightIn(min = RetomeDimensoes.AlturaChipMin),
    )
}

@Composable
private fun rotuloAcessivelCartao(
    nome: String,
    bloqueio: StatusPermissao?,
    motivo: String?,
): String =
    when {
        bloqueio != null -> {
            val status =
                stringResource(
                    if (bloqueio == StatusPermissao.PENDENTE) {
                        R.string.inicio_bloqueio_pendente
                    } else {
                        R.string.inicio_bloqueio_negado
                    },
                )
            stringResource(R.string.cartao_bloqueado_desc, nome, status)
        }

        motivo != null -> stringResource(R.string.cartao_indisponivel_desc, nome, motivo)
        else -> stringResource(R.string.cartao_iniciar_desc, nome)
    }

@Composable
fun CartaoPassatempoInicio(
    item: ItemPastime,
    bloqueio: StatusPermissao?,
    onTocar: () -> Unit,
    onEditar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Cartao)
    val bloqueado = bloqueio != null
    val motivo = item.problema?.let { textoProblema(it) }
    val rotuloAcessivel = rotuloAcessivelCartao(item.nomeExibido, bloqueio, motivo)
    val rotuloEditar = stringResource(R.string.editar_pastime_desc, item.nomeExibido)
    val acaoLabel =
        if (!bloqueado && motivo != null) stringResource(R.string.cartao_problema_acao) else null
    val base =
        Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(cores.surface)
            .border(RetomeDimensoes.BordaFina, cores.border, forma)
    val interativo =
        if (bloqueado) {
            base
                .pointerInput(onEditar) { detectTapGestures(onLongPress = { onEditar() }) }
                .semantics(mergeDescendants = true) {
                    contentDescription = rotuloAcessivel
                    onLongClick(label = rotuloEditar) {
                        onEditar()
                        true
                    }
                }
        } else {
            base
                .combinedClickable(
                    role = Role.Button,
                    onClickLabel = acaoLabel,
                    onLongClickLabel = rotuloEditar,
                    onLongClick = onEditar,
                    onClick = onTocar,
                ).semantics(mergeDescendants = true) {
                    contentDescription = rotuloAcessivel
                }
        }
    Row(
        modifier =
            modifier
                .then(interativo)
                .heightIn(min = 72.dp)
                .padding(RetomeEspacamento.Grande),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
    ) {
        IdentificacaoPastime(item = item, modifier = Modifier.weight(1f))
        if (!bloqueado) {
            IconeAcaoCartao(disponivel = motivo == null)
        }
    }
}

@Composable
private fun IconeAcaoCartao(disponivel: Boolean) {
    val cores = RetomeTheme.cores
    Icon(
        painter =
            painterResource(
                if (disponivel) R.drawable.ic_arrow_forward else R.drawable.ic_chevron_right,
            ),
        contentDescription = null,
        tint = if (disponivel) cores.text else cores.textMuted,
        modifier = Modifier.size(RetomeDimensoes.Icone),
    )
}

@Composable
fun CartaoGerenciamentoPassatempo(
    item: ItemPastime,
    onEditar: () -> Unit,
    onRemover: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Cartao)
    val rotuloEditar = stringResource(R.string.editar_pastime_desc, item.nomeExibido)
    val rotuloRemover = stringResource(R.string.remover_pastime_desc, item.nomeExibido)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(forma)
                .background(cores.surface)
                .border(RetomeDimensoes.BordaFina, cores.border, forma)
                .padding(RetomeEspacamento.Grande),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
    ) {
        IdentificacaoPastime(
            item = item,
            alinhamentoIcone =
                if (item.problema != null) {
                    Alignment.Top
                } else {
                    Alignment.CenterVertically
                },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RetomeBotaoTexto(
                texto = stringResource(R.string.acao_editar),
                onClick = onEditar,
                cor = cores.accent,
                descricao = rotuloEditar,
            )
            RetomeBotaoTexto(
                texto = stringResource(R.string.acao_remover),
                onClick = onRemover,
                cor = cores.danger,
                descricao = rotuloRemover,
            )
        }
    }
}
