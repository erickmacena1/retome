package com.erickmacena.retome.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokensTest {
    @Test
    fun paletaClaraCorrespondeAoContrato() {
        val cores = RetomeCoresClaro
        assertEquals(Color(0xFFF5F2EB), cores.bg)
        assertEquals(Color(0xFFFFFDF9), cores.surface)
        assertEquals(Color(0xFFECE6DA), cores.surfaceMuted)
        assertEquals(Color(0xFF171717), cores.text)
        assertEquals(Color(0xFF57524A), cores.textMuted)
        assertEquals(Color(0xFFD8D1C4), cores.border)
        assertEquals(Color(0xFF6B655B), cores.outline)
        assertEquals(Color(0xFF171717), cores.primary)
        assertEquals(Color(0xFFFFFDF9), cores.onPrimary)
        assertEquals(Color(0xFF4E7385), cores.accent)
        assertEquals(Color(0xFFDDE8ED), cores.accentTint)
        assertEquals(Color(0xFF171717), cores.onAccentTint)
        assertEquals(Color(0xFFD5AD58), cores.warning)
        assertEquals(Color(0xFFF6EACD), cores.warningTint)
        assertEquals(Color(0xFF5B430D), cores.onWarningTint)
        assertEquals(Color(0xFFB24B3C), cores.danger)
        assertEquals(Color(0xFFFFFDF9), cores.onDanger)
        assertEquals(Color(0xFFF7DDD8), cores.dangerTint)
        assertEquals(Color(0xFF7A2C22), cores.onDangerTint)
    }

    @Test
    fun paletaEscuraCorrespondeAoContrato() {
        val cores = RetomeCoresEscuro
        assertEquals(Color(0xFF171717), cores.bg)
        assertEquals(Color(0xFF232220), cores.surface)
        assertEquals(Color(0xFF2D2B27), cores.surfaceMuted)
        assertEquals(Color(0xFFF5F2EB), cores.text)
        assertEquals(Color(0xFFBDB6A8), cores.textMuted)
        assertEquals(Color(0xFF3D3A33), cores.border)
        assertEquals(Color(0xFF8E8779), cores.outline)
        assertEquals(Color(0xFFF5F2EB), cores.primary)
        assertEquals(Color(0xFF171717), cores.onPrimary)
        assertEquals(Color(0xFF9EBFCE), cores.accent)
        assertEquals(Color(0xFF263840), cores.accentTint)
        assertEquals(Color(0xFFF5F2EB), cores.onAccentTint)
        assertEquals(Color(0xFFE1BC6B), cores.warning)
        assertEquals(Color(0xFF3B3120), cores.warningTint)
        assertEquals(Color(0xFFF3DFB0), cores.onWarningTint)
        assertEquals(Color(0xFFE58F7F), cores.danger)
        assertEquals(Color(0xFF171717), cores.onDanger)
        assertEquals(Color(0xFF3D2421), cores.dangerTint)
        assertEquals(Color(0xFFF6C4BA), cores.onDangerTint)
    }

    @Test
    fun contrastesMinimosDoContratoSaoAtendidos() {
        val claro = RetomeCoresClaro
        assertEquals(16.04, razaoContraste(claro.bg, claro.text), 0.02)
        assertEquals(6.93, razaoContraste(claro.bg, claro.textMuted), 0.02)
        assertEquals(4.56, razaoContraste(claro.bg, claro.accent), 0.02)
        assertEquals(5.21, razaoContraste(claro.danger, claro.onDanger), 0.02)
        assertTrue(razaoContraste(claro.accentTint, claro.onAccentTint) >= 7.3)
        assertTrue(razaoContraste(claro.warningTint, claro.onWarningTint) >= 7.3)
        assertEquals(7.37, razaoContraste(claro.dangerTint, claro.onDangerTint), 0.02)

        val escuro = RetomeCoresEscuro
        assertEquals(16.04, razaoContraste(escuro.bg, escuro.text), 0.02)
        assertEquals(8.90, razaoContraste(escuro.bg, escuro.textMuted), 0.02)
        assertEquals(9.22, razaoContraste(escuro.bg, escuro.accent), 0.02)
        assertEquals(7.31, razaoContraste(escuro.danger, escuro.onDanger), 0.02)
        assertTrue(razaoContraste(escuro.accentTint, escuro.onAccentTint) >= 7.3)
        assertTrue(razaoContraste(escuro.warningTint, escuro.onWarningTint) >= 7.3)
        assertTrue(razaoContraste(escuro.dangerTint, escuro.onDangerTint) >= 7.3)
    }

    @Test
    fun espacamentosERaiosSeguemOGrade() {
        assertEquals(4.dp, RetomeEspacamento.Xs)
        assertEquals(8.dp, RetomeEspacamento.Pequeno)
        assertEquals(12.dp, RetomeEspacamento.Medio)
        assertEquals(16.dp, RetomeEspacamento.Grande)
        assertEquals(24.dp, RetomeEspacamento.ExtraGrande)
        assertEquals(32.dp, RetomeEspacamento.Maximo)

        assertEquals(12.dp, RetomeRaios.Botao)
        assertEquals(12.dp, RetomeRaios.Campo)
        assertEquals(12.dp, RetomeRaios.Segmentado)
        assertEquals(10.dp, RetomeRaios.SegmentoInterno)
        assertEquals(16.dp, RetomeRaios.Cartao)
        assertEquals(20.dp, RetomeRaios.CartaoDestaque)
        assertEquals(24.dp, RetomeRaios.Dialogo)
        assertEquals(999.dp, RetomeRaios.Chip)
    }

    @Test
    fun alvosDeToqueEBordasSeguemOContrato() {
        assertEquals(48.dp, RetomeDimensoes.ToqueMinimo)
        assertEquals(52.dp, RetomeDimensoes.AlturaBotao)
        assertEquals(52.dp, RetomeDimensoes.AlturaCampo)
        assertEquals(56.dp, RetomeDimensoes.LinhaLista)
        assertEquals(56.dp, RetomeDimensoes.TopAppBar)
        assertEquals(28.dp, RetomeDimensoes.AlturaChipMin)
        assertEquals(32.dp, RetomeDimensoes.AlturaChipMax)
        assertEquals(480.dp, RetomeDimensoes.LarguraMaximaConteudo)
        assertEquals(1.dp, RetomeDimensoes.BordaFina)
        assertEquals(1.5.dp, RetomeDimensoes.BordaContorno)
        assertEquals(2.dp, RetomeDimensoes.BordaFoco)
    }

    @Test
    fun margemLateralVariaComALarguraDaTela() {
        assertEquals(20.dp, margemLateralDp(360))
        assertEquals(20.dp, margemLateralDp(399))
        assertEquals(24.dp, margemLateralDp(400))
        assertEquals(24.dp, margemLateralDp(430))
    }
}
