package com.example.pizzeriaapp

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class CreadoresActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_creadores)

        findViewById<Button>(R.id.btnRegresarCreadores).setOnClickListener {
            finish()
        }
    }
}