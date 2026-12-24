package com.erickmacena.retome.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.erickmacena.retome.R

/** Escala tipográfica Plus Jakarta Sans de docs/02-interfaces.md. */
object RetomeTipografia {
    val familia =
        FontFamily(
            Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
            Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
            Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
            Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
        )

    val hero =
        TextStyle(
            fontFamily = familia,
            fontSize = 32.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
        )

    val destaque =
        TextStyle(
            fontFamily = familia,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
        )

    val tituloTela =
        TextStyle(
            fontFamily = familia,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
        )

    val tituloSecao =
        TextStyle(
            fontFamily = familia,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold,
        )

    val tituloCartao =
        TextStyle(
            fontFamily = familia,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
        )

    val tituloItemLista =
        TextStyle(
            fontFamily = familia,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium,
        )

    val corpo =
        TextStyle(
            fontFamily = familia,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Normal,
        )

    val corpoSecundario =
        TextStyle(
            fontFamily = familia,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal,
        )

    val corpoSecundarioMedio =
        TextStyle(
            fontFamily = familia,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )

    val botao =
        TextStyle(
            fontFamily = familia,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
        )

    val rotuloStatus =
        TextStyle(
            fontFamily = familia,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )

    val subtituloLista =
        TextStyle(
            fontFamily = familia,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Normal,
        )

    val legenda =
        TextStyle(
            fontFamily = familia,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
        )

    val rotuloSecao =
        TextStyle(
            fontFamily = familia,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.06.em,
        )

    val tituloDialogo =
        TextStyle(
            fontFamily = familia,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold,
        )

    val corpoDialogo =
        TextStyle(
            fontFamily = familia,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,
        )

    val material =
        Typography(
            displayLarge = hero,
            displayMedium = destaque,
            displaySmall = tituloTela,
            headlineLarge = destaque,
            headlineMedium = tituloTela,
            headlineSmall = tituloSecao,
            titleLarge = tituloSecao,
            titleMedium = tituloCartao,
            titleSmall = tituloItemLista,
            bodyLarge = corpo,
            bodyMedium = corpoSecundario,
            bodySmall = legenda,
            labelLarge = botao,
            labelMedium = rotuloStatus,
            labelSmall = rotuloSecao,
        )
}
