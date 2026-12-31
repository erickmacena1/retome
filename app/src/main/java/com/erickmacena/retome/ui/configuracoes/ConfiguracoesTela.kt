package com.erickmacena.retome.ui.configuracoes

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.erickmacena.retome.R
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.domain.configuracoes.Aparencia
import com.erickmacena.retome.domain.configuracoes.RegrasIntervalo
import com.erickmacena.retome.domain.configuracoes.ResultadoIntervalo
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.ui.components.DialogoConflitoPasta
import com.erickmacena.retome.ui.components.RetomeBotaoIcone
import com.erickmacena.retome.ui.components.RetomeBotaoSecundario
import com.erickmacena.retome.ui.components.RetomeBotaoTexto
import com.erickmacena.retome.ui.components.RetomeCartao
import com.erickmacena.retome.ui.components.RetomeMensagemInline
import com.erickmacena.retome.ui.components.RetomeRotuloSecao
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.components.RetomeTopAppBar
import com.erickmacena.retome.ui.components.TipoMensagem
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

private const val MAX_DIGITOS_INTERVALO = 4

@Composable
fun ConfiguracoesTela(
    intervaloMinutos: Int,
    permissoes: EstadoPermissoes,
    onSalvarIntervalo: (Int) -> Unit,
    onAcaoAcessoUso: () -> Unit,
    onAcaoNotificacoes: () -> Unit,
    onEntenderPermissoes: () -> Unit,
    onVoltar: () -> Unit,
    aparencia: Aparencia = Aparencia.PADRAO,
    onSelecionarAparencia: (Aparencia) -> Unit = {},
    pastaCsvRotulo: String? = null,
    conflitoPasta: Boolean = false,
    erroTrocaPasta: Boolean = false,
    onEscolherPasta: () -> Unit = {},
    onCancelarConflito: () -> Unit = {},
    onSubstituirPasta: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val edicao = remember { EdicaoIntervalo(intervaloMinutos) }
    LaunchedEffect(intervaloMinutos) {
        edicao.sincronizar(intervaloMinutos)
    }
    RetomeTelaBase(modifier = modifier) { margem, _ ->
        Column(modifier = Modifier.fillMaxHeight().fillMaxWidth()) {
            RetomeTopAppBar(
                titulo = stringResource(R.string.configuracoes_titulo),
                onVoltar = onVoltar,
            )
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = margem)
                        .padding(top = RetomeEspacamento.Pequeno, bottom = RetomeEspacamento.Maximo),
                verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.ExtraGrande),
            ) {
                SecaoSessao(
                    intervaloMinutos = intervaloMinutos,
                    texto = edicao.texto,
                    erro = edicao.erro,
                    onTextoChange = edicao::aoMudarTexto,
                    onFocoChange = { focado ->
                        val validado = edicao.aoMudarFoco(focado)
                        if (validado != null && validado != intervaloMinutos) {
                            onSalvarIntervalo(validado)
                        }
                    },
                    onAlterarValor = { novoValor ->
                        edicao.alterar(novoValor)
                        if (novoValor != intervaloMinutos) {
                            onSalvarIntervalo(novoValor)
                        }
                    },
                )
                SecaoAparencia(aparencia, onSelecionarAparencia)
                SecaoArmazenamento(
                    rotulo = pastaCsvRotulo,
                    erroTroca = erroTrocaPasta,
                    onEscolherPasta = onEscolherPasta,
                )
                SecaoPermissoes(
                    permissoes = permissoes,
                    onAcaoAcessoUso = onAcaoAcessoUso,
                    onAcaoNotificacoes = onAcaoNotificacoes,
                    onEntenderPermissoes = onEntenderPermissoes,
                )
            }
        }
    }
    if (conflitoPasta) {
        DialogoConflitoPasta(
            onCancelar = onCancelarConflito,
            onSubstituir = onSubstituirPasta,
        )
    }
}

@Composable
private fun SecaoArmazenamento(
    rotulo: String?,
    erroTroca: Boolean,
    onEscolherPasta: () -> Unit,
) {
    val cores = RetomeTheme.cores
    Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno)) {
        RetomeRotuloSecao(texto = stringResource(R.string.configuracoes_secao_armazenamento))
        RetomeCartao(padding = 20.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs)) {
                Text(
                    text = stringResource(R.string.configuracoes_pasta_titulo),
                    style = RetomeTipografia.tituloCartao,
                    color = cores.text,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = rotulo ?: stringResource(R.string.configuracoes_pasta_interno),
                    style = RetomeTipografia.corpo,
                    color = cores.text,
                )
                Text(
                    text = stringResource(R.string.configuracoes_pasta_legenda),
                    style = RetomeTipografia.subtituloLista,
                    color = cores.textMuted,
                )
                RetomeBotaoSecundario(
                    texto =
                        stringResource(
                            if (rotulo == null) {
                                R.string.configuracoes_pasta_escolher
                            } else {
                                R.string.configuracoes_pasta_alterar
                            },
                        ),
                    onClick = onEscolherPasta,
                    modifier = Modifier.padding(top = RetomeEspacamento.Pequeno),
                )
            }
        }
        if (erroTroca) {
            RetomeMensagemInline(
                tipo = TipoMensagem.ERRO,
                titulo = stringResource(R.string.configuracoes_pasta_erro_titulo),
                corpo = stringResource(R.string.configuracoes_pasta_erro_corpo),
            )
        }
    }
}

private class EdicaoIntervalo(
    intervaloInicial: Int,
) {
    var texto by mutableStateOf(intervaloInicial.toString())
    var erro by mutableStateOf(false)
    private var focado by mutableStateOf(false)

    fun aoMudarTexto(novo: String) {
        if (novo.length <= MAX_DIGITOS_INTERVALO && novo.all { it.isDigit() }) texto = novo
    }

    fun aoMudarFoco(focadoAgora: Boolean): Int? {
        val eraFocado = focado
        focado = focadoAgora
        return if (eraFocado && !focadoAgora) aplicar() else null
    }

    fun alterar(novoValor: Int) {
        erro = false
        texto = novoValor.toString()
    }

    fun sincronizar(intervaloMinutos: Int) {
        if (!focado) texto = intervaloMinutos.toString()
    }

    private fun aplicar(): Int? =
        when (val resultado = RegrasIntervalo.validar(texto)) {
            is ResultadoIntervalo.Valido -> {
                erro = false
                texto = resultado.valor.toString()
                resultado.valor
            }

            ResultadoIntervalo.Invalido -> {
                erro = true
                null
            }
        }
}

@Composable
private fun SecaoSessao(
    intervaloMinutos: Int,
    texto: String,
    erro: Boolean,
    onTextoChange: (String) -> Unit,
    onFocoChange: (Boolean) -> Unit,
    onAlterarValor: (Int) -> Unit,
) {
    val cores = RetomeTheme.cores
    Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno)) {
        RetomeRotuloSecao(texto = stringResource(R.string.configuracoes_secao_sessao))
        RetomeCartao(padding = 20.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio)) {
                Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs)) {
                    Text(
                        text = stringResource(R.string.configuracoes_intervalo_titulo),
                        style = RetomeTipografia.tituloCartao,
                        color = cores.text,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = stringResource(R.string.configuracoes_intervalo_descricao),
                        style = RetomeTipografia.corpo,
                        color = cores.textMuted,
                    )
                }
                CampoComPassos(
                    intervaloMinutos = intervaloMinutos,
                    texto = texto,
                    onTextoChange = onTextoChange,
                    onFocoChange = onFocoChange,
                    onAlterarValor = onAlterarValor,
                )
                if (erro) {
                    ErroIntervalo()
                }
            }
        }
    }
}

@Composable
private fun CampoComPassos(
    intervaloMinutos: Int,
    texto: String,
    onTextoChange: (String) -> Unit,
    onFocoChange: (Boolean) -> Unit,
    onAlterarValor: (Int) -> Unit,
) {
    val focoManager = LocalFocusManager.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = RetomeEspacamento.Xs),
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RetomeBotaoIcone(
            icone = R.drawable.ic_remove,
            descricao = stringResource(R.string.configuracoes_intervalo_diminuir),
            onClick = {
                val base = valorValido(texto) ?: intervaloMinutos
                onAlterarValor(RegrasIntervalo.diminuir(base))
            },
            forma = RoundedCornerShape(RetomeRaios.Campo),
            comBorda = true,
            enabled = intervaloMinutos > RegrasIntervalo.MINIMO,
        )
        CampoIntervalo(
            texto = texto,
            onTextoChange = onTextoChange,
            onFocusChange = onFocoChange,
            onConcluirEdicao = { focoManager.clearFocus() },
            modifier = Modifier.weight(1f),
        )
        RetomeBotaoIcone(
            icone = R.drawable.ic_add,
            descricao = stringResource(R.string.configuracoes_intervalo_aumentar),
            onClick = {
                val base = valorValido(texto) ?: intervaloMinutos
                onAlterarValor(RegrasIntervalo.incrementar(base))
            },
            forma = RoundedCornerShape(RetomeRaios.Campo),
            comBorda = true,
            enabled = intervaloMinutos < RegrasIntervalo.MAXIMO,
        )
    }
}

@Composable
private fun ErroIntervalo() {
    val cores = RetomeTheme.cores
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Assertive },
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_error),
            contentDescription = null,
            tint = cores.danger,
            modifier = Modifier.size(RetomeDimensoes.IconePequeno),
        )
        Text(
            text = stringResource(R.string.configuracoes_intervalo_erro),
            style = RetomeTipografia.rotuloStatus,
            color = cores.danger,
        )
    }
}

@Composable
private fun SecaoPermissoes(
    permissoes: EstadoPermissoes,
    onAcaoAcessoUso: () -> Unit,
    onAcaoNotificacoes: () -> Unit,
    onEntenderPermissoes: () -> Unit,
) {
    val cores = RetomeTheme.cores
    Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno)) {
        RetomeRotuloSecao(texto = stringResource(R.string.configuracoes_secao_permissoes))
        RetomeCartao(padding = 0.dp) {
            LinhaAcessoUsoConfiguracoes(
                status = permissoes.acessoUso,
                onAcao = onAcaoAcessoUso,
            )
            HorizontalDivider(
                thickness = RetomeDimensoes.BordaFina,
                color = cores.border,
            )
            LinhaNotificacoesConfiguracoes(
                status = permissoes.notificacoes,
                onAcao = onAcaoNotificacoes,
            )
        }
        RetomeBotaoTexto(
            texto = stringResource(R.string.configuracoes_entender_permissoes),
            onClick = onEntenderPermissoes,
            alinhamento = Alignment.Center,
            modifier = Modifier.fillMaxWidth().padding(top = RetomeEspacamento.Xs),
        )
    }
}

@Composable
private fun LinhaAcessoUsoConfiguracoes(
    status: StatusPermissao,
    onAcao: () -> Unit,
) {
    LinhaPermissaoConfiguracoes(
        titulo = stringResource(R.string.configuracoes_acesso_titulo),
        descricao = stringResource(R.string.configuracoes_acesso_descricao),
        status = status,
        apoio =
            if (status == StatusPermissao.CONCEDIDA) {
                null
            } else {
                stringResource(R.string.configuracoes_acesso_apoio)
            },
        rotuloAcao =
            if (status == StatusPermissao.CONCEDIDA) {
                stringResource(R.string.configuracoes_acao_gerenciar)
            } else {
                stringResource(R.string.configuracoes_acao_conceder)
            },
        onAcao = onAcao,
    )
}

@Composable
private fun LinhaNotificacoesConfiguracoes(
    status: StatusPermissao,
    onAcao: () -> Unit,
) {
    LinhaPermissaoConfiguracoes(
        titulo = stringResource(R.string.configuracoes_notificacoes_titulo),
        descricao = stringResource(R.string.configuracoes_notificacoes_descricao),
        status = status,
        apoio =
            if (status == StatusPermissao.NEGADA) {
                stringResource(R.string.configuracoes_notificacoes_apoio)
            } else {
                null
            },
        rotuloAcao =
            if (status == StatusPermissao.CONCEDIDA) {
                stringResource(R.string.configuracoes_acao_gerenciar)
            } else {
                stringResource(R.string.configuracoes_acao_ativar)
            },
        onAcao = onAcao,
    )
}

private fun valorValido(texto: String): Int? = (RegrasIntervalo.validar(texto) as? ResultadoIntervalo.Valido)?.valor

@Composable
fun ConfiguracoesRoute(
    intervaloMinutos: Int,
    gerenciadorPermissoes: GerenciadorPermissoes,
    onSalvarIntervalo: (Int) -> Unit,
    onEntenderPermissoes: () -> Unit,
    onVoltar: () -> Unit,
    aparencia: Aparencia = Aparencia.PADRAO,
    onSelecionarAparencia: (Aparencia) -> Unit = {},
    estadoPasta: PastaCsvUiState = PastaCsvUiState(),
    onEscolherPasta: () -> Unit = {},
    onCancelarConflito: () -> Unit = {},
    onSubstituirPasta: () -> Unit = {},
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
    ConfiguracoesTela(
        intervaloMinutos = intervaloMinutos,
        permissoes = permissoes,
        onSalvarIntervalo = onSalvarIntervalo,
        onAcaoAcessoUso = {
            gerenciadorPermissoes.solicitarAcessoUso()
            permissoes = gerenciadorPermissoes.estadoAtual()
        },
        onAcaoNotificacoes = {
            if (permissoes.notificacoes == StatusPermissao.PENDENTE) {
                gerenciadorPermissoes.registrarSolicitacaoNotificacoes()
                launcherNotificacoes.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                gerenciadorPermissoes.solicitarNotificacoesNoSistema()
                permissoes = gerenciadorPermissoes.estadoAtual()
            }
        },
        onEntenderPermissoes = onEntenderPermissoes,
        onVoltar = onVoltar,
        aparencia = aparencia,
        onSelecionarAparencia = onSelecionarAparencia,
        pastaCsvRotulo = estadoPasta.rotulo,
        conflitoPasta = estadoPasta.conflito,
        erroTrocaPasta = estadoPasta.erro,
        onEscolherPasta = onEscolherPasta,
        onCancelarConflito = onCancelarConflito,
        onSubstituirPasta = onSubstituirPasta,
    )
}
