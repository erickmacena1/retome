package com.erickmacena.retome.ui.inicio

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.erickmacena.retome.ui.components.RetomeTelaBase
import com.erickmacena.retome.ui.components.RetomeTopAppBar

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
