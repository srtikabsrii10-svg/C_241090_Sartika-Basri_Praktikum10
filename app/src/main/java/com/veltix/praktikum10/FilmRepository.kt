package com.veltix.praktikum10

import java.io.IOException
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.HttpException

class FilmRepository(
    private val filmApi: FilmApi
) {
    suspend fun getFilms(query: String): ApiResult<List<Film>> {
        return try {
            val response = filmApi.getFilms(
                limit = 20,
                offset = 0,
                q = query.takeIf { it.isNotBlank() }
            )

            val data = response.data
            if (!response.success || data == null) {
                ApiResult.Error(response.message)
            } else {
                ApiResult.Success(data.items)
            }
        } catch (e: HttpException) {
            makeHttpError(e)
        } catch (e: IOException) {
            ApiResult.Error("Koneksi bermasalah. Periksa internet lalu coba lagi.")
        }
    }

    suspend fun getFilm(id: Int): ApiResult<Film> {
        return try {
            val response = filmApi.getFilm(id)
            val film = response.data

            if (!response.success || film == null) {
                ApiResult.Error(response.message)
            } else {
                ApiResult.Success(film)
            }
        } catch (e: HttpException) {
            makeHttpError(e)
        } catch (e: IOException) {
            ApiResult.Error("Koneksi bermasalah. Periksa internet lalu coba lagi.")
        }
    }

    suspend fun checkSession(): ApiResult<Member> {
        return try {
            val response = filmApi.me()
            val member = response.data

            if (!response.success || member == null) {
                ApiResult.Error(response.message)
            } else {
                ApiResult.Success(member)
            }
        } catch (e: HttpException) {
            makeHttpError(e)
        } catch (e: IOException) {
            ApiResult.Error("Koneksi bermasalah. Periksa internet lalu coba lagi.")
        }
    }

    // Mengambil riwayat aktivitas member
    suspend fun getActivities(
        action: String? = null
    ): ApiResult<AktivitasListData> {
        return try {
            val response = filmApi.getActivities(
                limit = 20,
                offset = 0,
                action = action
            )

            val data = response.data
            if (!response.success || data == null) {
                ApiResult.Error(response.message)
            } else {
                ApiResult.Success(data)
            }
        } catch (e: HttpException) {
            makeHttpError(e)
        } catch (e: IOException) {
            ApiResult.Error("Koneksi bermasalah. Periksa internet lalu coba lagi.")
        }
    }

    private fun makeHttpError(e: HttpException): ApiResult.Error {
        val code = e.code()
        val body = e.response()?.errorBody()?.string()
        val retrySeconds = e.response()
            ?.headers()
            ?.get("Retry-After")
            ?.toLongOrNull()

        val message = when (code) {
            401 -> "Sesi berakhir. Silakan masuk kembali."
            404 -> "Data tidak ditemukan."
            422 -> firstValidationMessage(body)
                ?: "Data yang dimasukkan tidak valid."
            429 -> retrySeconds?.let {
                "Terlalu banyak permintaan. Coba lagi dalam $it detik."
            } ?: "Terlalu banyak permintaan. Coba lagi nanti."
            else -> readServerMessage(body) ?: "Terjadi kesalahan ($code)."
        }

        return ApiResult.Error(
            message = message,
            code = code,
            retryAfterSeconds = retrySeconds
        )
    }

    private fun firstValidationMessage(body: String?): String? {
        val errors = readJson(body)?.optJSONObject("errors") ?: return null
        val keys = errors.keys()
        if (!keys.hasNext()) return null

        return when (val value = errors.opt(keys.next())) {
            is JSONArray -> value.optString(0).takeIf { it.isNotBlank() }
            is String -> value.takeIf { it.isNotBlank() }
            else -> null
        }
    }

    private fun readServerMessage(body: String?): String? {
        return readJson(body)
            ?.optString("message")
            ?.takeIf { it.isNotBlank() }
    }

    private fun readJson(body: String?): JSONObject? {
        if (body.isNullOrBlank()) return null
        return runCatching { JSONObject(body) }.getOrNull()
    }
}
