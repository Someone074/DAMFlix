package com.example.damflix.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.damflix.R
import com.example.damflix.ui.viewmodel.FirestorePeliculaViewModel

@Composable
fun DetallePeliculaCloudScreen(
    peliculaId: String,
    viewModel: FirestorePeliculaViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(peliculaId) {
        viewModel.cargarPeliculaPorId(peliculaId)
    }

    val pelicula by viewModel.peliculaSeleccionada.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(onClick = onVolver) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(id = R.string.ico_desc_comeback),
                modifier = Modifier.size(ButtonDefaults.IconSize) // Tamaño estándar para botones
            )

            Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
            Text(text = stringResource(id = R.string.btn_volver))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (pelicula == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = pelicula!!.titulo,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.detalle_director, pelicula!!.director),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.detalle_anio, pelicula!!.anio),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = stringResource(id =
                            if (pelicula!!.esVista) R.string.estado_vista
                            else R.string.estado_pendiente
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}