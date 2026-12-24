package com.erickmacena.retome

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class IconeAppTest {
    private val res = File("src/main/res")

    @Test
    fun `icone adaptativo usa as tres camadas aprovadas`() {
        for (nome in listOf("ic_launcher", "ic_launcher_round")) {
            val xml = File(res, "mipmap-anydpi-v26/$nome.xml").readText()
            assertTrue(xml.contains("@drawable/ic_launcher_background"))
            assertTrue(xml.contains("@drawable/ic_launcher_foreground"))
            assertTrue(xml.contains("@drawable/ic_launcher_monochrome"))
        }
        val manifesto = File("src/main/AndroidManifest.xml").readText()
        assertTrue(manifesto.contains("android:icon=\"@mipmap/ic_launcher\""))
        assertTrue(manifesto.contains("android:roundIcon=\"@mipmap/ic_launcher_round\""))
    }

    @Test
    fun `camadas do icone correspondem aos svgs e respeitam area segura`() {
        val frente = File(res, "drawable/ic_launcher_foreground.xml").readText()
        val mono = File(res, "drawable/ic_launcher_monochrome.xml").readText()
        val svgFrente = File("../docs/design/icones/marca-frente-cor-108dp.svg").readText()
        val svgMono = File("../docs/design/icones/marca-icone-mono-108dp.svg").readText()
        val pathFrente = extrairPath(frente)
        val pathMono = extrairPath(mono)
        assertEquals(pathFrente, pathMono)
        assertEquals(extrairPathSvg(svgFrente), extrairPathSvg(svgMono))
        assertTrue(frente.contains("android:fillType=\"evenOdd\""))
        assertTrue(frente.contains("android:fillColor=\"#FF171717\""))
        assertTrue("path acima do limite de string do AAPT", pathFrente.length < 32_768)
        assertEquals(47, Regex("M").findAll(pathFrente).count())
        assertEquals(47, Regex("Z").findAll(pathFrente).count())
        val pontos = interpretarPathRelativo(pathFrente)
        val xs = pontos.map { it.first }
        val ys = pontos.map { it.second }
        assertTrue("x minimo ${xs.min()} fora da area segura", xs.min() >= 21.0)
        assertTrue("x maximo ${xs.max()} fora da area segura", xs.max() <= 87.0)
        assertTrue("y minimo ${ys.min()} fora da area segura", ys.min() >= 21.0)
        assertTrue("y maximo ${ys.max()} fora da area segura", ys.max() <= 87.0)
        assertEquals(24.0, xs.min(), 0.15)
        assertEquals(84.0, xs.max(), 0.15)
        assertEquals(32.52, ys.min(), 0.15)
        assertEquals(75.48, ys.max(), 0.15)
    }

    @Test
    fun `fundo do icone usa o papel do tema claro`() {
        val fundo = File(res, "drawable/ic_launcher_background.xml").readText()
        assertTrue(fundo.contains("android:fillColor=\"#FFF5F2EB\""))
        assertTrue(fundo.contains("android:viewportWidth=\"108\""))
        assertTrue(fundo.contains("android:viewportHeight=\"108\""))
    }

    @Test
    fun `icones funcionais sao vector drawables de 24 dp`() {
        val nomes =
            listOf(
                "arrow_back",
                "chevron_right",
                "edit",
                "schedule",
                "settings",
                "share",
                "check_circle",
                "error",
                "warning",
                "hourglass_empty",
                "add",
                "remove",
                "notifications",
                "notifications_off",
            )
        for (nome in nomes) {
            val xml = File(res, "drawable/ic_$nome.xml").readText()
            assertTrue("$nome sem largura 24dp", xml.contains("android:width=\"24dp\""))
            assertTrue("$nome sem altura 24dp", xml.contains("android:height=\"24dp\""))
            assertTrue("$nome sem viewport 960", xml.contains("android:viewportWidth=\"960\""))
            assertTrue("$nome sem path", xml.contains("android:pathData="))
        }
    }

    private fun extrairPath(xml: String): String =
        Regex("""android:pathData="([^"]+)"""")
            .find(xml)
            ?.groupValues
            ?.get(1)
            ?: error("XML sem pathData")

    private fun extrairPathSvg(svg: String): String =
        Regex("""<path[^>]*\sd="([^"]+)"""")
            .find(svg)
            ?.groupValues
            ?.get(1)
            ?: error("SVG sem path")

    private fun interpretarPathRelativo(path: String): List<Pair<Double, Double>> {
        val pontos = mutableListOf<Pair<Double, Double>>()
        var x = 0.0
        var y = 0.0
        val tokens = Regex("""[MlZ]|-?\d+(?:\.\d+)?""").findAll(path).map { it.value }.toList()
        var comando = ""
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            if (token.first().isLetter()) {
                comando = token
                i++
                continue
            }
            val dx = token.toDouble()
            val dy = tokens[i + 1].toDouble()
            if (comando == "M") {
                x = dx
                y = dy
                comando = "l"
            } else {
                x += dx
                y += dy
            }
            pontos += x to y
            i += 2
        }
        return pontos
    }
}
