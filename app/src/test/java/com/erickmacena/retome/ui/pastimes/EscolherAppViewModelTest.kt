package com.erickmacena.retome.ui.pastimes

import com.erickmacena.retome.fakes.FakeInstalledAppCatalog
import com.erickmacena.retome.fakes.MainDispatcherRule
import com.erickmacena.retome.platform.pacote.AppInstalado
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EscolherAppViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @get:Rule
    val main = MainDispatcherRule(dispatcher)

    private val app = AppInstalado(pacote = "com.exemplo.app", rotulo = "App de teste", icone = null)

    @Test
    fun `carrega lista depois do estado carregando`() {
        val catalogo = FakeInstalledAppCatalog(apps = listOf(app))
        val vm = EscolherAppViewModel(catalogo, dispatcher)

        assertEquals(EscolherAppUiState.Carregando, vm.estado.value)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(EscolherAppUiState.Lista(listOf(app)), vm.estado.value)
    }

    @Test
    fun `lista vazia resulta em estado vazio`() {
        val vm = EscolherAppViewModel(FakeInstalledAppCatalog(), dispatcher)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(EscolherAppUiState.Vazio, vm.estado.value)
    }

    @Test
    fun `erro no catalogo permite tentar novamente`() {
        val catalogo = FakeInstalledAppCatalog(apps = listOf(app), falha = true)
        val vm = EscolherAppViewModel(catalogo, dispatcher)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(EscolherAppUiState.Erro, vm.estado.value)

        catalogo.falha = false
        vm.tentarNovamente()
        assertEquals(EscolherAppUiState.Carregando, vm.estado.value)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(EscolherAppUiState.Lista(listOf(app)), vm.estado.value)
    }
}
