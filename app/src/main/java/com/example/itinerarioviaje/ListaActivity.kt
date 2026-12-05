package com.example.itinerarioviaje

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class ListaActivity : Activity(), ViajeAdapter.Listener {
    private lateinit var adapter: ViajeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)
        val listaViajes = findViewById<RecyclerView>(R.id.listaViajes)
        listaViajes.layoutManager = LinearLayoutManager(this)
        adapter = ViajeAdapter(this)
        listaViajes.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        adapter.setViajes(ViajeRepository.getViajes(this))
    }

    fun abrirAgregar(view: View) {
        startActivity(Intent(this, AgregarActivity::class.java))
    }

    fun abrirIA(view: View) {
        startActivity(Intent(this, IAActivity::class.java))
    }

    fun abrirPerfil(view: View) {
        startActivity(Intent(this, PerfilActivity::class.java))
    }

    fun cerrarSesion(view: View) {
        AlertDialog.Builder(this)
            .setTitle(R.string.confirmar_cierre_sesion_titulo)
            .setMessage(R.string.confirmar_cierre_sesion_mensaje)
            .setPositiveButton(R.string.confirmar_cierre_sesion_si) { _, _ ->
                FirebaseAuth.getInstance().signOut()
                Toast.makeText(this, R.string.sesion_cerrada, Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            }
            .setNegativeButton(R.string.confirmar_cierre_sesion_no, null)
            .show()
    }

    override fun onViajeSeleccionado(viaje: Viaje) {
        val intent = Intent(this, DetalleActivity::class.java).apply {
            putExtra(DetalleActivity.EXTRA_ID, viaje.id)
            putExtra(DetalleActivity.EXTRA_DESTINO, viaje.destino)
            putExtra(DetalleActivity.EXTRA_FECHA, viaje.fecha)
            putExtra(DetalleActivity.EXTRA_DURACION, viaje.duracion)
            putExtra(DetalleActivity.EXTRA_PRESUPUESTO, viaje.presupuesto)
            putExtra(DetalleActivity.EXTRA_ACTIVIDADES, viaje.actividades)
            putExtra(DetalleActivity.EXTRA_HORAS, viaje.horas)
            putExtra(DetalleActivity.EXTRA_REALIZADO, viaje.realizado)
        }
        startActivity(intent)
    }

    override fun onHorasActualizadas(viaje: Viaje) {
        ViajeRepository.guardarViaje(this, viaje)
    }
}
