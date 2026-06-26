package com.example.listasmart.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.RankingItem
import com.google.android.material.card.MaterialCardView

class RankingAdapter : RecyclerView.Adapter<RankingAdapter.ViewHolder>() {

    private val items = mutableListOf<RankingItem>()

    fun submit(newItems: List<RankingItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ranking, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val card: MaterialCardView = itemView.findViewById(R.id.card_rank)
        private val pos: TextView = itemView.findViewById(R.id.text_rank_position)
        private val medal: ImageView = itemView.findViewById(R.id.image_rank_medal)
        private val name: TextView = itemView.findViewById(R.id.text_rank_name)
        private val points: TextView = itemView.findViewById(R.id.text_rank_points)

        fun bind(item: RankingItem) {
            val context = itemView.context
            pos.text = item.position.toString()
            name.text = item.name
            points.text = context.getString(R.string.ranking_points, item.points)

            val medalColor = when (item.position) {
                1 -> R.color.medal_gold
                2 -> R.color.medal_silver
                3 -> R.color.medal_bronze
                else -> null
            }

            if (medalColor != null) {
                val color = ContextCompat.getColor(context, medalColor)
                pos.backgroundTintList = ColorStateList.valueOf(color)
                pos.setTextColor(Color.WHITE)
                medal.visibility = View.VISIBLE
                medal.imageTintList = ColorStateList.valueOf(color)
                card.strokeColor = if (item.position == 1) color
                    else ContextCompat.getColor(context, R.color.neutral_outline)
                card.strokeWidth = if (item.position == 1) dp(2) else dp(1)
            } else {
                pos.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_peach))
                pos.setTextColor(ContextCompat.getColor(context, R.color.brand_orange))
                medal.visibility = View.GONE
                card.strokeColor = ContextCompat.getColor(context, R.color.neutral_outline)
                card.strokeWidth = dp(1)
            }
        }

        private fun dp(value: Int): Int =
            (value * itemView.resources.displayMetrics.density).toInt()
    }
}
