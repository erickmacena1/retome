package com.erickmacena.retome.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.erickmacena.retome.R
import com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeFormaDialogo
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

private const val ALFA_SCRIM_DIALOGO = 0.32f

@Composable
fun RetomeDialogo(
    titulo: String,
    corpo: String,
    onDismissRequest: () -> Unit,
    acoes: @Composable () -> Unit,
) {
    val cores = RetomeTheme.cores
    val visualizacao = LocalView.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties =
            DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
            ),
    ) {
        SideEffect {
            (visualizacao.parent as? DialogWindowProvider)?.window?.setDimAmount(0f)
        }
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = ALFA_SCRIM_DIALOGO))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ).padding(horizontal = RetomeDimensoes.MargemMinimaDialogo),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier =
                    Modifier
                        .widthIn(max = RetomeDimensoes.LarguraMaximaConteudo)
                        .fillMaxWidth()
                        .clip(RetomeFormaDialogo)
                        .background(cores.surface)
                        .border(RetomeDimensoes.BordaFina, cores.border, RetomeFormaDialogo)
                        .padding(RetomeDimensoes.PaddingDialogo),
                verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
            ) {
                Text(
                    text = titulo,
                    style = RetomeTipografia.tituloDialogo,
                    color = cores.text,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = corpo,
                    style = RetomeTipografia.corpoDialogo,
                    color = cores.textMuted,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = RetomeEspacamento.Pequeno),
                    horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    acoes()
                }
            }
        }
    }
}

@Composable
fun BotaoDialogo(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destrutivo: Boolean = false,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Botao)
    Button(
        onClick = onClick,
        shape = forma,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (destrutivo) cores.danger else cores.primary,
                contentColor = if (destrutivo) cores.onDanger else cores.onPrimary,
            ),
        contentPadding =
            androidx.compose.foundation.layout
                .PaddingValues(horizontal = RetomeEspacamento.Grande),
        modifier = modifier.heightIn(min = RetomeDimensoes.ToqueMinimo),
    ) {
        Text(
            text = texto,
            style = RetomeTipografia.botao,
        )
    }
}

@Composable
fun DialogoPassatempoIndisponivel(
    motivo: ProblemaDisponibilidade,
    onCancelar: () -> Unit,
    onEditar: () -> Unit,
) {
    val corpo =
        when (motivo) {
            ProblemaDisponibilidade.APP_INDISPONIVEL -> stringResource(R.string.dialogo_indisponivel_app)
            ProblemaDisponibilidade.ARQUIVO_INDISPONIVEL -> stringResource(R.string.dialogo_indisponivel_arquivo)
            ProblemaDisponibilidade.TIPO_NAO_ACEITO -> stringResource(R.string.dialogo_indisponivel_tipo)
        }
    RetomeDialogo(
        titulo = stringResource(R.string.dialogo_indisponivel_titulo),
        corpo = corpo,
        onDismissRequest = onCancelar,
    ) {
        RetomeBotaoTexto(texto = stringResource(R.string.acao_cancelar), onClick = onCancelar)
        BotaoDialogo(texto = stringResource(R.string.acao_editar), onClick = onEditar)
    }
}

@Composable
fun DialogoNaoFoiPossivelAbrir(
    onCancelar: () -> Unit,
    onEditar: () -> Unit,
) {
    RetomeDialogo(
        titulo = stringResource(R.string.dialogo_abrir_falha_titulo),
        corpo = stringResource(R.string.dialogo_abrir_falha_corpo),
        onDismissRequest = onCancelar,
    ) {
        RetomeBotaoTexto(texto = stringResource(R.string.acao_cancelar), onClick = onCancelar)
        BotaoDialogo(texto = stringResource(R.string.acao_editar), onClick = onEditar)
    }
}

@Composable
fun DialogoRemoverPassatempo(
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit,
) {
    RetomeDialogo(
        titulo = stringResource(R.string.dialogo_remover_titulo),
        corpo = stringResource(R.string.dialogo_remover_corpo),
        onDismissRequest = onCancelar,
    ) {
        RetomeBotaoTexto(texto = stringResource(R.string.acao_cancelar), onClick = onCancelar)
        BotaoDialogo(
            texto = stringResource(R.string.acao_remover),
            onClick = onConfirmar,
            destrutivo = true,
        )
    }
}

@Composable
fun DialogoConflitoPasta(
    onCancelar: () -> Unit,
    onSubstituir: () -> Unit,
) {
    RetomeDialogo(
        titulo = stringResource(R.string.dialogo_conflito_pasta_titulo),
        corpo = stringResource(R.string.dialogo_conflito_pasta_corpo),
        onDismissRequest = onCancelar,
    ) {
        RetomeBotaoTexto(texto = stringResource(R.string.acao_cancelar), onClick = onCancelar)
        BotaoDialogo(
            texto = stringResource(R.string.acao_substituir),
            onClick = onSubstituir,
            destrutivo = true,
        )
    }
}

@Composable
fun DialogoDescartarAlteracoes(
    onContinuarEditando: () -> Unit,
    onDescartar: () -> Unit,
) {
    RetomeDialogo(
        titulo = stringResource(R.string.dialogo_descartar_titulo),
        corpo = stringResource(R.string.dialogo_descartar_corpo),
        onDismissRequest = onContinuarEditando,
    ) {
        RetomeBotaoTexto(
            texto = stringResource(R.string.acao_continuar_editando),
            onClick = onContinuarEditando,
        )
        BotaoDialogo(
            texto = stringResource(R.string.acao_descartar),
            onClick = onDescartar,
            destrutivo = true,
        )
    }
}
