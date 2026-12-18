package com.example.medidores

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

/** Muestra cada registro como: (n) Código ... Fecha */
class LecturaAdapter(
    private var datos: List<Lectura>,
    private val onClick: (Lectura) -> Unit,
    private val onLongClick: (Lectura) -> Unit
) : RecyclerView.Adapter<LecturaAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvNumero: TextView = v.findViewById(R.id.tvNumero)
        val tvCodigo: TextView = v.findViewById(R.id.tvCodigo)
        val tvBarrio: TextView = v.findViewById(R.id.tvBarrio)
        val tvFecha: TextView = v.findViewById(R.id.tvFecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lectura, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val l = datos[position]
        holder.tvNumero.text = (position + 1).toString()
        holder.tvCodigo.text = l.codigoMedidor
        holder.tvBarrio.text = l.barrio
        holder.tvFecha.text = fechaCorta(l.fecha)
        holder.itemView.setOnClickListener { onClick(l) }
        holder.itemView.setOnLongClickListener { onLongClick(l); true }
    }

    override fun getItemCount() = datos.size

    fun actualizar(nuevos: List<Lectura>) {
        datos = nuevos
        notifyDataSetChanged()
    }

    companion object {
        private val entrada = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        private val salida = SimpleDateFormat("dd/MM/yy", Locale.getDefault())

        /** "2026-12-12 10:30:00" -> "12/12/26" (como en la pizarra) */
        fun fechaCorta(f: String): String =
            try { salida.format(entrada.parse(f)!!) } catch (e: Exception) { f }
    }
}
