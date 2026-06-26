package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.listasmart.R
import com.example.listasmart.data.ApiColaboracaoRepository
import com.example.listasmart.data.AuthApiRepository
import com.example.listasmart.data.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var session: SessionManager
    private lateinit var nameView: TextView
    private lateinit var emailView: TextView
    private lateinit var tierView: TextView
    private lateinit var pointsView: TextView
    private lateinit var nextLevelView: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var statPrices: TextView
    private lateinit var statProducts: TextView
    private lateinit var statPoints: TextView
    private lateinit var savedValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        applyBarsInsets(findViewById(R.id.screen_root), findViewById(R.id.bottom_nav))

        session = SessionManager(this)
        nameView = findViewById(R.id.text_profile_name)
        emailView = findViewById(R.id.text_profile_email)
        tierView = findViewById(R.id.text_tier)
        pointsView = findViewById(R.id.text_profile_points)
        nextLevelView = findViewById(R.id.text_next_level_points)
        progressBar = findViewById(R.id.progress_points)
        progressText = findViewById(R.id.text_progress)
        statPrices = findViewById(R.id.text_stat_prices)
        statProducts = findViewById(R.id.text_stat_products)
        statPoints = findViewById(R.id.text_stat_points)
        savedValue = findViewById(R.id.text_saved_value)

        nameView.text = session.loggedInUserName().orEmpty()
        bindPoints(0)

        bindOption(R.id.row_ranking, R.drawable.ic_trophy, R.string.profile_menu_ranking) {
            startActivity(Intent(this, RankingActivity::class.java))
        }
        bindOption(R.id.row_history, R.drawable.ic_clipboard_list, R.string.profile_menu_history) {
            startActivity(Intent(this, HistoricoActivity::class.java))
        }
        bindOption(R.id.row_favorites, R.drawable.ic_heart_outline, R.string.profile_menu_favorites) {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }

        findViewById<View>(R.id.card_economia).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        findViewById<View>(R.id.button_logout).setOnClickListener { logout() }

        setUpBottomNav()
        loadProfile()
    }

    private fun loadProfile() {
        val userId = session.loggedInUserId() ?: return
        lifecycleScope.launch {
            val profile = AuthApiRepository().profile(userId)
            if (profile != null) {
                nameView.text = profile.name
                emailView.text = profile.email
                emailView.visibility = View.VISIBLE
                bindPoints(profile.points)
            } else {
                showError(R.string.profile_error)
            }

            val resumo = ApiColaboracaoRepository().resumo(userId)
            if (resumo != null) {
                statPrices.text = resumo.prices.toString()
                statProducts.text = resumo.products.toString()
                savedValue.text = PriceFormatter.format(resumo.prices * 250L)
            }
        }
    }

    private fun bindPoints(points: Int) {
        val (tierRes, nextLevel) = when {
            points < 50 -> R.string.profile_tier_bronze to 50
            points < 150 -> R.string.profile_tier_silver to 150
            else -> R.string.profile_tier_gold to 300
        }
        tierView.setText(tierRes)
        pointsView.text = getString(R.string.profile_points_value, points)
        nextLevelView.text = getString(R.string.profile_points_value, nextLevel)
        progressBar.max = nextLevel
        progressBar.progress = points.coerceAtMost(nextLevel)
        progressText.text = getString(R.string.profile_progress, points, nextLevel)

        val prices = points / 10
        statPrices.text = prices.toString()
        statProducts.text = "0"
        statPoints.text = points.toString()
        savedValue.text = PriceFormatter.format(prices * 250L)
    }

    private fun bindOption(rowId: Int, iconRes: Int, titleRes: Int, onClick: () -> Unit) {
        val row = findViewById<View>(rowId)
        row.findViewById<ImageView>(R.id.option_icon).setImageResource(iconRes)
        row.findViewById<TextView>(R.id.option_title).setText(titleRes)
        row.setOnClickListener { onClick() }
    }

    private fun setUpBottomNav() {
        findViewById<View>(R.id.button_scanner_nav).setOnClickListener {
            startActivity(Intent(this, ScannerActivity::class.java))
        }
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_profile
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_profile -> true
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    false
                }
                R.id.nav_lists -> {
                    startActivity(Intent(this, ListBrowserActivity::class.java))
                    false
                }
                R.id.nav_search -> {
                    startActivity(Intent(this, ProductSearchActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    private fun logout() {
        session.logout()
        val intent = Intent(this, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
