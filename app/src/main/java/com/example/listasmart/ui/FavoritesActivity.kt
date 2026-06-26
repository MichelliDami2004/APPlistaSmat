package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.ApiFavoritosRepository
import com.example.listasmart.data.FavoriteMarket
import com.example.listasmart.data.FavoriteProduct
import com.example.listasmart.data.Favorites
import com.example.listasmart.data.SessionManager
import kotlinx.coroutines.launch

class FavoritesActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var favorites: ApiFavoritosRepository
    private var userId: String? = null

    private val adapter by lazy {
        FavoritesAdapter(
            onProductClick = { openProduct(it) },
            onRemoveProduct = { removeProduct(it) },
            onRemoveMarket = { removeMarket(it) },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simple_list)

        findViewById<TextView>(R.id.text_title).setText(R.string.favorites_title)
        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        recycler = findViewById(R.id.recycler)
        emptyView = findViewById(R.id.text_empty)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        favorites = ApiFavoritosRepository()
        userId = SessionManager(this).loggedInUserId()
    }

    private fun load() {
        val id = userId
        if (id.isNullOrBlank()) {
            showEmpty(R.string.favorites_login_required)
            return
        }
        lifecycleScope.launch {
            val data = favorites.list(id)
            render(data)
        }
    }

    private fun render(data: Favorites) {
        if (data.isEmpty) {
            showEmpty(R.string.favorites_empty)
            return
        }
        emptyView.visibility = View.GONE
        recycler.visibility = View.VISIBLE

        val rows = buildList {
            if (data.products.isNotEmpty()) {
                add(FavoriteRow.Header(R.string.favorites_section_products, R.drawable.ic_box))
                data.products.forEach { add(FavoriteRow.ProductItem(it)) }
            }
            if (data.markets.isNotEmpty()) {
                add(FavoriteRow.Header(R.string.favorites_section_markets, R.drawable.ic_store))
                data.markets.forEach { add(FavoriteRow.MarketItem(it)) }
            }
        }
        adapter.submit(rows)
    }

    private fun openProduct(product: FavoriteProduct) {
        startActivity(
            Intent(this, ProductDetailActivity::class.java)
                .putExtra(ProductDetailActivity.EXTRA_PRODUCT_API_ID, product.apiId),
        )
    }

    private fun removeProduct(product: FavoriteProduct) {
        val id = userId ?: return
        lifecycleScope.launch {
            favorites.setProductFavorite(id, product.apiId, favorite = false)
            showSuccess(R.string.favorites_removed)
            load()
        }
    }

    private fun removeMarket(market: FavoriteMarket) {
        val id = userId ?: return
        lifecycleScope.launch {
            favorites.setMarketFavorite(id, market.id, favorite = false)
            showSuccess(R.string.favorites_removed)
            load()
        }
    }

    private fun showEmpty(messageRes: Int) {
        recycler.visibility = View.GONE
        emptyView.visibility = View.VISIBLE
        emptyView.setText(messageRes)
    }

    override fun onResume() {
        super.onResume()
        load()
    }
}
