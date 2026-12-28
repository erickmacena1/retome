package com.erickmacena.retome.ui.pastimes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.erickmacena.retome.R
import com.erickmacena.retome.ui.components.RetomeBotaoPrimario
import com.erickmacena.retome.ui.components.RetomeBotaoSecundario
import com.erickmacena.retome.ui.components.RetomeBotaoTexto
import com.erickmacena.retome.ui.components.RetomeMensagemInline
import com.erickmacena.retome.ui.components.TipoMensagem
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
internal fun CartaoSemArquivo(onEscolherArquivo: () -> Unit) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Campo)
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(forma)
                .background(cores.surface)
                .border(RetomeDimensoes.BordaFina, cores.border, forma)
                .padding(RetomeEspacamento.Grande),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_attach_file),
                contentDescription = null,
                tint = cores.textMuted,
                modifier = Modifier.size(RetomeDimensoes.Icone),
            )
            Text(
                text = stringResource(R.string.arquivo_nenhum),
                style = RetomeTipografia.tituloCartao,
                color = cores.text,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            RetomeBotaoTexto(
                texto = stringResource(R.string.acao_escolher_arquivo),
                onClick = onEscolherArquivo,
            )
        }
    }
}

@Composable
internal fun CartaoArquivoSelecionado(
    arquivo: ArquivoFormulario,
    onTrocar: () -> Unit,
    onDesvincular: () -> Unit,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Campo)
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(forma)
                .background(cores.surface)
                .border(RetomeDimensoes.BordaFina, cores.border, forma)
                .padding(RetomeEspacamento.Grande),
        verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_description),
                contentDescription = null,
                tint = cores.textMuted,
                modifier = Modifier.size(RetomeDimensoes.Icone),
            )
            Text(
                text = arquivo.fileName,
                style = RetomeTipografia.tituloCartao,
                color = cores.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RetomeBotaoTexto(
                texto = stringResource(R.string.acao_trocar_arquivo),
                onClick = onTrocar,
                cor = cores.accent,
                descricao = stringResource(R.string.trocar_arquivo_desc, arquivo.fileName),
            )
            RetomeBotaoTexto(
                texto = stringResource(R.string.acao_desvincular_arquivo),
                onClick = onDesvincular,
                cor = cores.accent,
                descricao = stringResource(R.string.desvincular_arquivo_desc, arquivo.fileName),
            )
        }
    }
}

@Composable
internal fun AcaoRemoverPassatempo(onClick: () -> Unit) {
    val cores = RetomeTheme.cores
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = RetomeDimensoes.ToqueMinimo)
                .clip(RoundedCornerShape(RetomeRaios.Botao))
                .clickable(role = Role.Button, onClick = onClick)
                .semantics(mergeDescendants = true) {}
                .padding(vertical = RetomeEspacamento.Pequeno),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_delete),
            contentDescription = null,
            tint = cores.danger,
            modifier = Modifier.size(RetomeDimensoes.Icone),
        )
        Text(
            text = stringResource(R.string.form_remover_passatempo),
            style = RetomeTipografia.botao,
            color = cores.danger,
        )
    }
}

@Composable
internal fun BarraAcoesFormulario(
    margem: androidx.compose.ui.unit.Dp,
    habilitarSalvar: Boolean,
    onCancelar: () -> Unit,
    onSalvar: () -> Unit,
) {
    val cores = RetomeTheme.cores
    Column(modifier = Modifier.fillMaxWidth().background(cores.bg)) {
        HorizontalDivider(
            thickness = RetomeDimensoes.BordaFina,
            color = cores.border,
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = margem)
                    .padding(vertical = RetomeEspacamento.Grande),
            horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RetomeBotaoSecundario(
                texto = stringResource(R.string.acao_cancelar),
                onClick = onCancelar,
                modifier = Modifier.weight(1f).heightIn(min = RetomeDimensoes.AlturaBotao),
            )
            RetomeBotaoPrimario(
                texto = stringResource(R.string.acao_salvar),
                onClick = onSalvar,
                enabled = habilitarSalvar,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun MensagensFormulario(estado: FormularioUiState) {
    if (estado.erroSalvacao) {
        RetomeMensagemInline(
            tipo = TipoMensagem.ERRO,
            titulo = stringResource(R.string.form_salvar_erro_titulo),
            corpo = stringResource(R.string.form_salvar_erro_corpo),
        )
    }
    if (estado.erroRemocao) {
        RetomeMensagemInline(
            tipo = TipoMensagem.ERRO,
            titulo = stringResource(R.string.form_remover_erro_titulo),
            corpo = stringResource(R.string.form_remover_erro_corpo),
        )
    }
}
