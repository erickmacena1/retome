package com.erickmacena.retome.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalRetomeCores = staticCompositionLocalOf { RetomeCoresClaro }

val RetomeFormas =
    Shapes(
        extraSmall = RoundedCornerShape(RetomeRaios.Botao),
        small = RoundedCornerShape(RetomeRaios.Botao),
        medium = RoundedCornerShape(RetomeRaios.Cartao),
        large = RoundedCornerShape(RetomeRaios.Dialogo),
        extraLarge = RoundedCornerShape(RetomeRaios.Dialogo),
    )

val RetomeRaiosFormas = RoundedCornerShape(RetomeRaios.Botao)
val RetomeFormaCartaoDestaque = RoundedCornerShape(RetomeRaios.CartaoDestaque)
val RetomeFormaChip = RoundedCornerShape(RetomeRaios.Chip)
val RetomeFormaSegmentoInterno = RoundedCornerShape(RetomeRaios.SegmentoInterno)
val RetomeFormaDialogo = RoundedCornerShape(RetomeRaios.Dialogo)

private val TintaFixa = Color(0xFF171717)

/** Converte os tokens claros para os papéis do Material 3. */
fun esquemaClaro(cores: RetomeCores): ColorScheme =
    lightColorScheme(
        primary = cores.primary,
        onPrimary = cores.onPrimary,
        primaryContainer = cores.accentTint,
        onPrimaryContainer = cores.onAccentTint,
        secondary = cores.accent,
        onSecondary = cores.onPrimary,
        secondaryContainer = cores.warningTint,
        onSecondaryContainer = cores.onWarningTint,
        tertiary = cores.warning,
        onTertiary = TintaFixa,
        background = cores.bg,
        onBackground = cores.text,
        surface = cores.surface,
        onSurface = cores.text,
        surfaceVariant = cores.surfaceMuted,
        onSurfaceVariant = cores.textMuted,
        outline = cores.outline,
        outlineVariant = cores.border,
        error = cores.danger,
        onError = cores.onDanger,
        errorContainer = cores.dangerTint,
        onErrorContainer = cores.onDangerTint,
        inverseSurface = cores.text,
        inverseOnSurface = cores.bg,
        inversePrimary = cores.accent,
        scrim = Color.Black,
    )

/** Converte os tokens escuros para os papéis do Material 3. */
fun esquemaEscuro(cores: RetomeCores): ColorScheme =
    darkColorScheme(
        primary = cores.primary,
        onPrimary = cores.onPrimary,
        primaryContainer = cores.accentTint,
        onPrimaryContainer = cores.onAccentTint,
        secondary = cores.accent,
        onSecondary = cores.onPrimary,
        secondaryContainer = cores.warningTint,
        onSecondaryContainer = cores.onWarningTint,
        tertiary = cores.warning,
        onTertiary = TintaFixa,
        background = cores.bg,
        onBackground = cores.text,
        surface = cores.surface,
        onSurface = cores.text,
        surfaceVariant = cores.surfaceMuted,
        onSurfaceVariant = cores.textMuted,
        outline = cores.outline,
        outlineVariant = cores.border,
        error = cores.danger,
        onError = cores.onDanger,
        errorContainer = cores.dangerTint,
        onErrorContainer = cores.onDangerTint,
        inverseSurface = cores.text,
        inverseOnSurface = cores.bg,
        inversePrimary = cores.accent,
        scrim = Color.Black,
    )

object RetomeTheme {
    val cores: RetomeCores
        @Composable get() = LocalRetomeCores.current
}

@Composable
fun RetomeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val cores = if (darkTheme) RetomeCoresEscuro else RetomeCoresClaro
    val esquema = if (darkTheme) esquemaEscuro(cores) else esquemaClaro(cores)
    CompositionLocalProvider(LocalRetomeCores provides cores) {
        MaterialTheme(
            colorScheme = esquema,
            typography = RetomeTipografia.material,
            shapes = RetomeFormas,
            content = content,
        )
    }
}
