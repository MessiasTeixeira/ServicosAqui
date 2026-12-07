package com.example.servicosaqui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicosaqui.model.AnuncioDao
import com.example.servicosaqui.model.AuthRepository
import com.example.servicosaqui.model.TipoUsuario
import com.example.servicosaqui.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContaUIState(
    val logado: Boolean = false,
    val uid: String = "",
    val usuario: Usuario? = null,
    val email: String = "",
    val temAnuncio: Boolean = false,
    val carregando: Boolean = false,
    val erro: String? = null
)

class ContaViewModel(
    private val authRepository: AuthRepository,
    private val dao: AnuncioDao
) : ViewModel() {
    private val _uiState = MutableStateFlow(ContaUIState())
    val uiState: StateFlow<ContaUIState> = _uiState

    fun carregar() {
        val uid = authRepository.uidAtual()
        if (uid == null) {
            _uiState.value = ContaUIState()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(logado = true, uid = uid, email = authRepository.emailAtual(), carregando = true, erro = null) }
            try {
                val usuario = authRepository.usuarioAtual()
                val temAnuncio = usuario?.tipo == TipoUsuario.PRESTADOR && dao.buscarPorId(uid) != null
                _uiState.update { it.copy(usuario = usuario, temAnuncio = temAnuncio, carregando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(carregando = false, erro = "Não foi possível carregar seus dados. Verifique a conexão.") }
            }
        }
    }

    fun salvarNome(nome: String) {
        val usuario = _uiState.value.usuario ?: return
        if (nome.isBlank()) {
            _uiState.update { it.copy(erro = "O nome não pode ficar vazio.") }
            return
        }
        viewModelScope.launch {
            try {
                authRepository.atualizarNome(usuario, nome.trim())
                _uiState.update { it.copy(usuario = usuario.copy(nome = nome.trim()), erro = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(erro = "Não foi possível salvar o nome. Tente de novo.") }
            }
        }
    }

    fun sair() {
        authRepository.sair()
        _uiState.value = ContaUIState()
    }
}
