
package com.veltix.praktikum10

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FilmUiState(
    val films: List<Film> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val status: String = "",
    val error: String? = null,
    val errorCode: Int? = null,
    val retryAfterSeconds: Long? = null
)

class FilmViewModel : ViewModel() {

    private val repository = FilmRepository(ApiClient.filmApi)

    private val _uiState = MutableStateFlow(FilmUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadFilms("")
    }

    fun search(query: String) {
        loadFilms(query)
    }

    fun reload() {
        loadFilms(_uiState.value.query)
    }

    // Fungsi sementara untuk menguji status sesi login.
    fun testSession() {
        viewModelScope.launch {
            when (val result = repository.checkSession()) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        status = "Sesi masih valid",
                        error = null,
                        errorCode = null
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.message,
                        errorCode = result.code
                    )
                }
            }
        }
    }

    private fun loadFilms(query: String) {
        if (_uiState.value.isLoading) return

        _uiState.value = _uiState.value.copy(
            query = query,
            isLoading = true,
            error = null,
            errorCode = null,
            retryAfterSeconds = null
        )

        viewModelScope.launch {
            when (val result = repository.getFilms(query)) {
                is ApiResult.Success -> {
                    val films = result.data

                    val statusText = if (query.isBlank()) {
                        "Menampilkan ${films.size} film"
                    } else {
                        "Ditemukan ${films.size} film cocok"
                    }

                    _uiState.value = FilmUiState(
                        films = films,
                        query = query,
                        status = statusText
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message,
                        errorCode = result.code,
                        retryAfterSeconds = result.retryAfterSeconds
                    )
                }
            }
        }
    }
}
