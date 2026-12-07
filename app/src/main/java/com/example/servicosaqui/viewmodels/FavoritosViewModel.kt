package com.example.servicosaqui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicosaqui.data.FavoritoEntity
import com.example.servicosaqui.data.FavoritoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritosUIState(
    val favoritos: List<FavoritoEntity> = emptyList(),
    val carregando: Boolean = false,
    val erro: String? = null
)

class FavoritosViewModel(private val repository: FavoritoRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(FavoritosUIState())
    val uiState: StateFlow<FavoritosUIState> = _uiState

    fun carregar() {
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true, erro = null) }
            try {
                val favoritos = repository.listarTodos()
                _uiState.update { it.copy(favoritos = favoritos, carregando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(carregando = false, erro = "Não foi possível carregar os favoritos.") }
            }
        }
    }

    fun remover(favorito: FavoritoEntity) {
        viewModelScope.launch {
            try {
                repository.remover(favorito)
                carregar()
            } catch (e: Exception) {
                _uiState.update { it.copy(erro = "Não foi possível remover o favorito. Tente de novo.") }
            }
        }
    }
}
