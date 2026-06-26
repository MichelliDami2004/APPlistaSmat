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
class LoginPresenterTest {

    private class RecordingView : LoginView {
        var clearedErrors = false
        var emailError = false
        var passwordError = false
        var invalidCredentials = false
        var errorShown = false
        var successUserId: String? = null
        var successName: String? = null

        override fun clearErrors() { clearedErrors = true }
        override fun showEmailError() { emailError = true }
        override fun showPasswordError() { passwordError = true }
        override fun showInvalidCredentials() { invalidCredentials = true }
        override fun showError() { errorShown = true }
        override fun onLoginSuccess(userId: String, name: String) {
            successUserId = userId
            successName = name
        }
    }

    private class FakeAuth(private val outcome: AuthOutcome) : AuthSource {
        var loginCalls = 0
        override suspend fun login(email: String, password: String): AuthOutcome {
            loginCalls++
            return outcome
        }
        override suspend fun register(name: String, email: String, password: String): AuthOutcome =
            AuthOutcome.NetworkError
        override suspend fun profile(userId: String): UserProfile? = null
    }

    private val view = RecordingView()

    @Test
    fun `login bem-sucedido propaga id e nome`() = runTest {
        val auth = FakeAuth(AuthOutcome.Success("64f0abc", "Ana"))
        LoginPresenter(auth, view, this).login("ana@x.com", "segredo123")
        advanceUntilIdle()

        assertEquals("64f0abc", view.successUserId)
        assertEquals("Ana", view.successName)
        assertTrue(view.clearedErrors)
        assertEquals(1, auth.loginCalls)
    }

    @Test
    fun `credenciais invalidas sinalizam erro sem sucesso`() = runTest {
        LoginPresenter(FakeAuth(AuthOutcome.InvalidCredentials), view, this).login("ana@x.com", "segredo123")
        advanceUntilIdle()

        assertTrue(view.invalidCredentials)
        assertEquals(null, view.successUserId)
    }

    @Test
    fun `falha de rede mostra erro de conexao`() = runTest {
        LoginPresenter(FakeAuth(AuthOutcome.NetworkError), view, this).login("ana@x.com", "segredo123")
        advanceUntilIdle()

        assertTrue(view.errorShown)
        assertEquals(null, view.successUserId)
    }

    @Test
    fun `e-mail invalido nao chama a rede`() = runTest {
        val auth = FakeAuth(AuthOutcome.InvalidCredentials)
        LoginPresenter(auth, view, this).login("sem-arroba", "segredo123")
        advanceUntilIdle()

        assertTrue(view.emailError)
        assertEquals(0, auth.loginCalls)
        assertEquals(null, view.successUserId)
    }

    @Test
    fun `senha curta nao chama a rede`() = runTest {
        val auth = FakeAuth(AuthOutcome.InvalidCredentials)
        LoginPresenter(auth, view, this).login("ana@x.com", "123")
        advanceUntilIdle()

        assertTrue(view.passwordError)
        assertEquals(0, auth.loginCalls)
    }

    @Test
    fun `e-mail com espacos ao redor e aceito apos trim`() = runTest {
        val auth = FakeAuth(AuthOutcome.Success("7", "Ana"))
        LoginPresenter(auth, view, this).login("  ana@x.com  ", "segredo123")
        advanceUntilIdle()

        assertFalse(view.emailError)
        assertEquals("7", view.successUserId)
    }
}
