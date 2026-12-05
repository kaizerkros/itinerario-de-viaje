package com.example.itinerarioviaje

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.json.JSONArray
import org.json.JSONException
import java.util.UUID

object ViajeRepository {
    private const val PREFERENCES = "itinerario_viaje"
    private const val KEY_VIAJES = "viajes"
    private const val KEY_MUESTRAS_MIGRADAS = "muestras_migradas"
    private const val TAG = "ViajeRepository"

    fun getViajes(context: Context): List<Viaje> {
        val preferences = preferences(context)
        if (!preferences.contains(KEY_VIAJES)) {
            guardar(preferences, crearViajesDeEjemplo(context))
            marcarMuestrasMigradas(preferences)
        }
        val viajes = leer(preferences.getString(KEY_VIAJES, "[]") ?: "[]")
        if (!preferences.getBoolean(KEY_MUESTRAS_MIGRADAS, false)) {
            agregarMuestrasQueFaltan(context, preferences, viajes)
        }
        return viajes
    }

    fun guardarViaje(context: Context, viaje: Viaje): Viaje {
        val viajes = getViajes(context).toMutableList()
        val guardado = viaje.copy(
            id = if (viaje.id.isEmpty()) UUID.randomUUID().toString() else viaje.id
        )
        val posicion = viajes.indexOfFirst { it.id == guardado.id }
        if (posicion >= 0) {
            viajes[posicion] = guardado
        } else {
            viajes.add(0, guardado)
        }
        guardar(preferences(context), viajes)
        sincronizarViaje(guardado)
        return guardado
    }

    fun eliminarViaje(context: Context, id: String) {
        val viajes = getViajes(context).filterNot { it.id == id }
        guardar(preferences(context), viajes)
        eliminarViajeRemoto(id)
    }

    private fun preferences(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    private fun crearViajesDeEjemplo(context: Context): List<Viaje> = listOf(
        Viaje(
            id = "ejemplo_valparaiso",
            destino = context.getString(R.string.viaje_valparaiso),
            fecha = "20/12/2026",
            duracion = "4 días",
            presupuesto = "$250.000",
            actividades = "Paseo por el puerto\nTour por los cerros\nPlaya y gastronomía",
            horas = 6
        ),
        Viaje(
            id = "ejemplo_torres_paine",
            destino = context.getString(R.string.viaje_torres_paine),
            fecha = "05/01/2027",
            duracion = "7 días",
            presupuesto = "$680.000",
            actividades = "Circuito de senderismo\nMiradores del parque",
            horas = 10
        ),
        Viaje(
            id = "ejemplo_atacama",
            destino = context.getString(R.string.viaje_atacama),
            fecha = "18/02/2027",
            duracion = "5 días",
            presupuesto = "$520.000",
            actividades = "Valle de la Luna\nGéiseres del Tatio",
            horas = 8
        ),
        Viaje(
            id = "ejemplo_chiloe",
            destino = context.getString(R.string.viaje_chiloe),
            fecha = "10/03/2027",
            duracion = "4 días",
            presupuesto = "$310.000",
            actividades = "Palafitos de Castro\nParque Nacional Chiloé",
            horas = 5
        ),
        Viaje(
            id = "ejemplo_lago",
            destino = context.getString(R.string.viaje_lago),
            fecha = "22/04/2027",
            duracion = "3 días",
            presupuesto = "$190.000",
            actividades = "Lago Llanquihue\nSaltos del Petrohué",
            horas = 4
        )
    )

    private fun agregarMuestrasQueFaltan(
        context: Context,
        preferences: SharedPreferences,
        viajes: MutableList<Viaje>
    ) {
        for (ejemplo in crearViajesDeEjemplo(context)) {
            if (viajes.size >= 5) break
            if (viajes.none { it.id == ejemplo.id }) viajes.add(ejemplo)
        }
        guardar(preferences, viajes)
        marcarMuestrasMigradas(preferences)
    }

    private fun marcarMuestrasMigradas(preferences: SharedPreferences) {
        if (!preferences.edit().putBoolean(KEY_MUESTRAS_MIGRADAS, true).commit()) {
            throw IllegalStateException("No se pudo actualizar la versión de los itinerarios.")
        }
    }

    private fun leer(value: String): MutableList<Viaje> {
        try {
            val array = JSONArray(value)
            val viajes = mutableListOf<Viaje>()
            for (index in 0 until array.length()) {
                viajes.add(Viaje.fromJson(array.getJSONObject(index)))
            }
            return viajes
        } catch (exception: JSONException) {
            throw IllegalStateException("No se pudieron cargar los itinerarios guardados.", exception)
        }
    }

    private fun guardar(preferences: SharedPreferences, viajes: List<Viaje>) {
        val array = JSONArray()
        try {
            viajes.forEach { array.put(it.toJson()) }
        } catch (exception: JSONException) {
            throw IllegalStateException("No se pudieron preparar los itinerarios.", exception)
        }
        if (!preferences.edit().putString(KEY_VIAJES, array.toString()).commit()) {
            throw IllegalStateException("No se pudieron guardar los itinerarios en el dispositivo.")
        }
    }

    private fun sincronizarViaje(viaje: Viaje) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val datos = mapOf(
            "destino" to viaje.destino,
            "fecha" to viaje.fecha,
            "duracion" to viaje.duracion,
            "presupuesto" to viaje.presupuesto,
            "actividades" to viaje.actividades,
            "horas" to viaje.horas,
            "realizado" to viaje.realizado
        )
        FirebaseFirestore.getInstance()
            .collection("usuarios").document(user.uid)
            .collection("viajes").document(viaje.id)
            .set(datos)
            .addOnFailureListener { error ->
                Log.e(TAG, "No se pudo sincronizar el itinerario ${viaje.id}.", error)
            }
    }

    private fun eliminarViajeRemoto(id: String) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        FirebaseFirestore.getInstance()
            .collection("usuarios").document(user.uid)
            .collection("viajes").document(id)
            .delete()
            .addOnFailureListener { error ->
                Log.e(TAG, "No se pudo eliminar el itinerario remoto $id.", error)
            }
    }
}
