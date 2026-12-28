package com.erickmacena.retome.ui.historico

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.erickmacena.retome.data.sessao.ResultadoLeituraSessoes
import com.erickmacena.retome.data.sessao.SessaoRepository
import com.erickmacena.retome.domain.historico.HistoricoPeriodo
import com.erickmacena.retome.domain.historico.HistoricoSessoes
import com.erickmacena.retome.domain.historico.PeriodoHistorico
import com.erickmacena.retome.domain.sessao.Sessao
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

sealed interface HistoricoUiState {
    data object Carregando : HistoricoUiState

    data object ErroLeitura : HistoricoUiState

    data object Vazio : HistoricoUiState

    data class Dados(
        val periodo: PeriodoHistorico,
        val historico: HistoricoPeriodo,
        val avisoLinhasInvalidas: Boolean,
        val erroExportacao: Boolean = false,
    ) : HistoricoUiState
}

class HistoricoViewModel(
    private val repositorio: SessaoRepository,
    private val agora: () -> Instant,
    private val fuso: ZoneId,
) : ViewModel() {
    private val _estado = MutableStateFlow<HistoricoUiState>(HistoricoUiState.Carregando)
    val estado: StateFlow<HistoricoUiState> = _estado.asStateFlow()

    private var sessoes: List<Sessao> = emptyList()
    private var linhasInvalidas = false
    private var periodoSelecionado = PeriodoHistorico.SEMANA
    private var leitura: Job? = null

    init {
        carregar()
    }

    fun aoRetomar() {
        if (_estado.value != HistoricoUiState.Carregando) carregar()
    }

    fun tentarNovamente() {
        carregar()
    }

    fun selecionarPeriodo(periodo: PeriodoHistorico) {
        if (periodo == periodoSelecionado) return
        periodoSelecionado = periodo
        if (_estado.value is HistoricoUiState.Dados) publicarDados()
    }

    fun registrarErroExportacao() {
        val atual = _estado.value
        if (atual is HistoricoUiState.Dados) {
            _estado.value = atual.copy(erroExportacao = true)
        }
    }

    fun limparErroExportacao() {
        val atual = _estado.value
        if (atual is HistoricoUiState.Dados && atual.erroExportacao) {
            _estado.value = atual.copy(erroExportacao = false)
        }
    }

    private fun carregar() {
        leitura?.cancel()
        _estado.value = HistoricoUiState.Carregando
        leitura =
            viewModelScope.launch {
                when (val resultado = repositorio.lerSessoes()) {
                    is ResultadoLeituraSessoes.Sucesso -> {
                        sessoes = resultado.sessoes
                        linhasInvalidas = resultado.linhasInvalidas > 0
                        if (sessoes.isEmpty()) {
                            _estado.value = HistoricoUiState.Vazio
                        } else {
                            publicarDados()
                        }
                    }

                    ResultadoLeituraSessoes.Erro -> _estado.value = HistoricoUiState.ErroLeitura
                }
            }
    }

    private fun publicarDados() {
        val periodo = periodoSelecionado
        val historico = HistoricoSessoes.calcular(sessoes, periodo, agora(), fuso)
        _estado.value =
            HistoricoUiState.Dados(
                periodo = periodo,
                historico = historico,
                avisoLinhasInvalidas = linhasInvalidas,
            )
    }
}
