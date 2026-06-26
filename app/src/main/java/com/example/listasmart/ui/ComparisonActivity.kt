package com.example.listasmart.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.ApiCatalogRepository
import com.example.listasmart.data.ApiComparisonRepository
import com.example.listasmart.data.MarketBreakdown
import com.example.listasmart.data.SqliteShoppingListRepository
import com.example.listasmart.model.ListItem
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class ComparisonActivity : AppCompatActivity(), ComparisonView {

    private lateinit var presenter: ComparisonPresenter
    private lateinit var marketsAdapter: ComparisonMarketsAdapter
    private lateinit var splitAdapter: BestSplitAdapter

    private var catalogNames: List<String> = emptyList()

    private lateinit var singleContainer: View
    private lateinit var splitContainer: View
    private lateinit var messageView: TextView
    private lateinit var bestMarketName: TextView
    private lateinit var bestSavings: TextView
    private lateinit var bestSavingsCaption: TextView
    private lateinit var splitTotal: TextView
    private lateinit var splitSavings: TextView
    private lateinit var splitUncovered: TextView
    private lateinit var tabs: TabLayout

    private var hasComparison = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comparison)

        val listId = intent.getLongExtra(EXTRA_LIST_ID, ListItem.UNSAVED_ID)
        if (listId == ListItem.UNSAVED_ID) {
            finish()
            return
        }

        singleContainer = findViewById(R.id.container_single)
        splitContainer = findViewById(R.id.container_split)
        messageView = findViewById(R.id.comparison_message)
        bestMarketName = findViewById(R.id.best_market_name)
        bestSavings = findViewById(R.id.best_savings)
        bestSavingsCaption = findViewById(R.id.best_savings_caption)
        splitTotal = findViewById(R.id.split_total)
        splitSavings = findViewById(R.id.split_savings)
        splitUncovered = findViewById(R.id.split_uncovered)
        tabs = findViewById(R.id.tabs)

        marketsAdapter = ComparisonMarketsAdapter(
            subtitleFor = ::marketSubtitle,
            onSwap = ::showSwapDialog,
        )
        findViewById<RecyclerView>(R.id.markets_recycler).apply {
            layoutManager = LinearLayoutManager(this@ComparisonActivity)
            adapter = marketsAdapter
        }

        splitAdapter = BestSplitAdapter()
        findViewById<RecyclerView>(R.id.split_recycler).apply {
            layoutManager = LinearLayoutManager(this@ComparisonActivity)
            adapter = splitAdapter
        }

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = renderSelectedTab()
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        presenter = ComparisonPresenter(
            listRepository = SqliteShoppingListRepository.create(this),
            comparisonSource = ApiComparisonRepository(),
            view = this,
            listId = listId,
            scope = lifecycleScope,
        )

        loadCatalogNames()
    }

    private fun loadCatalogNames() {
        val repository = ApiCatalogRepository()
        lifecycleScope.launch {
            catalogNames = try {
                repository.searchCatalog("").map { it.product.name }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        presenter.load()
    }

    override fun showListName(name: String) {
    }

    override fun showComparison(
        markets: List<MarketBreakdown>,
        cheapestMarketName: String?,
        savingsCents: Long,
    ) {
        hasComparison = true
        messageView.visibility = View.GONE

        marketsAdapter.submit(markets)

        if (cheapestMarketName != null) {
            bestMarketName.text = cheapestMarketName
            val showSavings = savingsCents > 0L
            bestSavings.visibility = if (showSavings) View.VISIBLE else View.GONE
            bestSavingsCaption.visibility = if (showSavings) View.VISIBLE else View.GONE
            bestSavings.text =
                getString(R.string.comparison_savings, PriceFormatter.format(savingsCents))
        }
        renderSelectedTab()
    }

    private fun showSwapDialog(productName: String) {
        val input = AutoCompleteTextView(this).apply {
            setAdapter(ArrayAdapter(this@ComparisonActivity, android.R.layout.simple_list_item_1, catalogNames))
            threshold = 1
            hint = getString(R.string.comparison_swap_hint)
        }
        val padding = (16 * resources.displayMetrics.density).toInt()
        val container = FrameLayout(this).apply { setPadding(padding, padding / 2, padding, 0) }
        container.addView(input)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.comparison_swap_title, productName))
            .setView(container)
            .setPositiveButton(R.string.item_save) { _, _ ->
                presenter.swapProduct(productName, input.text?.toString().orEmpty())
            }
            .setNegativeButton(R.string.item_cancel, null)
            .show()
    }

    override fun showBestSplit(
        entries: List<BestSplitEntry>,
        totalCents: Long,
        savingsVsSingleCents: Long,
        uncoveredProducts: Int,
    ) {
        splitAdapter.submit(entries)
        splitTotal.text =
            getString(R.string.comparison_split_total, PriceFormatter.format(totalCents))

        splitSavings.visibility = if (savingsVsSingleCents > 0L) View.VISIBLE else View.GONE
        splitSavings.text = getString(
            R.string.comparison_split_savings,
            PriceFormatter.format(savingsVsSingleCents),
        )

        splitUncovered.visibility = if (uncoveredProducts > 0) View.VISIBLE else View.GONE
        splitUncovered.text = getString(R.string.comparison_split_uncovered, uncoveredProducts)
    }

    override fun showNoPrices() {
        showMessage(getString(R.string.comparison_no_prices))
    }

    override fun showEmptyList() {
        showMessage(getString(R.string.comparison_empty_list))
    }

    override fun showListNotFound() {
        showError(R.string.list_not_found)
        finish()
    }

    override fun showError() {
        showMessage(getString(R.string.auth_error_connection))
    }

    private fun renderSelectedTab() {
        if (!hasComparison) return
        val splitSelected = tabs.selectedTabPosition == 1
        singleContainer.visibility = if (splitSelected) View.GONE else View.VISIBLE
        splitContainer.visibility = if (splitSelected) View.VISIBLE else View.GONE
    }

    private fun showMessage(text: String) {
        hasComparison = false
        singleContainer.visibility = View.GONE
        splitContainer.visibility = View.GONE
        marketsAdapter.submit(emptyList())
        splitAdapter.submit(emptyList())
        messageView.text = text
        messageView.visibility = View.VISIBLE
    }

    private fun marketSubtitle(market: MarketBreakdown): String =
        if (market.isComplete) {
            getString(R.string.comparison_total_label)
        } else {
            getString(R.string.comparison_coverage, market.coveredProducts, market.totalProducts)
        }

    companion object {
        const val EXTRA_LIST_ID = "com.example.listasmart.ui.EXTRA_COMPARISON_LIST_ID"
    }
}
