package com.example.listasmart.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.listasmart.R
import com.example.listasmart.data.ApiPriceContributionRepository
import com.example.listasmart.data.SessionManager
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegisterPriceActivity : AppCompatActivity(), RegisterPriceView {

    private lateinit var presenter: RegisterPricePresenter

    private lateinit var marketLayout: TextInputLayout
    private lateinit var priceLayout: TextInputLayout
    private lateinit var productField: AutoCompleteTextView
    private lateinit var marketField: AutoCompleteTextView
    private lateinit var priceField: TextInputEditText
    private lateinit var dateField: TextInputEditText
    private lateinit var brandText: TextView
    private lateinit var imageProduct: ImageView

    private var brandByProduct: Map<String, String?> = emptyMap()

    private var imageByProduct: Map<String, String?> = emptyMap()

    private val collectionDate: Calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_price)

        marketLayout = findViewById(R.id.til_market)
        priceLayout = findViewById(R.id.til_price)
        productField = findViewById(R.id.input_product)
        marketField = findViewById(R.id.input_market)
        priceField = findViewById(R.id.input_price)
        dateField = findViewById(R.id.input_date)
        brandText = findViewById(R.id.text_product_brand)
        imageProduct = findViewById(R.id.image_product)

        val session = SessionManager(this)
        presenter = RegisterPricePresenter(
            source = ApiPriceContributionRepository(),
            view = this,
            scope = lifecycleScope,
            userIdProvider = { session.loggedInUserId() },
        )
        presenter.loadOptions()

        renderDate()
        dateField.setOnClickListener { openDatePicker() }
        findViewById<TextInputLayout>(R.id.til_date).setEndIconOnClickListener { openDatePicker() }

        productField.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) = Unit
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: android.text.Editable?) {
                val nome = s?.toString()?.trim()
                val brand = brandByProduct[nome]
                brandText.text = brand.orEmpty()
                brandText.visibility = if (brand.isNullOrBlank()) View.GONE else View.VISIBLE
                imageProduct.loadProductImage(imageByProduct[nome])
            }
        })

        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        findViewById<View>(R.id.button_save_price).setOnClickListener {
            presenter.save(
                rawProduct = productField.text?.toString().orEmpty(),
                rawMarket = marketField.text?.toString().orEmpty(),
                rawPrice = priceField.text?.toString().orEmpty(),
                recordedAt = collectionDate.timeInMillis,
            )
        }

        intent.getStringExtra(EXTRA_PRODUCT_NAME)?.let { productField.setText(it) }
    }

    override fun showOptions(
        productNames: List<String>,
        marketNames: List<String>,
        brandByProduct: Map<String, String?>,
    ) {
        productField.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, productNames),
        )
        marketField.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, marketNames),
        )
        this.brandByProduct = brandByProduct
    }

    override fun showProductImages(imageByProduct: Map<String, String?>) {
        this.imageByProduct = imageByProduct
    }

    override fun clearErrors() {
        productField.error = null
        marketLayout.error = null
        priceLayout.error = null
    }

    override fun showProductError() {
        productField.error = getString(R.string.register_price_error_product)
    }

    override fun showMarketError() {
        marketLayout.error = getString(R.string.register_price_error_market)
    }

    override fun showPriceError() {
        priceLayout.error = getString(R.string.register_price_error_value)
    }

    override fun showPriceOutOfRange(referenceCents: Long, sameMarket: Boolean) {
        priceLayout.error = getString(R.string.register_price_out_of_range_field)
        val message = getString(
            if (sameMarket) {
                R.string.register_price_out_of_range_market
            } else {
                R.string.register_price_out_of_range_average
            },
            PriceFormatter.format(referenceCents),
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.register_price_out_of_range_title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    override fun showNotLoggedIn() {
        showError(R.string.write_error_not_logged_in)
    }

    override fun showError() {
        showError(R.string.auth_error_connection)
    }

    override fun onPriceSaved(productName: String, marketName: String, priceCents: Long) {
        showSuccess(
            getString(
                R.string.register_price_saved,
                productName,
                marketName,
                PriceFormatter.format(priceCents),
            ),
        )

        productField.setText("")
        priceField.text = null
        productField.requestFocus()
    }

    private fun openDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, day ->
                collectionDate.set(year, month, day)
                renderDate()
            },
            collectionDate.get(Calendar.YEAR),
            collectionDate.get(Calendar.MONTH),
            collectionDate.get(Calendar.DAY_OF_MONTH),
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    private fun renderDate() {
        dateField.setText(dateFormat.format(collectionDate.time))
    }

    companion object {
        const val EXTRA_PRODUCT_NAME: String = "extra_product_name"
    }
}
