package com.erickmacena.retome.ui.pastimes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.erickmacena.retome.platform.pacote.AppInstalado
import com.erickmacena.retome.platform.pacote.InstalledAppCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface EscolherAppUiState {
    data object Carregando : EscolherAppUiState

    data class Lista(
        val apps: List<AppInstalado>,
    ) : EscolherAppUiState

    data object Vazio : EscolherAppUiState

    data object Erro : EscolherAppUiState
}

class EscolherAppViewModel(
    private val catalogo: InstalledAppCatalog,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _estado = MutableStateFlow<EscolherAppUiState>(EscolherAppUiState.Carregando)
    val estado: StateFlow<EscolherAppUiState> = _estado.asStateFlow()

    private var carga: Job? = null

    init {
        carregar()
    }

    fun tentarNovamente() {
        carregar()
    }

    private fun carregar() {
        carga?.cancel()
        _estado.value = EscolherAppUiState.Carregando
        carga =
            viewModelScope.launch {
                val resultado =
                    try {
                        withContext(ioDispatcher) { catalogo.listarAppsLancaveis() }
                    } catch (erro: CancellationException) {
                        throw erro
                    } catch (_: Exception) {
                        null
                    }
                _estado.value =
                    when {
                        resultado == null -> EscolherAppUiState.Erro
                        resultado.isEmpty() -> EscolherAppUiState.Vazio
                        else -> EscolherAppUiState.Lista(resultado)
                    }
            }
    }
}
