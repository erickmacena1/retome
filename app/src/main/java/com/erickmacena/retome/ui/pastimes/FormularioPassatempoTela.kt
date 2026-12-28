package com.erickmacena.retome.ui.pastimes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.erickmacena.retome.R
import com.erickmacena.retome.domain.pastime.PastimeRules
import com.erickmacena.retome.platform.pacote.PastimeIcon
import com.erickmacena.retome.ui.components.DialogoDescartarAlteracoes
import com.erickmacena.retome.ui.components.DialogoRemoverPassatempo
import com.erickmacena.retome.ui.components.RetomeIndicadorCarregando
import com.erickmacena.retome.ui.components.RetomeMensagemInline
import com.erickmacena.retome.ui.components.RetomePainelErro
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.components.RetomeTopAppBar
import com.erickmacena.retome.ui.components.TipoMensagem
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
fun FormularioPassatempoTela(
    estado: FormularioUiState,
    onSolicitarSaida: () -> Boolean,
    onConfirmarDescarte: () -> Unit,
    onSelecionarApp: () -> Unit,
    onNomeChange: (String) -> Unit,
    onEscolherArquivo: () -> Unit,
    onDesvincularArquivo: () -> Unit,
    onSalvar: () -> Unit,
    onRemover: () -> Unit,
    onTentarNovamenteCarregar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var mostrarDescarte by remember { mutableStateOf(false) }
    var mostrarRemover by remember { mutableStateOf(false) }
    val tentarSair = { if (onSolicitarSaida()) mostrarDescarte = true }
    BackHandler(enabled = !estado.finalizado) { tentarSair() }
    RetomeTelaBase(modifier = modifier) { margem, _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            val titulo =
                stringResource(
                    if (estado.modo == ModoFormulario.EDITAR) {
                        R.string.editar_passatempo_titulo
                    } else {
                        R.string.adicionar_passatempo_titulo
                    },
                )
            RetomeTopAppBar(titulo = titulo, onVoltar = tentarSair)
            CorpoFormulario(
                estado = estado,
                margem = margem,
                onSelecionarApp = onSelecionarApp,
                onNomeChange = onNomeChange,
                onEscolherArquivo = onEscolherArquivo,
                onDesvincularArquivo = onDesvincularArquivo,
                onSalvar = onSalvar,
                onCancelar = tentarSair,
                onRemover = { mostrarRemover = true },
                onTentarNovamenteCarregar = onTentarNovamenteCarregar,
                modifier = Modifier.weight(1f),
            )
        }
    }
    if (mostrarDescarte) {
        DialogoDescartarAlteracoes(
            onContinuarEditando = { mostrarDescarte = false },
            onDescartar = {
                mostrarDescarte = false
                onConfirmarDescarte()
            },
        )
    }
    if (mostrarRemover) {
        DialogoRemoverPassatempo(
            onCancelar = { mostrarRemover = false },
            onConfirmar = {
                mostrarRemover = false
                onRemover()
            },
        )
    }
}

@Composable
private fun CorpoFormulario(
    estado: FormularioUiState,
    margem: androidx.compose.ui.unit.Dp,
    onSelecionarApp: () -> Unit,
    onNomeChange: (String) -> Unit,
    onEscolherArquivo: () -> Unit,
    onDesvincularArquivo: () -> Unit,
    onSalvar: () -> Unit,
    onCancelar: () -> Unit,
    onRemover: () -> Unit,
    onTentarNovamenteCarregar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        estado.carregando -> {
            Box(
                modifier = modifier.fillMaxWidth().padding(horizontal = margem),
                contentAlignment = Alignment.Center,
            ) {
                RetomeIndicadorCarregando(texto = stringResource(R.string.form_carregando))
            }
        }

        estado.erroLeitura -> {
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
                    onAcao = onTentarNovamenteCarregar,
                )
            }
        }

        else -> {
            ConteudoFormulario(
                estado = estado,
                margem = margem,
                onSelecionarApp = onSelecionarApp,
                onNomeChange = onNomeChange,
                onEscolherArquivo = onEscolherArquivo,
                onDesvincularArquivo = onDesvincularArquivo,
                onSalvar = onSalvar,
                onCancelar = onCancelar,
                onRemover = onRemover,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun ConteudoFormulario(
    estado: FormularioUiState,
    margem: androidx.compose.ui.unit.Dp,
    onSelecionarApp: () -> Unit,
    onNomeChange: (String) -> Unit,
    onEscolherArquivo: () -> Unit,
    onDesvincularArquivo: () -> Unit,
    onSalvar: () -> Unit,
    onCancelar: () -> Unit,
    onRemover: () -> Unit,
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
                    .padding(top = RetomeEspacamento.Medio, bottom = RetomeEspacamento.ExtraGrande),
            verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.ExtraGrande),
        ) {
            SecaoAplicativo(app = estado.app, onSelecionarApp = onSelecionarApp)
            SecaoNome(estado = estado, onNomeChange = onNomeChange)
            SecaoArquivo(
                estado = estado,
                onEscolherArquivo = onEscolherArquivo,
                onDesvincularArquivo = onDesvincularArquivo,
            )
            MensagensFormulario(estado = estado)
            if (estado.modo == ModoFormulario.EDITAR) {
                AcaoRemoverPassatempo(onClick = onRemover)
            }
        }
        BarraAcoesFormulario(
            margem = margem,
            habilitarSalvar = !estado.bloqueiaSalvar,
            onCancelar = onCancelar,
            onSalvar = onSalvar,
        )
    }
}

@Composable
private fun RotuloSecaoFormulario(
    titulo: String,
    etiqueta: String,
) {
    val cores = RetomeTheme.cores
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = titulo,
            style = RetomeTipografia.rotuloStatus,
            color = cores.textMuted,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = etiqueta,
            style = RetomeTipografia.rotuloSecao,
            color = cores.textMuted,
        )
    }
}

@Composable
private fun SecaoAplicativo(
    app: AppSelecionado?,
    onSelecionarApp: () -> Unit,
) {
    val cores = RetomeTheme.cores
    Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno)) {
        RotuloSecaoFormulario(
            titulo = stringResource(R.string.secao_aplicativo),
            etiqueta = stringResource(R.string.etiqueta_obrigatorio),
        )
        CartaoSelecaoApp(app = app, onClick = onSelecionarApp)
        if (app == null) {
            Text(
                text = stringResource(R.string.form_app_apoio),
                style = RetomeTipografia.subtituloLista,
                color = cores.textMuted,
                modifier = Modifier.padding(start = RetomeEspacamento.Xs),
            )
        } else if (!app.disponivel) {
            RetomeMensagemInline(
                tipo = TipoMensagem.ERRO,
                titulo = stringResource(R.string.app_indisponivel_titulo),
                corpo = stringResource(R.string.app_indisponivel_corpo),
            )
        }
    }
}

@Composable
private fun CartaoSelecaoApp(
    app: AppSelecionado?,
    onClick: () -> Unit,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Campo)
    val descricao = app?.rotulo ?: stringResource(R.string.escolher_app_titulo)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clip(forma)
                .background(cores.surface)
                .border(RetomeDimensoes.BordaFina, cores.border, forma)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics(mergeDescendants = true) { contentDescription = descricao }
                .padding(horizontal = RetomeEspacamento.Grande, vertical = RetomeEspacamento.Medio),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Medio),
    ) {
        RetomeIconeApp(icone = app?.icone ?: PastimeIcon.Fallback, tamanho = 40.dp)
        Text(
            text = app?.rotulo ?: stringResource(R.string.escolher_app_titulo),
            style = RetomeTipografia.tituloCartao,
            color = cores.text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = cores.textMuted,
            modifier = Modifier.size(RetomeDimensoes.Icone),
        )
    }
}

@Composable
private fun SecaoNome(
    estado: FormularioUiState,
    onNomeChange: (String) -> Unit,
) {
    Column {
        RotuloSecaoFormulario(
            titulo = stringResource(R.string.secao_nome),
            etiqueta = stringResource(R.string.etiqueta_opcional),
        )
        Spacer(modifier = Modifier.height(RetomeEspacamento.Pequeno))
        CampoNome(texto = estado.nome.texto, onTextoChange = onNomeChange)
        Spacer(modifier = Modifier.height(RetomeEspacamento.Xs))
        ApoioNome(nome = estado.nome.texto)
    }
}

@Composable
private fun CampoNome(
    texto: String,
    onTextoChange: (String) -> Unit,
) {
    val cores = RetomeTheme.cores
    val forma = RoundedCornerShape(RetomeRaios.Campo)
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    val focoManager = LocalFocusManager.current
    val descricao = stringResource(R.string.secao_nome)
    BasicTextField(
        value = texto,
        onValueChange = onTextoChange,
        singleLine = true,
        textStyle = RetomeTipografia.corpo.copy(color = cores.text),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focoManager.clearFocus() }),
        cursorBrush = SolidColor(cores.accent),
        interactionSource = fonte,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = RetomeDimensoes.AlturaCampo)
                .clip(forma)
                .background(cores.surface)
                .border(
                    width = if (focado) RetomeDimensoes.BordaFoco else RetomeDimensoes.BordaContorno,
                    color = if (focado) cores.accent else cores.outline,
                    shape = forma,
                ).padding(horizontal = RetomeEspacamento.Grande, vertical = 14.dp)
                .semantics { contentDescription = descricao },
    )
}

@Composable
private fun ApoioNome(nome: String) {
    val cores = RetomeTheme.cores
    val normalizado = PastimeRules.normalizarNome(nome)
    val contador = normalizado.codePointCount(0, normalizado.length)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = stringResource(R.string.nome_apoio),
            style = RetomeTipografia.subtituloLista,
            color = cores.textMuted,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.nome_contador, contador),
            style = RetomeTipografia.subtituloLista,
            color = cores.textMuted,
        )
    }
}

@Composable
private fun SecaoArquivo(
    estado: FormularioUiState,
    onEscolherArquivo: () -> Unit,
    onDesvincularArquivo: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RetomeEspacamento.Pequeno)) {
        RotuloSecaoFormulario(
            titulo = stringResource(R.string.secao_arquivo),
            etiqueta = stringResource(R.string.etiqueta_opcional),
        )
        val arquivo = estado.arquivo
        if (arquivo == null) {
            CartaoSemArquivo(onEscolherArquivo = onEscolherArquivo)
        } else {
            CartaoArquivoSelecionado(
                arquivo = arquivo,
                onTrocar = onEscolherArquivo,
                onDesvincular = onDesvincularArquivo,
            )
        }
        MensagemArquivo(estado = estado)
    }
}

@Composable
private fun MensagemArquivo(estado: FormularioUiState) {
    when (estado.erroArquivo) {
        ErroArquivo.TIPO_NAO_ACEITO ->
            RetomeMensagemInline(
                tipo = TipoMensagem.ERRO,
                titulo = stringResource(R.string.erro_tipo_nao_aceito_titulo),
                corpo = stringResource(R.string.erro_tipo_nao_aceito_corpo),
            )

        ErroArquivo.SEM_PERMISSAO ->
            RetomeMensagemInline(
                tipo = TipoMensagem.ERRO,
                titulo = stringResource(R.string.erro_sem_permissao_titulo),
                corpo = stringResource(R.string.erro_sem_permissao_corpo),
            )

        ErroArquivo.ARQUIVO_INDISPONIVEL ->
            RetomeMensagemInline(
                tipo = TipoMensagem.ERRO,
                titulo = stringResource(R.string.erro_arquivo_indisponivel_titulo),
                corpo = stringResource(R.string.erro_arquivo_indisponivel_corpo),
            )

        null -> {
            if (estado.avisoArquivo == AvisoArquivo.TIPO_DESCONHECIDO) {
                RetomeMensagemInline(
                    tipo = TipoMensagem.AVISO,
                    titulo = stringResource(R.string.aviso_tipo_desconhecido_titulo),
                    corpo = stringResource(R.string.aviso_tipo_desconhecido_corpo),
                )
            }
        }
    }
}
