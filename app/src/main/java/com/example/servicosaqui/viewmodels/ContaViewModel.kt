package com.example.servicosaqui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicosaqui.model.AuthRepository
import com.example.servicosaqui.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContaUIState(
    val logado: Boolean = false,
    val usuario: Usuario? = null,
    val email: String = "",
    val carregando: Boolean = false,
    val erro: String? = null
)

class ContaViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ContaUIState())
    val uiState: StateFlow<ContaUIState> = _uiState

    fun carregar() {
        if (authRepository.uidAtual() == null) {
            _uiState.value = ContaUIState()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(logado = true, email = authRepository.emailAtual(), carregando = true, erro = null) }
            try {
                val usuario = authRepository.usuarioAtual()
                _uiState.update { it.copy(usuario = usuario, carregando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(carregando = false, erro = "Não foi possível carregar seus dados. Verifique a conexão.") }
            }
        }
    }

    fun sair() {
        authRepository.sair()
        _uiState.value = ContaUIState()
    }
}
