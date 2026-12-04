package com.example.damflix.data.repository

import com.example.damflix.data.model.PeliculaCloud
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestorePeliculaRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val coleccionPeliculas = db.collection("peliculas")

    // READ (Listado reactivo en tiempo real)
    fun observarPeliculas(): Flow<List<PeliculaCloud>> = callbackFlow {
        val listener = coleccionPeliculas.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val lista = snapshot?.toObjects(PeliculaCloud::class.java).orEmpty()
            trySend(lista)
        }
        // Libera el listener automáticamente al cancelar la corrutina
        awaitClose { listener.remove() }
    }

    // READ (Consulta puntual de un documento por su ID)
    suspend fun obtenerPorId(id: String): PeliculaCloud? {
        if (id.isEmpty()) return null
        val snapshot = coleccionPeliculas.document(id).get().await()
        return snapshot.toObject(PeliculaCloud::class.java)
    }

    // CREATE (Inserción de nuevo documento en la nube)
    suspend fun guardarPelicula(pelicula: PeliculaCloud) {
        coleccionPeliculas.add(pelicula).await()
    }

    // UPDATE PARCIAL (Modifica solo el campo 'esFavorita')
    suspend fun conmutarFavorito(pelicula: PeliculaCloud) {
        if (pelicula.id.isNotEmpty()) {
            coleccionPeliculas.document(pelicula.id)
                .update("esFavorita", !pelicula.esFavorita)
                .await()
        }
    }

    // UPDATE COMPLETO (Sobrescribe los datos editados de una película existente)
    suspend fun actualizarPelicula(pelicula: PeliculaCloud) {
        if (pelicula.id.isNotEmpty()) {
            coleccionPeliculas.document(pelicula.id)
                .set(pelicula)
                .await()
        }
    }

    // DELETE (Eliminación del documento en Firestore)
    suspend fun eliminarPelicula(peliculaId: String) {
        if (peliculaId.isNotEmpty()) {
            coleccionPeliculas.document(peliculaId).delete().await()
        }
    }
}