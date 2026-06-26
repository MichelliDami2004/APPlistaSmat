package com.example.listasmart.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {

    private lateinit var db: JdbcDatabase
    private lateinit var repository: SqliteAuthRepository

    private var tick = 1_000L
    private val clock: () -> Long = { ++tick }

    @Before
    fun setUp() {
        db = JdbcDatabase.inMemoryWithSchema()
        repository = SqliteAuthRepository(db, clock)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `register cria a conta e retorna o usuario`() {
        val result = repository.register("Ana Silva", "ana@exemplo.com", "segredo123")

        assertTrue(result is RegisterResult.Success)
        val user = (result as RegisterResult.Success).user
        assertTrue(user.id > 0)
        assertEquals("ana@exemplo.com", user.email)
        assertEquals("Ana Silva", user.name)
    }

    @Test
    fun `login retorna o nome cadastrado`() {
        repository.register("Ana Silva", "ana@exemplo.com", "segredo123")

        val result = repository.login("ana@exemplo.com", "segredo123")

        assertTrue(result is LoginResult.Success)
        assertEquals("Ana Silva", (result as LoginResult.Success).user.name)
    }

    @Test
    fun `register persiste o nome sem espacos nas pontas`() {
        repository.register("  Ana Silva  ", "outra@exemplo.com", "segredo123")

        val stored = UserDao.findByEmail(db, "outra@exemplo.com")
        assertEquals("Ana Silva", stored?.name)
    }

    @Test
    fun `register rejeita e-mail ja cadastrado`() {
        repository.register("Ana Silva", "ana@exemplo.com", "segredo123")

        val result = repository.register("Outra Ana", "ana@exemplo.com", "outraSenha")

        assertEquals(RegisterResult.EmailAlreadyExists, result)
    }

    @Test
    fun `register normaliza e-mail - maiusculas e espacos contam como mesma conta`() {
        repository.register("Ana Silva", "ana@exemplo.com", "segredo123")

        val result = repository.register("Ana Silva", "  ANA@Exemplo.com ", "segredo123")

        assertEquals(RegisterResult.EmailAlreadyExists, result)
    }

    @Test
    fun `login autentica com a senha correta`() {
        repository.register("Ana Silva", "ana@exemplo.com", "segredo123")

        val result = repository.login("ana@exemplo.com", "segredo123")

        assertTrue(result is LoginResult.Success)
        assertEquals("ana@exemplo.com", (result as LoginResult.Success).user.email)
    }

    @Test
    fun `login aceita e-mail com case diferente do cadastro`() {
        repository.register("Ana Silva", "ana@exemplo.com", "segredo123")

        val result = repository.login("ANA@EXEMPLO.COM", "segredo123")

        assertTrue(result is LoginResult.Success)
    }

    @Test
    fun `login falha com senha incorreta`() {
        repository.register("Ana Silva", "ana@exemplo.com", "segredo123")

        val result = repository.login("ana@exemplo.com", "errada")

        assertEquals(LoginResult.InvalidCredentials, result)
    }

    @Test
    fun `login falha para e-mail inexistente`() {
        val result = repository.login("ninguem@exemplo.com", "qualquer")

        assertEquals(LoginResult.InvalidCredentials, result)
    }

    @Test
    fun `a senha nao e persistida em texto puro`() {
        repository.register("Ana Silva", "ana@exemplo.com", "segredo123")

        val stored = UserDao.findByEmail(db, "ana@exemplo.com")
        assertNotNull(stored)
        assertTrue(stored!!.passwordHash != "segredo123")
        assertTrue(PasswordHasher.verify("segredo123", stored.passwordHash))
    }
}
