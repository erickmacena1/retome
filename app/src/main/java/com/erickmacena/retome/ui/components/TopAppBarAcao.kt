package com.erickmacena.retome.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.erickmacena.retome.ui.theme.RetomeDimensoes
import com.erickmacena.retome.ui.theme.RetomeEspacamento
import com.erickmacena.retome.ui.theme.RetomeRaios
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

@Composable
internal fun RetomeAcaoTopAppBar(
    texto: String,
    @DrawableRes icone: Int?,
    habilitada: Boolean,
    onClick: () -> Unit,
) {
    val cores = RetomeTheme.cores
    val fonte = remember { MutableInteractionSource() }
    val focado by fonte.collectIsFocusedAsState()
    val forma = RoundedCornerShape(RetomeRaios.Botao)
    Row(
        modifier =
            Modifier
                .heightIn(min = RetomeDimensoes.ToqueMinimo)
                .clip(forma)
                .then(if (focado) Modifier.border(RetomeDimensoes.BordaFoco, cores.accent, forma) else Modifier)
                .clickable(
                    enabled = habilitada,
                    interactionSource = fonte,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ).semantics(mergeDescendants = true) {}
                .padding(horizontal = RetomeEspacamento.Pequeno),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RetomeEspacamento.Xs),
    ) {
        if (icone != null && habilitada) {
            Icon(
                painter = painterResource(icone),
                contentDescription = null,
                tint = cores.text,
                modifier = Modifier.size(RetomeDimensoes.IconeAviso),
            )
        }
        Text(
            text = texto,
            style = RetomeTipografia.corpoSecundarioMedio.copy(fontWeight = FontWeight.SemiBold),
            color = if (habilitada) cores.text else cores.textMuted,
            maxLines = 1,
        )
    }
}
