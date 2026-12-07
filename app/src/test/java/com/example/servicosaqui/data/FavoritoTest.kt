package com.example.servicosaqui.data

import com.example.servicosaqui.model.Anuncio
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoritoTest {
    @Test
    fun anuncioViraFavoritoComOsDadosDoCard() {
        val anuncio = Anuncio(
            id = "abc",
            nome = "Maria Limpeza",
            categoria = "Limpeza",
            descricao = "Faxina completa",
            areaAtendida = "Manaíra — João Pessoa/PB",
            ativo = true
        )

        val favorito = anuncio.paraFavorito()

        assertEquals(FavoritoEntity("abc", "Maria Limpeza", "Limpeza", "Manaíra — João Pessoa/PB"), favorito)
    }
}
