package com.example.damflix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.damflix.ui.navigation.AppDAMFlixMainScreen
import com.example.damflix.ui.theme.DAMFlixTheme
import com.example.damflix.ui.viewmodel.ExplorarViewModel
import com.example.damflix.ui.viewmodel.ExplorarViewModelFactory
import com.example.damflix.ui.viewmodel.FirestorePeliculaViewModel
import com.example.damflix.ui.viewmodel.FirestorePeliculaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as DAMFlixApplication

        // Fábricas de ambos ViewModels
        val firestoreFactory = FirestorePeliculaViewModelFactory(app.repository)
        val explorarFactory = ExplorarViewModelFactory(app.repository)

        setContent {
            DAMFlixTheme {
                // Instancias de los ViewModels
                val firestoreViewModel: FirestorePeliculaViewModel = viewModel(factory = firestoreFactory)
                val explorarViewModel: ExplorarViewModel = viewModel(factory = explorarFactory)

                AppDAMFlixMainScreen(
                    firestoreViewModel = firestoreViewModel,
                    explorarViewModel = explorarViewModel
                )
            }
        }
    }
}

