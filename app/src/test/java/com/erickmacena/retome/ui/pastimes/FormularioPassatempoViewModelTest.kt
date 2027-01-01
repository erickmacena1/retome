package com.erickmacena.retome.ui.pastimes

import com.erickmacena.retome.data.pastime.GerenciadorPastimes
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.fakes.FakeAppAvailabilityChecker
import com.erickmacena.retome.fakes.FakeAppFileAcceptanceChecker
import com.erickmacena.retome.fakes.FakeFileAvailabilityChecker
import com.erickmacena.retome.fakes.FakeFileMetadataReader
import com.erickmacena.retome.fakes.FakePastimeIconProvider
import com.erickmacena.retome.fakes.FakePastimeRepository
import com.erickmacena.retome.fakes.FakePreferenciasRepository
import com.erickmacena.retome.fakes.FakeUriPermissionStore
import com.erickmacena.retome.fakes.MainDispatcherRule
import com.erickmacena.retome.fakes.arquivoSintetico
import com.erickmacena.retome.fakes.pastimeSintetico
import com.erickmacena.retome.platform.files.FileMetadata
import com.erickmacena.retome.platform.files.FileMimeResolver
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import com.erickmacena.retome.platform.files.ResultadoAceiteTipo
import com.erickmacena.retome.platform.pacote.DisponibilidadeApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FormularioPassatempoViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val pacote = "com.exemplo.app"
    private val rotulo = "App de teste"
    private val uriUm = "content://provedor-sintetico/documentos/um"
    private val uriDois = "content://provedor-sintetico/documentos/dois"
    private val idFixo = PastimeId("00000000-0000-4000-8000-000000000001")

    private inner class Ambiente(
        inicial: List<Pastime> = emptyList(),
        persistidas: Set<String> = emptySet(),
        pastaCsv: String? = null,
    ) {
        val repo = FakePastimeRepository(inicial)
        val store = FakeUriPermissionStore(persistidas)
        val gerenciador =
            GerenciadorPastimes(
                repositorio = repo,
                permissoesArquivo = LinkedFilePermissionManager(store),
                preferenciasRepository = FakePreferenciasRepository(Preferencias(pastaCsvUri = pastaCsv)),
            )
        val appChecker = FakeAppAvailabilityChecker()
        val fileChecker = FakeFileAvailabilityChecker()
        val metadados = mutableMapOf<String, FileMetadata>()
        val metadataReader = FakeFileMetadataReader(metadados)
        val acceptance = FakeAppFileAcceptanceChecker()
        val mimeResolver = FileMimeResolver()

        init {
            metadados[uriUm] = FileMetadata("Meu livro.epub", "application/epub+zip")
            metadados[uriDois] = FileMetadata("Meu exercicio.pdf", "application/pdf")
        }

        fun adicionar() =
            FormularioPassatempoViewModel(
                modo = ModoFormulario.ADICIONAR,
                idExistente = null,
                repositorio = repo,
                gerenciador = gerenciador,
                appAvailabilityChecker = appChecker,
                fileAvailabilityChecker = fileChecker,
                metadataReader = metadataReader,
                mimeResolver = mimeResolver,
                acceptanceChecker = acceptance,
                iconeProvider = FakePastimeIconProvider(),
                gerarId = { idFixo },
            )

        fun editar(id: PastimeId) =
            FormularioPassatempoViewModel(
                modo = ModoFormulario.EDITAR,
                idExistente = id,
                repositorio = repo,
                gerenciador = gerenciador,
                appAvailabilityChecker = appChecker,
                fileAvailabilityChecker = fileChecker,
                metadataReader = metadataReader,
                mimeResolver = mimeResolver,
                acceptanceChecker = acceptance,
                iconeProvider = FakePastimeIconProvider(),
                gerarId = { idFixo },
            )
    }

    @Test
    fun `adicionar exige app normaliza nome e persiste`() {
        val ambiente = Ambiente()
        val vm = ambiente.adicionar()
        assertTrue(vm.estado.value.bloqueiaSalvar)
        vm.aoSalvar()
        assertTrue(ambiente.repo.atual.isEmpty())

        vm.aoSelecionarApp(pacote, rotulo)
        vm.aoDigitarNome("  Meu livro  ")
        assertFalse(vm.estado.value.bloqueiaSalvar)
        vm.aoSalvar()

        val salvo = ambiente.repo.atual.single()
        assertEquals(idFixo, salvo.id)
        assertEquals(pacote, salvo.targetPackage)
        assertEquals(rotulo, salvo.appLabel)
        assertEquals("Meu livro", salvo.customName)
        assertNull(salvo.linkedFile)
        assertTrue(vm.estado.value.finalizado)
    }

    @Test
    fun `nome respeita limite de 60 caracteres Unicode`() {
        val ambiente = Ambiente()
        val vm = ambiente.adicionar()
        vm.aoDigitarNome("a".repeat(65))
        assertEquals(60, vm.estado.value.nome.texto.length)

        vm.aoDigitarNome("\uD83D\uDCDA".repeat(70))
        val texto = vm.estado.value.nome.texto
        assertEquals(60, texto.codePointCount(0, texto.length))
        assertEquals(120, texto.length)
    }

    @Test
    fun `nome com 60 caracteres apos trim e salvo e acima do limite e limitado`() {
        val ambiente = Ambiente()
        val vm = ambiente.adicionar()
        vm.aoSelecionarApp(pacote, rotulo)
        vm.aoDigitarNome("  " + "a".repeat(60) + "  ")
        assertEquals(
            60,
            vm.estado.value.nome.texto
                .trim()
                .length,
        )
        vm.aoSalvar()
        assertEquals(
            "a".repeat(60),
            ambiente.repo.atual
                .single()
                .customName,
        )

        val outroAmbiente = Ambiente()
        val outro = outroAmbiente.adicionar()
        outro.aoSelecionarApp(pacote, rotulo)
        outro.aoDigitarNome("b".repeat(61))
        assertEquals(60, outro.estado.value.nome.texto.length)
        outro.aoSalvar()
        assertEquals(
            "b".repeat(60),
            outroAmbiente.repo.atual
                .single()
                .customName,
        )
    }

    @Test
    fun `selecionar arquivo aceito solicita permissao e preenche nome`() {
        val ambiente = Ambiente()
        val vm = ambiente.adicionar()
        vm.aoSelecionarArquivo(uriUm)
        assertTrue(vm.estado.value.arquivo != null)
        assertTrue(ambiente.store.capturas.isEmpty())

        vm.aoSelecionarApp(pacote, rotulo)
        val estado = vm.estado.value
        assertEquals("Meu livro", estado.nome.texto)
        assertTrue(estado.arquivo?.permissaoOk == true)
        assertTrue(ambiente.store.capturas.contains(uriUm))
        assertTrue(ambiente.store.possuiLeitura(uriUm))
        assertNull(estado.erroArquivo)
        assertNull(estado.avisoArquivo)
        assertFalse(estado.bloqueiaSalvar)

        vm.aoSalvar()
        val salvo = ambiente.repo.atual.single()
        assertNotNull(salvo.linkedFile)
        assertEquals(uriUm, salvo.linkedFile?.uri)
        assertEquals("Meu livro.epub", salvo.linkedFile?.fileName)
        assertEquals("application/epub+zip", salvo.linkedFile?.mimeType)
    }

    @Test
    fun `nome manual nao e sobrescrito ao trocar arquivo`() {
        val ambiente = Ambiente()
        val vm = ambiente.adicionar()
        vm.aoSelecionarApp(pacote, rotulo)
        vm.aoDigitarNome("Leitura da tarde")
        vm.aoSelecionarArquivo(uriUm)
        assertEquals("Leitura da tarde", vm.estado.value.nome.texto)
        vm.aoSelecionarArquivo(uriDois)
        assertEquals("Leitura da tarde", vm.estado.value.nome.texto)
        assertTrue(ambiente.store.possuiLeitura(uriDois))
    }

    @Test
    fun `editar reabre e trocar arquivo atualiza nome`() {
        val pastime = pastimeSintetico(arquivo = arquivoSintetico(uri = uriUm))
        val ambiente = Ambiente(listOf(pastime), persistidas = setOf(uriUm))
        val vm = ambiente.editar(pastime.id)

        assertEquals("Meu livro", vm.estado.value.nome.texto)
        vm.aoSelecionarArquivo(uriDois)
        assertEquals("Meu exercicio", vm.estado.value.nome.texto)
        assertTrue(ambiente.store.possuiLeitura(uriDois))
    }

    @Test
    fun `desvincular limpa nome e libera permissoes ao salvar`() {
        val pastime = pastimeSintetico(arquivo = arquivoSintetico(uri = uriUm))
        val ambiente = Ambiente(listOf(pastime), persistidas = setOf(uriUm))
        val vm = ambiente.editar(pastime.id)

        vm.aoSelecionarArquivo(uriDois)
        assertTrue(ambiente.store.possuiLeitura(uriDois))
        vm.aoDesvincularArquivo()

        assertEquals("", vm.estado.value.nome.texto)
        assertNull(vm.estado.value.arquivo)
        assertFalse(ambiente.store.possuiLeitura(uriDois))
        vm.aoSalvar()

        val atualizado = ambiente.repo.atual.single()
        assertNull(atualizado.linkedFile)
        assertNull(atualizado.customName)
        assertFalse(ambiente.store.possuiLeitura(uriUm))
        assertTrue(vm.estado.value.finalizado)
    }

    @Test
    fun `tipo nao aceito bloqueia salvar sem solicitar permissao`() {
        val ambiente = Ambiente()
        ambiente.acceptance.resultado = { _, _ -> ResultadoAceiteTipo.NAO_ACEITO }
        val vm = ambiente.adicionar()
        vm.aoSelecionarApp(pacote, rotulo)
        vm.aoSelecionarArquivo(uriUm)

        val estado = vm.estado.value
        assertEquals(ErroArquivo.TIPO_NAO_ACEITO, estado.erroArquivo)
        assertTrue(estado.bloqueiaSalvar)
        assertTrue(ambiente.store.capturas.isEmpty())
        vm.aoSalvar()
        assertTrue(ambiente.repo.atual.isEmpty())
    }

    @Test
    fun `tipo desconhecido permite salvar com aviso`() {
        val ambiente = Ambiente()
        val uri = "content://provedor-sintetico/documentos/tres"
        ambiente.metadados[uri] = FileMetadata("Meu arquivo.xyz", null)
        val vm = ambiente.adicionar()
        vm.aoSelecionarApp(pacote, rotulo)
        vm.aoSelecionarArquivo(uri)

        val estado = vm.estado.value
        assertEquals(AvisoArquivo.TIPO_DESCONHECIDO, estado.avisoArquivo)
        assertNull(estado.erroArquivo)
        assertFalse(estado.bloqueiaSalvar)
        assertTrue(ambiente.store.possuiLeitura(uri))
        vm.aoSalvar()
        val salvo = ambiente.repo.atual.single()
        assertEquals("Meu arquivo.xyz", salvo.linkedFile?.fileName)
        assertNull(salvo.linkedFile?.mimeType)
    }

    @Test
    fun `provedor sem permissao persistente bloqueia salvar`() {
        val ambiente = Ambiente()
        ambiente.store.capturaPermitida = false
        val vm = ambiente.adicionar()
        vm.aoSelecionarApp(pacote, rotulo)
        vm.aoSelecionarArquivo(uriUm)

        val estado = vm.estado.value
        assertEquals(ErroArquivo.SEM_PERMISSAO, estado.erroArquivo)
        assertTrue(estado.bloqueiaSalvar)
        assertTrue(ambiente.store.persistidas.isEmpty())
        vm.aoSalvar()
        assertTrue(ambiente.repo.atual.isEmpty())
    }

    @Test
    fun `falha de gravacao mantem dados e erro inline`() {
        val ambiente = Ambiente()
        ambiente.repo.falhaCriacao = true
        val vm = ambiente.adicionar()
        vm.aoSelecionarApp(pacote, rotulo)
        vm.aoDigitarNome("Meu livro")
        vm.aoSalvar()

        val estado = vm.estado.value
        assertTrue(estado.erroSalvacao)
        assertFalse(estado.finalizado)
        assertEquals("Meu livro", estado.nome.texto)
        assertEquals(rotulo, estado.app?.rotulo)
        assertTrue(ambiente.repo.atual.isEmpty())

        ambiente.repo.falhaCriacao = false
        vm.aoSalvar()
        assertEquals(1, ambiente.repo.atual.size)
        assertTrue(vm.estado.value.finalizado)
    }

    @Test
    fun `arquivo indisponivel na edicao nao e mantido ao salvar`() {
        val pastime = pastimeSintetico(arquivo = arquivoSintetico(uri = uriUm))
        val ambiente = Ambiente(listOf(pastime), persistidas = setOf(uriUm))
        ambiente.fileChecker.acessivel = { false }
        val vm = ambiente.editar(pastime.id)

        val estado = vm.estado.value
        assertEquals(ErroArquivo.ARQUIVO_INDISPONIVEL, estado.erroArquivo)
        assertFalse(estado.bloqueiaSalvar)
        vm.aoSalvar()
        val atualizado = ambiente.repo.atual.single()
        assertNull(atualizado.linkedFile)
        assertFalse(ambiente.store.possuiLeitura(uriUm))
        assertTrue(vm.estado.value.finalizado)
    }

    @Test
    fun `app indisponivel na edicao permanece visivel e pode ser trocado`() {
        val pastime = pastimeSintetico(pacote = pacote, rotulo = rotulo)
        val ambiente = Ambiente(listOf(pastime))
        ambiente.appChecker.estados = mapOf(pacote to DisponibilidadeApp.NAO_INSTALADO)
        val vm = ambiente.editar(pastime.id)

        val antes = vm.estado.value
        assertEquals(rotulo, antes.app?.rotulo)
        assertFalse(antes.app?.disponivel == true)

        vm.aoSelecionarApp("com.exemplo.novo", "Outro app")
        assertTrue(
            vm.estado.value.app
                ?.disponivel == true,
        )
        assertEquals(
            "Outro app",
            vm.estado.value.app
                ?.rotulo,
        )
    }

    @Test
    fun `descartar com alteracoes exige confirmacao e libera uri efemera`() {
        val ambiente = Ambiente()
        val vm = ambiente.adicionar()
        assertFalse(vm.temAlteracoes())
        vm.aoSelecionarApp(pacote, rotulo)
        vm.aoSelecionarArquivo(uriUm)
        assertTrue(vm.temAlteracoes())
        assertTrue(vm.aoSolicitarSaida())
        assertFalse(vm.estado.value.finalizado)

        vm.aoConfirmarDescarte()
        assertTrue(vm.estado.value.finalizado)
        assertFalse(ambiente.store.possuiLeitura(uriUm))
        assertTrue(ambiente.repo.atual.isEmpty())
    }

    @Test
    fun `sem alteracoes volta direto`() {
        val ambiente = Ambiente()
        val vm = ambiente.adicionar()
        assertFalse(vm.aoSolicitarSaida())
        assertTrue(vm.estado.value.finalizado)
    }

    @Test
    fun `remover no modo editar apaga do repositorio e libera permissao`() {
        val pastime = pastimeSintetico(arquivo = arquivoSintetico(uri = uriUm))
        val ambiente = Ambiente(listOf(pastime), persistidas = setOf(uriUm))
        val vm = ambiente.editar(pastime.id)
        vm.aoRemover()

        assertTrue(ambiente.repo.atual.isEmpty())
        assertTrue(vm.estado.value.finalizado)
        assertFalse(ambiente.store.possuiLeitura(uriUm))
    }

    @Test
    fun `falha ao remover mantem formulario com erro`() {
        val pastime = pastimeSintetico()
        val ambiente = Ambiente(listOf(pastime))
        ambiente.repo.falhaRemocao = true
        val vm = ambiente.editar(pastime.id)
        vm.aoRemover()

        assertTrue(vm.estado.value.erroRemocao)
        assertFalse(vm.estado.value.finalizado)
        assertEquals(1, ambiente.repo.atual.size)
    }

    @Test
    fun `falha de leitura na edicao permite tentar novamente`() {
        val pastime = pastimeSintetico()
        val ambiente = Ambiente()
        val vm = ambiente.editar(pastime.id)
        assertTrue(vm.estado.value.erroLeitura)

        ambiente.repo.definirLista(listOf(pastime))
        vm.tentarNovamenteCarregar()
        assertFalse(vm.estado.value.erroLeitura)
        assertEquals(
            pastime.id,
            ambiente.repo.atual
                .single()
                .id,
        )
    }
}
