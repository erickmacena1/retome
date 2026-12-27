package com.erickmacena.retome.ui.boasvindas

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.erickmacena.retome.R
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.ui.components.CacoIlustracao
import com.erickmacena.retome.ui.components.RetomeApoio
import com.erickmacena.retome.ui.components.RetomeBotaoIcone
import com.erickmacena.retome.ui.components.RetomeBotaoPrimario
import com.erickmacena.retome.ui.components.RetomeBotaoSecundario
import com.erickmacena.retome.ui.components.RetomeCartao
import com.erickmacena.retome.ui.components.RetomeChipStatus
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.navigation.OrigemBoasVindas
import com.erickmacena.retome.ui.theme.RetomeCores
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
fun BoasVindasTela(
    permissoes: EstadoPermissoes,
    reaberta: Boolean,
    onVoltar: (() -> Unit)?,
    onConcederAcesso: () -> Unit,
    onAtivarNotificacoes: () -> Unit,
    onPrincipal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    val tudoConcedido = permissoes.tudoConcedido
    val habilitado = permissoes.continuarHabilitado
    val titulo =
        stringResource(
            if (tudoConcedido) R.string.boas_vindas_tudo_pronto_titulo else R.string.boas_vindas_titulo,
        )
    val subtitulo =
        stringResource(
            if (tudoConcedido) R.string.boas_vindas_tudo_pronto_subtitulo else R.string.boas_vindas_subtitulo,
        )
    val rotuloPrincipal =
        when {
            reaberta -> stringResource(R.string.boas_vindas_concluir)
            habilitado -> stringResource(R.string.boas_vindas_comecar)
            else -> stringResource(R.string.boas_vindas_continuar)
        }
    RetomeTelaBase(modifier = modifier) { margem, _ ->
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            CabecalhoBoasVindas(
                margem = margem,
                onVoltar = onVoltar,
                cores = cores,
            )
            ConteudoBoasVindas(
                titulo = titulo,
                subtitulo = subtitulo,
                permissoes = permissoes,
                onConcederAcesso = onConcederAcesso,
                onAtivarNotificacoes = onAtivarNotificacoes,
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = margem)
                        .padding(top = RetomeEspacamento.Pequeno, bottom = RetomeEspacamento.Grande),
            )
            RodapeBoasVindas(
                margem = margem,
                habilitado = habilitado,
                rotuloPrincipal = rotuloPrincipal,
                onPrincipal = onPrincipal,
            )
        }
    }
}

@Composable
private fun ConteudoBoasVindas(
    titulo: String,
    subtitulo: String,
    permissoes: EstadoPermissoes,
    onConcederAcesso: () -> Unit,
    onAtivarNotificacoes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Grande),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
        ) {
            CacoIlustracao(tamanho = 96.dp)
            Text(
                text = titulo,
                style = RetomeTipografia.tituloTela,
                color = cores.text,
                textAlign = TextAlign.Center,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .semantics { heading() },
            )
            Text(
                text = subtitulo,
                style = RetomeTipografia.corpo,
                color = cores.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        CartoesPermissoesBoasVindas(
            permissoes = permissoes,
            onConcederAcesso = onConcederAcesso,
            onAtivarNotificacoes = onAtivarNotificacoes,
        )
        RetomeApoio(
            texto = stringResource(R.string.boas_vindas_rodape),
            modifier = Modifier.fillMaxWidth().padding(horizontal = RetomeEspacamento.Pequeno),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CartoesPermissoesBoasVindas(
    permissoes: EstadoPermissoes,
    onConcederAcesso: () -> Unit,
    onAtivarNotificacoes: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
    ) {
        CartaoPermissaoBoasVindas(
            titulo = stringResource(R.string.boas_vindas_acesso_titulo),
            descricao = stringResource(R.string.boas_vindas_acesso_descricao),
            status = permissoes.acessoUso,
            acaoTexto = stringResource(R.string.boas_vindas_acesso_acao),
            apoioNegado = stringResource(R.string.boas_vindas_acesso_negado_apoio),
            obrigatoria = true,
            onAcao = onConcederAcesso,
        )
        CartaoPermissaoBoasVindas(
            titulo = stringResource(R.string.boas_vindas_notificacoes_titulo),
            descricao = stringResource(R.string.boas_vindas_notificacoes_descricao),
            status = permissoes.notificacoes,
            acaoTexto = stringResource(R.string.boas_vindas_notificacoes_acao),
            apoioNegado = stringResource(R.string.boas_vindas_notificacoes_negadas_apoio),
            obrigatoria = false,
            onAcao = onAtivarNotificacoes,
        )
    }
}

@Composable
private fun RodapeBoasVindas(
    margem: androidx.compose.ui.unit.Dp,
    habilitado: Boolean,
    rotuloPrincipal: String,
    onPrincipal: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = margem)
                .padding(top = RetomeEspacamento.Pequeno, bottom = RetomeEspacamento.ExtraGrande),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
    ) {
        RetomeBotaoPrimario(
            texto = rotuloPrincipal,
            onClick = onPrincipal,
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth(),
        )
        if (!habilitado) {
            RetomeApoio(
                texto = stringResource(R.string.boas_vindas_ajuda_continuar),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite },
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CabecalhoBoasVindas(
    margem: androidx.compose.ui.unit.Dp,
    onVoltar: (() -> Unit)?,
    cores: RetomeCores,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = if (onVoltar != null) RetomeEspacamento.Pequeno else margem,
                    end = margem,
                    top = RetomeEspacamento.Medio,
                    bottom = RetomeEspacamento.Pequeno,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onVoltar != null) {
            RetomeBotaoIcone(
                icone = R.drawable.ic_arrow_back,
                descricao = stringResource(R.string.acao_voltar),
                onClick = onVoltar,
            )
            Spacer(modifier = Modifier.width(RetomeEspacamento.Xs))
        }
        Text(
            text = stringResource(R.string.app_name),
            style = RetomeTipografia.tituloTela,
            color = cores.text,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun CartaoPermissaoBoasVindas(
    titulo: String,
    descricao: String,
    status: StatusPermissao,
    acaoTexto: String,
    apoioNegado: String,
    obrigatoria: Boolean,
    onAcao: () -> Unit,
) {
    val cores = RetomeTheme.cores
    RetomeCartao(padding = RetomeEspacamento.Grande) {
        Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = titulo,
                    style = RetomeTipografia.tituloCartao,
                    color = cores.text,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                if (obrigatoria) {
                    Text(
                        text = stringResource(R.string.boas_vindas_obrigatoria),
                        style = RetomeTipografia.rotuloSecao,
                        color = cores.textMuted,
                    )
                }
            }
            Text(
                text = descricao,
                style = RetomeTipografia.corpo,
                color = cores.textMuted,
            )
            if (status == StatusPermissao.NEGADA) {
                RetomeApoio(
                    texto = apoioNegado,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = RetomeEspacamento.Xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RetomeChipStatus(status = status)
                if (status != StatusPermissao.CONCEDIDA) {
                    RetomeBotaoSecundario(
                        texto = acaoTexto,
                        onClick = onAcao,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }
    }
}

@Composable
fun BoasVindasRoute(
    origem: OrigemBoasVindas,
    gerenciadorPermissoes: GerenciadorPermissoes,
    aoConcluir: () -> Unit,
    aoVoltar: () -> Unit,
) {
    var permissoes by remember(gerenciadorPermissoes) { mutableStateOf(gerenciadorPermissoes.estadoAtual()) }
    val launcherNotificacoes =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
            gerenciadorPermissoes.registrarResultadoNotificacoes(concedida)
            permissoes = gerenciadorPermissoes.estadoAtual()
        }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissoes = gerenciadorPermissoes.estadoAtual()
    }
    val reaberta = origem != OrigemBoasVindas.PRIMEIRO_ACESSO
    BoasVindasTela(
        permissoes = permissoes,
        reaberta = reaberta,
        onVoltar = if (reaberta) aoVoltar else null,
        onConcederAcesso = {
            gerenciadorPermissoes.solicitarAcessoUso()
            permissoes = gerenciadorPermissoes.estadoAtual()
        },
        onAtivarNotificacoes = {
            if (permissoes.notificacoes == StatusPermissao.PENDENTE) {
                gerenciadorPermissoes.registrarSolicitacaoNotificacoes()
                launcherNotificacoes.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                gerenciadorPermissoes.solicitarNotificacoesNoSistema()
                permissoes = gerenciadorPermissoes.estadoAtual()
            }
        },
        onPrincipal = aoConcluir,
    )
}
