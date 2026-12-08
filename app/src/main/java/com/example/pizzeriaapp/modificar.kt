package com.example.pizzeriaapp

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.util.Calendar

//Descarga los registros desde mostrar.php y los carga en la
// ListaCircular. Muestra el registro actual en el formulario
// sincronizando los dos Spinners y el RadioGroup de tamaño.
// Los botones 'Anterior' y 'Siguiente' invocan retroceder()
// y avanzar() sobre la lista circular. Al presionar 'Guardar Cambios'
// , envía los datos actualizados por POST a modificar.php.
class modificar : AppCompatActivity() {

    private lateinit var tvIdPedido: TextView
    private lateinit var etCliente: EditText
    private lateinit var etTelefono: EditText
    private lateinit var etDireccion: EditText
    private lateinit var spSabor: Spinner
    private lateinit var spMasa: Spinner
    private lateinit var rgTamano: RadioGroup
    private lateinit var etExtras: EditText
    private lateinit var etFecha: EditText
    private lateinit var etHora: EditText
    private lateinit var etCantidad: EditText
    private lateinit var tvTotal: TextView

    private val listaCircular = ListaCircular()
    private val sabores = arrayOf("Pepperoni Clásica", "Hawaiana", "Mexicana", "Cuatro Quesos", "Suprema")
    private val masas = arrayOf("Tradicional", "Orilla Rellena de Queso", "Masa Delgada Crujiente", "Sartén")

    private var idActual = ""
    private var precioUnitario = 160.0
    private var tamanoSeleccionado = "12\" Mediana"
    private var totalCalculado = 160.0

    private val URL_VER = "http://10.0.2.2/pizzeria/mostrar.php"
    private val URL_MODIFICAR = "http://10.0.2.2/pizzeria/modificar.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_modificar)

        tvIdPedido = findViewById(R.id.tvModIdPedido)
        etCliente = findViewById(R.id.etModCliente)
        etTelefono = findViewById(R.id.etModTelefono)
        etDireccion = findViewById(R.id.etModDireccion)
        spSabor = findViewById(R.id.spModSabor)
        spMasa = findViewById(R.id.spModMasa)
        rgTamano = findViewById(R.id.rgModTamano)
        etExtras = findViewById(R.id.etModExtras)
        etFecha = findViewById(R.id.etModFecha)
        etHora = findViewById(R.id.etModHora)
        etCantidad = findViewById(R.id.etModCantidad)
        tvTotal = findViewById(R.id.tvModTotal)

        spSabor.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, sabores)
        spMasa.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, masas)

        etFecha.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                etFecha.setText(String.format("%02d/%02d/%04d", d, m + 1, y))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        etHora.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, h, min ->
                etHora.setText(String.format("%02d:%02d", h, min))
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        rgTamano.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbModChica -> { precioUnitario = 120.0; tamanoSeleccionado = "10\" Chica" }
                R.id.rbModMediana -> { precioUnitario = 160.0; tamanoSeleccionado = "12\" Mediana" }
                R.id.rbModFamiliar -> { precioUnitario = 210.0; tamanoSeleccionado = "14\" Familiar" }
            }
            calcularTotal()
        }

        etCantidad.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { calcularTotal() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Botones Anterior y Siguiente usando ListaCircular
        findViewById<Button>(R.id.btnAnteriorCircular).setOnClickListener {
            listaCircular.retroceder()?.let { mostrarDatoEnFormulario(it.dato) }
        }

        findViewById<Button>(R.id.btnSiguienteCircular).setOnClickListener {
            listaCircular.avanzar()?.let { mostrarDatoEnFormulario(it.dato) }
        }

        findViewById<Button>(R.id.btnActualizarPedido).setOnClickListener { validarYActualizar() }
        findViewById<Button>(R.id.btnRegresarMod).setOnClickListener { finish() }

        cargarEnListaCircular()
    }

    private fun cargarEnListaCircular() {
        val queue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(
            Request.Method.GET, URL_VER, null,
            { response ->
                listaCircular.limpiar()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    val dato = Datos(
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
                    listaCircular.insertar(i, dato)
                }
                listaCircular.actual?.dato?.let { mostrarDatoEnFormulario(it) }
            },
            { error ->
                Toast.makeText(this, "Error al cargar registros: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        queue.add(request)
    }

    private fun mostrarDatoEnFormulario(dato: Datos) {
        idActual = dato.id
        tvIdPedido.text = "Editando Pedido #${dato.id}"
        etCliente.setText(dato.cliente)
        etTelefono.setText(dato.telefono)
        etDireccion.setText(dato.direccion)
        etExtras.setText(dato.extras)
        etFecha.setText(dato.fecha)
        etHora.setText(dato.hora)
        etCantidad.setText(dato.cantidad)

        val posSabor = sabores.indexOf(dato.saborPizza)
        if (posSabor >= 0) spSabor.setSelection(posSabor)

        val posMasa = masas.indexOf(dato.masa)
        if (posMasa >= 0) spMasa.setSelection(posMasa)

        when {
            dato.tamano.contains("10") -> rgTamano.check(R.id.rbModChica)
            dato.tamano.contains("14") -> rgTamano.check(R.id.rbModFamiliar)
            else -> rgTamano.check(R.id.rbModMediana)
        }
        calcularTotal()
    }

    private fun calcularTotal() {
        val cant = etCantidad.text.toString().toIntOrNull() ?: 0
        totalCalculado = precioUnitario * cant
        tvTotal.text = String.format("$%.2f", totalCalculado)
    }

    private fun validarYActualizar() {
        if (idActual.isEmpty()) {
            Toast.makeText(this, "No hay ningún pedido seleccionado", Toast.LENGTH_SHORT).show()
            return
        }
        val cliente = etCliente.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val direccion = etDireccion.text.toString().trim()
        val extras = etExtras.text.toString().trim().ifEmpty { "Ninguno" }
        val fecha = etFecha.text.toString().trim()
        val hora = etHora.text.toString().trim()
        val cantidad = etCantidad.text.toString().toIntOrNull() ?: 0

        if (cliente.isEmpty() || telefono.length < 10 || direccion.isEmpty() || fecha.isEmpty() || hora.isEmpty() || cantidad <= 0) {
            Toast.makeText(this, "Verifica que todos los campos estén completos y válidos", Toast.LENGTH_SHORT).show()
            return
        }

        val queue = Volley.newRequestQueue(this)
        val request = object : StringRequest(
            Request.Method.POST, URL_MODIFICAR,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("mensaje"), Toast.LENGTH_LONG).show()
                    if (json.getString("status") == "success") {
                        cargarEnListaCircular()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Error al actualizar: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = idActual
                params["cliente"] = cliente
                params["telefono"] = telefono
                params["direccion"] = direccion
                params["sabor"] = spSabor.selectedItem.toString()
                params["masa"] = spMasa.selectedItem.toString()
                params["tamano"] = tamanoSeleccionado
                params["extras"] = extras
                params["fecha"] = fecha
                params["hora"] = hora
                params["cantidad"] = cantidad.toString()
                params["total"] = totalCalculado.toString()
                return params
            }
        }
        queue.add(request)
    }
}