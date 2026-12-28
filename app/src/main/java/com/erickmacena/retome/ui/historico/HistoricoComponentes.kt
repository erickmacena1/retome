package com.erickmacena.retome.ui.historico

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.historico.DiaSessoes
import com.erickmacena.retome.domain.historico.GrupoPassatempo
import com.erickmacena.retome.domain.historico.ResumoPeriodo
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.ui.components.RetomeCartao
import com.erickmacena.retome.ui.pastimes.RetomeIconeApp
import com.erickmacena.retome.ui.theme.RetomeCores
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

private const val PADDING_CARTAO_RESUMO_DP = 20

@Composable
internal fun CartaoResumo(resumo: ResumoPeriodo) {
    val cores = RetomeTheme.cores
    val estiloLegenda =
        RetomeTipografia.subtituloLista.copy(
            fontWeight = FontWeight.Medium,
            fontFeatureSettings = "tnum",
        )
    RetomeCartao(padding = PADDING_CARTAO_RESUMO_DP.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs)) {
            Text(
                text = resumo.rotulo,
                style = estiloLegenda,
                color = cores.textMuted,
            )
            Text(
                text = resumo.totalFormatado,
                style = RetomeTipografia.hero.copy(fontFeatureSettings = "tnum"),
                color = cores.text,
            )
            Text(
                text =
                    pluralStringResource(
                        R.plurals.historico_quantidade_sessoes,
                        resumo.quantidadeSessoes,
                        resumo.quantidadeSessoes,
                    ),
                style = estiloLegenda,
                color = cores.textMuted,
            )
        }
    }
}

@Composable
internal fun SecaoPorPassatempo(
    grupos: List<GrupoPassatempo>,
    cores: RetomeCores,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio)) {
        Text(
            text = stringResource(R.string.historico_por_passatempo),
            style = RetomeTipografia.tituloSecao,
            color = cores.text,
            modifier = Modifier.semantics { heading() },
        )
        RetomeCartao(padding = 0.dp) {
            grupos.forEachIndexed { indice, grupo ->
                if (indice > 0) {
                    HorizontalDivider(
                        color = cores.border,
                        thickness = RetomeDimensoes.BordaFina,
                    )
                }
                LinhaGrupo(grupo = grupo, cores = cores)
            }
        }
    }
}

@Composable
internal fun LinhaGrupo(
    grupo: GrupoPassatempo,
    cores: RetomeCores,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = RetomeEspacamento.Grande, vertical = RetomeEspacamento.Grande),
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RetomeIconeApp(icone = PastimeIcon.Fallback)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
        ) {
            Text(
                text = grupo.nomeExibido,
                style = RetomeTipografia.tituloCartao,
                color = cores.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val secundario = grupo.nomeAppSecundario
            if (secundario != null) {
                Text(
                    text = secundario,
                    style = RetomeTipografia.subtituloLista.copy(fontWeight = FontWeight.Medium),
                    color = cores.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = grupo.totalFormatado,
            style = RetomeTipografia.tituloCartao.copy(fontFeatureSettings = "tnum"),
            color = cores.text,
        )
    }
}

@Composable
internal fun SecaoSessoes(
    dias: List<DiaSessoes>,
    cores: RetomeCores,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Grande)) {
        Text(
            text = stringResource(R.string.historico_sessoes),
            style = RetomeTipografia.tituloSecao,
            color = cores.text,
            modifier = Modifier.semantics { heading() },
        )
        Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Grande)) {
            dias.forEach { dia ->
                Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno)) {
                    Text(
                        text = dia.rotulo,
                        style = RetomeTipografia.subtituloLista.copy(fontWeight = FontWeight.Medium),
                        color = cores.textMuted,
                        modifier = Modifier.padding(horizontal = RetomeEspacamento.Xs),
                    )
                    RetomeCartao(padding = 0.dp) {
                        dia.sessoes.forEachIndexed { indice, sessao ->
                            if (indice > 0) {
                                HorizontalDivider(
                                    color = cores.border,
                                    thickness = RetomeDimensoes.BordaFina,
                                )
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = RetomeDimensoes.LinhaLista)
                                        .padding(
                                            horizontal = RetomeEspacamento.Grande,
                                            vertical = RetomeEspacamento.Medio,
                                        ),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text =
                                        "${sessao.horaFormatada} · ${sessao.nomeExibido} — " +
                                            sessao.duracaoFormatada,
                                    style = RetomeTipografia.corpoDialogo.copy(fontFeatureSettings = "tnum"),
                                    color = cores.text,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
