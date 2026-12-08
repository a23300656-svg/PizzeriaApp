package com.example.pizzeriaapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
//Un RecyclerView optimiza la memoria del dispositivo reciclando
// las vistas que salen de la pantalla mientras el
// usuario desliza. Los adaptadores actúan como
// puente entre la colección MutableList<Pedidos>
// y el diseño XML de cada fila:

//•	PedidosAdapter.kt: Conecta los pedidos con el diseño
// item_holder.xml dentro de VerActivity. En onCreateViewHolder ()
// infla la tarjeta XML; en onBindViewHolder() asigna los
// textos de sabor, masa, cliente, teléfono, tamaño, fecha
// y total, y configura el evento onItemClick para abrir
// la tarjeta detallada al tocar cualquier fila.
class PedidosAdapter(
    private val listaPedidos: MutableList<Pedidos>,
    private val onItemClick: (Pedidos) -> Unit
) : RecyclerView.Adapter<PedidosAdapter.ViewHolderClass>() {

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSabor: TextView = itemView.findViewById(R.id.tvItemSabor)
        val tvCliente: TextView = itemView.findViewById(R.id.tvItemCliente)
        val tvDetalles: TextView = itemView.findViewById(R.id.tvItemDetalles)
        val tvTotal: TextView = itemView.findViewById(R.id.tvItemTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_holder, parent, false)
        return ViewHolderClass(view)
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val item = listaPedidos[position]
        holder.tvSabor.text = "${item.saborPizza} (${item.masa})"
        holder.tvCliente.text = "Cliente: ${item.cliente} • Tel: ${item.telefono}"
        holder.tvDetalles.text = "${item.tamano} • Cant: ${item.cantidad} • ${item.fecha}"
        holder.tvTotal.text = "$${item.total}"

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = listaPedidos.size
}