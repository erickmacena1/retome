package com.erickmacena.retome.ui.passatempos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.erickmacena.retome.data.pastime.EstadoPassatempos
import com.erickmacena.retome.data.pastime.GerenciadorPastimes
import com.erickmacena.retome.data.pastime.PastimeRepository
import com.erickmacena.retome.data.pastime.ResultadoGravacao
import com.erickmacena.retome.data.pastime.sincronizarRotulosDisponiveis
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.pacote.InstalledAppCatalog
import com.erickmacena.retome.platform.pacote.PastimeIconProvider
import com.erickmacena.retome.ui.pastimes.ItemPastime
import com.erickmacena.retome.ui.pastimes.montarItemPastime
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PassatemposUiState {
    data object Carregando : PassatemposUiState

    data object ErroLeitura : PassatemposUiState

    data class Carregado(
        val itens: List<ItemPastime>,
    ) : PassatemposUiState
}

class PassatemposViewModel(
    private val repositorio: PastimeRepository,
    private val gerenciador: GerenciadorPastimes,
    private val avaliador: AvaliadorDisponibilidade,
    private val iconeProvider: PastimeIconProvider,
    private val catalogo: InstalledAppCatalog,
) : ViewModel() {
    private val _estado = MutableStateFlow<PassatemposUiState>(PassatemposUiState.Carregando)
    val estado: StateFlow<PassatemposUiState> = _estado.asStateFlow()

    private val _erroRemocao = MutableStateFlow(false)
    val erroRemocao: StateFlow<Boolean> = _erroRemocao.asStateFlow()

    private var coleta: Job? = null

    init {
        iniciarLeitura()
    }

    fun tentarNovamente() {
        _erroRemocao.value = false
        iniciarLeitura()
    }

    fun aoRetomar() {
        if (_estado.value is PassatemposUiState.Carregado) iniciarLeitura()
    }

    fun remover(id: PastimeId) {
        viewModelScope.launch {
            _erroRemocao.value = false
            val resultado = gerenciador.remover(id)
            _erroRemocao.value = resultado != ResultadoGravacao.SUCESSO
        }
    }

    private fun iniciarLeitura() {
        coleta?.cancel()
        _estado.value = PassatemposUiState.Carregando
        coleta =
            viewModelScope.launch {
                repositorio.observePastimes().collect { estado ->
                    when (estado) {
                        EstadoPassatempos.ErroLeitura -> _estado.value = PassatemposUiState.ErroLeitura
                        is EstadoPassatempos.Carregado -> {
                            val lista =
                                sincronizarRotulosDisponiveis(
                                    repositorio = repositorio,
                                    catalogo = catalogo,
                                    avaliador = avaliador,
                                    lista = estado.passatempos,
                                )
                            publicar(lista)
                        }
                    }
                }
            }
    }

    private fun publicar(lista: List<Pastime>) {
        _estado.value =
            PassatemposUiState.Carregado(
                itens =
                    lista.map { pastime ->
                        montarItemPastime(
                            pastime = pastime,
                            avaliador = avaliador,
                            iconeProvider = iconeProvider,
                        )
                    },
            )
    }
}
