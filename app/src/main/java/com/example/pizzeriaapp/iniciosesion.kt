package com.example.pizzeriaapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
//Al iniciar la aplicación, consulta el archivo local de SharedPreferences
// llamado 'SesionPizzaGo'. Si la bandera booleana 'sesion_activa'
// es verdadera, redirige automáticamente a MainActivity.
// De lo contrario, valida que los campos no estén vacíos
// y envía una petición POST a login.php mediante Volley.
// Si el JSON confirma el acceso, guarda la sesión activa
// y el nombre del usuario en SharedPreferences.
class iniciosesion : AppCompatActivity() {

    private val URL_LOGIN = "http://10.0.2.2/pizzeria/login.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificar si ya existe una sesión guardada en SharedPreferences
        val prefs = getSharedPreferences("SesionPizzaGo", Context.MODE_PRIVATE)
        if (prefs.getBoolean("sesion_activa", false)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_iniciosesion)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnIngresar = findViewById<Button>(R.id.btnIngresar)

        btnIngresar.setOnClickListener {
            val user = etUsuario.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (user.isEmpty()) {
                etUsuario.error = "Ingresa tu nombre de usuario"
                etUsuario.requestFocus()
                return@setOnClickListener
            }
//hola que tal
            if (pass.isEmpty()) {
                etPassword.error = "Ingresa tu contraseña"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            validarUsuario(user, pass)
        }
    }

    private fun validarUsuario(usuario: String, password: String) {
        val queue = Volley.newRequestQueue(this)
        val request = object : StringRequest(
            Request.Method.POST, URL_LOGIN,
            { response ->
                try {
                    val json = JSONObject(response)
                    val status = json.getString("status")
                    val mensaje = json.getString("mensaje")

                    if (status == "success") {
                        // Guardar sesión en SharedPreferences
                        val prefs = getSharedPreferences("SesionPizzaGo", Context.MODE_PRIVATE)
                        prefs.edit()
                            .putBoolean("sesion_activa", true)
                            .putString("usuario_actual", json.optString("usuario", usuario))
                            .apply()

                        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar respuesta del servidor", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "No se pudo conectar al servidor: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["usuario"] = usuario
                params["password"] = password
                return params
            }
        }
        queue.add(request)
    }
}