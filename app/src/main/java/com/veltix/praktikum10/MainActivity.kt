package com.veltix.praktikum10

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: FilmAdapter
    private lateinit var progress: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvSession: TextView
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var btnLoad: Button
    private lateinit var btnLogout: Button
    private lateinit var btnRiwayat: Button

    private val films = mutableListOf<Film>()
    private lateinit var session: SessionManager

    private val viewModel: FilmViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.init(this)
        session = SessionManager(this)

        if (!session.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        progress = findViewById(R.id.progress)
        tvStatus = findViewById(R.id.tvStatus)
        tvSession = findViewById(R.id.tvSession)
        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        btnLoad = findViewById(R.id.btnLoad)
        btnLogout = findViewById(R.id.btnLogout)
        btnRiwayat = findViewById(R.id.btnRiwayat)

        adapter = FilmAdapter(this, films)

        val listView = findViewById<ListView>(R.id.listFilm)
        listView.adapter = adapter

        tvSession.text = "Masuk sebagai ${session.name()}"

        listView.setOnItemClickListener { _, _, position, _ ->
            val film = films[position]

            Log.d("CEK_FILM_ID", "ID dikirim: ${film.id}")

            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("film_id", film.id)
            startActivity(intent)
        }

        btnSearch.setOnClickListener {
            viewModel.search(etSearch.text.toString().trim())
        }

        btnLoad.setOnClickListener {
            viewModel.reload()
        }

        btnLogout.setOnClickListener {
            logout()
        }

        // Membuka halaman riwayat aktivitas
        btnRiwayat.setOnClickListener {
            startActivity(
                Intent(this, RiwayatActivity::class.java)
            )
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->

                    if (state.errorCode == 401) {
                        logout()
                        return@collect
                    }

                    progress.visibility =
                        if (state.isLoading) View.VISIBLE else View.GONE

                    btnLoad.isEnabled = !state.isLoading
                    btnSearch.isEnabled = !state.isLoading

                    tvStatus.text = state.error ?: state.status

                    films.clear()
                    films.addAll(state.films)
                    adapter.notifyDataSetChanged()
                }
            }
        }
    }

    private fun logout() {
        lifecycleScope.launch {
            try {
                ApiClient.filmApi.logout()
            } catch (e: Exception) {
                Log.w(
                    "Login",
                    "Logout server gagal; sesi lokal tetap dihapus",
                    e
                )
            }

            session.clear()

            startActivity(
                Intent(this@MainActivity, LoginActivity::class.java)
            )
            finish()
        }
    }
}
