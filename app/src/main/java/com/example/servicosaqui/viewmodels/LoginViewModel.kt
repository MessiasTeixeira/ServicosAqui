package com.example.servicosaqui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicosaqui.model.AuthRepository
import com.example.servicosaqui.model.emailValido
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUIState(
    val email: String = "",
    val senha: String = "",
    val carregando: Boolean = false,
    val erro: String? = null,
    val aviso: String? = null,
    val logado: Boolean = false
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUIState())
    val uiState: StateFlow<LoginUIState> = _uiState

    fun alterarEmail(email: String) {
        _uiState.update { it.copy(email = email, erro = null, aviso = null) }
    }

    fun alterarSenha(senha: String) {
        _uiState.update { it.copy(senha = senha, erro = null) }
    }

    fun entrar() {
        val estado = _uiState.value
        if (!emailValido(estado.email) || estado.senha.isEmpty()) {
            _uiState.update { it.copy(erro = "Informe o e-mail e a senha.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true, erro = null, aviso = null) }
            try {
                authRepository.entrar(estado.email.trim(), estado.senha)
                _uiState.update { it.copy(carregando = false, logado = true) }
            } catch (e: Exception) {
                val mensagem = when (e) {
                    is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> "E-mail ou senha incorretos."
                    is FirebaseNetworkException -> "Sem conexão. Verifique a internet e tente de novo."
                    else -> "Não foi possível entrar. Tente de novo."
                }
                _uiState.update { it.copy(carregando = false, erro = mensagem) }
            }
        }
    }

    fun esqueciSenha() {
        val email = _uiState.value.email.trim()
        if (!emailValido(email)) {
            _uiState.update { it.copy(erro = "Digite seu e-mail acima para redefinir a senha.") }
            return
        }
        viewModelScope.launch {
            try {
                authRepository.redefinirSenha(email)
                _uiState.update { it.copy(erro = null, aviso = "Se houver uma conta com esse e-mail, enviamos um link para criar uma nova senha.") }
            } catch (e: Exception) {
                _uiState.update { it.copy(erro = "Não foi possível enviar o e-mail. Tente de novo.") }
            }
        }
    }
}
