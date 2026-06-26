package com.example.listasmart.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.MarketBreakdown
import com.example.listasmart.data.MarketProductLine

class ComparisonMarketsAdapter(
    private val subtitleFor: (MarketBreakdown) -> String,
    private val onSwap: (productName: String) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private sealed interface Row {
        data class Header(val market: MarketBreakdown, val rank: Int, val expanded: Boolean) : Row
        data class Line(val line: MarketProductLine) : Row
    }

    private var markets: List<MarketBreakdown> = emptyList()
    private val expandedRanks = mutableSetOf<Int>()
    private var rows: List<Row> = emptyList()

    fun submit(newMarkets: List<MarketBreakdown>) {
        markets = newMarkets
        expandedRanks.clear()
        if (newMarkets.isNotEmpty()) expandedRanks.add(0)
        rebuild()
    }

    private fun rebuild() {
        rows = buildList {
            markets.forEachIndexed { rank, market ->
                val expanded = expandedRanks.contains(rank)
                add(Row.Header(market, rank, expanded))
                if (expanded) market.lines.forEach { add(Row.Line(it)) }
            }
        }
        notifyDataSetChanged()
    }

    private fun toggle(rank: Int) {
        if (!expandedRanks.add(rank)) expandedRanks.remove(rank)
        rebuild()
    }

    override fun getItemViewType(position: Int): Int =
        if (rows[position] is Row.Header) TYPE_HEADER else TYPE_LINE

    override fun getItemCount(): Int = rows.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderHolder(inflater.inflate(R.layout.item_market_total, parent, false))
        } else {
            LineHolder(inflater.inflate(R.layout.item_comparison_product_line, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is Row.Header -> (holder as HeaderHolder).bind(row.market, row.rank, row.expanded)
            is Row.Line -> (holder as LineHolder).bind(row.line)
        }
    }

    inner class HeaderHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val initial: TextView = itemView.findViewById(R.id.market_initial)
        private val name: TextView = itemView.findViewById(R.id.market_name)
        private val subtitle: TextView = itemView.findViewById(R.id.market_subtitle)
        private val total: TextView = itemView.findViewById(R.id.market_total)
        private val chevron: ImageView = itemView.findViewById(R.id.market_chevron)

        fun bind(market: MarketBreakdown, rank: Int, expanded: Boolean) {
            val context = itemView.context
            initial.text = market.marketName.trim().take(1).uppercase()
            initial.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, CIRCLE_PALETTE[rank % CIRCLE_PALETTE.size]),
            )
            name.text = market.marketName
            subtitle.text = subtitleFor(market)
            total.text = PriceFormatter.format(market.totalCents)
            chevron.rotation = if (expanded) 90f else 0f
            itemView.setOnClickListener { toggle(rank) }
        }
    }

    inner class LineHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.product_line_name)
        private val meta: TextView = itemView.findViewById(R.id.product_line_meta)
        private val price: TextView = itemView.findViewById(R.id.product_line_price)
        private val swap: TextView = itemView.findViewById(R.id.product_line_swap)

        fun bind(line: MarketProductLine) {
            val context = itemView.context
            name.text = line.productName

            if (line.lineTotalCents == null) {
                meta.text = context.getString(R.string.comparison_line_no_price)
                price.text = context.getString(R.string.placeholder_dash)
                price.setTextColor(ContextCompat.getColor(context, R.color.neutral_text_secondary))
            } else {
                meta.text =
                    if (line.cheapestHere) {
                        context.getString(R.string.comparison_line_qty_cheapest, line.quantity)
                    } else {
                        context.getString(R.string.comparison_line_qty, line.quantity)
                    }
                price.text = PriceFormatter.format(line.lineTotalCents)
                price.setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (line.cheapestHere) R.color.market_green else R.color.neutral_text,
                    ),
                )
            }

            swap.setOnClickListener { onSwap(line.productName) }
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_LINE = 1

        val CIRCLE_PALETTE = listOf(
            R.color.market_green,
            R.color.market_red,
            R.color.market_blue,
            R.color.market_orange,
        )
    }
}
