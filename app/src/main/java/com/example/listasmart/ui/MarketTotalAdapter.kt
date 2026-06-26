package com.example.listasmart.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.model.MarketTotal

class MarketTotalAdapter(
    private val subtitleFor: (MarketTotal) -> String,
) : RecyclerView.Adapter<MarketTotalAdapter.ViewHolder>() {

    private val markets = mutableListOf<MarketTotal>()

    fun submit(newMarkets: List<MarketTotal>) {
        markets.clear()
        markets.addAll(newMarkets)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_market_total, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(markets[position], position)
    }

    override fun getItemCount(): Int = markets.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val initialView: TextView = itemView.findViewById(R.id.market_initial)
        private val nameView: TextView = itemView.findViewById(R.id.market_name)
        private val subtitleView: TextView = itemView.findViewById(R.id.market_subtitle)
        private val totalView: TextView = itemView.findViewById(R.id.market_total)

        fun bind(market: MarketTotal, position: Int) {
            val context = itemView.context
            initialView.text = market.marketName.trim().take(1).uppercase()
            initialView.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, CIRCLE_PALETTE[position % CIRCLE_PALETTE.size]),
            )
            nameView.text = market.marketName
            subtitleView.text = subtitleFor(market)
            totalView.text = PriceFormatter.format(market.totalCents)
        }
    }

    private companion object {
        val CIRCLE_PALETTE = listOf(
            R.color.market_green,
            R.color.market_red,
            R.color.market_blue,
            R.color.market_orange,
        )
    }
}
