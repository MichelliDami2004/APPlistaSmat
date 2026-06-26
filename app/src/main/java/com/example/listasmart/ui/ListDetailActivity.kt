package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.ApiCatalogRepository
import com.example.listasmart.data.ProductSummary
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.data.SqliteShoppingListRepository
import com.example.listasmart.model.ListItem
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class ListDetailActivity : AppCompatActivity(), ListDetailView, AddProductSheet.Listener {

    private lateinit var presenter: ListDetailPresenter
    private lateinit var adapter: ListItemAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: View
    private lateinit var totalView: TextView
    private lateinit var totalItemsView: TextView
    private lateinit var listNameView: TextView

    private var currentListId: Long = ListItem.UNSAVED_ID

    private var lastItems: List<ListItem> = emptyList()

    private var catalog: List<ProductSummary> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_detail)

        val listId = intent.getLongExtra(EXTRA_LIST_ID, ListItem.UNSAVED_ID)
        if (listId == ListItem.UNSAVED_ID) {
            finish()
            return
        }
        currentListId = listId

        recyclerView = findViewById(R.id.item_recycler)
        emptyView = findViewById(R.id.empty_items_view)
        totalView = findViewById(R.id.total_estimated)
        totalItemsView = findViewById(R.id.total_items)
        listNameView = findViewById(R.id.text_list_name)

        adapter = ListItemAdapter(
            onIncrement = { presenter.incrementQuantity(it.id) },
            onDecrement = { presenter.decrementQuantity(it.id) },
            onDelete = { presenter.deleteItem(it.id) },
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        presenter = ListDetailPresenter(repository(), this, listId)

        findViewById<FloatingActionButton>(R.id.fab_add_item).setOnClickListener {
            AddProductSheet().show(supportFragmentManager, "add_product")
        }
        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        findViewById<View>(R.id.button_compare).setOnClickListener { openComparison() }
        findViewById<View>(R.id.button_rename).setOnClickListener { showRenameDialog() }
        findViewById<View>(R.id.button_share_list).setOnClickListener { shareList() }

        loadCatalogForAutocomplete()
    }

    private fun loadCatalogForAutocomplete() {
        val repository = ApiCatalogRepository()
        lifecycleScope.launch {
            catalog = try {
                repository.searchCatalog("")
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        presenter.load()
    }

    private fun openComparison() {
        val intent = Intent(this, ComparisonActivity::class.java)
            .putExtra(ComparisonActivity.EXTRA_LIST_ID, currentListId)
        startActivity(intent)
    }

    private fun shareList() {
        val itemsText = lastItems.joinToString("\n") { "• ${it.name} (${it.quantity} un)" }
        val text = "${listNameView.text} — Lista Smart 🛒\n$itemsText"
        val sendIntent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(sendIntent, null))
    }

    private fun showRenameDialog() {
        val form = layoutInflater.inflate(R.layout.dialog_create_list, null)
        val nameField = form.findViewById<EditText>(R.id.input_list_name)
        nameField.setText(listNameView.text)

        AlertDialog.Builder(this)
            .setTitle(R.string.rename_list_title)
            .setView(form)
            .setPositiveButton(R.string.item_save) { _, _ ->
                presenter.renameList(nameField.text?.toString().orEmpty())
            }
            .setNegativeButton(R.string.item_cancel, null)
            .show()
    }

    override fun showListName(name: String) {
        listNameView.text = name
    }

    override fun showItemCount(totalItems: Int) {
        totalItemsView.text = getString(R.string.list_detail_total_items, totalItems)
    }

    override fun showItems(items: List<ListItem>) {
        lastItems = items
        emptyView.visibility = View.GONE
        recyclerView.visibility = View.VISIBLE
        adapter.submit(items)
    }

    override fun showEmptyItems() {
        lastItems = emptyList()
        adapter.submit(emptyList())
        recyclerView.visibility = View.GONE
        emptyView.visibility = View.VISIBLE
    }

    override fun showTotal(totalCents: Long) {
        totalView.text = getString(R.string.list_detail_total, PriceFormatter.format(totalCents))
    }

    override fun showListNotFound() {
        showError(R.string.list_not_found)
        finish()
    }

    override fun showInvalidItem() {
        showError(R.string.item_name_required)
    }

    override fun onProductChosen(
        name: String,
        quantity: Int,
        unitPriceCents: Long,
        favorite: Boolean,
    ) {
        val priceReais = "%d.%02d".format(unitPriceCents / 100, unitPriceCents % 100)
        val saved = presenter.saveItem(
            itemId = ListItem.UNSAVED_ID,
            rawName = name,
            rawQuantity = quantity.toString(),
            rawPrice = priceReais,
            rawSupermarket = "",
            favorite = favorite,
        )
        if (saved) {
            showSuccess(getString(R.string.add_sheet_added, name))
        }
    }

    private fun showAddItemDialog() {
        showItemFormDialog(existing = null)
    }

    private fun showItemFormDialog(existing: ListItem?) {
        val form = layoutInflater.inflate(R.layout.dialog_edit_item, null)
        val nameField = form.findViewById<AutoCompleteTextView>(R.id.input_item_name)
        val quantityField = form.findViewById<EditText>(R.id.input_item_quantity)
        val priceField = form.findViewById<EditText>(R.id.input_item_price)
        val supermarketField = form.findViewById<EditText>(R.id.input_item_supermarket)
        val favoriteField = form.findViewById<CheckBox>(R.id.input_item_favorite)

        nameField.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, catalog.map { it.product.name }),
        )
        nameField.setOnItemClickListener { _, _, position, _ ->
            val name = nameField.adapter.getItem(position) as? String ?: return@setOnItemClickListener
            catalog.firstOrNull { it.product.name == name }?.minPriceCents?.let { cents ->
                priceField.setText(centsToInput(cents))
            }
        }

        if (existing != null) {
            nameField.setText(existing.name)
            quantityField.setText(existing.quantity.toString())
            priceField.setText(centsToInput(existing.unitPriceCents))
            supermarketField.setText(existing.supermarket.orEmpty())
            favoriteField.isChecked = existing.favorite
        }

        val titleRes = if (existing == null) R.string.add_item_title else R.string.edit_item_title
        val itemId = existing?.id ?: ListItem.UNSAVED_ID

        val builder = AlertDialog.Builder(this)
            .setTitle(titleRes)
            .setView(form)
            .setPositiveButton(R.string.item_save) { _, _ ->
                presenter.saveItem(
                    itemId = itemId,
                    rawName = nameField.text?.toString().orEmpty(),
                    rawQuantity = quantityField.text?.toString().orEmpty(),
                    rawPrice = priceField.text?.toString().orEmpty(),
                    rawSupermarket = supermarketField.text?.toString().orEmpty(),
                    favorite = favoriteField.isChecked,
                )
            }
            .setNegativeButton(R.string.item_cancel, null)

        if (existing != null) {
            builder.setNeutralButton(R.string.item_delete) { _, _ ->
                presenter.deleteItem(existing.id)
            }
        }

        builder.show()
    }

    private fun centsToInput(cents: Long): String =
        if (cents == 0L) "" else (cents / 100.0).toString()

    private fun repository(): ShoppingListRepository =
        SqliteShoppingListRepository.create(this)

    companion object {
        const val EXTRA_LIST_ID = "com.example.listasmart.ui.EXTRA_LIST_ID"
    }
}
