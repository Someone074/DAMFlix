package com.example.damflix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.damflix.data.repository.FirestorePeliculaRepository
import com.example.damflix.data.model.PeliculaCloud
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FirestorePeliculaViewModel(private val repository: FirestorePeliculaRepository) : ViewModel() {

    // Flujo reactivo en tiempo real conectado a Firestore
    val listaPeliculas: StateFlow<List<PeliculaCloud>> = repository.observarPeliculas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Estado para la película seleccionada en Detalle o Edición
    private val _peliculaSeleccionada = MutableStateFlow<PeliculaCloud?>(null)
    val peliculaSeleccionada: StateFlow<PeliculaCloud?> = _peliculaSeleccionada.asStateFlow()

    fun cargarPeliculaPorId(id: String) {
        viewModelScope.launch {
            _peliculaSeleccionada.value = if (id.isBlank()) null else repository.obtenerPorId(id)
        }
    }

    fun limpiarSeleccion() {
        _peliculaSeleccionada.value = null
    }

    fun crearPelicula(titulo: String, director: String, anio: Int, esVista: Boolean, posterUrl: String, trailerUrl: String) {
        viewModelScope.launch {
            val nueva = PeliculaCloud(
                titulo = titulo,
                director = director,
                anio = anio,
                esVista = esVista,
                posterUrl = posterUrl,
                trailerUrl = trailerUrl
            )
            repository.guardarPelicula(nueva)
        }
    }

    fun editarPelicula(peliculaEditada: PeliculaCloud) {
        viewModelScope.launch {
            repository.actualizarPelicula(peliculaEditada)
        }
    }

    fun conmutarFavorito(pelicula: PeliculaCloud) {
        viewModelScope.launch {
            repository.conmutarFavorito(pelicula)
        }
    }

    fun borrarPelicula(peliculaId: String) {
        viewModelScope.launch {
            repository.eliminarPelicula(peliculaId)
        }
    }
}