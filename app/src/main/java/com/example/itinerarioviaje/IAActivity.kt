package com.example.itinerarioviaje

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView

class IAActivity : Activity() {
    private lateinit var edtConsulta: EditText
    private lateinit var txtRespuesta: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)
        edtConsulta = findViewById(R.id.edtConsultaIA)
        txtRespuesta = findViewById(R.id.txtRespuestaIA)
    }

    fun preguntarIA(view: View) {
        val consulta = edtConsulta.text.toString().trim()
        if (consulta.isEmpty()) {
            edtConsulta.error = getString(R.string.error_ia_vacio)
            edtConsulta.requestFocus()
            return
        }
        edtConsulta.error = null
        txtRespuesta.text = AsistenteViaje.responder(this, consulta)
    }

    fun volverLista(view: View) {
        finish()
    }
}
