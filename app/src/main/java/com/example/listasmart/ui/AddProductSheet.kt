package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.ApiCatalogRepository
import com.example.listasmart.data.ApiFavoritosRepository
import com.example.listasmart.data.CatalogSource
import com.example.listasmart.data.FavoriteProduct
import com.example.listasmart.data.FavoritosSource
import com.example.listasmart.data.ProductSummary
import com.example.listasmart.data.SessionManager
import com.example.listasmart.model.Product
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.switchmaterial.SwitchMaterial
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AddProductSheet : BottomSheetDialogFragment() {

    fun interface Listener {
        fun onProductChosen(name: String, quantity: Int, unitPriceCents: Long, favorite: Boolean)
    }

    private val catalog: CatalogSource = ApiCatalogRepository()
    private val favoritesSource: FavoritosSource = ApiFavoritosRepository()
    private var searchJob: Job? = null

    private var selected: ProductSummary? = null
    private var quantity = 1
    private var cameFromFavorites = false

    private lateinit var groupChooser: View
    private lateinit var groupSearch: View
    private lateinit var groupFavorites: View
    private lateinit var groupDetail: View
    private lateinit var backButton: ImageButton
    private lateinit var titleView: TextView

    private lateinit var searchInput: EditText
    private lateinit var resultsRecycler: RecyclerView
    private lateinit var emptyText: TextView
    private lateinit var resultsAdapter: ProductSearchAdapter

    private lateinit var favoritesRecycler: RecyclerView
    private lateinit var favoritesEmpty: TextView
    private lateinit var favoritesAdapter: ProductSearchAdapter

    private lateinit var detailImage: ImageView
    private lateinit var detailName: TextView
    private lateinit var detailType: TextView
    private lateinit var qtyText: TextView
    private lateinit var favoriteSwitch: SwitchMaterial

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = inflater.inflate(R.layout.sheet_add_product, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        groupChooser = view.findViewById(R.id.group_chooser)
        groupSearch = view.findViewById(R.id.group_search)
        groupFavorites = view.findViewById(R.id.group_favorites)
        groupDetail = view.findViewById(R.id.group_detail)
        backButton = view.findViewById(R.id.button_sheet_back)
        titleView = view.findViewById(R.id.text_sheet_title)

        searchInput = view.findViewById(R.id.input_sheet_search)
        resultsRecycler = view.findViewById(R.id.recycler_sheet_results)
        emptyText = view.findViewById(R.id.text_sheet_empty)

        favoritesRecycler = view.findViewById(R.id.recycler_sheet_favorites)
        favoritesEmpty = view.findViewById(R.id.text_sheet_favorites_empty)

        detailImage = view.findViewById(R.id.image_product)
        detailName = view.findViewById(R.id.text_detail_name)
        detailType = view.findViewById(R.id.text_detail_type)
        qtyText = view.findViewById(R.id.text_qty)
        favoriteSwitch = view.findViewById(R.id.switch_favorite)

        backButton.setOnClickListener { onBack() }
        view.findViewById<View>(R.id.button_sheet_close).setOnClickListener { dismiss() }

        view.findViewById<View>(R.id.card_option_search).setOnClickListener { showSearch() }
        view.findViewById<View>(R.id.card_option_scan).setOnClickListener {
            startActivity(Intent(requireContext(), ScannerActivity::class.java))
            dismiss()
        }
        view.findViewById<View>(R.id.card_option_favorites).setOnClickListener { showFavorites() }

        resultsAdapter = ProductSearchAdapter { onResultClick(it, fromFavorites = false) }
        resultsRecycler.layoutManager = LinearLayoutManager(requireContext())
        resultsRecycler.adapter = resultsAdapter

        favoritesAdapter = ProductSearchAdapter { onResultClick(it, fromFavorites = true) }
        favoritesRecycler.layoutManager = LinearLayoutManager(requireContext())
        favoritesRecycler.adapter = favoritesAdapter
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) = Unit
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                doSearch(s?.toString().orEmpty())
            }
        })

        view.findViewById<View>(R.id.button_qty_minus).setOnClickListener {
            if (quantity > 1) { quantity--; renderQuantity() }
        }
        view.findViewById<View>(R.id.button_qty_plus).setOnClickListener {
            quantity++; renderQuantity()
        }
        view.findViewById<View>(R.id.button_add_to_list).setOnClickListener { commit() }
        view.findViewById<View>(R.id.button_cancel).setOnClickListener { dismiss() }

        showChooser()
    }

    private fun showChooser() {
        titleView.setText(R.string.add_sheet_title)
        backButton.visibility = View.INVISIBLE
        groupChooser.visibility = View.VISIBLE
        groupSearch.visibility = View.GONE
        groupFavorites.visibility = View.GONE
        groupDetail.visibility = View.GONE
    }

    private fun showSearch() {
        titleView.setText(R.string.add_sheet_title)
        backButton.visibility = View.VISIBLE
        groupChooser.visibility = View.GONE
        groupSearch.visibility = View.VISIBLE
        groupFavorites.visibility = View.GONE
        groupDetail.visibility = View.GONE
        doSearch(searchInput.text?.toString().orEmpty())
        searchInput.requestFocus()
    }

    private fun showFavorites() {
        titleView.setText(R.string.add_sheet_title)
        backButton.visibility = View.VISIBLE
        groupChooser.visibility = View.GONE
        groupSearch.visibility = View.GONE
        groupFavorites.visibility = View.VISIBLE
        groupDetail.visibility = View.GONE
        loadFavorites()
    }

    private fun showDetail() {
        val summary = selected ?: return
        titleView.setText(R.string.add_sheet_title)
        backButton.visibility = View.VISIBLE
        groupChooser.visibility = View.GONE
        groupSearch.visibility = View.GONE
        groupFavorites.visibility = View.GONE
        groupDetail.visibility = View.VISIBLE

        detailImage.loadProductImage(summary.product.imageUrl)
        detailName.text = summary.product.name
        detailType.text = summary.product.brand?.ifBlank { null }
            ?: getString(R.string.add_sheet_default_type)
        quantity = 1
        renderQuantity()
        favoriteSwitch.isChecked = cameFromFavorites
    }

    private fun onBack() {
        when {
            groupDetail.isVisible() -> if (cameFromFavorites) showFavorites() else showSearch()
            groupSearch.isVisible() -> showChooser()
            groupFavorites.isVisible() -> showChooser()
            else -> dismiss()
        }
    }

    private fun View.isVisible() = visibility == View.VISIBLE

    private fun doSearch(rawQuery: String) {
        searchJob?.cancel()
        searchJob = viewLifecycleOwner.lifecycleScope.launch {
            delay(DEBOUNCE_MS)
            val results = try {
                catalog.searchCatalog(rawQuery)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                emptyList()
            }
            resultsAdapter.submit(results)
            if (results.isEmpty()) {
                emptyText.visibility = View.VISIBLE
                emptyText.text = getString(R.string.add_sheet_search_empty, rawQuery.trim())
            } else {
                emptyText.visibility = View.GONE
            }
        }
    }

    private fun onResultClick(summary: ProductSummary, fromFavorites: Boolean) {
        selected = summary
        cameFromFavorites = fromFavorites
        showDetail()
    }

    private fun loadFavorites() {
        val userId = SessionManager(requireContext()).loggedInUserId()
        if (userId.isNullOrBlank()) {
            favoritesAdapter.submit(emptyList())
            favoritesEmpty.visibility = View.VISIBLE
            favoritesEmpty.setText(R.string.add_sheet_favorites_login_required)
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            val products = try {
                favoritesSource.list(userId).products
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                emptyList()
            }
            favoritesAdapter.submit(products.map { it.toSummary() })
            if (products.isEmpty()) {
                favoritesEmpty.visibility = View.VISIBLE
                favoritesEmpty.setText(R.string.add_sheet_favorites_empty)
            } else {
                favoritesEmpty.visibility = View.GONE
            }
        }
    }

    private fun FavoriteProduct.toSummary(): ProductSummary =
        ProductSummary(
            product = Product(id = 0L, name = name, brand = brand, apiId = apiId, imageUrl = imageUrl),
            minPriceCents = priceCents,
        )

    private fun renderQuantity() {
        qtyText.text = quantity.toString()
    }

    private fun commit() {
        val summary = selected ?: return
        (activity as? Listener)?.onProductChosen(
            name = summary.product.name,
            quantity = quantity,
            unitPriceCents = summary.minPriceCents ?: 0L,
            favorite = favoriteSwitch.isChecked,
        )
        dismiss()
    }

    private companion object {
        const val DEBOUNCE_MS = 300L
    }
}
