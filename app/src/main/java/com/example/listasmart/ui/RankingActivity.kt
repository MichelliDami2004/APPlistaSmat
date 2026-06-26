package com.example.listasmart.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.listasmart.R
import com.example.listasmart.data.ApiColaboracaoRepository
import kotlinx.coroutines.launch

class RankingActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: TextView
    private val adapter = RankingAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simple_list)

        findViewById<TextView>(R.id.text_title).setText(R.string.ranking_title)
        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        recycler = findViewById(R.id.recycler)
        emptyView = findViewById(R.id.text_empty)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        load()
    }

    private fun load() {
        lifecycleScope.launch {
            val ranking = ApiColaboracaoRepository().ranking()
            if (ranking.isEmpty()) {
                recycler.visibility = View.GONE
                emptyView.visibility = View.VISIBLE
                emptyView.setText(R.string.ranking_empty)
            } else {
                emptyView.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                adapter.submit(ranking)
            }
        }
    }
}
