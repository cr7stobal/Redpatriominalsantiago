package com.example.redpatriominalsantiago.model

import androidx.compose.runtime.mutableStateListOf

data class Salida(
    val id: Int,
    val ruta: String,
    val establecimiento: String,
    val fecha: String,
    val hora: String,
    val estudiantes: Int,
    val nivel: String,
    val accesibilidad: String,
    val guia: Boolean,
    val estado: String,
    val progreso: Float,
    val detalle: String
)

// CAMBIO: rutas ya definidas para los colegios, ellos no crean rutas
val rutasColegio = listOf(
    Ruta(1, "Ruta Patrimonio Sur", listOf(1, 2, 4), false),
    Ruta(2, "Ruta Iglesias de Maipú", listOf(3, 1), false),
    Ruta(3, "Ruta Campanarios de Adobe", listOf(4, 1), false)
)

object SalidasAgendadas {
    // salidas de ejemplo, la ultima ya esta realizada
    val salidas = mutableStateListOf(
        Salida(1, "Ruta Patrimonio Sur", "Colegio Ejemplo N° 1 (ficticio)", "Jue 08 oct", "10:00", 32, "7° básico",
            "2 estudiantes en silla de ruedas: se requiere acceso universal.", true, "Confirmada", 1f, "Guía voluntario #07 asignado"),
        Salida(2, "Ruta Iglesias de Maipú", "Colegio Ejemplo N° 1 (ficticio)", "Vie 09 oct", "09:30", 28, "1° medio",
            "", false, "Pendiente", 0.66f, "2 de 3 recintos confirmados"),
        Salida(3, "Ruta Campanarios de Adobe", "Colegio Ejemplo N° 2 (ficticio)", "Vie 06 nov", "10:00", 40, "4° básico",
            "", true, "Esperando guía", 0.9f, "Recintos confirmados · falta guía"),
        Salida(4, "Ruta Patrimonio Sur", "Colegio Ejemplo N° 1 (ficticio)", "Mar 15 sep", "10:00", 30, "6° básico",
            "", false, "Realizada", 1f, "Salida realizada")
    )

    // GUARDA UNA SALIDA NUEVA
    fun agregar(
        ruta: String, establecimiento: String, fecha: String, hora: String,
        estudiantes: Int, nivel: String, accesibilidad: String, guia: Boolean
    ) {
        val nuevoId = (salidas.maxOfOrNull { it.id } ?: 0) + 1
        val estado = if (guia) "Esperando guía" else "Pendiente"
        salidas.add(
            Salida(nuevoId, ruta, establecimiento, fecha, hora, estudiantes, nivel, accesibilidad, guia,
                estado, 0.3f, "Esperando confirmación de los recintos")
        )
    }
}