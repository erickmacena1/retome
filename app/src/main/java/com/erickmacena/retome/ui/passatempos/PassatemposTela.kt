package com.erickmacena.retome.ui.passatempos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.ui.components.DialogoRemoverPassatempo
import com.erickmacena.retome.ui.components.RetomeBotaoPrimario
import com.erickmacena.retome.ui.components.RetomeIndicadorCarregando
import com.erickmacena.retome.ui.components.RetomeMensagemInline
import com.erickmacena.retome.ui.components.RetomePainelErro
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.components.RetomeTopAppBar
import com.erickmacena.retome.ui.components.TipoMensagem
import com.erickmacena.retome.ui.pastimes.CartaoGerenciamentoPassatempo
import com.erickmacena.retome.ui.pastimes.ItemPastime
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
fun PassatemposTela(
    estado: PassatemposUiState,
    erroRemocao: Boolean,
    onEditar: (PastimeId) -> Unit,
    onRemoverConfirmado: (PastimeId) -> Unit,
    onAdicionar: () -> Unit,
    onTentarNovamente: () -> Unit,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var paraRemover by remember { mutableStateOf<ItemPastime?>(null) }
    RetomeTelaBase(modifier = modifier) { margem, _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            RetomeTopAppBar(
                titulo = stringResource(R.string.passatempos_titulo),
                onVoltar = onVoltar,
            )
            CorpoPassatempos(
                estado = estado,
                erroRemocao = erroRemocao,
                margem = margem,
                onEditar = onEditar,
                onRemover = { paraRemover = it },
                onAdicionar = onAdicionar,
                onTentarNovamente = onTentarNovamente,
                modifier = Modifier.weight(1f),
            )
        }
    }
    paraRemover?.let { item ->
        DialogoRemoverPassatempo(
            onCancelar = { paraRemover = null },
            onConfirmar = {
                paraRemover = null
                onRemoverConfirmado(item.pastime.id)
            },
        )
    }
}

@Composable
private fun CorpoPassatempos(
    estado: PassatemposUiState,
    erroRemocao: Boolean,
    margem: androidx.compose.ui.unit.Dp,
    onEditar: (PastimeId) -> Unit,
    onRemover: (ItemPastime) -> Unit,
    onAdicionar: () -> Unit,
    onTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (estado) {
        PassatemposUiState.Carregando -> {
            Box(
                modifier = modifier.fillMaxWidth().padding(horizontal = margem),
                contentAlignment = Alignment.Center,
            ) {
                RetomeIndicadorCarregando(texto = stringResource(R.string.passatempos_carregando))
            }
        }

        PassatemposUiState.ErroLeitura -> {
            Column(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = margem)
                        .padding(top = RetomeEspacamento.Pequeno, bottom = RetomeEspacamento.ExtraGrande),
            ) {
                RetomePainelErro(
                    titulo = stringResource(R.string.inicio_erro_titulo),
                    corpo = stringResource(R.string.inicio_erro_corpo),
                    acaoTexto = stringResource(R.string.acao_tentar_novamente),
                    onAcao = onTentarNovamente,
                )
            }
        }

        is PassatemposUiState.Carregado -> {
            if (estado.itens.isEmpty()) {
                EstadoVazio(onAdicionar = onAdicionar, margem = margem, modifier = modifier)
            } else {
                ListaPassatempos(
                    itens = estado.itens,
                    erroRemocao = erroRemocao,
                    margem = margem,
                    onEditar = onEditar,
                    onRemover = onRemover,
                    onAdicionar = onAdicionar,
                    modifier = modifier,
                )
            }
        }
    }
}

@Composable
private fun EstadoVazio(
    onAdicionar: () -> Unit,
    margem: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = margem),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.passatempos_vazio_titulo),
                style = RetomeTipografia.tituloTela,
                color = cores.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().semantics { heading() },
            )
            Text(
                text = stringResource(R.string.passatempos_vazio_corpo),
                style = RetomeTipografia.corpo,
                color = cores.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = RetomeEspacamento.Pequeno),
            )
        }
        RodapeAdicionar(
            margem = margem,
            onAdicionar = onAdicionar,
        )
    }
}

@Composable
private fun ListaPassatempos(
    itens: List<ItemPastime>,
    erroRemocao: Boolean,
    margem: androidx.compose.ui.unit.Dp,
    onEditar: (PastimeId) -> Unit,
    onRemover: (ItemPastime) -> Unit,
    onAdicionar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = margem)
                    .padding(top = RetomeEspacamento.Pequeno, bottom = RetomeEspacamento.Grande),
            verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
        ) {
            if (erroRemocao) {
                RetomeMensagemInline(
                    tipo = TipoMensagem.ERRO,
                    titulo = stringResource(R.string.form_remover_erro_titulo),
                    corpo = stringResource(R.string.form_remover_erro_corpo),
                )
            }
            itens.forEach { item ->
                CartaoGerenciamentoPassatempo(
                    item = item,
                    onEditar = { onEditar(item.pastime.id) },
                    onRemover = { onRemover(item) },
                )
            }
        }
        RodapeAdicionar(
            margem = margem,
            onAdicionar = onAdicionar,
        )
    }
}

@Composable
private fun RodapeAdicionar(
    margem: androidx.compose.ui.unit.Dp,
    onAdicionar: () -> Unit,
) {
    val cores = RetomeTheme.cores
    Column(modifier = Modifier.fillMaxWidth().background(cores.bg)) {
        HorizontalDivider(
            thickness = RetomeDimensoes.BordaFina,
            color = cores.border,
        )
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = margem)
                    .padding(vertical = RetomeEspacamento.Grande),
        ) {
            RetomeBotaoPrimario(
                texto = stringResource(R.string.adicionar_passatempo_titulo),
                onClick = onAdicionar,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
