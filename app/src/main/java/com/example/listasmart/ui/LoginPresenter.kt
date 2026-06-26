package com.example.listasmart.ui

import com.example.listasmart.data.AuthOutcome
import com.example.listasmart.data.AuthSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

interface LoginView {

    fun clearErrors()

    fun showEmailError()

    fun showPasswordError()

    fun showInvalidCredentials()

    fun showError()

    fun onLoginSuccess(userId: String, name: String)
}

class LoginPresenter(
    private val auth: AuthSource,
    private val view: LoginView,
    private val scope: CoroutineScope,
) {

    fun login(rawEmail: String, password: String) {
        view.clearErrors()
        val email = rawEmail.trim()

        var valid = true
        if (!CredentialValidator.isValidEmail(email)) {
            view.showEmailError()
            valid = false
        }
        if (!CredentialValidator.isValidPassword(password)) {
            view.showPasswordError()
            valid = false
        }
        if (!valid) return

        scope.launch {
            val outcome = try {
                auth.login(email, password)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                AuthOutcome.NetworkError
            }
            when (outcome) {
                is AuthOutcome.Success -> view.onLoginSuccess(outcome.userId, outcome.name)
                AuthOutcome.InvalidCredentials -> view.showInvalidCredentials()
                else -> view.showError()
            }
        }
    }
}
