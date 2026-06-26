package com.example.listasmart.ui

import com.example.listasmart.data.AuthOutcome
import com.example.listasmart.data.AuthSource
import com.example.listasmart.data.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterPresenterTest {

    private class RecordingView : RegisterView {
        var clearedErrors = false
        var nameError = false
        var emailError = false
        var passwordError = false
        var mismatch = false
        var termsError = false
        var emailTaken = false
        var errorShown = false
        var successUserId: String? = null
        var successName: String? = null

        override fun clearErrors() { clearedErrors = true }
        override fun showNameError() { nameError = true }
        override fun showEmailError() { emailError = true }
        override fun showPasswordError() { passwordError = true }
        override fun showPasswordMismatch() { mismatch = true }
        override fun showTermsError() { termsError = true }
        override fun showEmailTaken() { emailTaken = true }
        override fun showError() { errorShown = true }
        override fun onRegisterSuccess(userId: String, name: String) {
            successUserId = userId
            successName = name
        }
    }

    private class FakeAuth(private val outcome: AuthOutcome) : AuthSource {
        var registerCalls = 0
        var lastName: String? = null
        override suspend fun login(email: String, password: String): AuthOutcome =
            AuthOutcome.InvalidCredentials
        override suspend fun register(name: String, email: String, password: String): AuthOutcome {
            registerCalls++
            lastName = name
            return outcome
        }
        override suspend fun profile(userId: String): UserProfile? = null
    }

    private val view = RecordingView()

    @Test
    fun `cadastro bem-sucedido propaga id e nome`() = runTest {
        val auth = FakeAuth(AuthOutcome.Success("99abc", "Ana Silva"))
        RegisterPresenter(auth, view, this)
            .register("Ana Silva", "ana@x.com", "segredo123", "segredo123", termsAccepted = true)
        advanceUntilIdle()

        assertEquals("99abc", view.successUserId)
        assertEquals("Ana Silva", view.successName)
        assertTrue(view.clearedErrors)
        assertEquals(1, auth.registerCalls)
        assertEquals("Ana Silva", auth.lastName)
    }

    @Test
    fun `e-mail ja existente sinaliza erro sem sucesso`() = runTest {
        RegisterPresenter(FakeAuth(AuthOutcome.EmailTaken), view, this)
            .register("Ana Silva", "ana@x.com", "segredo123", "segredo123", termsAccepted = true)
        advanceUntilIdle()

        assertTrue(view.emailTaken)
        assertEquals(null, view.successUserId)
    }

    @Test
    fun `falha de rede mostra erro de conexao`() = runTest {
        RegisterPresenter(FakeAuth(AuthOutcome.NetworkError), view, this)
            .register("Ana Silva", "ana@x.com", "segredo123", "segredo123", termsAccepted = true)
        advanceUntilIdle()

        assertTrue(view.errorShown)
        assertEquals(null, view.successUserId)
    }

    @Test
    fun `nome em branco nao chama a rede`() = runTest {
        val auth = FakeAuth(AuthOutcome.EmailTaken)
        RegisterPresenter(auth, view, this)
            .register("   ", "ana@x.com", "segredo123", "segredo123", termsAccepted = true)
        advanceUntilIdle()

        assertTrue(view.nameError)
        assertEquals(0, auth.registerCalls)
        assertEquals(null, view.successUserId)
    }

    @Test
    fun `termos nao aceitos nao chama a rede`() = runTest {
        val auth = FakeAuth(AuthOutcome.EmailTaken)
        RegisterPresenter(auth, view, this)
            .register("Ana Silva", "ana@x.com", "segredo123", "segredo123", termsAccepted = false)
        advanceUntilIdle()

        assertTrue(view.termsError)
        assertEquals(0, auth.registerCalls)
    }

    @Test
    fun `confirmacao diferente nao chama a rede`() = runTest {
        val auth = FakeAuth(AuthOutcome.EmailTaken)
        RegisterPresenter(auth, view, this)
            .register("Ana Silva", "ana@x.com", "segredo123", "outra123", termsAccepted = true)
        advanceUntilIdle()

        assertTrue(view.mismatch)
        assertEquals(0, auth.registerCalls)
    }

    @Test
    fun `e-mail invalido nao chama a rede`() = runTest {
        val auth = FakeAuth(AuthOutcome.EmailTaken)
        RegisterPresenter(auth, view, this)
            .register("Ana Silva", "invalido", "segredo123", "segredo123", termsAccepted = true)
        advanceUntilIdle()

        assertTrue(view.emailError)
        assertEquals(0, auth.registerCalls)
    }

    @Test
    fun `senha curta nao chama a rede e nao verifica confirmacao`() = runTest {
        val auth = FakeAuth(AuthOutcome.EmailTaken)
        RegisterPresenter(auth, view, this)
            .register("Ana Silva", "ana@x.com", "123", "123", termsAccepted = true)
        advanceUntilIdle()

        assertTrue(view.passwordError)
        assertFalse(view.mismatch)
        assertEquals(0, auth.registerCalls)
    }

    @Test
    fun `nome e enviado a rede sem espacos nas pontas`() = runTest {
        val auth = FakeAuth(AuthOutcome.Success("1", "Ana"))
        RegisterPresenter(auth, view, this)
            .register("  Ana  ", "ana@x.com", "segredo123", "segredo123", termsAccepted = true)
        advanceUntilIdle()

        assertEquals("Ana", auth.lastName)
    }
}
