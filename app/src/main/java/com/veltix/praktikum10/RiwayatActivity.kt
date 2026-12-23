package com.veltix.praktikum10

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class RiwayatActivity : AppCompatActivity() {

    private val repository by lazy {
        FilmRepository(ApiClient.filmApi)
    }

    private lateinit var adapter: RiwayatAdapter
    private lateinit var progress: ProgressBar
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat)

        ApiClient.init(this)

        // Tanpa token, riwayat tidak bisa diminta.
        if (!SessionManager(this).isLoggedIn()) {
            finish()
            return
        }

        adapter = RiwayatAdapter(this)
        progress = findViewById(R.id.progress)
        tvStatus = findViewById(R.id.tvStatus)

        findViewById<ListView>(R.id.listAktivitas).adapter = adapter

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnAll).setOnClickListener {
            load(null)
        }

        findViewById<Button>(R.id.btnDetail).setOnClickListener {
            load("view_detail")
        }

        findViewById<Button>(R.id.btnSearch).setOnClickListener {
            load("search")
        }

        load(null)
    }

    private fun load(action: String?) {
        progress.visibility = View.VISIBLE
        tvStatus.text = "Memuat riwayat..."

        lifecycleScope.launch {
            when (val result = repository.getActivities(action)) {
                is ApiResult.Success -> {
                    adapter.submit(result.data.items)

                    tvStatus.text =
                        if (result.data.items.isEmpty()) {
                            "Belum ada aktivitas untuk filter ini."
                        } else {
                            "${result.data.items.size} dari ${result.data.total} aktivitas"
                        }
                }

                is ApiResult.Error -> {
                    tvStatus.text = result.message
                    Log.e("Riwayat", "Gagal memuat: ${result.message}")

                    if (result.code == 401) {
                        finish()
                    }
                }
            }

            progress.visibility = View.GONE
        }
    }
}
