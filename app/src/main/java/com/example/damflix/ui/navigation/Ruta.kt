package com.example.damflix.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Public
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.damflix.R

sealed class Ruta(val path: String, val labelResId: Int, val icon: ImageVector) {
    object Inicio : Ruta("inicio", R.string.menu_inicio, Icons.Default.Home)
    object Catalogo : Ruta("catalogo", R.string.menu_catalogo, Icons.Default.List)
    object Formulario : Ruta("alta", R.string.menu_alta, Icons.Default.Add)
    object Explorar : Ruta("explorar", R.string.menu_explorar, Icons.Default.Public)

    // Rutas dinámicas con parámetro String (ID de documento en Firestore)
    object Detalle : Ruta("detalle/{peliculaId}", R.string.menu_catalogo, Icons.Default.Info) {
        fun crearRuta(peliculaId: String) = "detalle/$peliculaId"
    }
    object Editar : Ruta("editar/{peliculaId}", R.string.titulo_editar_pelicula, Icons.Default.Edit) {
        fun crearRuta(peliculaId: String) = "editar/$peliculaId"
    }
}