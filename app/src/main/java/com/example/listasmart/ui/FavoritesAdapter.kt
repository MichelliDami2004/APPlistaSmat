package com.example.listasmart.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.FavoriteMarket
import com.example.listasmart.data.FavoriteProduct

sealed interface FavoriteRow {
    data class Header(val titleRes: Int, val iconRes: Int) : FavoriteRow
    data class ProductItem(val product: FavoriteProduct) : FavoriteRow
    data class MarketItem(val market: FavoriteMarket) : FavoriteRow
}

class FavoritesAdapter(
    private val onProductClick: (FavoriteProduct) -> Unit,
    private val onRemoveProduct: (FavoriteProduct) -> Unit,
    private val onRemoveMarket: (FavoriteMarket) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val rows = mutableListOf<FavoriteRow>()

    fun submit(newRows: List<FavoriteRow>) {
        rows.clear()
        rows.addAll(newRows)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = rows.size

    override fun getItemViewType(position: Int): Int = when (rows[position]) {
        is FavoriteRow.Header -> TYPE_HEADER
        is FavoriteRow.ProductItem -> TYPE_PRODUCT
        is FavoriteRow.MarketItem -> TYPE_MARKET
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderViewHolder(
                inflater.inflate(R.layout.item_favorite_header, parent, false))
            TYPE_PRODUCT -> ProductViewHolder(
                inflater.inflate(R.layout.item_favorite_product, parent, false))
            else -> MarketViewHolder(
                inflater.inflate(R.layout.item_favorite_market, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is FavoriteRow.Header -> (holder as HeaderViewHolder).bind(row)
            is FavoriteRow.ProductItem -> (holder as ProductViewHolder).bind(row.product)
            is FavoriteRow.MarketItem -> (holder as MarketViewHolder).bind(row.market)
        }
    }

    private class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.text_section_title)
        private val icon: ImageView = itemView.findViewById(R.id.image_section_icon)
        fun bind(row: FavoriteRow.Header) {
            title.setText(row.titleRes)
            icon.setImageResource(row.iconRes)
        }
    }

    private inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val image: ImageView = itemView.findViewById(R.id.image_fav_product)
        private val name: TextView = itemView.findViewById(R.id.text_fav_product_name)
        private val brand: TextView = itemView.findViewById(R.id.text_fav_product_brand)
        private val price: TextView = itemView.findViewById(R.id.text_fav_product_price)
        private val remove: ImageButton = itemView.findViewById(R.id.button_fav_remove)

        fun bind(product: FavoriteProduct) {
            image.loadProductImage(product.imageUrl)
            name.text = product.name
            brand.text = product.brand.orEmpty()
            brand.visibility = if (product.brand.isNullOrBlank()) View.GONE else View.VISIBLE
            price.text = product.priceCents?.let {
                itemView.context.getString(R.string.search_price_from) + " " + PriceFormatter.format(it)
            } ?: itemView.context.getString(R.string.favorites_no_price)

            itemView.setOnClickListener { onProductClick(product) }
            remove.setOnClickListener { onRemoveProduct(product) }
        }
    }

    private inner class MarketViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val initial: TextView = itemView.findViewById(R.id.text_fav_market_initial)
        private val name: TextView = itemView.findViewById(R.id.text_fav_market_name)
        private val address: TextView = itemView.findViewById(R.id.text_fav_market_address)
        private val remove: ImageButton = itemView.findViewById(R.id.button_fav_remove)

        fun bind(market: FavoriteMarket) {
            initial.text = market.name.trim().take(1).uppercase()
            name.text = market.name
            address.text = market.address.orEmpty()
            address.visibility = if (market.address.isNullOrBlank()) View.GONE else View.VISIBLE
            remove.setOnClickListener { onRemoveMarket(market) }
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_PRODUCT = 1
        const val TYPE_MARKET = 2
    }
}
