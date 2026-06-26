package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.listasmart.R
import com.example.listasmart.data.AuthApiRepository
import com.example.listasmart.data.SessionManager
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity(), LoginView {

    private lateinit var presenter: LoginPresenter
    private lateinit var session: SessionManager

    private lateinit var emailLayout: TextInputLayout
    private lateinit var passwordLayout: TextInputLayout
    private lateinit var emailField: TextInputEditText
    private lateinit var passwordField: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)
        if (session.isLoggedIn()) {
            goToHome()
            return
        }

        setContentView(R.layout.activity_login)

        emailLayout = findViewById(R.id.til_email)
        passwordLayout = findViewById(R.id.til_password)
        emailField = findViewById(R.id.input_email)
        passwordField = findViewById(R.id.input_password)

        presenter = LoginPresenter(AuthApiRepository(), this, lifecycleScope)

        findViewById<View>(R.id.button_login).setOnClickListener {
            presenter.login(
                emailField.text?.toString().orEmpty(),
                passwordField.text?.toString().orEmpty(),
            )
        }
        findViewById<View>(R.id.button_go_register).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun clearErrors() {
        emailLayout.error = null
        passwordLayout.error = null
    }

    override fun showEmailError() {
        emailLayout.error = getString(R.string.auth_error_email_invalid)
    }

    override fun showPasswordError() {
        passwordLayout.error = getString(R.string.auth_error_password_short)
    }

    override fun showInvalidCredentials() {
        passwordLayout.error = getString(R.string.login_error_invalid_credentials)
    }

    override fun showError() {
        showError(R.string.auth_error_connection)
    }

    override fun onLoginSuccess(userId: String, name: String) {
        session.saveLoggedInUser(userId, name)
        goToHome()
    }

    private fun goToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}
