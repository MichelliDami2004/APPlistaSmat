package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.listasmart.R
import com.example.listasmart.data.ApiColaboracaoRepository
import com.example.listasmart.data.ApiDashboardRepository
import com.example.listasmart.data.SessionManager
import com.example.listasmart.data.SqliteShoppingListRepository
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity(), HomeView, HomeSummaryView {

    private lateinit var greetingText: TextView
    private lateinit var savedMonth: TextView
    private lateinit var savedYear: TextView
    private lateinit var topMarket: TextView
    private lateinit var contributed: TextView
    private lateinit var rankingPosition: TextView
    private lateinit var rankingTotal: TextView

    private lateinit var session: SessionManager
    private lateinit var summaryPresenter: HomeSummaryPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        applyBarsInsets(findViewById(R.id.screen_root), findViewById(R.id.bottom_nav))

        greetingText = findViewById(R.id.text_greeting)
        savedMonth = findViewById(R.id.text_saved_month)
        savedYear = findViewById(R.id.text_saved_year)
        topMarket = findViewById(R.id.text_top_market)
        contributed = findViewById(R.id.text_contributed)
        rankingPosition = findViewById(R.id.text_ranking_position)
        rankingTotal = findViewById(R.id.text_ranking_total)

        session = SessionManager(this)
        HomePresenter(this).load(session.loggedInUserName())

        summaryPresenter = HomeSummaryPresenter(
            lists = SqliteShoppingListRepository.create(this),
            dashboard = ApiDashboardRepository(),
            colaboracao = ApiColaboracaoRepository(),
            view = this,
            scope = lifecycleScope,
        )

        findViewById<View>(R.id.card_search_bar).setOnClickListener { openSearch() }
        findViewById<View>(R.id.card_search_product).setOnClickListener { openSearch() }
        findViewById<View>(R.id.card_create_list).setOnClickListener { openLists() }
        findViewById<View>(R.id.button_scan).setOnClickListener {
            startActivity(Intent(this, ScannerActivity::class.java))
        }
        findViewById<View>(R.id.quick_contribute).setOnClickListener {
            startActivity(Intent(this, RegisterPriceActivity::class.java))
        }
        findViewById<View>(R.id.quick_ranking).setOnClickListener {
            startActivity(Intent(this, RankingActivity::class.java))
        }
        findViewById<View>(R.id.quick_history).setOnClickListener { openLists() }
        findViewById<View>(R.id.quick_economia).setOnClickListener { openDashboard() }
        findViewById<View>(R.id.card_dashboard).setOnClickListener { openDashboard() }
        findViewById<View>(R.id.text_dashboard_details).setOnClickListener { openDashboard() }

        setUpBottomNav()
    }

    override fun onResume() {
        super.onResume()
        summaryPresenter.load(session.loggedInUserId(), session.loggedInUserName())
    }

    override fun showGreeting(firstName: String?) {
        greetingText.text =
            if (firstName != null) getString(R.string.home_greeting, firstName)
            else getString(R.string.home_greeting_fallback)
    }

    override fun showSummaryLoading() {
        val loading = getString(R.string.home_value_placeholder)
        savedMonth.text = loading
        savedYear.text = loading
        topMarket.text = loading
        contributed.text = loading
        rankingPosition.text = loading
        rankingTotal.text = ""
    }

    override fun showSummary(summary: HomeSummary) {
        savedMonth.text = PriceFormatter.format(summary.savedThisMonthCents)
        savedYear.text = PriceFormatter.format(summary.savedThisYearCents)
        topMarket.text = summary.topMarketName ?: getString(R.string.home_value_empty)
        contributed.text = summary.contributedPrices.toString()
        if (summary.rankingPosition != null) {
            rankingPosition.text = getString(R.string.home_ranking_position, summary.rankingPosition)
            rankingTotal.text = getString(R.string.home_ranking_total, summary.rankingTotal)
        } else {
            rankingPosition.text = getString(R.string.home_value_empty)
            rankingTotal.text = ""
        }
    }

    override fun showSummaryError() {
        val empty = getString(R.string.home_value_empty)
        savedMonth.text = empty
        savedYear.text = empty
        topMarket.text = empty
        contributed.text = empty
        rankingPosition.text = empty
        rankingTotal.text = ""
    }

    private fun setUpBottomNav() {
        findViewById<View>(R.id.button_scanner_nav).setOnClickListener {
            startActivity(Intent(this, ScannerActivity::class.java))
        }
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_lists -> {
                    openLists()
                    false
                }
                R.id.nav_search -> {
                    openSearch()
                    false
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                else -> {
                    Toast.makeText(this, R.string.feature_coming_soon, Toast.LENGTH_SHORT).show()
                    false
                }
            }
        }
    }

    private fun openLists() {
        startActivity(Intent(this, ListBrowserActivity::class.java))
    }

    private fun openSearch() {
        startActivity(Intent(this, ProductSearchActivity::class.java))
    }

    private fun openDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
    }
}
