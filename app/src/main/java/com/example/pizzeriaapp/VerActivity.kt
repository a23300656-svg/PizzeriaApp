package com.example.pizzeriaapp

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
//Consume mostrar.php mediante JsonArrayRequest para llenar
// una MutableList<Pedidos> en tiempo real. Al pulsar cualquier
// elemento del RecyclerView, ejecuta mostrarTarjetaDetalle(),
// inflando dialog_detalle_pedido.xml dentro de un cuadro modal
// transparente que exhibe los 10 datos completos. El botón
// 'Llamar al Cliente' construye un Intent implícito
// (Intent.ACTION_DIAL) con la URI 'tel:numero' para
// abrir el marcador telefónico del dispositivo.
class VerActivity : AppCompatActivity() {

    private lateinit var rvPedidos: RecyclerView
    private val listaPedidos: MutableList<Pedidos> = mutableListOf()
    private val URL_VER = "http://10.0.2.2/pizzeria/mostrar.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ver)

        rvPedidos = findViewById(R.id.rvPedidos)
        rvPedidos.layoutManager = LinearLayoutManager(this)

        findViewById<Button>(R.id.btnRegresarVer).setOnClickListener { finish() }

        cargarPedidos()
    }

    override fun onResume() {
        super.onResume()
        cargarPedidos()
    }

    private fun cargarPedidos() {
        val queue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(
            Request.Method.GET, URL_VER, null,
            { response ->
                listaPedidos.clear()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    val pedido = Pedidos(
                        id = obj.getString("id"),
                        cliente = obj.getString("cliente"),
                        telefono = obj.getString("telefono"),
                        direccion = obj.getString("direccion"),
                        saborPizza = obj.getString("sabor"),
                        masa = obj.getString("masa"),
                        tamano = obj.getString("tamano"),
                        extras = obj.getString("extras"),
                        fecha = obj.getString("fecha"),
                        hora = obj.getString("hora"),
                        cantidad = obj.getString("cantidad"),
                        total = obj.getString("total")
                    )
                    listaPedidos.add(pedido)
                }
                rvPedidos.adapter = PedidosAdapter(listaPedidos) { pedidoSeleccionado ->
                    mostrarTarjetaDetalle(pedidoSeleccionado)
                }
            },
            { error ->
                Toast.makeText(this, "Error al cargar registros: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        queue.add(request)
    }

    private fun mostrarTarjetaDetalle(pedido: Pedidos) {
        val vista = LayoutInflater.from(this).inflate(R.layout.dialog_detalle_pedido, null)
        val dialog = AlertDialog.Builder(this).setView(vista).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val tvTitulo = vista.findViewById<TextView>(R.id.tvDetTitulo)
        val tvInfo = vista.findViewById<TextView>(R.id.tvDetInfoCompleta)
        val btnLlamar = vista.findViewById<Button>(R.id.btnLlamarCliente)
        val btnCerrar = vista.findViewById<Button>(R.id.btnCerrarDetalle)

        tvTitulo.text = "Pedido #${pedido.id} • ${pedido.saborPizza}"
        tvInfo.text = """
            • Cliente: ${pedido.cliente}
            • Teléfono: ${pedido.telefono}
            • Dirección: ${pedido.direccion}
            • Especialidad: ${pedido.saborPizza}
            • Tipo de Masa: ${pedido.masa}
            • Tamaño: ${pedido.tamano}
            • Extras/Notas: ${pedido.extras}
            • Fecha de Entrega: ${pedido.fecha}
            • Hora de Entrega: ${pedido.hora}
            • Cantidad: ${pedido.cantidad}
            • Total: $${pedido.total}
        """.trimIndent()

        // Funcionalidad de llamada telefónica directa
        btnLlamar.setOnClickListener {
            if (pedido.telefono.isNotEmpty()) {
                val intentLlamada = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:${pedido.telefono}")
                }
                startActivity(intentLlamada)
            } else {
                Toast.makeText(this, "Este pedido no tiene teléfono registrado", Toast.LENGTH_SHORT).show()
            }
        }

        btnCerrar.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}