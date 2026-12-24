package com.erickmacena.retome.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ThemeConfigTest {
    @Test
    fun esquemaClaroMapeiaTodosOsPapeis() {
        val cores = RetomeCoresClaro
        val esquema = esquemaClaro(cores)
        assertEquals(cores.primary, esquema.primary)
        assertEquals(cores.onPrimary, esquema.onPrimary)
        assertEquals(cores.accentTint, esquema.primaryContainer)
        assertEquals(cores.onAccentTint, esquema.onPrimaryContainer)
        assertEquals(cores.accent, esquema.secondary)
        assertEquals(cores.warningTint, esquema.secondaryContainer)
        assertEquals(cores.onWarningTint, esquema.onSecondaryContainer)
        assertEquals(cores.warning, esquema.tertiary)
        assertEquals(cores.bg, esquema.background)
        assertEquals(cores.text, esquema.onBackground)
        assertEquals(cores.surface, esquema.surface)
        assertEquals(cores.text, esquema.onSurface)
        assertEquals(cores.surfaceMuted, esquema.surfaceVariant)
        assertEquals(cores.textMuted, esquema.onSurfaceVariant)
        assertEquals(cores.outline, esquema.outline)
        assertEquals(cores.border, esquema.outlineVariant)
        assertEquals(cores.danger, esquema.error)
        assertEquals(cores.onDanger, esquema.onError)
        assertEquals(cores.dangerTint, esquema.errorContainer)
        assertEquals(cores.onDangerTint, esquema.onErrorContainer)
    }

    @Test
    fun esquemaEscuroMapeiaTodosOsPapeis() {
        val cores = RetomeCoresEscuro
        val esquema = esquemaEscuro(cores)
        assertEquals(cores.primary, esquema.primary)
        assertEquals(cores.onPrimary, esquema.onPrimary)
        assertEquals(cores.accentTint, esquema.primaryContainer)
        assertEquals(cores.onAccentTint, esquema.onPrimaryContainer)
        assertEquals(cores.accent, esquema.secondary)
        assertEquals(cores.bg, esquema.background)
        assertEquals(cores.text, esquema.onBackground)
        assertEquals(cores.surface, esquema.surface)
        assertEquals(cores.surfaceMuted, esquema.surfaceVariant)
        assertEquals(cores.textMuted, esquema.onSurfaceVariant)
        assertEquals(cores.outline, esquema.outline)
        assertEquals(cores.border, esquema.outlineVariant)
        assertEquals(cores.danger, esquema.error)
        assertEquals(cores.onDanger, esquema.onError)
        assertEquals(cores.dangerTint, esquema.errorContainer)
        assertEquals(cores.onDangerTint, esquema.onErrorContainer)
    }

    @Test
    fun escalaTipograficaCorrespondeAoContrato() {
        assertEquals(32.sp, RetomeTipografia.hero.fontSize)
        assertEquals(36.sp, RetomeTipografia.hero.lineHeight)
        assertEquals(FontWeight.Bold, RetomeTipografia.hero.fontWeight)

        assertEquals(28.sp, RetomeTipografia.destaque.fontSize)
        assertEquals(34.sp, RetomeTipografia.destaque.lineHeight)

        assertEquals(20.sp, RetomeTipografia.tituloTela.fontSize)
        assertEquals(26.sp, RetomeTipografia.tituloTela.lineHeight)
        assertEquals(FontWeight.Bold, RetomeTipografia.tituloTela.fontWeight)

        assertEquals(18.sp, RetomeTipografia.tituloSecao.fontSize)
        assertEquals(24.sp, RetomeTipografia.tituloSecao.lineHeight)
        assertEquals(FontWeight.SemiBold, RetomeTipografia.tituloSecao.fontWeight)

        assertEquals(16.sp, RetomeTipografia.tituloCartao.fontSize)
        assertEquals(22.sp, RetomeTipografia.tituloCartao.lineHeight)
        assertEquals(FontWeight.SemiBold, RetomeTipografia.tituloCartao.fontWeight)

        assertEquals(16.sp, RetomeTipografia.corpo.fontSize)
        assertEquals(24.sp, RetomeTipografia.corpo.lineHeight)
        assertEquals(FontWeight.Normal, RetomeTipografia.corpo.fontWeight)

        assertEquals(14.sp, RetomeTipografia.corpoSecundario.fontSize)
        assertEquals(20.sp, RetomeTipografia.corpoSecundario.lineHeight)
        assertEquals(FontWeight.Medium, RetomeTipografia.corpoSecundarioMedio.fontWeight)

        assertEquals(16.sp, RetomeTipografia.botao.fontSize)
        assertEquals(20.sp, RetomeTipografia.botao.lineHeight)
        assertEquals(FontWeight.SemiBold, RetomeTipografia.botao.fontWeight)

        assertEquals(13.sp, RetomeTipografia.rotuloStatus.fontSize)
        assertEquals(18.sp, RetomeTipografia.rotuloStatus.lineHeight)
        assertEquals(FontWeight.SemiBold, RetomeTipografia.rotuloStatus.fontWeight)

        assertEquals(12.sp, RetomeTipografia.legenda.fontSize)
        assertEquals(16.sp, RetomeTipografia.legenda.lineHeight)
        assertEquals(FontWeight.Medium, RetomeTipografia.legenda.fontWeight)

        assertEquals(12.sp, RetomeTipografia.rotuloSecao.fontSize)
        assertEquals(16.sp, RetomeTipografia.rotuloSecao.lineHeight)
        assertEquals(FontWeight.Bold, RetomeTipografia.rotuloSecao.fontWeight)
        assertEquals(0.06f, RetomeTipografia.rotuloSecao.letterSpacing.value, 0.001f)

        assertEquals(20.sp, RetomeTipografia.tituloDialogo.fontSize)
        assertEquals(FontWeight.SemiBold, RetomeTipografia.tituloDialogo.fontWeight)
        assertEquals(15.sp, RetomeTipografia.corpoDialogo.fontSize)
        assertEquals(22.sp, RetomeTipografia.corpoDialogo.lineHeight)
    }

    @Test
    fun tipografiaMaterialUsaFamiliaLocalEmTodosOsEstilos() {
        val material = RetomeTipografia.material
        val estilos =
            listOf(
                material.displayLarge,
                material.displayMedium,
                material.displaySmall,
                material.headlineLarge,
                material.headlineMedium,
                material.headlineSmall,
                material.titleLarge,
                material.titleMedium,
                material.titleSmall,
                material.bodyLarge,
                material.bodyMedium,
                material.bodySmall,
                material.labelLarge,
                material.labelMedium,
                material.labelSmall,
            )
        estilos.forEach { estilo ->
            assertSame(RetomeTipografia.familia, estilo.fontFamily)
        }
    }

    @Test
    fun formasDoTemaSeguemOsRaios() {
        assertEquals(RoundedCornerShape(RetomeRaios.Botao), RetomeFormas.small)
        assertEquals(RoundedCornerShape(RetomeRaios.Cartao), RetomeFormas.medium)
        assertEquals(RoundedCornerShape(RetomeRaios.Dialogo), RetomeFormas.large)
        assertEquals(RoundedCornerShape(RetomeRaios.CartaoDestaque), RetomeFormaCartaoDestaque)
        assertEquals(RoundedCornerShape(RetomeRaios.Chip), RetomeFormaChip)
        assertEquals(RoundedCornerShape(RetomeRaios.SegmentoInterno), RetomeFormaSegmentoInterno)
        assertEquals(RoundedCornerShape(12.dp), RetomeRaiosFormas)
    }
}
