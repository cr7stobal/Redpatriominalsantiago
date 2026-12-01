package com.example.redpatriominalsantiago.model

import android.content.Context

object Sesion {
    var nombre = ""
    var iniciada = false

    // CAMBIO: tipos de usuario y datos del encargado de templo ficticio
    const val COLEGIO = "Colegio / Delegación"
    const val ENCARGADO = "Encargado de templo"
    const val MAIL_ENCARGADO = "cr.gaticao@admin.cl"
    const val PASS_ENCARGADO = "123"
    var tipo = "Turista"

    // CAMBIO: solo el turista arma rutas, colegio y encargado no
    fun esTurista() = tipo != COLEGIO && tipo != ENCARGADO

    // Abre El Almacenamiento Del Telefono Llamado Sesion
    private fun datos(context: Context) =
        context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    // GUARDA LA SESION EN EL TELEFONO
    fun guardar(context: Context, nombreUsuario: String) {
        nombre = nombreUsuario
        iniciada = true
        datos(context).edit()
            .putString("nombre", nombreUsuario)
            .putBoolean("iniciada", true)
            .putString("tipo", tipo)
            .apply()
    }

    fun cargar(context: Context) {
        nombre = datos(context).getString("nombre", "") ?: ""
        iniciada = datos(context).getBoolean("iniciada", false)
        tipo = datos(context).getString("tipo", "Turista") ?: "Turista"
    }

    fun cerrar(context: Context) {
        nombre = ""
        iniciada = false
        tipo = "Turista"
        datos(context).edit().clear().apply()
    }
}