package com.example.pizzeriaapp

data class Pedidos(
    val id: String,
    val cliente: String,
    val telefono: String,
    val direccion: String,
    val saborPizza: String,
    val masa: String,
    val tamano: String,
    val extras: String,
    val fecha: String,
    val hora: String,
    val cantidad: String,
    val total: String,
    var seleccionado: Boolean = false // Para la selección múltiple con CheckBox en Eliminar
)