package com.example.pizzeriaapp

class ListaCircular {
    var cabeza: NodoIndice? = null
    var actual: NodoIndice? = null

    fun insertar(indice: Int, dato: Datos) {
        val nuevo = NodoIndice(indice, dato)
        if (cabeza == null) {
            cabeza = nuevo
            nuevo.siguiente = nuevo
            nuevo.anterior = nuevo
            actual = cabeza
        } else {
            val ultimo = cabeza!!.anterior!!
            ultimo.siguiente = nuevo
            nuevo.anterior = ultimo
            nuevo.siguiente = cabeza
            cabeza!!.anterior = nuevo
        }
    }

    fun avanzar(): NodoIndice? {
        if (actual != null) {
            actual = actual?.siguiente
        }
        return actual
    }

    fun retroceder(): NodoIndice? {
        if (actual != null) {
            actual = actual?.anterior
        }
        return actual
    }

    fun limpiar() {
        cabeza = null
        actual = null
    }
}