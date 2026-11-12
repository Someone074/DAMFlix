package com.example.damflix.ui.viewmodel

import com.example.damflix.data.local.PeliculaEntity

sealed interface DetailUiState {
    object Cargando : DetailUiState
    data class Exito(val pelicula: PeliculaEntity) : DetailUiState
    data class Error(val mensaje: String) : DetailUiState
}