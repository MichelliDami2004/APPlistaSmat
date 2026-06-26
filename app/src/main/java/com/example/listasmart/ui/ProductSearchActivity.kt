package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.ApiCatalogRepository
import com.example.listasmart.data.ProductSummary

class ProductSearchActivity : AppCompatActivity(), ProductSearchView {

    private lateinit var presenter: ProductSearchPresenter
    private lateinit var adapter: ProductSearchAdapter

    private lateinit var resultsRecycler: RecyclerView
    private lateinit var emptyText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_search)

        resultsRecycler = findViewById(R.id.recycler_results)
        emptyText = findViewById(R.id.text_empty)

        adapter = ProductSearchAdapter(::onProductClick)
        resultsRecycler.layoutManager = LinearLayoutManager(this)
        resultsRecycler.adapter = adapter

        presenter = ProductSearchPresenter(ApiCatalogRepository(), this, lifecycleScope)

        val searchInput = findViewById<EditText>(R.id.input_search)
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) = Unit
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                presenter.search(s?.toString().orEmpty())
            }
        })

        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        findViewById<View>(R.id.card_request_product).setOnClickListener {
            startActivity(Intent(this, RequestProductActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        presenter.search(findViewById<EditText>(R.id.input_search).text?.toString().orEmpty())
    }

    override fun showResults(results: List<ProductSummary>) {
        emptyText.visibility = View.GONE
        resultsRecycler.visibility = View.VISIBLE
        adapter.submit(results)
    }

    override fun showEmpty(query: String) {
        adapter.submit(emptyList())
        resultsRecycler.visibility = View.GONE
        emptyText.visibility = View.VISIBLE
        emptyText.text = getString(R.string.search_empty_title, query)
    }

    override fun showError() {
        showError(R.string.search_error_connection)
    }

    private fun onProductClick(summary: ProductSummary) {
        val intent = Intent(this, ProductDetailActivity::class.java)
            .putExtra(ProductDetailActivity.EXTRA_PRODUCT_NAME, summary.product.name)
            .putExtra(ProductDetailActivity.EXTRA_PRODUCT_API_ID, summary.product.apiId)
        startActivity(intent)
    }
}
