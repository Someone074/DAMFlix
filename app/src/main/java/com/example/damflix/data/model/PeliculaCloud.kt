package com.example.damflix.data.model

import com.google.firebase.firestore.DocumentId

data class PeliculaCloud(
    @DocumentId
    val id: String = "", // Firestore inyecta aquí el ID único del documento
    val titulo: String = "",
    val director: String = "",
    val anio: Int = 0,
    val esVista: Boolean = false,
    val esFavorita: Boolean = false,
    val posterUrl: String = "",   // Puede contener URL HTTPS (TVMaze) o URI local (CameraX)
    val trailerUrl: String = ""   // URL de vídeo MP4 en streaming para Media3 ExoPlayer
)