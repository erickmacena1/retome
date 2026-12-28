package com.erickmacena.retome.ui.inicio

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.erickmacena.retome.R
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.components.RetomeTopAppBar

@Composable
fun HistoricoEstruturalTela(
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetomeTelaBase(modifier = modifier) { _, _ ->
        Column(modifier = Modifier.fillMaxHeight().fillMaxWidth()) {
            RetomeTopAppBar(
                titulo = stringResource(R.string.historico_titulo),
                onVoltar = onVoltar,
            )
        }
    }
}

@Composable
fun TelaReservada(
    titulo: String,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetomeTelaBase(modifier = modifier) { _, _ ->
        Column(modifier = Modifier.fillMaxHeight().fillMaxWidth()) {
            RetomeTopAppBar(
                titulo = titulo,
                onVoltar = onVoltar,
            )
        }
    }
}
