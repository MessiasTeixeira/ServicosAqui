package com.example.servicosaqui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicosaqui.data.FavoritoRepository
import com.example.servicosaqui.data.paraFavorito
import com.example.servicosaqui.model.Anuncio
import com.example.servicosaqui.model.AnuncioDao
import com.example.servicosaqui.model.AuthRepository
import com.example.servicosaqui.model.linkWhatsapp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUIState(
    val anuncio: Anuncio? = null,
    val favorito: Boolean = false,
    val carregando: Boolean = false,
    val erro: String? = null,
    val buscandoContato: Boolean = false,
    val erroContato: String? = null,
    val precisaLogin: Boolean = false,
    val linkWhatsapp: String? = null
)

class PerfilViewModel(
    private val dao: AnuncioDao,
    private val favoritoRepository: FavoritoRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PerfilUIState())
    val uiState: StateFlow<PerfilUIState> = _uiState

    fun carregar(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true, erro = null) }
            try {
                val anuncio = dao.buscarPorId(id)
                val favorito = favoritoRepository.ehFavorito(id)
                _uiState.update {
                    it.copy(
                        anuncio = anuncio,
                        favorito = favorito,
                        carregando = false,
                        erro = if (anuncio == null) "Este anúncio não está mais disponível." else null
                    )
                }
            } catch (e: FirebaseFirestoreException) {
                val mensagem = if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    "Este anúncio não está mais disponível."
                } else {
                    "Não foi possível carregar o perfil. Verifique a conexão e tente de novo."
                }
                _uiState.update { it.copy(carregando = false, erro = mensagem) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(carregando = false, erro = "Não foi possível carregar o perfil. Verifique a conexão e tente de novo.")
                }
            }
        }
    }

    fun alternarFavorito() {
        val anuncio = _uiState.value.anuncio ?: return
        viewModelScope.launch {
            try {
                if (_uiState.value.favorito) {
                    favoritoRepository.remover(anuncio.paraFavorito())
                } else {
                    favoritoRepository.adicionar(anuncio)
                }
                _uiState.update { it.copy(favorito = !it.favorito) }
            } catch (e: Exception) {
                _uiState.update { it.copy(erro = "Não foi possível atualizar os favoritos. Tente de novo.") }
            }
        }
    }

    fun contatar() {
        val anuncio = _uiState.value.anuncio ?: return
        if (authRepository.uidAtual() == null) {
            _uiState.update { it.copy(precisaLogin = true) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(buscandoContato = true, erroContato = null) }
            try {
                val whatsapp = dao.buscarWhatsapp(anuncio.id)
                if (whatsapp == null) {
                    _uiState.update { it.copy(buscandoContato = false, erroContato = "Este prestador ainda não informou o WhatsApp.") }
                } else {
                    _uiState.update { it.copy(buscandoContato = false, linkWhatsapp = linkWhatsapp(whatsapp)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(buscandoContato = false, erroContato = "Não foi possível buscar o contato. Tente de novo.") }
            }
        }
    }

    fun navegacaoFeita() {
        _uiState.update { it.copy(precisaLogin = false, linkWhatsapp = null) }
    }
}
