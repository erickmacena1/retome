package com.erickmacena.retome.ui.passatempos

import com.erickmacena.retome.data.pastime.GerenciadorPastimes
import com.erickmacena.retome.data.preferencias.Preferencias
import com.erickmacena.retome.fakes.FakeAppAvailabilityChecker
import com.erickmacena.retome.fakes.FakeAppFileAcceptanceChecker
import com.erickmacena.retome.fakes.FakeFileAvailabilityChecker
import com.erickmacena.retome.fakes.FakeInstalledAppCatalog
import com.erickmacena.retome.fakes.FakePastimeIconProvider
import com.erickmacena.retome.fakes.FakePastimeRepository
import com.erickmacena.retome.fakes.FakePreferenciasRepository
import com.erickmacena.retome.fakes.FakeUriPermissionStore
import com.erickmacena.retome.fakes.MainDispatcherRule
import com.erickmacena.retome.fakes.arquivoSintetico
import com.erickmacena.retome.fakes.pastimeSintetico
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PassatemposViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val uri = "content://provedor-sintetico/documentos/meu-livro"

    private fun criar(
        repo: FakePastimeRepository,
        store: FakeUriPermissionStore = FakeUriPermissionStore(),
    ): PassatemposViewModel {
        val gerenciador =
            GerenciadorPastimes(
                repositorio = repo,
                permissoesArquivo = LinkedFilePermissionManager(store),
                preferenciasRepository = FakePreferenciasRepository(Preferencias()),
            )
        return PassatemposViewModel(
            repositorio = repo,
            gerenciador = gerenciador,
            avaliador =
                AvaliadorDisponibilidade(
                    FakeAppAvailabilityChecker(),
                    FakeFileAvailabilityChecker(),
                    FakeAppFileAcceptanceChecker(),
                ),
            iconeProvider = FakePastimeIconProvider(),
            catalogo = FakeInstalledAppCatalog(),
        )
    }

    @Test
    fun `lista itens e remocao atualiza a lista e libera permissao`() {
        val pastime = pastimeSintetico(arquivo = arquivoSintetico(uri = uri))
        val repo = FakePastimeRepository(listOf(pastime))
        val store = FakeUriPermissionStore(setOf(uri))
        val vm = criar(repo, store)
        assertEquals(1, (vm.estado.value as PassatemposUiState.Carregado).itens.size)

        vm.remover(pastime.id)
        assertTrue(repo.atual.isEmpty())
        assertTrue((vm.estado.value as PassatemposUiState.Carregado).itens.isEmpty())
        assertFalse(store.possuiLeitura(uri))
        assertFalse(vm.erroRemocao.value)
    }

    @Test
    fun `falha ao remover mantem item e sinaliza erro`() {
        val pastime = pastimeSintetico()
        val repo = FakePastimeRepository(listOf(pastime))
        repo.falhaRemocao = true
        val vm = criar(repo)
        vm.remover(pastime.id)

        assertEquals(1, repo.atual.size)
        assertEquals(1, (vm.estado.value as PassatemposUiState.Carregado).itens.size)
        assertTrue(vm.erroRemocao.value)
    }

    @Test
    fun `erro de leitura permite tentar novamente`() {
        val repo = FakePastimeRepository()
        repo.definirErroLeitura()
        val vm = criar(repo)
        assertEquals(PassatemposUiState.ErroLeitura, vm.estado.value)

        repo.definirLista(listOf(pastimeSintetico()))
        vm.tentarNovamente()
        assertEquals(1, (vm.estado.value as PassatemposUiState.Carregado).itens.size)
    }
}
