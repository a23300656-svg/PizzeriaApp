package com.example.pizzeriaapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
//Conecta los pedidos con eli_holder.xml dentro de eliminar.
// Antes de asignar isChecked = item.seleccionado, limpia
// el listener previo con setOnCheckedChangeListener(null)
// para evitar que el reciclaje de vistas marque casillas
// equivocadas al hacer scroll. Su método obtenerIdsSeleccionados()
//  filtra los elementos marcados y retorna sus IDs.
class eliminaradapter(
    private val listaPedidos: MutableList<Pedidos>
) : RecyclerView.Adapter<eliminaradapter.ViewHolderClass>() {

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSabor: TextView = itemView.findViewById(R.id.tvEliSabor)
        val tvCliente: TextView = itemView.findViewById(R.id.tvEliCliente)
        val tvDetalles: TextView = itemView.findViewById(R.id.tvEliDetalles)
        val cbSeleccionar: CheckBox = itemView.findViewById(R.id.cbSeleccionarPedido)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.eli_holder, parent, false)
        return ViewHolderClass(view)
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val item = listaPedidos[position]
        holder.tvSabor.text = "#${item.id} • ${item.saborPizza}"
        holder.tvCliente.text = "Cliente: ${item.cliente} • $${item.total}"
        holder.tvDetalles.text = "${item.tamano} • Entrega: ${item.fecha} ${item.hora}"


        holder.cbSeleccionar.setOnCheckedChangeListener(null)
        holder.cbSeleccionar.isChecked = item.seleccionado

        holder.cbSeleccionar.setOnCheckedChangeListener { _, isChecked ->
            item.seleccionado = isChecked
        }


        holder.itemView.setOnClickListener {
            holder.cbSeleccionar.isChecked = !holder.cbSeleccionar.isChecked
        }
    }

    override fun getItemCount(): Int = listaPedidos.size

    fun obtenerIdsSeleccionados(): List<String> {
        return listaPedidos.filter { it.seleccionado }.map { it.id }
    }
}