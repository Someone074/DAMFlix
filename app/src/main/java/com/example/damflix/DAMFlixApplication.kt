package com.example.damflix

import android.app.Application
import com.example.damflix.data.repository.FirestorePeliculaRepository

class DAMFlixApplication : Application() {
    // Instancia única (Singleton) del repositorio de Firebase Firestore
    val repository by lazy { FirestorePeliculaRepository() }
}