package com.example.pizzeriaapp

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.util.Calendar
//Controla la pantalla principal de captura. Configura el Toolbar
// personalizado (setSupportActionBar) y despliega el menú con las
// 7 opciones exigidas. Carga dos listas desplegables (Spinner)
// mediante ArrayAdapter (especialidades de pizza y tipos de masa),
// abre selectores nativos DatePickerDialog y TimePickerDialog al
// tocar los campos de fecha y hora, calcula el total en tiempo
// real mediante un TextWatcher y valida todos los campos antes
// de enviarlos por POST a insertar.php.
class MainActivity : AppCompatActivity() {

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

    private var precioUnitario = 160.0
    private var tamanoSeleccionado = "12\" Mediana"
    private var totalCalculado = 160.0

    private val URL_GUARDAR = "http://10.0.2.2/pizzeria/insertar.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Mostrar saludo con el usuario guardado en SharedPreferences
        val prefs = getSharedPreferences("SesionPizzaGo", Context.MODE_PRIVATE)
        val usuarioActivo = prefs.getString("usuario_actual", "Chef")
        findViewById<TextView>(R.id.tvSaludoUsuario).text = "¡Hola, $usuarioActivo! Arma tu Pizza"

        etCliente = findViewById(R.id.etCliente)
        etTelefono = findViewById(R.id.etTelefono)
        etDireccion = findViewById(R.id.etDireccion)
        spSabor = findViewById(R.id.spSabor)
        spMasa = findViewById(R.id.spMasa)
        rgTamano = findViewById(R.id.rgTamano)
        etExtras = findViewById(R.id.etExtras)
        etFecha = findViewById(R.id.etFecha)
        etHora = findViewById(R.id.etHora)
        etCantidad = findViewById(R.id.etCantidad)
        tvTotal = findViewById(R.id.tvTotal)

        // Spinner 1: Especialidad
        val sabores = arrayOf("Pepperoni Clásica", "Hawaiana", "Mexicana", "Cuatro Quesos", "Suprema")
        spSabor.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, sabores)

        // Spinner 2: Tipo de Masa
        val masas = arrayOf("Tradicional", "Orilla Rellena de Queso", "Masa Delgada Crujiente", "Sartén")
        spMasa.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, masas)

        // Selector de Fecha (DatePickerDialog)
        etFecha.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                etFecha.setText(String.format("%02d/%02d/%04d", day, month + 1, year))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Selector de Hora (TimePickerDialog)
        etHora.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, hour, minute ->
                etHora.setText(String.format("%02d:%02d", hour, minute))
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        rgTamano.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbChica -> { precioUnitario = 120.0; tamanoSeleccionado = "10\" Chica" }
                R.id.rbMediana -> { precioUnitario = 160.0; tamanoSeleccionado = "12\" Mediana" }
                R.id.rbFamiliar -> { precioUnitario = 210.0; tamanoSeleccionado = "14\" Familiar" }
            }
            calcularTotal()
        }

        etCantidad.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { calcularTotal() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        findViewById<Button>(R.id.btnGuardar).setOnClickListener { validarYGuardar() }


    }

    private fun calcularTotal() {
        val cant = etCantidad.text.toString().toIntOrNull() ?: 0
        totalCalculado = precioUnitario * cant
        tvTotal.text = String.format("$%.2f", totalCalculado)
    }

    private fun validarYGuardar() {
        val cliente = etCliente.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val direccion = etDireccion.text.toString().trim()
        val extras = etExtras.text.toString().trim().ifEmpty { "Ninguno" }
        val fecha = etFecha.text.toString().trim()
        val hora = etHora.text.toString().trim()
        val cantidad = etCantidad.text.toString().toIntOrNull() ?: 0

        if (cliente.isEmpty()) {
            etCliente.error = "Ingresa el nombre del cliente"
            etCliente.requestFocus()
            return
        }
        if (telefono.length < 10) {
            etTelefono.error = "El teléfono debe tener 10 dígitos"
            etTelefono.requestFocus()
            return
        }
        if (direccion.isEmpty()) {
            etDireccion.error = "Ingresa la dirección de entrega"
            etDireccion.requestFocus()
            return
        }
        if (fecha.isEmpty()) {
            Toast.makeText(this, "Selecciona una fecha de entrega", Toast.LENGTH_SHORT).show()
            return
        }
        if (hora.isEmpty()) {
            Toast.makeText(this, "Selecciona una hora de entrega", Toast.LENGTH_SHORT).show()
            return
        }
        if (cantidad <= 0) {
            etCantidad.error = "La cantidad debe ser mayor a 0"
            etCantidad.requestFocus()
            return
        }

        guardarEnServidor(cliente, telefono, direccion, extras, fecha, hora, cantidad)
    }

    private fun guardarEnServidor(
        cliente: String, telefono: String, direccion: String,
        extras: String, fecha: String, hora: String, cantidad: Int
    ) {
        val queue = Volley.newRequestQueue(this)
        val request = object : StringRequest(
            Request.Method.POST, URL_GUARDAR,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("mensaje"), Toast.LENGTH_LONG).show()
                    if (json.getString("status") == "success") {
                        etCliente.text.clear()
                        etTelefono.text.clear()
                        etDireccion.text.clear()
                        etExtras.text.clear()
                        etFecha.text.clear()
                        etHora.text.clear()
                        etCantidad.setText("1")
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Error de red: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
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

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.op_registrar -> Toast.makeText(this, "Ya estás en Registrar", Toast.LENGTH_SHORT).show()
            R.id.op_ver -> startActivity(Intent(this, VerActivity::class.java))
            R.id.op_modificar -> startActivity(Intent(this, modificar::class.java))
            R.id.op_eliminar -> startActivity(Intent(this, eliminar::class.java))
            R.id.op_creadores -> startActivity(Intent(this, CreadoresActivity::class.java))
            R.id.op_contacto -> startActivity(Intent(this, ContactoActivity::class.java))
            R.id.op_salir -> {
                val prefs = getSharedPreferences("SesionPizzaGo", Context.MODE_PRIVATE)
                prefs.edit().clear().apply()
                startActivity(Intent(this, iniciosesion::class.java))
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }
}