package com.example.servicosaqui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicosaqui.model.AuthRepository
import com.example.servicosaqui.model.CampoConta
import com.example.servicosaqui.model.validarCadastro
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CadastroUIState(
    val nome: String = "",
    val email: String = "",
    val senha: String = "",
    val confirmacao: String = "",
    val tipo: String? = null,
    val camposInvalidos: Set<CampoConta> = emptySet(),
    val carregando: Boolean = false,
    val erro: String? = null,
    val cadastrado: Boolean = false
)

class CadastroViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CadastroUIState())
    val uiState: StateFlow<CadastroUIState> = _uiState

    fun alterarNome(nome: String) {
        _uiState.update { it.copy(nome = nome, camposInvalidos = it.camposInvalidos - CampoConta.NOME) }
    }

    fun alterarEmail(email: String) {
        _uiState.update { it.copy(email = email, camposInvalidos = it.camposInvalidos - CampoConta.EMAIL) }
    }

    fun alterarSenha(senha: String) {
        _uiState.update { it.copy(senha = senha, camposInvalidos = it.camposInvalidos - CampoConta.SENHA) }
    }

    fun alterarConfirmacao(confirmacao: String) {
        _uiState.update { it.copy(confirmacao = confirmacao, camposInvalidos = it.camposInvalidos - CampoConta.CONFIRMACAO) }
    }

    fun alterarTipo(tipo: String) {
        _uiState.update { it.copy(tipo = tipo, camposInvalidos = it.camposInvalidos - CampoConta.TIPO) }
    }

    fun cadastrar() {
        val estado = _uiState.value
        val invalidos = validarCadastro(estado.nome, estado.email, estado.senha, estado.confirmacao, estado.tipo)
        if (invalidos.isNotEmpty()) {
            _uiState.update { it.copy(camposInvalidos = invalidos) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true, erro = null) }
            try {
                authRepository.cadastrar(estado.nome.trim(), estado.email.trim(), estado.senha, estado.tipo.orEmpty())
                _uiState.update { it.copy(carregando = false, cadastrado = true) }
            } catch (e: Exception) {
                val mensagem = when (e) {
                    is FirebaseAuthUserCollisionException -> "Já existe uma conta com esse e-mail."
                    is FirebaseNetworkException -> "Sem conexão. Verifique a internet e tente de novo."
                    else -> "Não foi possível criar a conta. Tente de novo."
                }
                _uiState.update { it.copy(carregando = false, erro = mensagem) }
            }
        }
    }
}
