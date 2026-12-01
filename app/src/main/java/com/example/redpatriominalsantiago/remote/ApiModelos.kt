package com.example.redpatriominalsantiago.remote

import com.example.redpatriominalsantiago.model.Evento
import com.example.redpatriominalsantiago.model.Guia
import com.example.redpatriominalsantiago.model.GuiaVoluntario
import com.example.redpatriominalsantiago.model.Lugar
import com.example.redpatriominalsantiago.model.Ruta
import com.example.redpatriominalsantiago.model.Salida
import com.example.redpatriominalsantiago.model.Solicitud

// LO QUE SE ENVIA AL BACKEND (REQUEST) Y LO QUE RESPONDE (RESPONSE)
// los nombres de los campos son iguales a los del JSON del backend

data class LoginRequest(val mail: String, val pass: String)

// CAMBIO: rol es TURISTA o COLEGIO (los encargados no se registran solos)
data class RegistroRequest(val nombre: String, val mail: String, val pass: String, val rol: String)

// CAMBIO: el backend dice el rol del usuario y, si es encargado, el id de su recinto
data class UsuarioResponse(val id: Int, val nombre: String, val mail: String, val rol: String?, val lugarId: Int?)

data class LugarResponse(
    val id: Int,
    val nombre: String,
    val comuna: String,
    val direccion: String?,
    val abierto: Boolean,
    val estado: String?,
    val resumenHorario: String?,
    val historia: String?,
    val anio: String?,
    val estilo: String?,
    val horarios: List<String>?,
    val guias: List<String>?
)

data class EventoRequest(
    val fecha: String,
    val dia: String,
    val mes: String,
    val titulo: String,
    val hora: String,
    val distancia: String,
    val lugarId: Int
)

data class EventoResponse(
    val id: Int,
    val fecha: String,
    val dia: String?,
    val mes: String?,
    val titulo: String,
    val lugar: String,
    val lugarId: Int,
    val hora: String?,
    val distancia: String?
)

data class RutaRequest(val nombre: String, val paradas: List<Int>, val guia: Boolean)

data class RutaResponse(val id: Int, val nombre: String, val paradas: List<Int>, val guia: Boolean)

data class GuiaResponse(
    val id: Int,
    val codigo: String,
    val nombre: String,
    val funcion: String?,
    val rango: String?,
    val recinto: String?
)

data class SalidaRequest(
    val ruta: String,
    val establecimiento: String,
    val fecha: String,
    val hora: String,
    val estudiantes: Int,
    val nivel: String,
    val accesibilidad: String,
    val guia: Boolean
)

data class SalidaResponse(
    val id: Int,
    val ruta: String,
    val establecimiento: String,
    val fecha: String,
    val hora: String?,
    val estudiantes: Int,
    val nivel: String?,
    val accesibilidad: String?,
    val guia: Boolean,
    val estado: String,
    val progreso: Double,
    val detalle: String?
)

data class SolicitudResponse(
    val id: Int,
    val colegio: String,
    val estudiantes: Int,
    val fecha: String,
    val hora: String?,
    val ruta: String,
    val estado: String
)

data class EstadoRequest(val estado: String)

// CAMBIO: estado del recinto que elige el encargado (Abierto, Cerrado o En celebración)
data class EstadoLugarRequest(val estado: String)

// CAMBIO: aviso en tiempo real que se ve arriba de la agenda
data class AvisoRequest(val texto: String, val lugarId: Int)

data class AvisoResponse(val id: Int, val texto: String, val lugar: String, val lugarId: Int, val fecha: String?)

data class VoluntarioResponse(
    val id: Int,
    val codigo: String,
    val nombre: String,
    val detalle: String?,
    val estado: String
)

// el backend responde los errores con este formato (ApiError)
data class ApiError(val status: Int, val message: String?, val errors: List<String>?)

// CONVIERTE LO QUE LLEGA DEL BACKEND A LOS MODELOS QUE USAN LAS PANTALLAS
fun LugarResponse.aModelo() = Lugar(
    id, nombre, comuna, direccion ?: "", abierto, resumenHorario ?: "", historia ?: "",
    anio ?: "", estilo ?: "", horarios ?: emptyList(), guias ?: emptyList(),
    estado ?: if (abierto) "Abierto" else "Cerrado"
)

fun EventoResponse.aModelo() = Evento(fecha, dia ?: "", mes ?: "", titulo, lugar, hora ?: "", distancia ?: "")

fun RutaResponse.aModelo() = Ruta(id, nombre, paradas, guia)

fun GuiaResponse.aModelo() = Guia(codigo, nombre, funcion ?: "", rango ?: "", recinto ?: "")

fun SalidaResponse.aModelo() = Salida(
    id, ruta, establecimiento, fecha, hora ?: "", estudiantes, nivel ?: "", accesibilidad ?: "",
    guia, estado, progreso.toFloat(), detalle ?: ""
)

fun SolicitudResponse.aModelo() = Solicitud(id, colegio, estudiantes, fecha, hora ?: "", ruta, estado)

fun VoluntarioResponse.aModelo() = GuiaVoluntario(id, codigo, nombre, detalle ?: "", estado)
