package com.veltix.praktikum10

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import coil3.load

class FilmAdapter(
    private val context: Context,
    private val daftarFilm: List<Film>
) : BaseAdapter() {

    override fun getCount(): Int = daftarFilm.size

    override fun getItem(position: Int): Film = daftarFilm[position]

    override fun getItemId(position: Int): Long =
        daftarFilm[position].id.toLong()

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {

        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_film, parent, false)

        val film = getItem(position)

        val imgPoster = view.findViewById<ImageView>(R.id.imgPoster)
        val tvJudul = view.findViewById<TextView>(R.id.tvJudul)
        val tvTahun = view.findViewById<TextView>(R.id.tvTahun)
        val tvRating = view.findViewById<TextView>(R.id.tvRating)
        val tvKategori = view.findViewById<TextView>(R.id.tvKategori)

        tvJudul.text = film.title

        tvTahun.text = if (film.year != null) {
            "Tahun: ${film.year}"
        } else {
            "Tahun: -"
        }

        tvRating.text = if (film.rating == 0.0) {
            "Belum ada rating"
        } else {
            "Rating: ${film.rating}"
        }

        tvKategori.text = "Kategori: ${
            film.categories.joinToString(", ") { it.name }
        }"

        if (!film.posterUrl.isNullOrBlank()) {
            imgPoster.load(film.posterUrl)
        } else {
            imgPoster.setImageDrawable(null)
        }

        view.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("film_id", film.id)
            context.startActivity(intent)
        }

        return view
    }
}
