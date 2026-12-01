package com.example.redpatriominalsantiago.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// CAMBIO: el estado del recinto ahora esta en Lugar.estado y se guarda en el backend

// texto del aviso en tiempo real que se ve en la agenda (se carga del backend)
object AvisoRed {
    var texto by mutableStateOf("Capilla San Rafael abrirá hoy en horario especial de 15:00 a 17:00.")
}

data class Solicitud(
    val id: Int,
    val colegio: String,
    val estudiantes: Int,
    val fecha: String,
    val hora: String,
    val ruta: String,
    val estado: String
)

object SolicitudesVisita {
    // estados: Pendiente, Aceptada (falta guia), Con guía y Rechazada
    val solicitudes = mutableStateListOf(
        Solicitud(1, "Colegio Ejemplo N° 1", 32, "Jue 08 oct", "10:30", "Ruta Patrimonio Sur", "Pendiente"),
        Solicitud(2, "Colegio Ejemplo N° 1", 28, "Vie 09 oct", "09:30", "Ruta Iglesias de Maipú", "Pendiente"),
        Solicitud(3, "Colegio Ejemplo N° 2", 40, "Vie 06 nov", "10:00", "Ruta Campanarios de Adobe", "Aceptada")
    )

    // CAMBIA EL ESTADO DE UNA SOLICITUD
    fun cambiarEstado(id: Int, estado: String) {
        val posicion = solicitudes.indexOfFirst { it.id == id }
        if (posicion != -1) solicitudes[posicion] = solicitudes[posicion].copy(estado = estado)
    }
}

data class GuiaVoluntario(
    val id: Int,
    val codigo: String,
    val nombre: String,
    val detalle: String,
    val estado: String
)

object GuiasVoluntarios {
    val guias = mutableStateListOf(
        GuiaVoluntario(1, "G7", "Guía voluntario #07", "Sáb y dom · mañana", "Disponible"),
        GuiaVoluntario(2, "G3", "Guía voluntario #03", "Asignado: jue 08 oct", "Asignado"),
        GuiaVoluntario(3, "G12", "Guía voluntario #12", "Fines de semana · tarde", "Disponible"),
        GuiaVoluntario(4, "G5", "Guía voluntario #05", "Sin disponibilidad este mes", "No disponible")
    )

    // ASIGNA UN GUIA A UNA SOLICITUD
    fun asignar(idGuia: Int, idSolicitud: Int) {
        val posicion = guias.indexOfFirst { it.id == idGuia }
        val solicitud = SolicitudesVisita.solicitudes.find { it.id == idSolicitud }
        if (posicion != -1 && solicitud != null) {
            guias[posicion] = guias[posicion].copy(
                estado = "Asignado",
                detalle = "Asignado: ${solicitud.fecha.lowercase()}"
            )
            SolicitudesVisita.cambiarEstado(idSolicitud, "Con guía")
        }
    }
}