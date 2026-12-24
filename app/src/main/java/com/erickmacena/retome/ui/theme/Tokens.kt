package com.erickmacena.retome.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** Tokens de cor do contrato visual "Papel e tinta" (docs/02-interfaces.md). */
data class RetomeCores(
    val bg: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val text: Color,
    val textMuted: Color,
    val border: Color,
    val outline: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val accentTint: Color,
    val onAccentTint: Color,
    val warning: Color,
    val warningTint: Color,
    val onWarningTint: Color,
    val danger: Color,
    val onDanger: Color,
    val dangerTint: Color,
    val onDangerTint: Color,
)

private fun token(hex: Long): Color = Color(hex)

val RetomeCoresClaro =
    RetomeCores(
        bg = token(0xFFF5F2EB),
        surface = token(0xFFFFFDF9),
        surfaceMuted = token(0xFFECE6DA),
        text = token(0xFF171717),
        textMuted = token(0xFF57524A),
        border = token(0xFFD8D1C4),
        outline = token(0xFF6B655B),
        primary = token(0xFF171717),
        onPrimary = token(0xFFFFFDF9),
        accent = token(0xFF4E7385),
        accentTint = token(0xFFDDE8ED),
        onAccentTint = token(0xFF171717),
        warning = token(0xFFD5AD58),
        warningTint = token(0xFFF6EACD),
        onWarningTint = token(0xFF5B430D),
        danger = token(0xFFB24B3C),
        onDanger = token(0xFFFFFDF9),
        dangerTint = token(0xFFF7DDD8),
        onDangerTint = token(0xFF7A2C22),
    )

val RetomeCoresEscuro =
    RetomeCores(
        bg = token(0xFF171717),
        surface = token(0xFF232220),
        surfaceMuted = token(0xFF2D2B27),
        text = token(0xFFF5F2EB),
        textMuted = token(0xFFBDB6A8),
        border = token(0xFF3D3A33),
        outline = token(0xFF8E8779),
        primary = token(0xFFF5F2EB),
        onPrimary = token(0xFF171717),
        accent = token(0xFF9EBFCE),
        accentTint = token(0xFF263840),
        onAccentTint = token(0xFFF5F2EB),
        warning = token(0xFFE1BC6B),
        warningTint = token(0xFF3B3120),
        onWarningTint = token(0xFFF3DFB0),
        danger = token(0xFFE58F7F),
        onDanger = token(0xFF171717),
        dangerTint = token(0xFF3D2421),
        onDangerTint = token(0xFFF6C4BA),
    )

/** Luminância relativa WCAG a partir de um canal sRGB [0, 1]. */
private const val LIMIAR_SRGB = 0.04045
private const val DIVISOR_SRGB_BAIXO = 12.92
private const val OFFSET_SRGB = 0.055
private const val DIVISOR_SRGB_ALTO = 1.055
private const val EXPOENTE_SRGB = 2.4
private const val PESO_VERMELHO = 0.2126
private const val PESO_VERDE = 0.7152
private const val PESO_AZUL = 0.0722
private const val OFFSET_CONTRASTE = 0.05
private const val LARGURA_LIMIAR_MARGEM_LARGA = 400

private fun canalLinear(canal: Double): Double =
    if (canal <= LIMIAR_SRGB) {
        canal / DIVISOR_SRGB_BAIXO
    } else {
        ((canal + OFFSET_SRGB) / DIVISOR_SRGB_ALTO).pow(EXPOENTE_SRGB)
    }

fun luminanciaRelativa(cor: Color): Double {
    val r = canalLinear(cor.red.toDouble())
    val g = canalLinear(cor.green.toDouble())
    val b = canalLinear(cor.blue.toDouble())
    return PESO_VERMELHO * r + PESO_VERDE * g + PESO_AZUL * b
}

fun razaoContraste(
    fundo: Color,
    texto: Color,
): Double {
    val l1 = luminanciaRelativa(fundo)
    val l2 = luminanciaRelativa(texto)
    return (max(l1, l2) + OFFSET_CONTRASTE) / (min(l1, l2) + OFFSET_CONTRASTE)
}

/** Espaçamentos na grade base de 4 dp com ritmo vertical de 8 a 32 dp. */
object RetomeEspacamento {
    val Xs: Dp = 4.dp
    val Pequeno: Dp = 8.dp
    val Medio: Dp = 12.dp
    val Grande: Dp = 16.dp
    val ExtraGrande: Dp = 24.dp
    val Maximo: Dp = 32.dp
}

object RetomeRaios {
    val Botao: Dp = 12.dp
    val Campo: Dp = 12.dp
    val Segmentado: Dp = 12.dp
    val SegmentoInterno: Dp = 10.dp
    val Cartao: Dp = 16.dp
    val CartaoDestaque: Dp = 20.dp
    val Dialogo: Dp = 24.dp
    val Chip: Dp = 999.dp
}

object RetomeDimensoes {
    val ToqueMinimo: Dp = 48.dp
    val AlturaBotao: Dp = 52.dp
    val AlturaCampo: Dp = 52.dp
    val LinhaLista: Dp = 56.dp
    val TopAppBar: Dp = 56.dp
    val AlturaChipMin: Dp = 28.dp
    val AlturaChipMax: Dp = 32.dp
    val Icone: Dp = 24.dp
    val IconePequeno: Dp = 16.dp
    val IconeAviso: Dp = 20.dp
    val IconeErro: Dp = 24.dp
    val Spinner: Dp = 32.dp
    val LarguraMaximaConteudo: Dp = 480.dp
    val MargemLateralEstreita: Dp = 20.dp
    val MargemLateralLarga: Dp = 24.dp
    val MargemMinimaDialogo: Dp = 24.dp
    val BordaFina: Dp = 1.dp
    val BordaContorno: Dp = 1.5.dp
    val BordaFoco: Dp = 2.dp
    val PaddingCartao: Dp = 16.dp
    val PaddingCartaoDestaque: Dp = 24.dp
    val PaddingDialogo: Dp = 24.dp
    val ElevacaoDialogo: Dp = 2.dp
}

/** Margem lateral do contrato: 20 dp em 360–399 dp e 24 dp a partir de 400 dp. */
fun margemLateralDp(larguraDp: Int): Dp =
    if (larguraDp >= LARGURA_LIMIAR_MARGEM_LARGA) {
        RetomeDimensoes.MargemLateralLarga
    } else {
        RetomeDimensoes.MargemLateralEstreita
    }
