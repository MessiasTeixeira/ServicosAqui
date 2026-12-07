package com.example.servicosaqui.model

import org.junit.Assert.assertEquals
import org.junit.Test

class IniciaisTest {

    @Test
    fun usaPrimeiraEUltimaPalavra() {
        assertEquals("CE", iniciais("Carlos Eletricista"))
        assertEquals("MS", iniciais("maria da silva"))
    }

    @Test
    fun nomeDeUmaPalavraUsaUmaLetra() {
        assertEquals("A", iniciais("  ana "))
    }

    @Test
    fun nomeVazioViraInterrogacao() {
        assertEquals("?", iniciais(""))
    }
}
