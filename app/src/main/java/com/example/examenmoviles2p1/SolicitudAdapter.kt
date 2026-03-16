package com.example.examenmoviles2p1

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SolicitudAdapter(private val solicitudes: List<Solicitud>) :
    RecyclerView.Adapter<SolicitudAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombreCompleto: TextView = view.findViewById(R.id.tvNombreCompleto)
        val tvCurp: TextView = view.findViewById(R.id.tvCurp)
        val tvTipoBeca: TextView = view.findViewById(R.id.tvTipoBeca)
        val tvFechaCita: TextView = view.findViewById(R.id.tvFechaCita)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_solicitud, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val solicitud = solicitudes[position]
        holder.tvNombreCompleto.text = "${solicitud.nombre} ${solicitud.apellidos}"
        holder.tvCurp.text = "CURP: ${solicitud.curp}"
        holder.tvTipoBeca.text = solicitud.tipoBeca.name
        holder.tvFechaCita.text = "Fecha de Cita: ${solicitud.fechaCita ?: "No programada"}"
    }

    override fun getItemCount() = solicitudes.size
}