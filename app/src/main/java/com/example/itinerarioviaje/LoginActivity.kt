package com.example.itinerarioviaje

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : Activity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var edtCorreo: EditText
    private lateinit var edtContrasena: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        auth = FirebaseAuth.getInstance()
        edtCorreo = findViewById(R.id.edtCorreo)
        edtContrasena = findViewById(R.id.edtContrasena)
    }

    fun ingresar(view: View) {
        val correo = edtCorreo.text.toString().trim()
        val contrasena = edtContrasena.text.toString()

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

        edtCorreo.error = null
        edtContrasena.error = null
        findViewById<Button>(R.id.btnIngresar).isEnabled = false
        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnSuccessListener {
                Toast.makeText(this, getString(R.string.bienvenida, correo), Toast.LENGTH_SHORT).show()
                val intent = Intent(this, ListaActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            }
            .addOnFailureListener {
                findViewById<Button>(R.id.btnIngresar).isEnabled = true
                Toast.makeText(this, R.string.error_login_firebase, Toast.LENGTH_LONG).show()
            }
    }

    fun abrirRegistro(view: View) {
        startActivity(Intent(this, RegistroActivity::class.java))
    }
}
