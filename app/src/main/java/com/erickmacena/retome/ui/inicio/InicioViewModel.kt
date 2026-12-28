package com.erickmacena.retome.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.erickmacena.retome.data.pastime.EstadoPassatempos
import com.erickmacena.retome.data.pastime.PastimeRepository
import com.erickmacena.retome.data.pastime.sincronizarRotulosDisponiveis
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.sessao.ResultadoInicioSessao
import com.erickmacena.retome.data.sessao.StartSessionForPastime
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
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

sealed interface InicioUiState {
    data object Carregando : InicioUiState

    data object ErroLeitura : InicioUiState

    data class Conteudo(
        val itens: List<ItemPastime>,
        val permissoes: EstadoPermissoes,
    ) : InicioUiState
}

class InicioViewModel(
    private val repositorio: PastimeRepository,
    private val gerenciadorPermissoes: GerenciadorPermissoes,
    private val avaliador: AvaliadorDisponibilidade,
    private val iconeProvider: PastimeIconProvider,
    private val catalogo: InstalledAppCatalog,
    private val startSessionForPastime: StartSessionForPastime,
) : ViewModel() {
    private val _estado = MutableStateFlow<InicioUiState>(InicioUiState.Carregando)
    val estado: StateFlow<InicioUiState> = _estado.asStateFlow()

    private val _falhaAbertura = MutableStateFlow<ItemPastime?>(null)
    val falhaAbertura: StateFlow<ItemPastime?> = _falhaAbertura.asStateFlow()

    private var passatempos: List<Pastime>? = null
    private var coleta: Job? = null
    private var iniciandoSessao = false

    init {
        iniciarLeitura()
    }

    fun tentarNovamente() {
        iniciarLeitura()
    }

    fun aoRetomar() {
        passatempos?.let { publicar(it) }
    }

    fun atualizarPermissoes() {
        aoRetomar()
    }

    fun iniciarSessao(item: ItemPastime) {
        if (iniciandoSessao) return
        iniciandoSessao = true
        viewModelScope.launch {
            try {
                when (val resultado = startSessionForPastime.executar(item.pastime)) {
                    ResultadoInicioSessao.Iniciada,
                    ResultadoInicioSessao.SessaoJaAtiva,
                    -> Unit

                    ResultadoInicioSessao.SemAcessoUso -> aoRetomar()
                    is ResultadoInicioSessao.Indisponivel -> aoRetomar()
                    is ResultadoInicioSessao.FalhaAbertura -> _falhaAbertura.value = item
                }
            } finally {
                iniciandoSessao = false
            }
        }
    }

    fun fecharFalhaAbertura() {
        _falhaAbertura.value = null
        aoRetomar()
    }

    private fun iniciarLeitura() {
        coleta?.cancel()
        passatempos = null
        _estado.value = InicioUiState.Carregando
        coleta =
            viewModelScope.launch {
                repositorio.observePastimes().collect { estado ->
                    when (estado) {
                        EstadoPassatempos.ErroLeitura -> {
                            passatempos = null
                            _estado.value = InicioUiState.ErroLeitura
                        }

                        is EstadoPassatempos.Carregado -> {
                            passatempos = estado.passatempos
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
        val permissoes = gerenciadorPermissoes.estadoAtual()
        val itens =
            lista.map { pastime ->
                montarItemPastime(
                    pastime = pastime,
                    avaliador = avaliador,
                    iconeProvider = iconeProvider,
                )
            }
        _estado.value =
            InicioUiState.Conteudo(
                itens = itens,
                permissoes = permissoes,
            )
    }
}
