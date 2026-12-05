package com.example.itinerarioviaje

import android.content.Context
import java.text.Normalizer
import java.util.Locale

object AsistenteViaje {
    fun responder(context: Context, consulta: String): String {
        val normalizada = Normalizer.normalize(
            consulta.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(Regex("\\p{M}"), "")

        return when {
            "valparaiso" in normalizada -> context.getString(R.string.sugerencia_valparaiso)
            "atacama" in normalizada || "san pedro" in normalizada ->
                context.getString(R.string.sugerencia_atacama)
            "torres del paine" in normalizada || "paine" in normalizada ->
                context.getString(R.string.sugerencia_paine)
            "presupuesto" in normalizada || "econom" in normalizada ->
                context.getString(R.string.sugerencia_presupuesto)
            "seguridad" in normalizada || "seguro" in normalizada ->
                context.getString(R.string.sugerencia_seguridad)
            "comida" in normalizada || "comer" in normalizada || "restaurante" in normalizada ->
                context.getString(R.string.sugerencia_comida)
            "transporte" in normalizada || "movil" in normalizada || "traslado" in normalizada ->
                context.getString(R.string.sugerencia_transporte)
            else -> context.getString(R.string.sugerencia_general, consulta.trim())
        }
    }
}
