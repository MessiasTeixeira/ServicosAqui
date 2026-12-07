package com.example.servicosaqui.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacaoContaTest {

    @Test
    fun cadastroCompletoNaoTemCamposInvalidos() {
        assertTrue(validarCadastro("Ana", "ana@email.com", "123456", "123456", TipoUsuario.CLIENTE).isEmpty())
    }

    @Test
    fun cadastroVazioApontaTodosOsCampos() {
        assertEquals(
            setOf(CampoConta.NOME, CampoConta.EMAIL, CampoConta.SENHA, CampoConta.TIPO),
            validarCadastro("", "", "", "", null)
        )
    }

    @Test
    fun senhaCurtaEConfirmacaoDiferenteSaoApontadas() {
        assertEquals(
            setOf(CampoConta.SENHA, CampoConta.CONFIRMACAO),
            validarCadastro("Ana", "ana@email.com", "123", "321", TipoUsuario.PRESTADOR)
        )
    }

    @Test
    fun emailSemArrobaOuSemDominioEhInvalido() {
        assertFalse(emailValido("ana.email.com"))
        assertFalse(emailValido("ana@email"))
        assertTrue(emailValido(" ana@email.com "))
    }

    @Test
    fun whatsappPrecisaDeDddENumero() {
        assertTrue(whatsappValido("83999998888"))
        assertTrue(whatsappValido("8332221111"))
        assertFalse(whatsappValido("999998888"))
        assertFalse(whatsappValido("(83) 99999-8888"))
    }

    @Test
    fun linkDoWhatsappUsaOCodigoDoBrasil() {
        assertEquals("https://wa.me/5583999998888", linkWhatsapp("83999998888"))
    }
}
