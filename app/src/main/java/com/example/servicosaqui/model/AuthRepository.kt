package com.example.servicosaqui.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val usuarios by lazy { FirebaseFirestore.getInstance().collection("usuarios") }

    fun uidAtual(): String? {
        return auth.currentUser?.uid
    }

    fun emailAtual(): String {
        return auth.currentUser?.email.orEmpty()
    }

    suspend fun usuarioAtual(): Usuario? {
        val uid = uidAtual() ?: return null
        return usuarios.document(uid).get().await().toObject<Usuario>()
    }

    suspend fun entrar(email: String, senha: String) {
        auth.signInWithEmailAndPassword(email, senha).await()
    }

    suspend fun cadastrar(nome: String, email: String, senha: String, tipo: String) {
        val resultado = auth.createUserWithEmailAndPassword(email, senha).await()
        val uid = resultado.user?.uid ?: throw IllegalStateException("Conta criada sem usuário")
        usuarios.document(uid).set(mapOf("nome" to nome, "tipo" to tipo)).await()
    }

    suspend fun atualizarNome(usuario: Usuario, nome: String) {
        usuarios.document(usuario.id).set(mapOf("nome" to nome, "tipo" to usuario.tipo)).await()
    }

    suspend fun redefinirSenha(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    fun sair() {
        auth.signOut()
    }
}
