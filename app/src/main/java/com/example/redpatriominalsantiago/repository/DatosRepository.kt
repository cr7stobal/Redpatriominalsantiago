package com.example.redpatriominalsantiago.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.redpatriominalsantiago.model.AvisoRed
import com.example.redpatriominalsantiago.model.Evento
import com.example.redpatriominalsantiago.model.GuiasVoluntarios
import com.example.redpatriominalsantiago.model.RutasGuardadas
import com.example.redpatriominalsantiago.model.SalidasAgendadas
import com.example.redpatriominalsantiago.model.SolicitudesVisita
import com.example.redpatriominalsantiago.model.eventosEjemplo
import com.example.redpatriominalsantiago.model.guiasEjemplo
import com.example.redpatriominalsantiago.model.lugaresEjemplo
import com.example.redpatriominalsantiago.remote.ApiService
import com.example.redpatriominalsantiago.remote.AvisoRequest
import com.example.redpatriominalsantiago.remote.EstadoLugarRequest
import com.example.redpatriominalsantiago.remote.EstadoRequest
import com.example.redpatriominalsantiago.remote.EventoRequest
import com.example.redpatriominalsantiago.remote.RetrofitClient
import com.example.redpatriominalsantiago.remote.RutaRequest
import com.example.redpatriominalsantiago.remote.SalidaRequest
import com.example.redpatriominalsantiago.remote.aModelo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// CONECTA LAS LISTAS QUE USAN LAS PANTALLAS CON EL BACKEND
// 1) al abrir la app carga todo desde el backend
// 2) cada cambio se muestra al tiro en la pantalla y despues se envia al backend
// si el backend no responde, la app sigue funcionando con los datos de ejemplo
object DatosRepository {

    private val api: ApiService = RetrofitClient.api

    // corre en el hilo principal porque las listas de Compose se cambian ahi (Retrofit trabaja en segundo plano solo)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    // true cuando los datos vienen del backend
    var conectado by mutableStateOf(false)
        private set

    // CARGA TODOS LOS DATOS DEL BACKEND
    suspend fun cargarTodo() {
        try {
            reemplazar(lugaresEjemplo, api.lugares().map { it.aModelo() })
            reemplazar(eventosEjemplo, api.eventos().map { it.aModelo() })
            reemplazar(RutasGuardadas.rutas, api.rutas().map { it.aModelo() })
            reemplazar(guiasEjemplo, api.guias().map { it.aModelo() })
            reemplazar(SalidasAgendadas.salidas, api.salidas().map { it.aModelo() })
            reemplazar(SolicitudesVisita.solicitudes, api.solicitudes().map { it.aModelo() })
            reemplazar(GuiasVoluntarios.guias, api.voluntarios().map { it.aModelo() })
            // CAMBIO: el aviso en tiempo real es el mas reciente del backend
            api.avisos().firstOrNull()?.let { AvisoRed.texto = it.texto }
            conectado = true
            println("CR7: Datos cargados desde el backend")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            conectado = false
            println("CR7: Sin conexion con el backend, uso los datos de ejemplo: ${e.message} (${e.cause})")
        }
    }

    // GUARDA UNA RUTA NUEVA (id 0) O EDITA UNA EXISTENTE
    fun guardarRuta(id: Int, nombre: String, paradas: List<Int>, guia: Boolean) {
        RutasGuardadas.guardar(id, nombre, paradas, guia)
        enviar("guardar ruta") {
            val datos = RutaRequest(nombre, paradas, guia)
            if (id == 0) api.crearRuta(datos) else api.actualizarRuta(id, datos)
            reemplazar(RutasGuardadas.rutas, api.rutas().map { it.aModelo() })
        }
    }

    // PUBLICA UN EVENTO DEL ENCARGADO EN SU RECINTO
    fun publicarEvento(evento: Evento, lugarId: Int) {
        eventosEjemplo.add(evento)
        enviar("publicar evento") {
            api.crearEvento(
                EventoRequest(evento.fecha, evento.dia, evento.mes, evento.titulo, evento.hora, evento.distancia, lugarId)
            )
            reemplazar(eventosEjemplo, api.eventos().map { it.aModelo() })
        }
    }

    // AGENDA UNA SALIDA DE COLEGIO (el backend crea tambien la solicitud para el encargado)
    fun agendarSalida(
        ruta: String, establecimiento: String, fecha: String, hora: String,
        estudiantes: Int, nivel: String, accesibilidad: String, guia: Boolean
    ) {
        SalidasAgendadas.agregar(ruta, establecimiento, fecha, hora, estudiantes, nivel, accesibilidad, guia)
        enviar("agendar salida") {
            api.crearSalida(SalidaRequest(ruta, establecimiento, fecha, hora, estudiantes, nivel, accesibilidad, guia))
            reemplazar(SalidasAgendadas.salidas, api.salidas().map { it.aModelo() })
            reemplazar(SolicitudesVisita.solicitudes, api.solicitudes().map { it.aModelo() })
        }
    }

    // EL ENCARGADO ACEPTA O RECHAZA UNA SOLICITUD
    fun cambiarEstadoSolicitud(id: Int, estado: String) {
        SolicitudesVisita.cambiarEstado(id, estado)
        enviar("cambiar estado de solicitud") {
            api.cambiarEstado(id, EstadoRequest(estado))
            reemplazar(SolicitudesVisita.solicitudes, api.solicitudes().map { it.aModelo() })
        }
    }

    // EL ENCARGADO ASIGNA UN GUIA VOLUNTARIO A UNA SOLICITUD ACEPTADA
    fun asignarGuia(idGuia: Int, idSolicitud: Int) {
        GuiasVoluntarios.asignar(idGuia, idSolicitud)
        enviar("asignar guia") {
            api.asignarGuia(idGuia, idSolicitud)
            reemplazar(GuiasVoluntarios.guias, api.voluntarios().map { it.aModelo() })
        }
    }

    // CAMBIO: EL ENCARGADO CAMBIA EL ESTADO DE SU RECINTO (Abierto, Cerrado o En celebración)
    fun cambiarEstadoRecinto(lugarId: Int, estado: String) {
        val posicion = lugaresEjemplo.indexOfFirst { it.id == lugarId }
        if (posicion != -1) {
            lugaresEjemplo[posicion] = lugaresEjemplo[posicion].copy(abierto = estado != "Cerrado", estado = estado)
        }
        enviar("cambiar estado del recinto") {
            api.cambiarEstadoLugar(lugarId, EstadoLugarRequest(estado))
            reemplazar(lugaresEjemplo, api.lugares().map { it.aModelo() })
        }
    }

    // CAMBIO: EL ENCARGADO PUBLICA UN AVISO QUE SE VE ARRIBA DE LA AGENDA
    fun publicarAviso(texto: String, lugarId: Int) {
        AvisoRed.texto = texto
        enviar("publicar aviso") {
            api.crearAviso(AvisoRequest(texto, lugarId))
            api.avisos().firstOrNull()?.let { AvisoRed.texto = it.texto }
        }
    }

    // ENVIA UN CAMBIO AL BACKEND SIN BLOQUEAR LA PANTALLA
    private fun enviar(accion: String, peticion: suspend () -> Unit) {
        scope.launch {
            // CAMBIO: si al abrir la app no habia backend, vuelve a intentar conectarse antes de enviar
            if (!conectado) cargarTodo()
            if (!conectado) {
                println("CR7: Sin conexion, '$accion' quedo solo en el telefono")
                return@launch
            }
            try {
                peticion()
                println("CR7: '$accion' enviado al backend")
            } catch (e: Exception) {
                println("CR7: No se pudo enviar '$accion' al backend: ${e.message}")
            }
        }
    }

    // CAMBIA EL CONTENIDO DE UNA LISTA, LAS PANTALLAS SE ACTUALIZAN SOLAS
    private fun <T> reemplazar(lista: SnapshotStateList<T>, nuevos: List<T>) {
        lista.clear()
        lista.addAll(nuevos)
    }
}
