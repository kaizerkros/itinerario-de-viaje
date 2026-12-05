package com.example.itinerarioviaje

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : Activity() {
    private lateinit var auth: FirebaseAuth
    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        validarSesionYRedirigir(firebaseAuth.currentUser != null)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        FirebaseApp.initializeApp(this)
        auth = FirebaseAuth.getInstance()
    }

    override fun onStart() {
        super.onStart()
        auth.addAuthStateListener(authListener)
    }

    override fun onStop() {
        if (::auth.isInitialized) auth.removeAuthStateListener(authListener)
        super.onStop()
    }

    private fun validarSesionYRedirigir(haySesionActiva: Boolean) {
        val destino = if (haySesionActiva) ListaActivity::class.java else LoginActivity::class.java
        val intent = Intent(this, destino).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
