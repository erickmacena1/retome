package com.erickmacena.retome.ui.historico

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.historico.PeriodoHistorico
import com.erickmacena.retome.ui.components.CacoIlustracao
import com.erickmacena.retome.ui.components.RetomeBotaoSecundario
import com.erickmacena.retome.ui.components.RetomeIndicadorCarregando
import com.erickmacena.retome.ui.components.RetomeMensagemInline
import com.erickmacena.retome.ui.components.RetomePainelErro
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.components.RetomeTopAppBar
import com.erickmacena.retome.ui.components.TipoMensagem
import com.erickmacena.retome.ui.theme.RetomeCores
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

private const val TAMANHO_CACO_VAZIO_DP = 128
private const val LARGURA_TITULO_VAZIO_DP = 240
private const val LARGURA_CORPO_VAZIO_DP = 320

@Composable
fun HistoricoTela(
    estado: HistoricoUiState,
    onSelecionarPeriodo: (PeriodoHistorico) -> Unit,
    onExportar: () -> Unit,
    onTentarNovamente: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetomeTelaBase(modifier = modifier) { margem, cores ->
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            RetomeTopAppBar(
                titulo = stringResource(R.string.historico_titulo),
                onVoltar = onVoltar,
                acaoTexto = stringResource(R.string.historico_exportar),
                acaoIcone = R.drawable.ic_share,
                acaoHabilitada = estado is HistoricoUiState.Dados,
                onAcao = onExportar,
            )
            when (estado) {
                HistoricoUiState.Carregando ->
                    EstadoCarregando(margem = margem)

                HistoricoUiState.ErroLeitura ->
                    EstadoErro(
                        margem = margem,
                        onTentarNovamente = onTentarNovamente,
                        onAbrirConfiguracoes = onAbrirConfiguracoes,
                    )

                HistoricoUiState.Vazio ->
                    EstadoVazio(
                        margem = margem,
                        cores = cores,
                        onIrParaInicio = onVoltar,
                    )

                is HistoricoUiState.Dados ->
                    EstadoDados(
                        estado = estado,
                        margem = margem,
                        cores = cores,
                        onSelecionarPeriodo = onSelecionarPeriodo,
                    )
            }
        }
    }
}

@Composable
private fun ColumnScope.EstadoCarregando(margem: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = margem),
        contentAlignment = Alignment.Center,
    ) {
        RetomeIndicadorCarregando(texto = stringResource(R.string.historico_carregando))
    }
}

@Composable
private fun ColumnScope.EstadoErro(
    margem: androidx.compose.ui.unit.Dp,
    onTentarNovamente: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = margem)
                .padding(top = RetomeEspacamento.Grande, bottom = RetomeEspacamento.Maximo),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
    ) {
        RetomePainelErro(
            titulo = stringResource(R.string.historico_erro_titulo),
            corpo = stringResource(R.string.historico_erro_corpo),
            acaoTexto = stringResource(R.string.acao_tentar_novamente),
            onAcao = onTentarNovamente,
        )
        RetomeBotaoSecundario(
            texto = stringResource(R.string.historico_abrir_configuracoes),
            onClick = onAbrirConfiguracoes,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ColumnScope.EstadoVazio(
    margem: androidx.compose.ui.unit.Dp,
    cores: RetomeCores,
    onIrParaInicio: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
        val alturaMinima = maxHeight
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = alturaMinima)
                    .padding(horizontal = margem, vertical = RetomeEspacamento.Grande),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CacoIlustracao(tamanho = TAMANHO_CACO_VAZIO_DP.dp)
            Spacer(modifier = Modifier.height(RetomeEspacamento.Grande))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
            ) {
                Text(
                    text = stringResource(R.string.historico_vazio_titulo),
                    style = RetomeTipografia.tituloTela,
                    color = cores.text,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier
                            .widthIn(max = LARGURA_TITULO_VAZIO_DP.dp)
                            .semantics { heading() },
                )
                Text(
                    text = stringResource(R.string.historico_vazio_corpo),
                    style = RetomeTipografia.corpo,
                    color = cores.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = LARGURA_CORPO_VAZIO_DP.dp),
                )
            }
            Spacer(modifier = Modifier.height(RetomeEspacamento.Grande))
            RetomeBotaoSecundario(
                texto = stringResource(R.string.historico_ir_inicio),
                onClick = onIrParaInicio,
            )
        }
    }
}

@Composable
private fun ColumnScope.EstadoDados(
    estado: HistoricoUiState.Dados,
    margem: androidx.compose.ui.unit.Dp,
    cores: RetomeCores,
    onSelecionarPeriodo: (PeriodoHistorico) -> Unit,
) {
    val historico = estado.historico
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = margem)
                .padding(top = RetomeEspacamento.Grande, bottom = RetomeEspacamento.Maximo),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.ExtraGrande),
    ) {
        MensagensDados(estado = estado)
        SeletorPeriodo(
            selecionado = estado.periodo,
            onSelecionar = onSelecionarPeriodo,
        )
        CartaoResumo(resumo = historico.resumo)
        if (historico.grupos.isEmpty() && historico.dias.isEmpty()) {
            Text(
                text = stringResource(R.string.historico_periodo_sem_sessoes),
                style = RetomeTipografia.corpoSecundario,
                color = cores.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            SecaoPorPassatempo(grupos = historico.grupos, cores = cores)
            SecaoSessoes(dias = historico.dias, cores = cores)
        }
    }
}

@Composable
private fun MensagensDados(estado: HistoricoUiState.Dados) {
    val mostrarAviso = estado.avisoLinhasInvalidas
    val mostrarErro = estado.erroExportacao
    if (!mostrarAviso && !mostrarErro) return
    Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio)) {
        if (mostrarAviso) {
            RetomeMensagemInline(
                tipo = TipoMensagem.AVISO,
                titulo = stringResource(R.string.historico_linhas_invalidas_titulo),
                corpo = stringResource(R.string.historico_linhas_invalidas_corpo),
            )
        }
        if (mostrarErro) {
            RetomeMensagemInline(
                tipo = TipoMensagem.ERRO,
                titulo = stringResource(R.string.historico_exportar_erro_titulo),
                corpo = stringResource(R.string.historico_exportar_erro_corpo),
            )
        }
    }
}

@Composable
private fun SeletorPeriodo(
    selecionado: PeriodoHistorico,
    onSelecionar: (PeriodoHistorico) -> Unit,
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
                .padding(RetomeEspacamento.Xs),
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
    ) {
        PeriodoHistorico.entries.forEach { periodo ->
            SegmentoPeriodo(
                periodo = periodo,
                selecionado = periodo == selecionado,
                cores = cores,
                onSelecionar = onSelecionar,
            )
        }
    }
}

@Composable
private fun RowScope.SegmentoPeriodo(
    periodo: PeriodoHistorico,
    selecionado: Boolean,
    cores: RetomeCores,
    onSelecionar: (PeriodoHistorico) -> Unit,
) {
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    val forma = RoundedCornerShape(RetomeRaios.SegmentoInterno)
    val rotulo =
        when (periodo) {
            PeriodoHistorico.DIA -> stringResource(R.string.historico_periodo_dia)
            PeriodoHistorico.SEMANA -> stringResource(R.string.historico_periodo_semana)
            PeriodoHistorico.MES -> stringResource(R.string.historico_periodo_mes)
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
                    role = Role.Tab,
                    onClick = { onSelecionar(periodo) },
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
