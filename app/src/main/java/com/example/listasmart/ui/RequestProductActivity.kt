package com.example.listasmart.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.listasmart.R
import com.example.listasmart.data.ApiProductRequestRepository
import com.example.listasmart.data.SessionManager
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class RequestProductActivity : AppCompatActivity(), RequestProductView {

    private lateinit var presenter: RequestProductPresenter

    private lateinit var barcodeLayout: TextInputLayout
    private lateinit var nameLayout: TextInputLayout
    private lateinit var barcodeField: TextInputEditText
    private lateinit var nameField: TextInputEditText
    private lateinit var brandField: TextInputEditText
    private lateinit var categoryField: AutoCompleteTextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_product)

        barcodeLayout = findViewById(R.id.til_barcode)
        nameLayout = findViewById(R.id.til_name)
        barcodeField = findViewById(R.id.input_barcode)
        nameField = findViewById(R.id.input_name)
        brandField = findViewById(R.id.input_brand)
        categoryField = findViewById(R.id.input_category)

        categoryField.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, CATEGORIES),
        )

        intent.getStringExtra(EXTRA_BARCODE)?.let { barcodeField.setText(it) }

        val session = SessionManager(this)
        presenter = RequestProductPresenter(
            source = ApiProductRequestRepository(),
            view = this,
            scope = lifecycleScope,
            userIdProvider = { session.loggedInUserId() },
        )

        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        findViewById<View>(R.id.button_submit).setOnClickListener {
            presenter.submit(
                barcodeField.text?.toString().orEmpty(),
                nameField.text?.toString().orEmpty(),
                brandField.text?.toString().orEmpty(),
                categoryField.text?.toString().orEmpty(),
            )
        }
    }

    override fun clearErrors() {
        barcodeLayout.error = null
        nameLayout.error = null
    }

    override fun showNameError() {
        nameLayout.error = getString(R.string.request_error_name)
    }

    override fun showBarcodeError() {
        barcodeLayout.error = getString(R.string.request_error_barcode)
    }

    override fun showBarcodeTaken() {
        barcodeLayout.error = getString(R.string.request_error_barcode_taken)
    }

    override fun showNotLoggedIn() {
        showError(R.string.write_error_not_logged_in)
    }

    override fun showError() {
        showError(R.string.auth_error_connection)
    }

    override fun onSubmitted(productName: String) {
        showSuccess(getString(R.string.request_submitted, productName))
        finish()
    }

    companion object {
        const val EXTRA_BARCODE: String = "extra_barcode"

        private val CATEGORIES = listOf(
            "Alimentos", "Bebidas", "Laticínios", "Mercearia",
            "Higiene", "Limpeza", "Hortifruti", "Outros",
        )
    }
}
