package com.example.itinerarioviaje

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class IAActivity : ComponentActivity() {
    private lateinit var edtConsulta: EditText
    private lateinit var txtRespuesta: TextView
    private lateinit var txtConsultaUsuario: TextView
    private lateinit var btnPreguntar: Button
    private lateinit var scrollConversacion: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)
        edtConsulta = findViewById(R.id.edtConsultaIA)
        txtRespuesta = findViewById(R.id.txtRespuestaIA)
        txtConsultaUsuario = findViewById(R.id.txtConsultaUsuario)
        btnPreguntar = findViewById(R.id.btnPreguntarIA)
        scrollConversacion = findViewById(R.id.scrollConversacion)
    }

    fun preguntarIA(view: View) {
        val consulta = edtConsulta.text.toString().trim()
        if (consulta.isEmpty()) {
            edtConsulta.error = getString(R.string.error_ia_vacio)
            edtConsulta.requestFocus()
            return
        }
        edtConsulta.error = null
        txtConsultaUsuario.text = consulta
        txtConsultaUsuario.visibility = View.VISIBLE
        findViewById<TextView>(R.id.txtEtiquetaUsuario).visibility = View.VISIBLE
        txtRespuesta.visibility = View.VISIBLE
        btnPreguntar.isEnabled = false
        mostrarRespuesta(R.string.ia_leyendo_viajes)
        val coleccion = ViajeRepository.coleccionViajesDelUsuario()
        if (coleccion == null) {
            mostrarRespuesta(R.string.error_sesion_firestore)
            btnPreguntar.isEnabled = true
            return
        }

        coleccion.get().addOnCompleteListener { tarea ->
            if (isFinishing || isDestroyed) return@addOnCompleteListener
            if (!tarea.isSuccessful) {
                Log.e(TAG, "No se pudieron leer los itinerarios para la consulta de IA.", tarea.exception)
                mostrarRespuesta(R.string.error_ia_conexion)
                btnPreguntar.isEnabled = true
                return@addOnCompleteListener
            }
            val documentos = tarea.result?.documents
            if (documentos == null) {
                Log.e(TAG, "Firestore completó la lectura de itinerarios para IA sin resultado.")
                mostrarRespuesta(R.string.error_ia_conexion)
                btnPreguntar.isEnabled = true
                return@addOnCompleteListener
            }
            if (documentos.isEmpty()) {
                mostrarRespuesta(R.string.ia_sin_viajes)
                btnPreguntar.isEnabled = true
                return@addOnCompleteListener
            }

            val registros = documentos.joinToString(separator = "\n") { describirViaje(it) }
            generarRespuesta(consulta, registros)
        }
    }

    fun volverLista(view: View) {
        finish()
    }

    private fun describirViaje(documento: DocumentSnapshot): String {
        return listOf(
            "Destino: ${documento.getString("destino") ?: ""}",
            "Fecha: ${documento.getString("fecha") ?: ""}",
            "Duración: ${documento.getString("duracion") ?: ""}",
            "Presupuesto: ${documento.getString("presupuesto") ?: ""}",
            "Actividades: ${documento.getString("actividades") ?: ""}",
            "Horas: ${documento.getLong("horas") ?: 0L}"
        ).joinToString(separator = "; ")
    }

    @OptIn(PublicPreviewAPI::class)
    private fun generarRespuesta(consulta: String, registros: String) {
        mostrarRespuesta(R.string.ia_generando_respuesta)
        val instruccion = getString(R.string.gemini_instruction, consulta, registros)
        lifecycleScope.launch {
            try {
                val modelo = Firebase.ai(
                    backend = GenerativeBackend.googleAI()
                ).generativeModel(getString(R.string.gemini_model))
                val respuesta = modelo.generateContent(instruccion).text
                    ?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Gemini devolvió una respuesta vacía.")
                mostrarRespuesta(respuesta)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e(TAG, "No se pudo obtener una respuesta de Gemini.", error)
                mostrarRespuesta(R.string.error_ia_conexion)
            } finally {
                btnPreguntar.isEnabled = true
            }
        }
    }

    private fun mostrarRespuesta(respuesta: CharSequence) {
        txtRespuesta.text = respuesta
        txtRespuesta.visibility = View.VISIBLE
        scrollConversacion.post {
            scrollConversacion.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun mostrarRespuesta(recurso: Int) {
        mostrarRespuesta(getString(recurso))
    }

    companion object {
        private const val TAG = "IAActivity"
    }
}
