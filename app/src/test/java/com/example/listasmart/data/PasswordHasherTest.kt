package com.example.listasmart.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `verify aceita a senha correta`() {
        val stored = PasswordHasher.hash("segredo123")
        assertTrue(PasswordHasher.verify("segredo123", stored))
    }

    @Test
    fun `verify rejeita a senha incorreta`() {
        val stored = PasswordHasher.hash("segredo123")
        assertFalse(PasswordHasher.verify("segredo124", stored))
    }

    @Test
    fun `hash usa salt aleatorio - mesma senha gera hashes diferentes`() {
        val a = PasswordHasher.hash("mesmaSenha")
        val b = PasswordHasher.hash("mesmaSenha")

        assertNotEquals(a, b)

        assertTrue(PasswordHasher.verify("mesmaSenha", a))
        assertTrue(PasswordHasher.verify("mesmaSenha", b))
    }

    @Test
    fun `o formato persistido tem iteracoes, salt e hash separados por dois-pontos`() {
        val parts = PasswordHasher.hash("abcdef").split(":")
        assertTrue(parts.size == 3)
        assertTrue(parts[0].toInt() > 0)
    }

    @Test
    fun `verify retorna false sem lancar para hash malformado`() {
        assertFalse(PasswordHasher.verify("x", ""))
        assertFalse(PasswordHasher.verify("x", "sem-dois-pontos"))
        assertFalse(PasswordHasher.verify("x", "abc:def"))
        assertFalse(PasswordHasher.verify("x", "naoInteiro:aa:bb"))
    }
}
