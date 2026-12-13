package com.example.itinerarioviaje

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

object ViajeRepository {
    fun coleccionViajesDelUsuario(): CollectionReference? {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return null
        return FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("viajes")
    }
}
