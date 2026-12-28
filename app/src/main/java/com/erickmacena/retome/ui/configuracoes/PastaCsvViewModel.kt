package com.erickmacena.retome.ui.configuracoes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.data.sessao.ResultadoOperacaoPasta
import com.erickmacena.retome.data.sessao.SessaoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PastaCsvUiState(
    val uri: String? = null,
    val rotulo: String? = null,
    val conflitoUri: String? = null,
    val erro: Boolean = false,
) {
    val conflito: Boolean
        get() = conflitoUri != null
}

class PastaCsvViewModel(
    preferenciasRepository: PreferenciasRepository,
    private val repositorio: SessaoRepository,
    private val rotuloPasta: (String?) -> String?,
) : ViewModel() {
    private val _estado = MutableStateFlow(PastaCsvUiState())
    val estado: StateFlow<PastaCsvUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            preferenciasRepository.preferencias.collect { prefs ->
                _estado.update { atual ->
                    atual.copy(
                        uri = prefs.pastaCsvUri,
                        rotulo = rotuloPasta(prefs.pastaCsvUri),
                    )
                }
            }
        }
    }

    fun aoSelecionarPasta(uri: String?) {
        if (uri == null) return
        _estado.update { atual -> atual.copy(conflitoUri = null, erro = false) }
        viewModelScope.launch {
            when (repositorio.selecionarPasta(uri)) {
                ResultadoOperacaoPasta.SUCESSO ->
                    _estado.update { atual ->
                        atual.copy(uri = uri, rotulo = rotuloPasta(uri), conflitoUri = null, erro = false)
                    }

                ResultadoOperacaoPasta.CONFLITO ->
                    _estado.update { atual -> atual.copy(conflitoUri = uri, erro = false) }

                ResultadoOperacaoPasta.ERRO ->
                    _estado.update { atual -> atual.copy(conflitoUri = null, erro = true) }
            }
        }
    }

    fun cancelarConflito() {
        _estado.update { atual -> atual.copy(conflitoUri = null) }
    }

    fun confirmarSubstituicao() {
        val uri = _estado.value.conflitoUri ?: return
        _estado.update { atual -> atual.copy(conflitoUri = null) }
        viewModelScope.launch {
            val resultado = repositorio.substituirPasta(uri)
            _estado.update { atual ->
                if (resultado == ResultadoOperacaoPasta.SUCESSO) {
                    atual.copy(uri = uri, rotulo = rotuloPasta(uri), erro = false)
                } else {
                    atual.copy(erro = true)
                }
            }
        }
    }

    fun limparErro() {
        _estado.update { atual -> atual.copy(erro = false) }
    }
}
