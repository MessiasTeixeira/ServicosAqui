package com.example.servicosaqui.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favoritos")
data class FavoritoEntity(
    @PrimaryKey val id: String,
    val nome: String,
    val categoria: String,
    val areaAtendida: String
)
