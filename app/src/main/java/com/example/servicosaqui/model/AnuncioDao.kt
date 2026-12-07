package com.example.servicosaqui.model

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.tasks.await

class AnuncioDao {
    private val colecao by lazy { FirebaseFirestore.getInstance().collection("anuncios") }

    private fun contato(id: String) = colecao.document(id).collection("privado").document("contato")

    suspend fun listarAtivos(): List<Anuncio> {
        return colecao.whereEqualTo("ativo", true).get().await().toObjects<Anuncio>()
    }

    suspend fun buscarPorId(id: String): Anuncio? {
        val documento = colecao.document(id).get().await()
        return if (documento.exists()) documento.toObject<Anuncio>() else null
    }

    suspend fun salvar(anuncio: Anuncio) {
        colecao.document(anuncio.id).set(anuncio).await()
    }

    suspend fun excluir(anuncio: Anuncio) {
        contato(anuncio.id).delete().await()
        colecao.document(anuncio.id).delete().await()
    }

    suspend fun buscarWhatsapp(id: String): String? {
        return contato(id).get().await().getString("whatsapp")
    }

    suspend fun salvarWhatsapp(id: String, whatsapp: String) {
        contato(id).set(mapOf("whatsapp" to whatsapp)).await()
    }
}
