package com.example.damflix.ui.viewmodel

import androidx.annotation.StringRes
import com.example.damflix.data.local.PeliculaEntity

sealed interface DetailUiState {
    object Cargando : DetailUiState
    data class Exito(val pelicula: PeliculaEntity) : DetailUiState
    // @StringRes distingue entre un entero común y un ID de un texto de strings.xml
    data class Error(@StringRes val mensajeResId: Int) : DetailUiState
}