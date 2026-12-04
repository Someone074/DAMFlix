package com.example.damflix.ui.viewmodel

import com.example.damflix.data.model.PeliculaCloud

sealed interface ExplorarUiState {
    object Cargando : ExplorarUiState
    data class Exito(val peliculas: List<PeliculaCloud>) : ExplorarUiState
    data class Error(val mensajeResId: Int) : ExplorarUiState
}