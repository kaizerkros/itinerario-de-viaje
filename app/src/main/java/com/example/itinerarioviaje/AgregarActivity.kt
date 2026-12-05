package com.example.itinerarioviaje

import android.app.Activity
import android.os.Bundle
import android.view.View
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
        if (edtPresupuesto.text.toString().trim().isEmpty()) {
            edtPresupuesto.error = getString(R.string.error_presupuesto)
            edtPresupuesto.requestFocus()
            return
        }

        val viaje = Viaje(
            id = viajeExistente?.id ?: "",
            destino = edtDestino.text.toString().trim(),
            fecha = edtFechaInicio.text.toString().trim(),
            duracion = edtDuracion.text.toString().trim(),
            presupuesto = getString(
                R.string.presupuesto_formato,
                edtPresupuesto.text.toString().trim()
            ),
            actividades = edtActividades.text.toString().trim(),
            horas = horas,
            realizado = viajeExistente?.realizado ?: false
        )
        ViajeRepository.guardarViaje(this, viaje)
        Toast.makeText(this, R.string.viaje_guardado, Toast.LENGTH_SHORT).show()
        finish()
    }

    fun volver(view: View) {
        finish()
    }
}
