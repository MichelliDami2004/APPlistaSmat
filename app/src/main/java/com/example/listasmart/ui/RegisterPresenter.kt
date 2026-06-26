package com.example.listasmart.ui

import com.example.listasmart.data.AuthOutcome
import com.example.listasmart.data.AuthSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

interface RegisterView {

    fun clearErrors()

    fun showNameError()

    fun showEmailError()

    fun showPasswordError()

    fun showPasswordMismatch()

    fun showTermsError()

    fun showEmailTaken()

    fun showError()

    fun onRegisterSuccess(userId: String, name: String)
}

class RegisterPresenter(
    private val auth: AuthSource,
    private val view: RegisterView,
    private val scope: CoroutineScope,
) {

    fun register(
        rawName: String,
        rawEmail: String,
        password: String,
        confirmPassword: String,
        termsAccepted: Boolean,
    ) {
        view.clearErrors()
        val name = rawName.trim()
        val email = rawEmail.trim()

        var valid = true
        if (name.isBlank()) {
            view.showNameError()
            valid = false
        }
        if (!CredentialValidator.isValidEmail(email)) {
            view.showEmailError()
            valid = false
        }
        if (!CredentialValidator.isValidPassword(password)) {
            view.showPasswordError()
            valid = false
        } else if (password != confirmPassword) {
            view.showPasswordMismatch()
            valid = false
        }
        if (!termsAccepted) {
            view.showTermsError()
            valid = false
        }
        if (!valid) return

        scope.launch {
            val outcome = try {
                auth.register(name, email, password)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                AuthOutcome.NetworkError
            }
            when (outcome) {
                is AuthOutcome.Success -> view.onRegisterSuccess(outcome.userId, outcome.name)
                AuthOutcome.EmailTaken -> view.showEmailTaken()
                else -> view.showError()
            }
        }
    }
}
