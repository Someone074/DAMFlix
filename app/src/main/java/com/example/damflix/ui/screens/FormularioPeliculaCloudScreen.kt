package com.example.damflix.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.damflix.R
import com.example.damflix.ui.components.CaratulaPeliculaImage
import com.example.damflix.ui.components.VisorCamaraCapture
import com.example.damflix.ui.viewmodel.FirestorePeliculaViewModel

@Composable
fun FormularioPeliculaCloudScreen(
    peliculaId: String = "",
    viewModel: FirestorePeliculaViewModel,
    onOperacionCompletada: () -> Unit,
    modifier: Modifier = Modifier
) {
    val peliculaExistente by viewModel.peliculaSeleccionada.collectAsStateWithLifecycle()
    val esModoEdicion = peliculaId.isNotBlank()
    var posterUrl by remember { mutableStateOf("") }
    var trailerUrl by remember { mutableStateOf("") }
    var mostrarCamara by remember { mutableStateOf(false) }

    // Cargamos la película si estamos en modo edición
    LaunchedEffect(peliculaId) {
        if (esModoEdicion) {
            viewModel.cargarPeliculaPorId(peliculaId)
        } else {
            viewModel.limpiarSeleccion()
        }
    }

    var titulo by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var anioTexto by remember { mutableStateOf("") }
    var esVista by remember { mutableStateOf(false) }

    // Rellenamos los campos cuando Firestore devuelve el documento a editar
    LaunchedEffect(peliculaExistente) {
        peliculaExistente?.let { p ->
            if (esModoEdicion) {
                titulo = p.titulo
                director = p.director
                anioTexto = p.anio.toString()
                esVista = p.esVista
                posterUrl = p.posterUrl
                trailerUrl = p.trailerUrl
            }
        }
    }

    val esFormularioValido = titulo.isNotBlank() &&
            director.isNotBlank() &&
            anioTexto.toIntOrNull() != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = stringResource(
                id = if (esModoEdicion) R.string.titulo_editar_pelicula else R.string.titulo_nueva_pelicula
            ),
            style = MaterialTheme.typography.headlineMedium
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CaratulaPeliculaImage(
                posterUrl = posterUrl,
                tituloPelicula = titulo.ifBlank { "Nueva" },
                ancho = 72.dp,
                alto = 104.dp
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { mostrarCamara = !mostrarCamara },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.btn_abrir_camara))
                }
            }
        }

        if (mostrarCamara) {
            VisorCamaraCapture(
                onFotoCapturada = { nuevaUri ->
                    posterUrl = nuevaUri
                    mostrarCamara = false
                },
                onCancelar = { mostrarCamara = false }
            )
        }

        OutlinedTextField(
            value = trailerUrl,
            onValueChange = { trailerUrl = it },
            label = { Text(stringResource(R.string.label_trailer_url)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        CampoEntrada(titulo, { titulo = it }, R.string.label_titulo, KeyboardType.Text)
        CampoEntrada(director, { director = it }, R.string.label_director, KeyboardType.Text)
        CampoEntrada(anioTexto, { anioTexto = it }, R.string.label_anio, KeyboardType.Number)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = esVista, onCheckedChange = { esVista = it })
            Text(text = stringResource(R.string.label_ya_vista))
        }

        Column(  // Tamaño normal pero centrado
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 100.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val anio = anioTexto.toIntOrNull() ?: 0
                    if (esModoEdicion && peliculaExistente != null) {
                        viewModel.editarPelicula(
                            peliculaExistente!!.copy(
                                titulo = titulo,
                                director = director,
                                anio = anio,
                                esVista = esVista,
                                posterUrl = posterUrl,
                                trailerUrl = trailerUrl
                            )
                        )
                    } else {
                        viewModel.crearPelicula(
                            titulo = titulo,
                            director = director,
                            anio = anio,
                            esVista = esVista,
                            posterUrl = posterUrl,
                            trailerUrl = trailerUrl
                        )
                    }
                    onOperacionCompletada()
                },
                enabled = esFormularioValido,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = stringResource(
                        id = if (esModoEdicion) R.string.btn_actualizar else R.string.btn_guardar
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(70.dp))
    }
}

@Composable
fun CampoEntrada(valor: String, onChange: (String) -> Unit, etiqueta: Int, keyboardType: KeyboardType) {
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(text = stringResource(id = etiqueta)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
}