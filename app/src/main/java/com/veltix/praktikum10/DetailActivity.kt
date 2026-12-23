package com.veltix.praktikum10

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil3.load
import coil3.request.error
import coil3.request.placeholder
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        findViewById<Button>(R.id.btnKembali).setOnClickListener {
            finish()
        }

        val filmId = intent.getIntExtra("film_id", -1)

        Log.d("CEK_FILM_ID", "ID diterima: $filmId")

        if (filmId <= 0) {
            Toast.makeText(
                this,
                "ID film tidak valid",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        muatDetailFilm(filmId)
    }

    private fun muatDetailFilm(id: Int) {
        lifecycleScope.launch {
            try {
                val response = ApiClient.filmApi.getFilm(id)
                val film = response.data

                if (response.success && film != null) {

                    findViewById<TextView>(R.id.tvDetailJudul).text =
                        film.title

                    findViewById<TextView>(R.id.tvDetailTahun).text =
                        "Tahun: ${film.year ?: "-"}"

                    findViewById<TextView>(R.id.tvDetailDurasi).text =
                        "Durasi: ${film.runtime?.let { "$it menit" } ?: "-"}"

                    findViewById<TextView>(R.id.tvDetailRating).text =
                        if (film.rating > 0) {
                            "Rating: ${film.rating}"
                        } else {
                            "Belum ada rating"
                        }

                    val kategori = film.categories.joinToString(", ") {
                        it.name
                    }

                    findViewById<TextView>(R.id.tvDetailKategori).text =
                        "Kategori: ${kategori.ifBlank { "-" }}"

                    findViewById<TextView>(R.id.tvDetailTagline).text =
                        film.tagline ?: "Tidak ada tagline"

                    findViewById<TextView>(R.id.tvDetailSinopsis).text =
                        film.overview ?: "Sinopsis belum tersedia"

                    findViewById<ImageView>(R.id.imgDetailPoster).load(
                        film.posterUrl
                    ) {
                        placeholder(android.R.drawable.ic_menu_gallery)
                        error(android.R.drawable.ic_menu_gallery)
                    }

                } else {
                    findViewById<TextView>(R.id.tvDetailSinopsis).text =
                        "Data tidak ditemukan."

                    Log.e("Film", "Data detail kosong atau tidak berhasil")
                }

            } catch (e: HttpException) {

                if (e.code() == 404) {
                    findViewById<TextView>(R.id.tvDetailSinopsis).text =
                        "Data tidak ditemukan."
                } else {
                    Toast.makeText(
                        this@DetailActivity,
                        "Gagal memuat detail (kode ${e.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                Log.e("Film", "Gagal memuat detail film", e)

            } catch (e: IOException) {

                Toast.makeText(
                    this@DetailActivity,
                    "Tidak dapat terhubung ke server",
                    Toast.LENGTH_SHORT
                ).show()

                Log.e("Film", "Koneksi gagal saat memuat detail", e)
            }
        }
    }

    companion object {
        const val EXTRA_FILM_ID = "film_id"
    }
}
