package com.erickmacena.retome.ui.inicio

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.ui.components.CacoIlustracao
import com.erickmacena.retome.ui.components.CacoSimbolo
import com.erickmacena.retome.ui.components.DialogoNaoFoiPossivelAbrir
import com.erickmacena.retome.ui.components.DialogoPassatempoIndisponivel
import com.erickmacena.retome.ui.components.RetomeBotaoPrimario
import com.erickmacena.retome.ui.components.RetomeBotaoTexto
import com.erickmacena.retome.ui.components.RetomeCartao
import com.erickmacena.retome.ui.components.RetomeIndicadorCarregando
import com.erickmacena.retome.ui.components.RetomePainelErro
import com.erickmacena.retome.ui.components.RetomeRotuloSecao
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.pastimes.CartaoPassatempoInicio
import com.erickmacena.retome.ui.pastimes.ItemPastime
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeFormaChip
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
fun InicioTela(
    estado: InicioUiState,
    onEditarPassatempos: () -> Unit,
    onAdicionarPassatempo: () -> Unit,
    onAbrirHistorico: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
    onConcederAcesso: () -> Unit,
    onEntenderPermissoes: () -> Unit,
    onAtivarNotificacoes: () -> Unit,
    onTentarNovamente: () -> Unit,
    onEditarPassatempo: (PastimeId) -> Unit,
    onIniciarSessao: (ItemPastime) -> Unit = {},
    falhaAbertura: ItemPastime? = null,
    onFecharFalhaAbertura: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var indisponivel by remember { mutableStateOf<ItemPastime?>(null) }
    val acessoConcedido =
        (estado as? InicioUiState.Conteudo)?.permissoes?.acessoUsoConcedido == true
    RetomeTelaBase(modifier = modifier) { margem, _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            val mostrarEditar = estado is InicioUiState.Conteudo && estado.itens.isNotEmpty()
            CabecalhoInicio(
                margem = margem,
                mostrarEditar = mostrarEditar,
                onEditar = onEditarPassatempos,
            )
            CorpoInicio(
                estado = estado,
                margem = margem,
                onAdicionarPassatempo = onAdicionarPassatempo,
                onAbrirHistorico = onAbrirHistorico,
                onAbrirConfiguracoes = onAbrirConfiguracoes,
                onConcederAcesso = onConcederAcesso,
                onEntenderPermissoes = onEntenderPermissoes,
                onAtivarNotificacoes = onAtivarNotificacoes,
                onTentarNovamente = onTentarNovamente,
                onTocarCartao = { item ->
                    if (!acessoConcedido) return@CorpoInicio
                    if (item.problema == null) {
                        onIniciarSessao(item)
                    } else {
                        indisponivel = item
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
    indisponivel?.let { item ->
        val motivo = item.problema
        if (motivo != null) {
            DialogoPassatempoIndisponivel(
                motivo = motivo,
                onCancelar = { indisponivel = null },
                onEditar = {
                    indisponivel = null
                    onEditarPassatempo(item.pastime.id)
                },
            )
        }
    }
    falhaAbertura?.let { item ->
        DialogoNaoFoiPossivelAbrir(
            onCancelar = onFecharFalhaAbertura,
            onEditar = {
                onFecharFalhaAbertura()
                onEditarPassatempo(item.pastime.id)
            },
        )
    }
}

@Composable
private fun CorpoInicio(
    estado: InicioUiState,
    margem: androidx.compose.ui.unit.Dp,
    onAdicionarPassatempo: () -> Unit,
    onAbrirHistorico: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
    onConcederAcesso: () -> Unit,
    onEntenderPermissoes: () -> Unit,
    onAtivarNotificacoes: () -> Unit,
    onTentarNovamente: () -> Unit,
    onTocarCartao: (ItemPastime) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (estado) {
        InicioUiState.Carregando -> {
            Box(
                modifier = modifier.fillMaxWidth().padding(horizontal = margem),
                contentAlignment = Alignment.Center,
            ) {
                RetomeIndicadorCarregando(texto = stringResource(R.string.inicio_carregando))
            }
        }

        InicioUiState.ErroLeitura -> {
            InicioErro(
                margem = margem,
                onTentarNovamente = onTentarNovamente,
                onAbrirHistorico = onAbrirHistorico,
                onAbrirConfiguracoes = onAbrirConfiguracoes,
                modifier = modifier,
            )
        }

        is InicioUiState.Conteudo -> {
            if (estado.itens.isEmpty()) {
                ConteudoVazio(
                    margem = margem,
                    onAdicionarPassatempo = onAdicionarPassatempo,
                    onAbrirHistorico = onAbrirHistorico,
                    onAbrirConfiguracoes = onAbrirConfiguracoes,
                    modifier = modifier,
                )
            } else {
                ConteudoLista(
                    estado = estado,
                    margem = margem,
                    onTocarCartao = onTocarCartao,
                    onConcederAcesso = onConcederAcesso,
                    onEntenderPermissoes = onEntenderPermissoes,
                    onAtivarNotificacoes = onAtivarNotificacoes,
                    onAbrirHistorico = onAbrirHistorico,
                    onAbrirConfiguracoes = onAbrirConfiguracoes,
                    modifier = modifier,
                )
            }
        }
    }
}

@Composable
private fun InicioErro(
    margem: androidx.compose.ui.unit.Dp,
    onTentarNovamente: () -> Unit,
    onAbrirHistorico: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = margem)
                .padding(bottom = RetomeEspacamento.ExtraGrande),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.ExtraGrande),
    ) {
        RetomePainelErro(
            titulo = stringResource(R.string.inicio_erro_titulo),
            corpo = stringResource(R.string.inicio_erro_corpo),
            acaoTexto = stringResource(R.string.acao_tentar_novamente),
            onAcao = onTentarNovamente,
        )
        CartaoAgrupado(
            onAbrirHistorico = onAbrirHistorico,
            onAbrirConfiguracoes = onAbrirConfiguracoes,
        )
    }
}

@Composable
private fun CabecalhoInicio(
    margem: androidx.compose.ui.unit.Dp,
    mostrarEditar: Boolean,
    onEditar: () -> Unit,
) {
    val cores = RetomeTheme.cores
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = margem)
                .padding(vertical = RetomeEspacamento.Grande),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CacoSimbolo(tamanho = 36.dp, escala = 1.5f)
        Spacer(modifier = Modifier.width(RetomeEspacamento.Pequeno))
        Text(
            text = stringResource(R.string.app_name),
            style = RetomeTipografia.tituloTela,
            color = cores.text,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (mostrarEditar) {
            RetomeBotaoTexto(
                texto = stringResource(R.string.acao_editar),
                onClick = onEditar,
                cor = cores.accent,
                descricao = stringResource(R.string.editar_passatempos),
            )
        }
    }
}

@Composable
private fun ConteudoVazio(
    margem: androidx.compose.ui.unit.Dp,
    onAdicionarPassatempo: () -> Unit,
    onAbrirHistorico: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = margem)
                .padding(top = RetomeEspacamento.Medio, bottom = RetomeEspacamento.ExtraGrande),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.ExtraGrande),
    ) {
        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val alturaMinima = maxHeight
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = alturaMinima)
                        .padding(vertical = RetomeEspacamento.Grande),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CacoIlustracao(tamanho = 128.dp)
                Spacer(modifier = Modifier.height(RetomeEspacamento.Grande))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
                ) {
                    Text(
                        text = stringResource(R.string.inicio_vazio_titulo),
                        style = RetomeTipografia.tituloTela,
                        color = cores.text,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().semantics { heading() },
                    )
                    Text(
                        text = stringResource(R.string.inicio_vazio_corpo),
                        style = RetomeTipografia.corpo,
                        color = cores.textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 320.dp),
                    )
                }
                Spacer(modifier = Modifier.height(RetomeEspacamento.Grande))
                RetomeBotaoPrimario(
                    texto = stringResource(R.string.adicionar_passatempo_titulo),
                    onClick = onAdicionarPassatempo,
                )
            }
        }
        CartaoAgrupado(
            onAbrirHistorico = onAbrirHistorico,
            onAbrirConfiguracoes = onAbrirConfiguracoes,
        )
    }
}

@Composable
private fun ConteudoLista(
    estado: InicioUiState.Conteudo,
    margem: androidx.compose.ui.unit.Dp,
    onTocarCartao: (ItemPastime) -> Unit,
    onConcederAcesso: () -> Unit,
    onEntenderPermissoes: () -> Unit,
    onAtivarNotificacoes: () -> Unit,
    onAbrirHistorico: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val acessoConcedido = estado.permissoes.acessoUsoConcedido
    val bloqueio = if (acessoConcedido) null else estado.permissoes.acessoUso
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = margem)
                .padding(top = RetomeEspacamento.Pequeno, bottom = RetomeEspacamento.ExtraGrande),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.ExtraGrande),
    ) {
        if (bloqueio != null) {
            PainelBloqueioAcessoUso(
                status = bloqueio,
                onConcederAcesso = onConcederAcesso,
                onEntenderPermissoes = onEntenderPermissoes,
            )
        } else if (!estado.permissoes.notificacoesConcedidas) {
            AvisoNotificacoes(onAtivar = onAtivarNotificacoes)
        }
        Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio)) {
            RetomeRotuloSecao(texto = stringResource(R.string.inicio_passatempos_rotulo))
            estado.itens.forEach { item ->
                CartaoPassatempoInicio(
                    item = item,
                    bloqueio = bloqueio,
                    onTocar = { onTocarCartao(item) },
                )
            }
        }
        CartaoAgrupado(
            onAbrirHistorico = onAbrirHistorico,
            onAbrirConfiguracoes = onAbrirConfiguracoes,
        )
    }
}

@Composable
private fun PainelBloqueioAcessoUso(
    status: StatusPermissao,
    onConcederAcesso: () -> Unit,
    onEntenderPermissoes: () -> Unit,
) {
    val cores = RetomeTheme.cores
    val pendente = status == StatusPermissao.PENDENTE
    val forma = RoundedCornerShape(RetomeRaios.Cartao)
    val corBorda = if (pendente) cores.warning else cores.danger
    val fundoChip = if (pendente) cores.warningTint else cores.dangerTint
    val corChip = if (pendente) cores.onWarningTint else cores.onDangerTint
    val iconeChip = if (pendente) R.drawable.ic_warning else R.drawable.ic_error
    val textoChip =
        stringResource(
            if (pendente) R.string.inicio_bloqueio_pendente else R.string.inicio_bloqueio_negado,
        )
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(forma)
                .background(cores.surface)
                .border(RetomeDimensoes.BordaContorno, corBorda, forma)
                .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio)) {
            ChipBloqueio(
                texto = textoChip,
                icone = iconeChip,
                fundo = fundoChip,
                conteudo = corChip,
            )
            Text(
                text = stringResource(R.string.inicio_bloqueio_corpo),
                style = RetomeTipografia.corpoSecundario,
                color = cores.textMuted,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = RetomeEspacamento.Xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
        ) {
            RetomeBotaoPrimario(
                texto = stringResource(R.string.inicio_conceder_acesso),
                onClick = onConcederAcesso,
                modifier = Modifier.fillMaxWidth(),
            )
            RetomeBotaoTexto(
                texto = stringResource(R.string.inicio_entender_permissoes),
                onClick = onEntenderPermissoes,
                alinhamento = Alignment.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ChipBloqueio(
    texto: String,
    @DrawableRes icone: Int,
    fundo: androidx.compose.ui.graphics.Color,
    conteudo: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier =
            Modifier
                .heightIn(min = RetomeDimensoes.AlturaChipMin)
                .clip(RetomeFormaChip)
                .background(fundo)
                .padding(horizontal = RetomeEspacamento.Medio, vertical = RetomeEspacamento.Xs),
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icone),
            contentDescription = null,
            tint = conteudo,
            modifier = Modifier.size(RetomeDimensoes.IconePequeno),
        )
        Text(
            text = texto,
            style = RetomeTipografia.rotuloStatus,
            color = conteudo,
        )
    }
}

@Composable
private fun AvisoNotificacoes(onAtivar: () -> Unit) {
    val cores = RetomeTheme.cores
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RetomeRaios.Botao))
                .background(cores.warningTint)
                .padding(
                    start = RetomeEspacamento.Medio,
                    end = RetomeEspacamento.Xs,
                    top = RetomeEspacamento.Pequeno,
                    bottom = RetomeEspacamento.Pequeno,
                ),
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_notifications_off),
            contentDescription = null,
            tint = cores.onWarningTint,
            modifier = Modifier.size(RetomeDimensoes.IconeAviso),
        )
        Text(
            text = stringResource(R.string.inicio_aviso_notificacoes),
            style = RetomeTipografia.corpoSecundario,
            color = cores.onWarningTint,
            modifier = Modifier.weight(1f),
        )
        RetomeBotaoTexto(
            texto = stringResource(R.string.acao_ativar),
            onClick = onAtivar,
            cor = cores.onWarningTint,
        )
    }
}

@Composable
private fun CartaoAgrupado(
    onAbrirHistorico: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    RetomeCartao(modifier = modifier, padding = 0.dp) {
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
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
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
                style = RetomeTipografia.tituloItemLista.copy(fontWeight = FontWeight.SemiBold),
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
