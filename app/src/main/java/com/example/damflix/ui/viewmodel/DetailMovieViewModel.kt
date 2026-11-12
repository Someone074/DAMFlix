package com.example.damflix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.damflix.R
import com.example.damflix.data.repository.MovieRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailMovieViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Cargando)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun cargarDetallePelicula(peliculaId: Int) {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Cargando

            val resultado = withContext(Dispatchers.IO) {
                kotlinx.coroutines.delay(1000) // Simulación de retardo para apreciar el spinner de carga
                repository.obtenerPorId(peliculaId)
            }

            if (resultado != null) {
                _uiState.value = DetailUiState.Exito(resultado)
            } else {
                _uiState.value = DetailUiState.Error(R.string.movie_notfound)
            }
        }
    }
}