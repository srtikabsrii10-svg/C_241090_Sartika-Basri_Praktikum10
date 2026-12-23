package com.veltix.praktikum10

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class RiwayatAdapter(private val context: Context) : BaseAdapter() {

    private var data: List<Aktivitas> = emptyList()

    fun submit(items: List<Aktivitas>) {
        data = items
        notifyDataSetChanged()
    }

    override fun getCount(): Int = data.size

    override fun getItem(position: Int): Any = data[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup?
    ): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_aktivitas, parent, false)

        val item = data[position]

        // Dua jenis aktivitas memakai kolom berbeda
        val title = when (item.action) {
            "search" -> "Mencari: ${item.query ?: ""}"
            "view_detail" -> "Membuka ${item.filmTitle ?: "film"}"
            else -> item.action
        }

        view.findViewById<TextView>(R.id.tvAction).text = title
        view.findViewById<TextView>(R.id.tvKind).text = item.action
        view.findViewById<TextView>(R.id.tvTime).text = item.createdAt

        return view
    }
}
