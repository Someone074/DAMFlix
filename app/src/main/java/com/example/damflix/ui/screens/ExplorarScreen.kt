package com.example.damflix.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.damflix.R
import com.example.damflix.ui.components.CaratulaPeliculaImage
import com.example.damflix.ui.viewmodel.ExplorarUiState
import com.example.damflix.ui.viewmodel.ExplorarViewModel

@Composable
fun ExplorarScreen(
    viewModel: ExplorarViewModel,
    onPeliculaImportada: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var textoBusqueda by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        // Barra de búsqueda conectada al endpoint /search/shows
        OutlinedTextField(
            value = textoBusqueda,
            onValueChange = {
                textoBusqueda = it
                viewModel.buscarOnline(it)
            },
            label = { Text(stringResource(R.string.label_buscar_api)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        when (val state = uiState) {
            is ExplorarUiState.Cargando -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ExplorarUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(id = state.mensajeResId),
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.cargarPeliculasOnline() }) {
                        Text(text = stringResource(id = R.string.btn_reintentar))
                    }
                }
            }
            is ExplorarUiState.Exito -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.peliculas) { pelicula ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Miniatura asíncrona cargada con Coil
                                CaratulaPeliculaImage(
                                    posterUrl = pelicula.posterUrl,
                                    tituloPelicula = pelicula.titulo,
                                    ancho = 56.dp,
                                    alto = 80.dp
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = pelicula.titulo, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${pelicula.director} • ${pelicula.anio}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Button(onClick = {
                                    viewModel.importarAFirestore(pelicula)
                                    onPeliculaImportada()
                                }) {
                                    Text(text = stringResource(id = R.string.btn_importar_nube))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}