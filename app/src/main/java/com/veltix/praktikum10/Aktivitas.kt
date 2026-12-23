
package com.veltix.praktikum10
import com.google.gson.annotations.SerializedName

data class Aktivitas(
    @SerializedName("id") val id: String?,
    @SerializedName("film_id") val filmId: Int?,
    @SerializedName("film_title") val filmTitle: String?,
    val action: String,
    val query: String?,
    @SerializedName("created_at") val createdAt: String
)

data class AktivitasListData(
    val items: List<Aktivitas>,
    val total: Int,
    val limit: Int,
    val offset: Int
)
