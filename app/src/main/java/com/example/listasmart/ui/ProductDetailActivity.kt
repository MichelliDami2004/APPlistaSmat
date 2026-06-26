package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.listasmart.R
import com.example.listasmart.data.ApiCatalogRepository
import com.example.listasmart.data.ApiFavoritosRepository
import com.example.listasmart.data.SessionManager
import com.example.listasmart.data.SqliteShoppingListRepository
import com.example.listasmart.model.MarketPrice

class ProductDetailActivity : AppCompatActivity(), ProductDetailView {

    private lateinit var presenter: ProductDetailPresenter

    private lateinit var imageProduct: ImageView
    private lateinit var nameText: TextView
    private lateinit var brandText: TextView
    private lateinit var favoriteButton: ImageButton
    private lateinit var cheapestCard: View
    private lateinit var cheapestMarketText: TextView
    private lateinit var cheapestUpdatedText: TextView
    private lateinit var cheapestPriceText: TextView
    private lateinit var noPricesText: TextView
    private lateinit var compareLabel: View
    private lateinit var pricesCard: View
    private lateinit var pricesContainer: LinearLayout

    private var shareSnippet: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val apiId = intent.getStringExtra(EXTRA_PRODUCT_API_ID)
        val productName = intent.getStringExtra(EXTRA_PRODUCT_NAME)
        if (apiId.isNullOrBlank() && productName.isNullOrBlank()) {
            finish()
            return
        }
        setContentView(R.layout.activity_product_detail)

        imageProduct = findViewById(R.id.image_product)
        nameText = findViewById(R.id.text_product_name)
        brandText = findViewById(R.id.text_product_brand)
        favoriteButton = findViewById(R.id.button_favorite)
        cheapestCard = findViewById(R.id.card_cheapest)
        cheapestMarketText = findViewById(R.id.text_cheapest_market)
        cheapestUpdatedText = findViewById(R.id.text_cheapest_updated)
        cheapestPriceText = findViewById(R.id.text_cheapest_price)
        noPricesText = findViewById(R.id.text_no_prices)
        compareLabel = findViewById(R.id.label_compare)
        pricesCard = findViewById(R.id.card_prices)
        pricesContainer = findViewById(R.id.container_prices)

        presenter = ProductDetailPresenter(
            catalog = ApiCatalogRepository(),
            listRepository = SqliteShoppingListRepository.create(this),
            view = this,
            scope = lifecycleScope,
            favorites = ApiFavoritosRepository(),
            userId = SessionManager(this).loggedInUserId(),
        )

        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        favoriteButton.setOnClickListener { presenter.toggleFavorite() }
        findViewById<View>(R.id.button_share).setOnClickListener { shareProduct() }
        findViewById<View>(R.id.button_add_to_list).setOnClickListener {
            presenter.addToList(getString(R.string.detail_default_list_name))
        }

        if (!apiId.isNullOrBlank()) {
            presenter.load(apiId)
        } else {
            presenter.loadByName(productName!!)
        }
    }

    override fun showProduct(name: String, brand: String?) {
        nameText.text = name
        brandText.text = brand.orEmpty()
        brandText.visibility = if (brand.isNullOrBlank()) View.GONE else View.VISIBLE
    }

    override fun showProductImage(imageUrl: String?) {
        imageProduct.loadProductImage(imageUrl)
    }

    override fun showFavorite(favorite: Boolean) {
        favoriteButton.setImageResource(
            if (favorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline,
        )
    }

    override fun showCheapest(marketName: String, priceCents: Long, daysAgo: Int) {
        cheapestCard.visibility = View.VISIBLE
        noPricesText.visibility = View.GONE
        cheapestMarketText.text = marketName
        cheapestPriceText.text = PriceFormatter.format(priceCents)
        cheapestUpdatedText.text = when (daysAgo) {
            0 -> getString(R.string.detail_updated_today)
            1 -> getString(R.string.detail_updated_yesterday)
            else -> getString(R.string.detail_updated_days_ago, daysAgo)
        }
        shareSnippet = getString(
            R.string.detail_share_text,
            nameText.text,
            PriceFormatter.format(priceCents),
            marketName,
        )
    }

    override fun showPrices(prices: List<MarketPrice>) {
        compareLabel.visibility = View.VISIBLE
        pricesCard.visibility = View.VISIBLE
        pricesContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        for (price in prices) {
            val item = inflater.inflate(R.layout.item_market_price, pricesContainer, false)
            item.findViewById<TextView>(R.id.text_market_name).text = price.marketName
            item.findViewById<TextView>(R.id.text_market_price).text =
                PriceFormatter.format(price.priceCents)
            pricesContainer.addView(item)
        }
    }

    override fun showNoPrices() {
        cheapestCard.visibility = View.GONE
        noPricesText.visibility = View.VISIBLE
        compareLabel.visibility = View.GONE
        pricesCard.visibility = View.GONE
        pricesContainer.removeAllViews()
    }

    override fun showAddedToList(listName: String) {
        showSuccess(getString(R.string.detail_added_to_list, listName))
    }

    override fun closeNotFound() {
        showError(R.string.detail_product_not_found)
        finish()
    }

    override fun showError() {
        showError(R.string.search_error_connection)
        finish()
    }

    private fun shareProduct() {
        val text = shareSnippet ?: nameText.text.toString()
        val sendIntent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(sendIntent, null))
    }

    companion object {
        const val EXTRA_PRODUCT_NAME: String = "extra_product_name"

        const val EXTRA_PRODUCT_API_ID: String = "extra_product_api_id"
    }
}
