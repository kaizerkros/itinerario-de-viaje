package com.example.itinerarioviaje

import org.json.JSONException
import org.json.JSONObject

data class Viaje(
    val id: String,
    val destino: String,
    val fecha: String,
    val duracion: String,
    val presupuesto: String,
    val actividades: String,
    var horas: Int = 0,
    val realizado: Boolean = false
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "destino" to destino,
        "fecha" to fecha,
        "duracion" to duracion,
        "presupuesto" to presupuesto,
        "actividades" to actividades,
        "horas" to horas,
        "realizado" to realizado
    )

    fun toJson(): JSONObject {
        return try {
            JSONObject()
                .put("id", id)
                .put("destino", destino)
                .put("fecha", fecha)
                .put("duracion", duracion)
                .put("presupuesto", presupuesto)
                .put("actividades", actividades)
                .put("horas", horas)
                .put("realizado", realizado)
        } catch (exception: JSONException) {
            throw IllegalStateException("No se pudo preparar el itinerario.", exception)
        }
    }

    fun serialize(): String {
        return try {
            toJson().toString()
        } catch (exception: JSONException) {
            throw IllegalStateException("No se pudo serializar el itinerario.", exception)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): Viaje {
            return try {
                Viaje(
                    id = json.getString("id"),
                    destino = json.getString("destino"),
                    fecha = json.getString("fecha"),
                    duracion = json.getString("duracion"),
                    presupuesto = json.getString("presupuesto"),
                    actividades = json.optString("actividades", ""),
                    horas = json.optInt("horas", 0),
                    realizado = json.optBoolean("realizado", false)
                )
            } catch (exception: JSONException) {
                throw IllegalStateException("No se pudo leer el itinerario.", exception)
            }
        }

        fun deserialize(value: String): Viaje {
            return try {
                fromJson(JSONObject(value))
            } catch (exception: JSONException) {
                throw IllegalStateException("No se pudo leer el itinerario.", exception)
            }
        }
    }
}
