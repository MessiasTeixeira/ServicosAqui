package com.example.servicosaqui.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FavoritoDao {
    @Query("SELECT * FROM favoritos ORDER BY nome ASC")
    suspend fun listarTodos(): List<FavoritoEntity>

    @Query("SELECT * FROM favoritos WHERE id = :id")
    suspend fun buscarPorId(id: String): FavoritoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(favorito: FavoritoEntity)

    @Delete
    suspend fun excluir(favorito: FavoritoEntity)
}
