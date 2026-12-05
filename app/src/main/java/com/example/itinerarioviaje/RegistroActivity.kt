package com.example.itinerarioviaje

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

class RegistroActivity : Activity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var edtNombre: EditText
    private lateinit var edtCorreo: EditText
    private lateinit var edtContrasena: EditText
    private lateinit var edtRepetir: EditText
    private lateinit var tiposViaje: RadioGroup
    private lateinit var terminos: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)
        auth = FirebaseAuth.getInstance()
        edtNombre = findViewById(R.id.edtNombre)
        edtCorreo = findViewById(R.id.edtCorreoRegistro)
        edtContrasena = findViewById(R.id.edtContrasenaRegistro)
        edtRepetir = findViewById(R.id.edtRepetirContrasena)
        tiposViaje = findViewById(R.id.rbgTipoViaje)
        terminos = findViewById(R.id.chkTerminos)
    }

    fun registrar(view: View) {
        val nombre = edtNombre.text.toString().trim()
        val correo = edtCorreo.text.toString().trim()
        val contrasena = edtContrasena.text.toString()
        val repetir = edtRepetir.text.toString()

        if (nombre.isEmpty()) {
            edtNombre.error = getString(R.string.error_nombre_vacio)
            edtNombre.requestFocus()
            return
        }
        if (correo.isEmpty()) {
            edtCorreo.error = getString(R.string.error_correo_vacio)
            edtCorreo.requestFocus()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = getString(R.string.error_correo_invalido)
            edtCorreo.requestFocus()
            return
        }
        if (contrasena.isEmpty()) {
            edtContrasena.error = getString(R.string.error_contrasena_vacia)
            edtContrasena.requestFocus()
            return
        }
        if (contrasena.length < 6) {
            edtContrasena.error = getString(R.string.error_contrasena_corta)
            edtContrasena.requestFocus()
            return
        }
        if (contrasena != repetir) {
            edtRepetir.error = getString(R.string.error_contrasenas_distintas)
            edtRepetir.requestFocus()
            return
        }
        if (!terminos.isChecked) {
            Toast.makeText(this, R.string.error_terminos, Toast.LENGTH_SHORT).show()
            return
        }
        val seleccionado = tiposViaje.checkedRadioButtonId
        if (seleccionado == -1) {
            Toast.makeText(this, R.string.error_tipo_viaje, Toast.LENGTH_SHORT).show()
            return
        }

        val tipoViaje = when (seleccionado) {
            R.id.rbNaturaleza -> getString(R.string.rb_naturaleza)
            R.id.rbCiudad -> getString(R.string.rb_ciudad)
            else -> getString(R.string.rb_playa)
        }
        edtNombre.error = null
        edtCorreo.error = null
        edtContrasena.error = null
        edtRepetir.error = null

        findViewById<android.widget.Button>(R.id.btnRegistrar).isEnabled = false
        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    auth.signOut()
                    findViewById<android.widget.Button>(R.id.btnRegistrar).isEnabled = true
                    Toast.makeText(this, R.string.error_registro_firebase, Toast.LENGTH_LONG).show()
                } else {
                    guardarPerfil(user, nombre, tipoViaje)
                }
            }
            .addOnFailureListener { error ->
                findViewById<android.widget.Button>(R.id.btnRegistrar).isEnabled = true
                if (error is FirebaseAuthUserCollisionException) {
                    edtCorreo.error = getString(R.string.error_correo_repetido)
                    edtCorreo.requestFocus()
                } else {
                    Toast.makeText(this, R.string.error_registro_firebase, Toast.LENGTH_LONG).show()
                }
            }
    }

    fun volverLogin(view: View) {
        finish()
    }

    private fun guardarPerfil(user: FirebaseUser, nombre: String, tipoViaje: String) {
        val perfil = mapOf("nombre" to nombre, "tipoViaje" to tipoViaje)
        FirebaseFirestore.getInstance().collection("usuarios").document(user.uid)
            .set(perfil)
            .addOnSuccessListener { finalizarRegistro(nombre, tipoViaje, true) }
            .addOnFailureListener { error ->
                Log.e(TAG, "No se pudo guardar el perfil de la cuenta ${user.uid}.", error)
                finalizarRegistro(nombre, tipoViaje, false)
            }
    }

    private fun finalizarRegistro(nombre: String, tipoViaje: String, perfilGuardado: Boolean) {
        auth.signOut()
        val mensaje = if (perfilGuardado) {
            R.string.registro_exitoso
        } else {
            R.string.registro_exitoso_sin_perfil
        }
        Toast.makeText(this, getString(mensaje, nombre, tipoViaje), Toast.LENGTH_LONG).show()
        finish()
    }

    companion object {
        private const val TAG = "RegistroActivity"
    }
}
