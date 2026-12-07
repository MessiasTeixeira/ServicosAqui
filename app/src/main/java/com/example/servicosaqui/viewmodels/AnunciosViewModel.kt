package com.example.servicosaqui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicosaqui.model.Anuncio
import com.example.servicosaqui.model.AnuncioDao
import com.example.servicosaqui.model.AuthRepository
import com.example.servicosaqui.model.TipoUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnunciosUIState(
    val logado: Boolean = false,
    val prestador: Boolean = false,
    val anuncio: Anuncio? = null,
    val carregando: Boolean = false,
    val erro: String? = null
)

class AnunciosViewModel(
    private val dao: AnuncioDao,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AnunciosUIState())
    val uiState: StateFlow<AnunciosUIState> = _uiState

    fun carregar() {
        val uid = authRepository.uidAtual()
        if (uid == null) {
            _uiState.value = AnunciosUIState()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(logado = true, carregando = true, erro = null) }
            try {
                val usuario = authRepository.usuarioAtual()
                val prestador = usuario?.tipo == TipoUsuario.PRESTADOR
                val anuncio = if (prestador) dao.buscarPorId(uid) else null
                _uiState.update { it.copy(prestador = prestador, anuncio = anuncio, carregando = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(carregando = false, erro = "Não foi possível carregar seu anúncio. Verifique a conexão e tente de novo.")
                }
            }
        }
    }

    fun alternarAtivo() {
        val anuncio = _uiState.value.anuncio ?: return
        viewModelScope.launch {
            try {
                dao.salvar(anuncio.copy(ativo = !anuncio.ativo))
                carregar()
            } catch (e: Exception) {
                _uiState.update { it.copy(erro = "Não foi possível atualizar o anúncio. Tente de novo.") }
            }
        }
    }

    fun excluir() {
        val anuncio = _uiState.value.anuncio ?: return
        viewModelScope.launch {
            try {
                dao.excluir(anuncio)
                carregar()
            } catch (e: Exception) {
                _uiState.update { it.copy(erro = "Não foi possível excluir o anúncio. Tente de novo.") }
            }
        }
    }
}
