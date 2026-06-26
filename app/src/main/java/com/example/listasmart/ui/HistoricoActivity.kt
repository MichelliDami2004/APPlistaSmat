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
import com.example.listasmart.data.SessionManager
import kotlinx.coroutines.launch

class HistoricoActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: TextView
    private val adapter = ContribuicaoAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simple_list)

        findViewById<TextView>(R.id.text_title).setText(R.string.historico_title)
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
        val userId = SessionManager(this).loggedInUserId() ?: return
        lifecycleScope.launch {
            val contribuicoes = ApiColaboracaoRepository().contribuicoes(userId)
            if (contribuicoes.isEmpty()) {
                recycler.visibility = View.GONE
                emptyView.visibility = View.VISIBLE
                emptyView.setText(R.string.historico_empty)
            } else {
                emptyView.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                adapter.submit(contribuicoes)
            }
        }
    }
}
