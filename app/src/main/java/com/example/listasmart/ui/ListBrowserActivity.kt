package com.example.listasmart.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.SessionManager
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.data.SqliteShoppingListRepository
import com.google.android.material.bottomnavigation.BottomNavigationView

class ListBrowserActivity : AppCompatActivity(), ListBrowserView {

    private lateinit var presenter: ListBrowserPresenter
    private lateinit var adapter: ShoppingListAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: View
    private lateinit var countView: TextView
    private lateinit var totalView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_browser)
        applyBarsInsets(findViewById(R.id.screen_root), findViewById(R.id.bottom_nav))

        recyclerView = findViewById(R.id.list_recycler)
        emptyView = findViewById(R.id.empty_view)
        countView = findViewById(R.id.text_lists_count)
        totalView = findViewById(R.id.text_lists_total)

        adapter = ShoppingListAdapter(
            onListClick = ::onListClick,
            onListDelete = ::confirmDeleteList,
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        presenter = ListBrowserPresenter(repository(), this)

        findViewById<View>(R.id.button_new_list).setOnClickListener { showCreateListDialog() }
        findViewById<View>(R.id.card_new_list_cta).setOnClickListener { showCreateListDialog() }
        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        findViewById<View>(R.id.button_logout).setOnClickListener { logout() }

        setUpBottomNav()
    }

    override fun onResume() {
        super.onResume()
        presenter.load()
    }

    private fun setUpBottomNav() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_lists
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_lists -> true
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    false
                }
                R.id.nav_search -> {
                    startActivity(Intent(this, ProductSearchActivity::class.java))
                    false
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                else -> false
            }
        }
        findViewById<View>(R.id.button_scanner_nav).setOnClickListener {
            startActivity(Intent(this, ScannerActivity::class.java))
        }
    }

    private fun logout() {
        SessionManager(this).logout()
        val intent = Intent(this, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }

    override fun showHeader(listCount: Int, totalCents: Long) {
        countView.text =
            if (listCount == 1) getString(R.string.lists_summary_count_one)
            else getString(R.string.lists_summary_count_other, listCount)
        totalView.text = PriceFormatter.format(totalCents)
    }

    override fun showLists(lists: List<ShoppingListSummary>) {
        emptyView.visibility = View.GONE
        recyclerView.visibility = View.VISIBLE
        adapter.submit(lists)
    }

    override fun showEmptyState() {
        adapter.submit(emptyList())
        recyclerView.visibility = View.GONE
        emptyView.visibility = View.VISIBLE
    }

    private fun showCreateListDialog() {
        val input = layoutInflater.inflate(R.layout.dialog_create_list, null)
        val nameField = input.findViewById<EditText>(R.id.input_list_name)

        AlertDialog.Builder(this)
            .setTitle(R.string.create_list_title)
            .setView(input)
            .setPositiveButton(R.string.create_list_confirm) { _, _ ->
                presenter.createList(nameField.text?.toString().orEmpty())
            }
            .setNegativeButton(R.string.create_list_cancel, null)
            .show()
    }

    private fun confirmDeleteList(summary: ShoppingListSummary) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_list_title)
            .setMessage(getString(R.string.delete_list_message, summary.list.name))
            .setPositiveButton(R.string.delete_list_confirm) { _, _ ->
                presenter.deleteList(summary.list.id)
            }
            .setNegativeButton(R.string.create_list_cancel, null)
            .show()
    }

    private fun onListClick(summary: ShoppingListSummary) {
        val intent = Intent(this, ListDetailActivity::class.java)
            .putExtra(ListDetailActivity.EXTRA_LIST_ID, summary.list.id)
        startActivity(intent)
    }

    private fun repository(): ShoppingListRepository =
        SqliteShoppingListRepository.create(this)
}
