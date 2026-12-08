package com.example.pizzeriaapp

class NodoIndice(var indice: Int, var dato: Datos) {
    var siguiente: NodoIndice? = null
    var anterior: NodoIndice? = null
}