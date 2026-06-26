package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import androidx.lifecycle.lifecycleScope
import com.example.listasmart.R
import com.example.listasmart.data.AuthApiRepository
import com.example.listasmart.data.SessionManager
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class RegisterActivity : AppCompatActivity(), RegisterView {

    private lateinit var presenter: RegisterPresenter
    private lateinit var session: SessionManager

    private lateinit var nameLayout: TextInputLayout
    private lateinit var emailLayout: TextInputLayout
    private lateinit var passwordLayout: TextInputLayout
    private lateinit var confirmLayout: TextInputLayout
    private lateinit var nameField: TextInputEditText
    private lateinit var emailField: TextInputEditText
    private lateinit var passwordField: TextInputEditText
    private lateinit var confirmField: TextInputEditText
    private lateinit var termsCheckbox: MaterialCheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        session = SessionManager(this)

        nameLayout = findViewById(R.id.til_name)
        emailLayout = findViewById(R.id.til_email)
        passwordLayout = findViewById(R.id.til_password)
        confirmLayout = findViewById(R.id.til_confirm)
        nameField = findViewById(R.id.input_name)
        emailField = findViewById(R.id.input_email)
        passwordField = findViewById(R.id.input_password)
        confirmField = findViewById(R.id.input_confirm)
        termsCheckbox = findViewById(R.id.checkbox_terms)

        termsCheckbox.text = HtmlCompat.fromHtml(
            getString(R.string.register_terms_html),
            HtmlCompat.FROM_HTML_MODE_LEGACY,
        )

        presenter = RegisterPresenter(AuthApiRepository(), this, lifecycleScope)

        findViewById<View>(R.id.button_register).setOnClickListener {
            presenter.register(
                nameField.text?.toString().orEmpty(),
                emailField.text?.toString().orEmpty(),
                passwordField.text?.toString().orEmpty(),
                confirmField.text?.toString().orEmpty(),
                termsCheckbox.isChecked,
            )
        }
        findViewById<View>(R.id.button_go_login).setOnClickListener {
            finish()
        }
        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun clearErrors() {
        nameLayout.error = null
        emailLayout.error = null
        passwordLayout.error = null
        confirmLayout.error = null
    }

    override fun showNameError() {
        nameLayout.error = getString(R.string.register_error_name)
    }

    override fun showEmailError() {
        emailLayout.error = getString(R.string.auth_error_email_invalid)
    }

    override fun showPasswordError() {
        passwordLayout.error = getString(R.string.auth_error_password_short)
    }

    override fun showPasswordMismatch() {
        confirmLayout.error = getString(R.string.auth_error_password_mismatch)
    }

    override fun showTermsError() {
        showError(R.string.register_error_terms)
    }

    override fun showEmailTaken() {
        emailLayout.error = getString(R.string.register_error_email_taken)
    }

    override fun showError() {
        showError(R.string.auth_error_connection)
    }

    override fun onRegisterSuccess(userId: String, name: String) {
        session.saveLoggedInUser(userId, name)
        val intent = Intent(this, HomeActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
