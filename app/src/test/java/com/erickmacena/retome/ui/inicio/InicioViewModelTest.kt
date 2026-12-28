package com.erickmacena.retome.ui.inicio

import com.erickmacena.retome.data.sessao.EstadoSessaoAtivaEmMemoria
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.fakes.FakeAppAvailabilityChecker
import com.erickmacena.retome.fakes.FakeAppFileAcceptanceChecker
import com.erickmacena.retome.fakes.FakeControladorServicoSessao
import com.erickmacena.retome.fakes.FakeFileAvailabilityChecker
import com.erickmacena.retome.fakes.FakeGerenciadorPermissoes
import com.erickmacena.retome.fakes.FakeInstalledAppCatalog
import com.erickmacena.retome.fakes.FakePastimeIconProvider
import com.erickmacena.retome.fakes.FakePastimeRepository
import com.erickmacena.retome.fakes.FakeResolvedorIntentsAbertura
import com.erickmacena.retome.fakes.MainDispatcherRule
import com.erickmacena.retome.fakes.arquivoSintetico
import com.erickmacena.retome.fakes.criarStartSessionForPastime
import com.erickmacena.retome.fakes.pastimeSintetico
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.pacote.DisponibilidadeApp
import com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class InicioViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private fun permissoesConcedidas() =
        FakeGerenciadorPermissoes(
            EstadoPermissoes(
                acessoUso = StatusPermissao.CONCEDIDA,
                notificacoes = StatusPermissao.CONCEDIDA,
            ),
        )

    private fun criar(
        repo: FakePastimeRepository,
        permissoes: FakeGerenciadorPermissoes = FakeGerenciadorPermissoes(),
        apps: FakeAppAvailabilityChecker = FakeAppAvailabilityChecker(),
        arquivos: FakeFileAvailabilityChecker = FakeFileAvailabilityChecker(),
        aceite: FakeAppFileAcceptanceChecker = FakeAppFileAcceptanceChecker(),
        catalogo: FakeInstalledAppCatalog = FakeInstalledAppCatalog(),
        estadoSessao: EstadoSessaoAtivaEmMemoria = EstadoSessaoAtivaEmMemoria(),
        servico: FakeControladorServicoSessao = FakeControladorServicoSessao(),
        resolvedor: FakeResolvedorIntentsAbertura = FakeResolvedorIntentsAbertura(),
    ): InicioViewModel {
        val avaliador = AvaliadorDisponibilidade(apps, arquivos, aceite)
        return InicioViewModel(
            repositorio = repo,
            gerenciadorPermissoes = permissoes,
            avaliador = avaliador,
            iconeProvider = FakePastimeIconProvider(),
            catalogo = catalogo,
            startSessionForPastime =
                criarStartSessionForPastime(
                    gerenciadorPermissoes = permissoes,
                    avaliador = avaliador,
                    estadoSessao = estadoSessao,
                    servicoSessao = servico,
                    resolvedor = resolvedor,
                ),
        )
    }

    @Test
    fun `lista passatempos com nome exibido secundario e problema de disponibilidade`() {
        val indisponivel = "content://provedor-sintetico/documentos/indisponivel"
        val repo =
            FakePastimeRepository(
                listOf(
                    pastimeSintetico(id = "1", nome = "Meu livro", rotulo = "Nome do app"),
                    pastimeSintetico(id = "2", nome = null, rotulo = "Nome do app"),
                    pastimeSintetico(
                        id = "3",
                        nome = "Meus exercicios",
                        arquivo = arquivoSintetico(uri = indisponivel),
                    ),
                    pastimeSintetico(id = "4", pacote = "com.app.ausente", nome = null),
                ),
            )
        val vm =
            criar(
                repo = repo,
                apps = FakeAppAvailabilityChecker(mapOf("com.app.ausente" to DisponibilidadeApp.NAO_INSTALADO)),
                arquivos = FakeFileAvailabilityChecker { it != indisponivel },
            )

        val estado = vm.estado.value as InicioUiState.Conteudo
        assertEquals(4, estado.itens.size)
        assertEquals("Meu livro", estado.itens[0].nomeExibido)
        assertEquals("Nome do app", estado.itens[0].nomeAppSecundario)
        assertEquals("Nome do app", estado.itens[1].nomeExibido)
        assertEquals(null, estado.itens[1].nomeAppSecundario)
        assertEquals(ProblemaDisponibilidade.ARQUIVO_INDISPONIVEL, estado.itens[2].problema)
        assertEquals(ProblemaDisponibilidade.APP_INDISPONIVEL, estado.itens[3].problema)
        assertEquals("Meus exercicios", estado.itens[2].nomeExibido)
        assertEquals("Nome do app", estado.itens[2].nomeAppSecundario)
    }

    @Test
    fun `erro de leitura permite tentar novamente`() {
        val repo = FakePastimeRepository()
        repo.definirErroLeitura()
        val vm = criar(repo)
        assertEquals(InicioUiState.ErroLeitura, vm.estado.value)

        repo.definirLista(listOf(pastimeSintetico()))
        vm.tentarNovamente()
        val estado = vm.estado.value
        assertTrue(estado is InicioUiState.Conteudo)
        assertEquals(1, (estado as InicioUiState.Conteudo).itens.size)
    }

    @Test
    fun `permissoes sao relidas ao retomar`() {
        val permissoes =
            FakeGerenciadorPermissoes(
                EstadoPermissoes(
                    acessoUso = StatusPermissao.PENDENTE,
                    notificacoes = StatusPermissao.PENDENTE,
                ),
            )
        val vm = criar(FakePastimeRepository(listOf(pastimeSintetico())), permissoes = permissoes)
        val antes = vm.estado.value as InicioUiState.Conteudo
        assertEquals(StatusPermissao.PENDENTE, antes.permissoes.acessoUso)

        permissoes.estado =
            EstadoPermissoes(
                acessoUso = StatusPermissao.CONCEDIDA,
                notificacoes = StatusPermissao.NEGADA,
            )
        vm.aoRetomar()
        val depois = vm.estado.value as InicioUiState.Conteudo
        assertEquals(StatusPermissao.CONCEDIDA, depois.permissoes.acessoUso)
        assertEquals(StatusPermissao.NEGADA, depois.permissoes.notificacoes)
    }

    @Test
    fun `iniciar passatempo disponivel aciona sessao e abertura`() {
        val servico = FakeControladorServicoSessao()
        val resolvedor = FakeResolvedorIntentsAbertura()
        val estado = EstadoSessaoAtivaEmMemoria()
        val vm =
            criar(
                FakePastimeRepository(listOf(pastimeSintetico())),
                permissoes = permissoesConcedidas(),
                estadoSessao = estado,
                servico = servico,
                resolvedor = resolvedor,
            )
        val item = (vm.estado.value as InicioUiState.Conteudo).itens.single()

        vm.iniciarSessao(item)

        assertNull(vm.falhaAbertura.value)
        assertEquals(1, servico.snapshots.size)
        assertEquals(1, resolvedor.alvos.size)
        assertNotNull(estado.atual())
        assertEquals("com.exemplo.app", estado.atual()?.targetPackage)
    }

    @Test
    fun `sem acesso ao uso nao inicia sessao`() {
        val servico = FakeControladorServicoSessao()
        val resolvedor = FakeResolvedorIntentsAbertura()
        val permissoes =
            FakeGerenciadorPermissoes(
                EstadoPermissoes(acessoUso = StatusPermissao.PENDENTE),
            )
        val vm =
            criar(
                FakePastimeRepository(listOf(pastimeSintetico())),
                permissoes = permissoes,
                servico = servico,
                resolvedor = resolvedor,
            )
        val item = (vm.estado.value as InicioUiState.Conteudo).itens.single()

        vm.iniciarSessao(item)

        assertNull(vm.falhaAbertura.value)
        assertEquals(0, servico.snapshots.size)
        assertEquals(0, resolvedor.consultasNormal)
    }

    @Test
    fun `falha de abertura exibe dialogo e recalcula disponibilidade ao fechar`() {
        val apps = FakeAppAvailabilityChecker()
        val resolvedor = FakeResolvedorIntentsAbertura(temNormal = false)
        val vm =
            criar(
                FakePastimeRepository(listOf(pastimeSintetico())),
                permissoes = permissoesConcedidas(),
                apps = apps,
                resolvedor = resolvedor,
            )
        val item = (vm.estado.value as InicioUiState.Conteudo).itens.single()

        vm.iniciarSessao(item)

        val falha = vm.falhaAbertura.value
        assertNotNull(falha)
        assertEquals(item.pastime.id, falha?.pastime?.id)
        assertTrue(resolvedor.alvos.isEmpty())

        apps.estados = mapOf("com.exemplo.app" to DisponibilidadeApp.DESATIVADO)
        vm.fecharFalhaAbertura()

        assertNull(vm.falhaAbertura.value)
        val atual = (vm.estado.value as InicioUiState.Conteudo).itens.single()
        assertEquals(ProblemaDisponibilidade.APP_INDISPONIVEL, atual.problema)
    }

    @Test
    fun `chamadas repetidas mantem uma unica sessao`() {
        val servico = FakeControladorServicoSessao()
        val resolvedor = FakeResolvedorIntentsAbertura()
        val vm =
            criar(
                FakePastimeRepository(listOf(pastimeSintetico())),
                permissoes = permissoesConcedidas(),
                servico = servico,
                resolvedor = resolvedor,
            )
        val item = (vm.estado.value as InicioUiState.Conteudo).itens.single()

        vm.iniciarSessao(item)
        vm.iniciarSessao(item)

        assertEquals(1, servico.snapshots.size)
        assertEquals(1, resolvedor.alvos.size)
    }

    @Test
    fun `rotulo do app e atualizado quando o app esta disponivel`() {
        val repo = FakePastimeRepository(listOf(pastimeSintetico(rotulo = "Rotulo antigo")))
        val catalogo = FakeInstalledAppCatalog(rotulos = mapOf("com.exemplo.app" to "Nome do app"))
        val vm = criar(repo, catalogo = catalogo)

        val estado = vm.estado.value as InicioUiState.Conteudo
        assertEquals("Nome do app", repo.atual.single().appLabel)
        assertEquals("Meu livro", estado.itens.single().nomeExibido)
        assertEquals("Nome do app", estado.itens.single().nomeAppSecundario)
    }
}
