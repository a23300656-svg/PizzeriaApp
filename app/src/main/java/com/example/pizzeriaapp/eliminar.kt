package com.example.pizzeriaapp

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
//Muestra todos los registros con casillas de verificación. Al pulsar
// 'Eliminar Seleccionados', obtiene los IDs marcados desde
// eliminaradapter, solicita confirmación mediante un AlertDialog,
// envía los IDs unidos por comas a eliminar.php y recarga automáticamente
// el RecyclerView para reflejar la eliminación en tiempo real.
class eliminar : AppCompatActivity() {

    private lateinit var rvEliminar: RecyclerView
    private lateinit var adapter: eliminaradapter
    private val listaPedidos: MutableList<Pedidos> = mutableListOf()

    private val URL_VER = "http://10.0.2.2/pizzeria/mostrar.php"
    private val URL_ELIMINAR = "http://10.0.2.2/pizzeria/eliminar.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_eliminar)

        rvEliminar = findViewById(R.id.rvEliminarPedidos)
        rvEliminar.layoutManager = LinearLayoutManager(this)
        adapter = eliminaradapter(listaPedidos)
        rvEliminar.adapter = adapter

        findViewById<Button>(R.id.btnEliminarSeleccionados).setOnClickListener {
            confirmarEliminacion()
        }

        findViewById<Button>(R.id.btnRegresarEliminar).setOnClickListener {
            finish()
        }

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
                adapter.notifyDataSetChanged()
            },
            { error ->
                Toast.makeText(this, "Error al cargar pedidos: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        queue.add(request)
    }

    private fun confirmarEliminacion() {
        val idsSeleccionados = adapter.obtenerIdsSeleccionados()
        if (idsSeleccionados.isEmpty()) {
            Toast.makeText(this, "Selecciona al menos un pedido con la casilla", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Deseas eliminar ${idsSeleccionados.size} pedido(s) seleccionado(s)?")
            .setPositiveButton("Sí, eliminar") { _, _ ->
                eliminarEnServidor(idsSeleccionados.joinToString(","))
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarEnServidor(idsSeparadosPorComa: String) {
        val queue = Volley.newRequestQueue(this)
        val request = object : StringRequest(
            Request.Method.POST, URL_ELIMINAR,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("mensaje"), Toast.LENGTH_LONG).show()
                    if (json.getString("status") == "success") {
                        cargarPedidos() // Recarga la lista desde MySQL en tiempo real
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar respuesta del servidor", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Error de conexión: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["ids"] = idsSeparadosPorComa
                return params
            }
        }
        queue.add(request)
    }
}