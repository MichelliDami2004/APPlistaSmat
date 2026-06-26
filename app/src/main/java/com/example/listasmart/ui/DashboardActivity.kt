package com.example.listasmart.ui

import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.listasmart.R
import com.example.listasmart.data.ApiDashboardRepository
import com.example.listasmart.data.SqliteShoppingListRepository
import com.example.listasmart.model.DashboardData
import com.example.listasmart.model.ListSaving
import com.example.listasmart.model.MarketRank
import com.example.listasmart.model.PriceTrend
import java.util.Locale
import kotlin.math.abs

class DashboardActivity : AppCompatActivity(), DashboardView {

    private lateinit var presenter: DashboardPresenter

    private lateinit var progress: ProgressBar
    private lateinit var content: View
    private lateinit var totalSavings: TextView
    private lateinit var savingsSubtitle: TextView
    private lateinit var totalEstimated: TextView
    private lateinit var average: TextView
    private lateinit var listCount: TextView
    private lateinit var containerSavings: LinearLayout
    private lateinit var emptySavings: TextView
    private lateinit var containerMarkets: LinearLayout
    private lateinit var emptyMarkets: TextView
    private lateinit var containerTrends: LinearLayout
    private lateinit var emptyTrends: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        progress = findViewById(R.id.progress_dashboard)
        content = findViewById(R.id.content_dashboard)
        totalSavings = findViewById(R.id.text_total_savings)
        savingsSubtitle = findViewById(R.id.text_savings_subtitle)
        totalEstimated = findViewById(R.id.text_total_estimated)
        average = findViewById(R.id.text_average)
        listCount = findViewById(R.id.text_list_count)
        containerSavings = findViewById(R.id.container_list_savings)
        emptySavings = findViewById(R.id.text_empty_savings)
        containerMarkets = findViewById(R.id.container_markets)
        emptyMarkets = findViewById(R.id.text_empty_markets)
        containerTrends = findViewById(R.id.container_trends)
        emptyTrends = findViewById(R.id.text_empty_trends)

        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        presenter = DashboardPresenter(
            lists = SqliteShoppingListRepository.create(this),
            source = ApiDashboardRepository(),
            view = this,
            scope = lifecycleScope,
        )
        presenter.load()
    }

    override fun showLoading() {
        progress.visibility = View.VISIBLE
        content.visibility = View.GONE
    }

    override fun showData(data: DashboardData) {
        progress.visibility = View.GONE
        content.visibility = View.VISIBLE

        totalSavings.text = PriceFormatter.format(data.totalSavingsCents)
        savingsSubtitle.text =
            getString(R.string.dashboard_savings_subtitle, data.comparedListCount)
        totalEstimated.text = PriceFormatter.format(data.totalEstimatedCents)
        average.text = PriceFormatter.format(data.averagePerListCents)
        listCount.text = data.listCount.toString()

        bindSavings(data.listSavings)
        bindMarkets(data.cheapestMarkets)
        bindTrends(data.priceTrends)
    }

    override fun showError() {
        progress.visibility = View.GONE
        showError(R.string.auth_error_connection)
    }

    private fun bindSavings(savings: List<ListSaving>) {
        containerSavings.removeAllViews()
        emptySavings.visibility = if (savings.isEmpty()) View.VISIBLE else View.GONE
        val inflater = LayoutInflater.from(this)
        savings.forEach { saving ->
            val row = inflater.inflate(R.layout.item_dashboard_saving, containerSavings, false)
            row.findViewById<TextView>(R.id.text_row_title).text = saving.listName
            val subtitle = row.findViewById<TextView>(R.id.text_row_subtitle)
            val value = row.findViewById<TextView>(R.id.text_row_value)
            if (saving.cheapestMarketName != null) {
                subtitle.text = highlightMarket(
                    getString(R.string.dashboard_list_cheapest_at, saving.cheapestMarketName),
                    saving.cheapestMarketName,
                )
                value.text = PriceFormatter.format(saving.savingsCents)
            } else {
                subtitle.text = getString(R.string.dashboard_list_no_compare)
                value.text = getString(R.string.home_value_empty)
            }
            containerSavings.addView(row)
        }
        hideLastDivider(containerSavings)
    }

    private fun bindMarkets(markets: List<MarketRank>) {
        containerMarkets.removeAllViews()
        emptyMarkets.visibility = if (markets.isEmpty()) View.VISIBLE else View.GONE
        val inflater = LayoutInflater.from(this)
        markets.forEachIndexed { index, market ->
            val row = inflater.inflate(R.layout.item_dashboard_market, containerMarkets, false)
            row.findViewById<TextView>(R.id.text_rank).text = (index + 1).toString()
            row.findViewById<TextView>(R.id.text_row_title).text = market.marketName
            row.findViewById<TextView>(R.id.text_row_subtitle).text =
                resources.getQuantityString(
                    R.plurals.dashboard_market_times, market.timesCheapest, market.timesCheapest,
                )
            val isBest = index == 0
            row.findViewById<View>(R.id.badge_best).visibility = if (isBest) View.VISIBLE else View.GONE
            row.findViewById<View>(R.id.img_chevron).visibility = if (isBest) View.GONE else View.VISIBLE
            containerMarkets.addView(row)
        }
        hideLastDivider(containerMarkets)
    }

    private fun bindTrends(trends: List<PriceTrend>) {
        containerTrends.removeAllViews()
        emptyTrends.visibility = if (trends.isEmpty()) View.VISIBLE else View.GONE
        val inflater = LayoutInflater.from(this)
        trends.forEach { trend ->
            val row = inflater.inflate(R.layout.item_dashboard_trend, containerTrends, false)
            val dropped = trend.deltaCents < 0
            val amount = PriceFormatter.format(abs(trend.deltaCents))
            val percent = String.format(Locale.forLanguageTag("pt-BR"), "%.1f%%", abs(trend.percent))

            row.findViewById<TextView>(R.id.text_trend_title).text = trend.productName
            row.findViewById<TextView>(R.id.text_trend_market).text =
                getString(R.string.dashboard_trend_at, trend.marketName)

            val value = row.findViewById<TextView>(R.id.text_trend_value)
            value.text = getString(
                if (dropped) R.string.dashboard_trend_down else R.string.dashboard_trend_up, amount,
            )
            value.setTextColor(
                ContextCompat.getColor(
                    this, if (dropped) R.color.brand_orange else R.color.semantic_error,
                ),
            )

            val today = row.findViewById<TextView>(R.id.text_trend_today)
            today.visibility = if (dropped) View.VISIBLE else View.GONE

            row.findViewById<TextView>(R.id.text_trend_footer).text = getString(
                if (dropped) R.string.dashboard_trend_footer_down else R.string.dashboard_trend_footer_up,
                percent,
            )
            row.findViewById<SparklineView>(R.id.sparkline).setValues(trend.points)
            containerTrends.addView(row)
        }
        hideLastDivider(containerTrends)
    }

    private fun highlightMarket(full: String, market: String): CharSequence {
        val start = full.indexOf(market)
        if (start < 0) return full
        return SpannableString(full).apply {
            setSpan(
                ForegroundColorSpan(ContextCompat.getColor(this@DashboardActivity, R.color.brand_orange)),
                start, start + market.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
        }
    }

    private fun hideLastDivider(container: ViewGroup) {
        val last = container.getChildAt(container.childCount - 1) ?: return
        last.findViewById<View?>(R.id.view_divider)?.visibility = View.GONE
    }
}
