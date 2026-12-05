package com.example.itinerarioviaje

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PerfilActivity : Activity() {
    private lateinit var txtNombre: TextView
    private lateinit var txtCorreo: TextView
    private lateinit var txtTipoViaje: TextView
    private lateinit var txtEstado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            abrirLogin()
            return
        }

        txtNombre = findViewById(R.id.txtNombrePerfil)
        txtCorreo = findViewById(R.id.txtCorreoPerfil)
        txtTipoViaje = findViewById(R.id.txtTipoViajePerfil)
        txtEstado = findViewById(R.id.txtEstadoPerfil)

        txtCorreo.text = user.email ?: getString(R.string.dato_no_disponible)
        txtNombre.text = user.displayName ?: getString(R.string.perfil_cargando)
        txtTipoViaje.text = getString(R.string.perfil_cargando)

        FirebaseFirestore.getInstance().collection("usuarios").document(user.uid).get()
            .addOnSuccessListener { documento ->
                if (documento.exists()) {
                    txtNombre.text = documento.getString("nombre")
                        ?: getString(R.string.dato_no_disponible)
                    txtTipoViaje.text = documento.getString("tipoViaje")
                        ?: getString(R.string.dato_no_disponible)
                    txtEstado.text = ""
                } else {
                    txtNombre.text = getString(R.string.dato_no_disponible)
                    txtTipoViaje.text = getString(R.string.dato_no_disponible)
                    txtEstado.setText(R.string.perfil_sin_datos)
                }
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "No se pudo cargar el perfil de la cuenta ${user.uid}.", error)
                txtEstado.setText(R.string.perfil_error_carga)
                Toast.makeText(this, R.string.perfil_error_carga, Toast.LENGTH_LONG).show()
            }
    }

    fun volverLista(view: View) {
        finish()
    }

    fun cerrarSesion(view: View) {
        FirebaseAuth.getInstance().signOut()
        Toast.makeText(this, R.string.sesion_cerrada, Toast.LENGTH_SHORT).show()
        abrirLogin()
    }

    private fun abrirLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    companion object {
        private const val TAG = "PerfilActivity"
    }
}
