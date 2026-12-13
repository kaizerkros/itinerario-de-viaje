package com.example.itinerarioviaje

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast

class AgregarActivity : Activity() {
    private var viajeExistente: Viaje? = null
    private lateinit var edtDestino: EditText
    private lateinit var edtFechaInicio: EditText
    private lateinit var edtDuracion: EditText
    private lateinit var edtHoras: EditText
    private lateinit var edtPresupuesto: EditText
    private lateinit var edtActividades: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar)
        edtDestino = findViewById(R.id.edtDestino)
        edtFechaInicio = findViewById(R.id.edtFechaInicio)
        edtDuracion = findViewById(R.id.edtDuracion)
        edtHoras = findViewById(R.id.edtHoras)
        edtPresupuesto = findViewById(R.id.edtPresupuesto)
        edtActividades = findViewById(R.id.edtActividades)

        val viajeJson = intent.getStringExtra(DetalleActivity.EXTRA_VIAJE)
        if (viajeJson != null) {
            viajeExistente = Viaje.deserialize(viajeJson)
            viajeExistente?.let { viaje ->
                edtDestino.setText(viaje.destino)
                edtFechaInicio.setText(viaje.fecha)
                edtDuracion.setText(viaje.duracion)
                edtHoras.setText(viaje.horas.toString())
                edtPresupuesto.setText(viaje.presupuesto.replace("$", "").replace(".", ""))
                edtActividades.setText(viaje.actividades)
            }
        }
    }

    fun buscarViaje(view: View) {
        val edtBusqueda = findViewById<EditText>(R.id.edtBusqueda)
        val consulta = edtBusqueda.text.toString().trim()
        if (consulta.isEmpty()) {
            edtBusqueda.error = getString(R.string.error_busqueda_vacia)
            edtBusqueda.requestFocus()
            return
        }
        val categoria = findViewById<Spinner>(R.id.spnCategoria).selectedItem.toString()
        Toast.makeText(
            this,
            getString(R.string.busqueda_resultado, categoria, consulta),
            Toast.LENGTH_LONG
        ).show()
    }

    fun guardarViaje(view: View) {
        if (edtDestino.text.toString().trim().isEmpty()) {
            edtDestino.error = getString(R.string.error_destino)
            edtDestino.requestFocus()
            return
        }
        if (edtFechaInicio.text.toString().trim().isEmpty()) {
            edtFechaInicio.error = getString(R.string.error_fecha)
            edtFechaInicio.requestFocus()
            return
        }
        if (edtDuracion.text.toString().trim().isEmpty()) {
            edtDuracion.error = getString(R.string.error_duracion)
            edtDuracion.requestFocus()
            return
        }
        val horas = edtHoras.text.toString().trim().toIntOrNull()
        if (horas == null || horas < 0) {
            edtHoras.error = getString(R.string.error_horas)
            edtHoras.requestFocus()
            return
        }
        val textoPresupuesto = edtPresupuesto.text.toString().trim()
        if (textoPresupuesto.isEmpty()) {
            edtPresupuesto.error = getString(R.string.error_presupuesto)
            edtPresupuesto.requestFocus()
            return
        }
        val presupuesto = textoPresupuesto.toIntOrNull()
        if (presupuesto == null || presupuesto < 0) {
            edtPresupuesto.error = getString(R.string.error_presupuesto_invalido)
            edtPresupuesto.requestFocus()
            return
        }
        val actividades = edtActividades.text.toString().trim()
        if (actividades.isEmpty()) {
            edtActividades.error = getString(R.string.error_actividades)
            edtActividades.requestFocus()
            return
        }
        listOf(
            edtDestino,
            edtFechaInicio,
            edtDuracion,
            edtHoras,
            edtPresupuesto,
            edtActividades
        ).forEach { it.error = null }

        val viaje = Viaje(
            id = viajeExistente?.id ?: "",
            destino = edtDestino.text.toString().trim(),
            fecha = edtFechaInicio.text.toString().trim(),
            duracion = edtDuracion.text.toString().trim(),
            presupuesto = getString(R.string.presupuesto_formato, presupuesto),
            actividades = actividades,
            horas = horas,
            realizado = viajeExistente?.realizado ?: false
        )
        val coleccion = ViajeRepository.coleccionViajesDelUsuario()
        if (coleccion == null) {
            Toast.makeText(this, R.string.error_sesion_firestore, Toast.LENGTH_LONG).show()
            return
        }

        val botonGuardar = findViewById<Button>(R.id.btnGuardarViaje)
        botonGuardar.isEnabled = false
        val datos = viaje.toFirestoreMap()
        val alCompletar: (Boolean, Exception?) -> Unit = { exitoso, error ->
            if (exitoso) {
                Toast.makeText(this, R.string.viaje_guardado, Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Log.e(TAG, "No se pudo guardar el itinerario en Firestore.", error)
                botonGuardar.isEnabled = true
                Toast.makeText(this, R.string.error_guardar_viaje, Toast.LENGTH_LONG).show()
            }
        }
        if (viaje.id.isBlank()) {
            coleccion.add(datos).addOnCompleteListener { tarea ->
                alCompletar(tarea.isSuccessful, tarea.exception)
            }
        } else {
            coleccion.document(viaje.id).set(datos).addOnCompleteListener { tarea ->
                alCompletar(tarea.isSuccessful, tarea.exception)
            }
        }
    }

    fun volver(view: View) {
        finish()
    }

    companion object {
        private const val TAG = "AgregarActivity"
    }
}
