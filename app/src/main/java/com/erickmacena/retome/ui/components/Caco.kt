package com.erickmacena.retome.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.erickmacena.retome.R
import com.erickmacena.retome.ui.theme.RetomeTheme

@Composable
fun CacoIlustracao(
    tamanho: Dp,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    Image(
        painter = painterResource(R.drawable.caco_ilustracao),
        contentDescription = null,
        colorFilter = ColorFilter.tint(cores.text),
        modifier = modifier.size(tamanho),
    )
}

@Composable
fun CacoSimbolo(
    tamanho: Dp,
    escala: Float,
    modifier: Modifier = Modifier,
) {
    val cores = RetomeTheme.cores
    Icon(
        painter = painterResource(R.drawable.ic_launcher_foreground),
        contentDescription = null,
        tint = cores.text,
        modifier =
            modifier
                .size(tamanho)
                .graphicsLayer(
                    scaleX = escala,
                    scaleY = escala,
                ),
    )
}
