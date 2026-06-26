package com.example.listasmart.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.ProductSummary

class ProductSearchAdapter(
    private val onProductClick: (ProductSummary) -> Unit,
) : RecyclerView.Adapter<ProductSearchAdapter.ViewHolder>() {

    private val items = mutableListOf<ProductSummary>()

    fun submit(results: List<ProductSummary>) {
        items.clear()
        items.addAll(results)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val image: ImageView = itemView.findViewById(R.id.image_product)
        private val nameText: TextView = itemView.findViewById(R.id.text_product_name)
        private val brandText: TextView = itemView.findViewById(R.id.text_product_brand)
        private val fromLabel: TextView = itemView.findViewById(R.id.text_price_from_label)
        private val priceText: TextView = itemView.findViewById(R.id.text_min_price)

        fun bind(summary: ProductSummary) {
            val product = summary.product
            image.loadProductImage(product.imageUrl)
            nameText.text = product.name

            val subtitle = product.brand ?: product.category
            brandText.text = subtitle.orEmpty()
            brandText.visibility = if (subtitle.isNullOrBlank()) View.GONE else View.VISIBLE

            if (summary.minPriceCents != null) {
                fromLabel.visibility = View.VISIBLE
                priceText.text = PriceFormatter.format(summary.minPriceCents)
            } else {
                fromLabel.visibility = View.GONE
                priceText.text = itemView.context.getString(R.string.search_no_price)
            }

            itemView.setOnClickListener { onProductClick(summary) }
        }
    }
}
