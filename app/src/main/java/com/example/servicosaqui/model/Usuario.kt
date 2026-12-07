package com.example.servicosaqui.model

import com.google.firebase.firestore.DocumentId

data class Usuario(
    @DocumentId val id: String = "",
    val nome: String = "",
    val tipo: String = ""
)

object TipoUsuario {
    const val CLIENTE = "CLIENTE"
    const val PRESTADOR = "PRESTADOR"
}
