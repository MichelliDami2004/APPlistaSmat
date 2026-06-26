package com.example.listasmart.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R

class BestSplitAdapter : RecyclerView.Adapter<BestSplitAdapter.ViewHolder>() {

    private val entries = mutableListOf<BestSplitEntry>()

    fun submit(newEntries: List<BestSplitEntry>) {
        entries.clear()
        entries.addAll(newEntries)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_best_split, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(entries[position])
    }

    override fun getItemCount(): Int = entries.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameView: TextView = itemView.findViewById(R.id.split_product_name)
        private val marketView: TextView = itemView.findViewById(R.id.split_market)
        private val priceView: TextView = itemView.findViewById(R.id.split_price)

        fun bind(entry: BestSplitEntry) {
            val context = itemView.context
            nameView.text = entry.productName
            marketView.text = context.getString(
                R.string.item_meta_with_market,
                context.getString(R.string.item_quantity_un, entry.quantity),
                entry.marketName,
            )
            priceView.text = PriceFormatter.format(entry.totalCents)
        }
    }
}
