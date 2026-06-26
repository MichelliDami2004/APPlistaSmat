package com.example.listasmart.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.model.ListItem

class ListItemAdapter(
    private val onIncrement: (ListItem) -> Unit = {},
    private val onDecrement: (ListItem) -> Unit = {},
    private val onDelete: (ListItem) -> Unit = {},
) : RecyclerView.Adapter<ListItemAdapter.ViewHolder>() {

    private val items = mutableListOf<ListItem>()

    fun submit(newItems: List<ListItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameView: TextView = itemView.findViewById(R.id.item_name)
        private val favoriteView: TextView = itemView.findViewById(R.id.item_favorite)
        private val metaView: TextView = itemView.findViewById(R.id.item_meta)
        private val quantityView: TextView = itemView.findViewById(R.id.item_quantity)
        private val decrementButton: View = itemView.findViewById(R.id.button_decrement)
        private val incrementButton: View = itemView.findViewById(R.id.button_increment)
        private val deleteButton: View = itemView.findViewById(R.id.button_delete)

        fun bind(item: ListItem) {
            val context = itemView.context
            nameView.text = item.name
            favoriteView.visibility = if (item.favorite) View.VISIBLE else View.GONE
            metaView.text = context.getString(R.string.item_quantity_un, item.quantity)
            quantityView.text = item.quantity.toString()

            incrementButton.setOnClickListener { onIncrement(item) }
            decrementButton.setOnClickListener { onDecrement(item) }
            deleteButton.setOnClickListener { onDelete(item) }
        }
    }
}
