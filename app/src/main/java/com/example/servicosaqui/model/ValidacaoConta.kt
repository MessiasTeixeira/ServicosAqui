package com.example.servicosaqui.model

enum class CampoConta {
    NOME,
    EMAIL,
    SENHA,
    CONFIRMACAO,
    TIPO
}

fun emailValido(email: String): Boolean {
    return Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(email.trim())
}

fun validarCadastro(
    nome: String,
    email: String,
    senha: String,
    confirmacao: String,
    tipo: String?
): Set<CampoConta> {
    val invalidos = mutableSetOf<CampoConta>()
    if (nome.isBlank()) invalidos.add(CampoConta.NOME)
    if (!emailValido(email)) invalidos.add(CampoConta.EMAIL)
    if (senha.length < 6) invalidos.add(CampoConta.SENHA)
    if (confirmacao != senha) invalidos.add(CampoConta.CONFIRMACAO)
    if (tipo == null) invalidos.add(CampoConta.TIPO)
    return invalidos
}

fun whatsappValido(numero: String): Boolean {
    return numero.all { it.isDigit() } && numero.length in 10..11
}

fun linkWhatsapp(numero: String): String {
    return "https://wa.me/55$numero"
}
