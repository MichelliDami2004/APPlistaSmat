package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.listasmart.R
import com.google.android.material.button.MaterialButton

class ScanResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan_result)

        val barcode = intent.getStringExtra(EXTRA_BARCODE).orEmpty()
        val productName = intent.getStringExtra(EXTRA_PRODUCT_NAME)
        val productBrand = intent.getStringExtra(EXTRA_PRODUCT_BRAND)
        val productApiId = intent.getStringExtra(EXTRA_PRODUCT_API_ID)
        val productImage = intent.getStringExtra(EXTRA_PRODUCT_IMAGE)

        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        findViewById<View>(R.id.button_scan_again).setOnClickListener { finish() }

        if (productName != null) {
            bindFound(productName, productBrand, productApiId, productImage)
        } else {
            bindNotFound(barcode)
        }
    }

    private fun bindFound(
        productName: String,
        productBrand: String?,
        productApiId: String?,
        productImage: String?,
    ) {
        findViewById<ImageView>(R.id.image_product).loadProductImage(productImage)
        findViewById<TextView>(R.id.text_product_name).text = productName
        val brandText = findViewById<TextView>(R.id.text_product_brand)
        brandText.text = productBrand.orEmpty()
        brandText.visibility = if (productBrand.isNullOrBlank()) View.GONE else View.VISIBLE

        findViewById<MaterialButton>(R.id.button_primary).setOnClickListener {
            startActivity(
                Intent(this, ProductDetailActivity::class.java)
                    .putExtra(ProductDetailActivity.EXTRA_PRODUCT_NAME, productName)
                    .putExtra(ProductDetailActivity.EXTRA_PRODUCT_API_ID, productApiId),
            )
        }
    }

    private fun bindNotFound(barcode: String) {
        findViewById<ImageView>(R.id.image_result).setImageResource(R.drawable.ic_result_not_found)

        val title = findViewById<TextView>(R.id.text_result_title)
        title.text = getString(R.string.scan_result_not_found)
        title.setTextColor(getColor(R.color.neutral_text))

        val subtitle = findViewById<TextView>(R.id.text_result_subtitle)
        subtitle.visibility = View.VISIBLE
        subtitle.text = getString(R.string.scan_result_not_found_subtitle, barcode)

        findViewById<View>(R.id.card_product).visibility = View.GONE

        val primary = findViewById<MaterialButton>(R.id.button_primary)
        primary.text = getString(R.string.scan_result_request_product)
        primary.setOnClickListener {
            startActivity(
                Intent(this, RequestProductActivity::class.java)
                    .putExtra(RequestProductActivity.EXTRA_BARCODE, barcode),
            )
            finish()
        }
    }

    companion object {
        const val EXTRA_BARCODE: String = "extra_barcode"

        const val EXTRA_PRODUCT_NAME: String = "extra_product_name"

        const val EXTRA_PRODUCT_BRAND: String = "extra_product_brand"

        const val EXTRA_PRODUCT_API_ID: String = "extra_product_api_id"

        const val EXTRA_PRODUCT_IMAGE: String = "extra_product_image"
    }
}
