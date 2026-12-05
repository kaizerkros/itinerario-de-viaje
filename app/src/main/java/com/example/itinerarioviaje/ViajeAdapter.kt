package com.example.itinerarioviaje

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ViajeAdapter(private val listener: Listener) :
    RecyclerView.Adapter<ViajeAdapter.ViajeViewHolder>() {

    interface Listener {
        fun onViajeSeleccionado(viaje: Viaje)
        fun onHorasActualizadas(viaje: Viaje)
    }

    private val viajes = mutableListOf<Viaje>()

    fun setViajes(nuevosViajes: List<Viaje>) {
        viajes.clear()
        viajes.addAll(nuevosViajes)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViajeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_viaje, parent, false)
        return ViajeViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViajeViewHolder, position: Int) {
        val viaje = viajes[position]
        holder.destino.text = viaje.destino
        holder.resumen.text = holder.itemView.context.getString(
            R.string.resumen_viaje, viaje.fecha, viaje.duracion, viaje.presupuesto
        )
        holder.mostrarHoras(viaje)
        holder.itemView.contentDescription =
            holder.itemView.context.getString(R.string.viaje_accessibility, viaje.destino)
        holder.itemView.setOnClickListener { listener.onViajeSeleccionado(viaje) }
        holder.sumarHora.setOnClickListener {
            viaje.horas++
            listener.onHorasActualizadas(viaje)
            holder.mostrarHoras(viaje)
        }
    }

    override fun getItemCount(): Int = viajes.size

    class ViajeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val destino: TextView = itemView.findViewById(R.id.txtDestinoTarjeta)
        val resumen: TextView = itemView.findViewById(R.id.txtResumenTarjeta)
        val horas: TextView = itemView.findViewById(R.id.txtHorasTarjeta)
        val sumarHora: Button = itemView.findViewById(R.id.btnSumarHora)

        fun mostrarHoras(viaje: Viaje) {
            horas.text = itemView.context.getString(R.string.horas_estimadas, viaje.horas)
        }
    }
}
