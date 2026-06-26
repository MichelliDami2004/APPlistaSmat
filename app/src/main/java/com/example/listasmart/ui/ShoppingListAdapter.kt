package com.example.listasmart.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import java.text.DateFormat
import java.util.Date

class ShoppingListAdapter(
    private val onListClick: (ShoppingListSummary) -> Unit = {},
    private val onListDelete: (ShoppingListSummary) -> Unit = {},
) : RecyclerView.Adapter<ShoppingListAdapter.ViewHolder>() {

    private val items = mutableListOf<ShoppingListSummary>()

    fun submit(newItems: List<ShoppingListSummary>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_shopping_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], onListClick, onListDelete)
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameView: TextView = itemView.findViewById(R.id.list_name)
        private val metaView: TextView = itemView.findViewById(R.id.list_meta)
        private val countView: TextView = itemView.findViewById(R.id.list_count)
        private val totalView: TextView = itemView.findViewById(R.id.list_total)
        private val menuView: ImageView = itemView.findViewById(R.id.list_menu)

        fun bind(
            summary: ShoppingListSummary,
            onListClick: (ShoppingListSummary) -> Unit,
            onListDelete: (ShoppingListSummary) -> Unit,
        ) {
            val context = itemView.context
            val list = summary.list

            nameView.text = list.name

            val timestamp = if (list.updatedAt > 0) list.updatedAt else list.createdAt
            metaView.text = context.getString(
                R.string.list_meta_updated_at,
                DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(timestamp)),
            )

            val countText =
                if (summary.itemCount == 1) context.getString(R.string.list_item_count_one)
                else context.getString(R.string.list_item_count_other, summary.itemCount)
            countView.text = "$countText · ${context.getString(R.string.list_total_estimated)}"
            totalView.text = PriceFormatter.format(summary.totalCents)

            itemView.setOnClickListener { onListClick(summary) }
            menuView.setOnClickListener { anchor ->
                PopupMenu(context, anchor).apply {
                    menu.add(0, MENU_DELETE, 0, R.string.delete_list_confirm)
                    setOnMenuItemClickListener { menuItem ->
                        if (menuItem.itemId == MENU_DELETE) {
                            onListDelete(summary)
                            true
                        } else {
                            false
                        }
                    }
                }.show()
            }
        }

        private companion object {
            const val MENU_DELETE = 1
        }
    }
}
