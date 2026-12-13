package com.example.itinerarioviaje

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot

class ListaActivity : Activity(), ViajeAdapter.Listener {
    private lateinit var adapter: ViajeAdapter
    private lateinit var estadoLista: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)
        val listaViajes = findViewById<RecyclerView>(R.id.listaViajes)
        listaViajes.layoutManager = LinearLayoutManager(this)
        adapter = ViajeAdapter(this)
        listaViajes.adapter = adapter
        estadoLista = findViewById(R.id.txtEstadoLista)
    }

    override fun onResume() {
        super.onResume()
        cargarViajes()
    }

    private fun cargarViajes() {
        estadoLista.visibility = View.VISIBLE
        estadoLista.setText(R.string.lista_cargando)
        val coleccion = ViajeRepository.coleccionViajesDelUsuario()
        if (coleccion == null) {
            adapter.setViajes(emptyList())
            estadoLista.setText(R.string.error_sesion_firestore)
            return
        }

        coleccion.orderBy("destino").get().addOnCompleteListener { tarea ->
            if (isFinishing || isDestroyed) return@addOnCompleteListener
            if (!tarea.isSuccessful) {
                Log.e(TAG, "No se pudieron cargar los itinerarios de Firestore.", tarea.exception)
                adapter.setViajes(emptyList())
                estadoLista.setText(R.string.error_cargar_viajes)
                estadoLista.visibility = View.VISIBLE
                return@addOnCompleteListener
            }

            val documentos = tarea.result?.documents
            if (documentos == null) {
                Log.e(TAG, "Firestore completó la consulta sin devolver documentos.")
                adapter.setViajes(emptyList())
                estadoLista.setText(R.string.error_cargar_viajes)
                estadoLista.visibility = View.VISIBLE
                return@addOnCompleteListener
            }
            try {
                val viajes = documentos.map(::convertirViaje)
                adapter.setViajes(viajes)
                if (viajes.isEmpty()) {
                    estadoLista.setText(R.string.lista_vacia)
                    estadoLista.visibility = View.VISIBLE
                } else {
                    estadoLista.visibility = View.GONE
                }
            } catch (error: IllegalStateException) {
                Log.e(TAG, "Se encontró un itinerario con datos inválidos en Firestore.", error)
                adapter.setViajes(emptyList())
                estadoLista.setText(R.string.error_cargar_viajes)
                estadoLista.visibility = View.VISIBLE
            }
        }
    }

    private fun convertirViaje(documento: DocumentSnapshot): Viaje {
        val destino = documento.getString("destino")
            ?: throw IllegalStateException("El itinerario ${documento.id} no tiene destino.")
        return Viaje(
            id = documento.id,
            destino = destino,
            fecha = documento.getString("fecha") ?: "",
            duracion = documento.getString("duracion") ?: "",
            presupuesto = documento.getString("presupuesto") ?: "",
            actividades = documento.getString("actividades") ?: "",
            horas = documento.getLong("horas")?.toInt() ?: 0,
            realizado = documento.getBoolean("realizado") ?: false
        )
    }

    fun abrirAgregar(view: View) {
        startActivity(Intent(this, AgregarActivity::class.java))
    }

    fun abrirIA(view: View) {
        startActivity(Intent(this, IAActivity::class.java))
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
        val coleccion = ViajeRepository.coleccionViajesDelUsuario()
        if (coleccion == null) {
            Toast.makeText(this, R.string.error_sesion_firestore, Toast.LENGTH_LONG).show()
            cargarViajes()
            return
        }
        coleccion.document(viaje.id).update("horas", viaje.horas)
            .addOnCompleteListener { tarea ->
                if (!tarea.isSuccessful) {
                    Log.e(TAG, "No se pudieron actualizar las horas del itinerario.", tarea.exception)
                    Toast.makeText(this, R.string.error_actualizar_viaje, Toast.LENGTH_LONG).show()
                    cargarViajes()
                }
            }
    }

    companion object {
        private const val TAG = "ListaActivity"
    }
}
