package com.example.itinerarioviaje

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView

class DetalleActivity : Activity() {
    private lateinit var viaje: Viaje

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        val intent = intent
        val destino = intent.getStringExtra(EXTRA_DESTINO)
        if (destino == null) {
            finish()
            return
        }
        viaje = Viaje(
            id = intent.getStringExtra(EXTRA_ID) ?: "",
            destino = destino,
            fecha = intent.getStringExtra(EXTRA_FECHA) ?: "",
            duracion = intent.getStringExtra(EXTRA_DURACION) ?: "",
            presupuesto = intent.getStringExtra(EXTRA_PRESUPUESTO) ?: "",
            actividades = intent.getStringExtra(EXTRA_ACTIVIDADES) ?: "",
            horas = intent.getIntExtra(EXTRA_HORAS, 0),
            realizado = intent.getBooleanExtra(EXTRA_REALIZADO, false)
        )
        mostrarViaje()
    }

    fun editar(view: View) {
        val editarIntent = Intent(this, AgregarActivity::class.java).apply {
            putExtra(EXTRA_VIAJE, viaje.serialize())
        }
        startActivity(editarIntent)
        finish()
    }

    fun marcarRealizado(view: View) {
        viaje = viaje.copy(realizado = !viaje.realizado)
        ViajeRepository.guardarViaje(this, viaje)
        mostrarViaje()
    }

    fun eliminar(view: View) {
        ViajeRepository.eliminarViaje(this, viaje.id)
        finish()
    }

    private fun mostrarViaje() {
        findViewById<TextView>(R.id.txtDestinoDetalle).text = viaje.destino
        findViewById<TextView>(R.id.txtFechaDetalle).text = viaje.fecha
        findViewById<TextView>(R.id.txtDuracionDetalle).text = viaje.duracion
        findViewById<TextView>(R.id.txtHorasDetalle).text =
            getString(R.string.horas_estimadas, viaje.horas)
        findViewById<TextView>(R.id.txtPresupuestoDetalle).text =
            getString(R.string.presupuesto_detalle_formato, viaje.presupuesto)
        findViewById<TextView>(R.id.txtActividades).text =
            viaje.actividades.ifEmpty { getString(R.string.sin_actividades) }
        findViewById<TextView>(R.id.txtEstadoDetalle).setText(
            if (viaje.realizado) R.string.estado_realizado else R.string.estado_pendiente
        )
        findViewById<Button>(R.id.btnMarcar).setText(
            if (viaje.realizado) R.string.marcar_pendiente else R.string.marcar
        )
    }

    companion object {
        const val EXTRA_VIAJE = "com.example.itinerarioviaje.VIAJE"
        const val EXTRA_ID = "com.example.itinerarioviaje.ID"
        const val EXTRA_DESTINO = "com.example.itinerarioviaje.DESTINO"
        const val EXTRA_FECHA = "com.example.itinerarioviaje.FECHA"
        const val EXTRA_DURACION = "com.example.itinerarioviaje.DURACION"
        const val EXTRA_PRESUPUESTO = "com.example.itinerarioviaje.PRESUPUESTO"
        const val EXTRA_ACTIVIDADES = "com.example.itinerarioviaje.ACTIVIDADES"
        const val EXTRA_HORAS = "com.example.itinerarioviaje.HORAS"
        const val EXTRA_REALIZADO = "com.example.itinerarioviaje.REALIZADO"
    }
}
