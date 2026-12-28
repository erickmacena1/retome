package com.erickmacena.retome.domain.pastime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PastimeRulesTest {
    @Test
    fun `normaliza nome removendo espacos das pontas`() {
        assertEquals("Meu livro", PastimeRules.normalizarNome("  Meu livro \n"))
        assertEquals("", PastimeRules.normalizarNome("   "))
    }

    @Test
    fun `limita nome a 40 caracteres Unicode sem quebrar par substituto`() {
        val quarenta = "a".repeat(40)
        assertFalse(PastimeRules.excedeLimite(quarenta))
        assertEquals(quarenta, PastimeRules.limitarNome("  $quarenta  "))

        val comEmoji = "Livro \uD83D\uDCDA ".repeat(10)
        val limitado = PastimeRules.limitarNome(comEmoji)
        assertEquals(40, limitado.codePointCount(0, limitado.length))
        assertTrue(PastimeRules.excedeLimite("b".repeat(41)))
        assertEquals(40, PastimeRules.limitarNome("b".repeat(41)).length)
    }

    @Test
    fun `nomeParaSalvar remove personalizacao quando vazio e bloqueia acima do limite`() {
        assertEquals(ResultadoNome.Valido(null), PastimeRules.nomeParaSalvar("   "))
        assertEquals(ResultadoNome.Valido("Meu livro"), PastimeRules.nomeParaSalvar(" Meu livro "))
        assertEquals(ResultadoNome.AcimaDoLimite, PastimeRules.nomeParaSalvar("c".repeat(41)))
    }

    @Test
    fun `displayName usa nome personalizado e cai para o rotulo do app`() {
        assertEquals("Meu livro", PastimeRules.displayName(" Meu livro ", "Nome do app"))
        assertEquals("Nome do app", PastimeRules.displayName(null, "Nome do app"))
        assertEquals("Nome do app", PastimeRules.displayName("   ", "Nome do app"))
    }

    @Test
    fun `nome do arquivo remove apenas a extensao final e aplica o limite`() {
        assertEquals("Meu livro", PastimeRules.nomeDoArquivo("Meu livro.epub"))
        assertEquals("Meu.livro", PastimeRules.nomeDoArquivo("Meu.livro.pdf"))
        assertEquals(".epub", PastimeRules.nomeDoArquivo(".epub"))
        assertEquals("Sem extensao", PastimeRules.nomeDoArquivo("  Sem extensao  "))
        assertEquals("Meu arquivo", PastimeRules.nomeDoArquivo("Meu arquivo."))
        val longo = "Livro muito comprido ".repeat(4) + ".epub"
        val nomeDoArquivo = PastimeRules.nomeDoArquivo(longo)
        assertEquals(40, nomeDoArquivo.codePointCount(0, nomeDoArquivo.length))
    }

    @Test
    fun `selecionar arquivo preenche nome sem sobrescrever digitacao manual`() {
        val aberto = PastimeRules.aoReabrir(null)
        val aposArquivo = PastimeRules.aoSelecionarArquivo(aberto, "Meu livro.epub")
        assertEquals(NameFieldState("Meu livro", NameOrigin.ARQUIVO), aposArquivo)

        val digitado = PastimeRules.aoDigitarNome(aposArquivo, "Leitura da tarde")
        val aposTroca = PastimeRules.aoSelecionarArquivo(digitado, "Meu exercicio.pdf")
        assertEquals(NameFieldState("Leitura da tarde", NameOrigin.MANUAL), aposTroca)
    }

    @Test
    fun `trocar arquivo em edicao reaberta atualiza o nome porque a origem nao e persistida`() {
        val reaberto = PastimeRules.aoReabrir("Meu livro")
        assertEquals(NameOrigin.INICIAL, reaberto.origem)
        val trocado = PastimeRules.aoSelecionarArquivo(reaberto, "Meu exercicio.pdf")
        assertEquals(NameFieldState("Meu exercicio", NameOrigin.ARQUIVO), trocado)
    }

    @Test
    fun `desvincular limpa o nome personalizado e volta ao nome do app`() {
        val aposDesvincular = PastimeRules.aoDesvincular()
        assertEquals(NameFieldState("", NameOrigin.INICIAL), aposDesvincular)
        assertEquals("Nome do app", PastimeRules.displayName(aposDesvincular.texto, "Nome do app"))
        assertEquals(ResultadoNome.Valido(null), PastimeRules.nomeParaSalvar(aposDesvincular.texto))
    }

    @Test
    fun `atualiza rotulo do app e mantem o anterior como fallback`() {
        val pastime =
            Pastime(
                id = PastimeId("00000000-0000-4000-8000-000000000001"),
                targetPackage = "com.exemplo.app",
                appLabel = "Nome antigo",
            )

        val atualizado = PastimeRules.comRotuloDisponivel(pastime, "Nome do app")
        assertEquals("Nome do app", atualizado.appLabel)
        assertEquals(pastime, PastimeRules.comRotuloDisponivel(pastime, null))
        assertEquals(pastime, PastimeRules.comRotuloDisponivel(pastime, "  "))
        assertEquals(atualizado, PastimeRules.comRotuloDisponivel(atualizado, null))
    }

    @Test
    fun `pastimes do mesmo app com nome duplicado mantem identidades distintas`() {
        val primeiro =
            Pastime(
                id = PastimeId("00000000-0000-4000-8000-000000000001"),
                targetPackage = "com.exemplo.app",
                appLabel = "Nome do app",
                customName = "Meu livro",
            )
        val segundo =
            Pastime(
                id = PastimeId("00000000-0000-4000-8000-000000000002"),
                targetPackage = "com.exemplo.app",
                appLabel = "Nome do app",
                customName = "Meu livro",
            )

        assertNotEquals(primeiro.id, segundo.id)
        assertNotEquals(primeiro, segundo)
        assertTrue(PastimeId.novo().valor.isNotBlank())
        assertNotEquals(PastimeId.novo(), PastimeId.novo())
    }
}
