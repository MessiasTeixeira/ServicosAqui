package com.example.servicosaqui.data

import com.example.servicosaqui.model.Anuncio

class FavoritoRepository(private val favoritoDao: FavoritoDao) {
    suspend fun listarTodos(): List<FavoritoEntity> {
        return favoritoDao.listarTodos()
    }

    suspend fun ehFavorito(id: String): Boolean {
        return favoritoDao.buscarPorId(id) != null
    }

    suspend fun adicionar(anuncio: Anuncio) {
        favoritoDao.inserir(anuncio.paraFavorito())
    }

    suspend fun remover(favorito: FavoritoEntity) {
        favoritoDao.excluir(favorito)
    }
}

fun Anuncio.paraFavorito(): FavoritoEntity {
    return FavoritoEntity(
        id = id,
        nome = nome,
        categoria = categoria,
        areaAtendida = areaAtendida
    )
}
