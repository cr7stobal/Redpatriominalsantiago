package com.example.redpatriominalsantiago.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// CADA FUNCION ES UN ENDPOINT DEL BACKEND, RETROFIT ARMA LA PETICION HTTP
interface ApiService {

    // usuarios
    @POST("usuarios/login")
    suspend fun login(@Body datos: LoginRequest): Response<UsuarioResponse>

    @POST("usuarios/registro")
    suspend fun registro(@Body datos: RegistroRequest): Response<UsuarioResponse>

    // lugares y eventos
    @GET("lugares")
    suspend fun lugares(): List<LugarResponse>

    // CAMBIO: el encargado cambia el estado de su recinto
    @PATCH("lugares/{id}/estado")
    suspend fun cambiarEstadoLugar(@Path("id") id: Int, @Body datos: EstadoLugarRequest): LugarResponse

    // CAMBIO: avisos en tiempo real (el primero es el mas reciente)
    @GET("avisos")
    suspend fun avisos(): List<AvisoResponse>

    @POST("avisos")
    suspend fun crearAviso(@Body datos: AvisoRequest): AvisoResponse

    @GET("eventos")
    suspend fun eventos(): List<EventoResponse>

    @POST("eventos")
    suspend fun crearEvento(@Body datos: EventoRequest): EventoResponse

    // rutas
    @GET("rutas")
    suspend fun rutas(): List<RutaResponse>

    @POST("rutas")
    suspend fun crearRuta(@Body datos: RutaRequest): RutaResponse

    @PUT("rutas/{id}")
    suspend fun actualizarRuta(@Path("id") id: Int, @Body datos: RutaRequest): RutaResponse

    // guias del qr
    @GET("guias")
    suspend fun guias(): List<GuiaResponse>

    // salidas de colegios
    @GET("salidas")
    suspend fun salidas(): List<SalidaResponse>

    @POST("salidas")
    suspend fun crearSalida(@Body datos: SalidaRequest): SalidaResponse

    // solicitudes de visita que revisa el encargado
    @GET("solicitudes")
    suspend fun solicitudes(): List<SolicitudResponse>

    @PATCH("solicitudes/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Int, @Body datos: EstadoRequest): SolicitudResponse

    // guias voluntarios
    @GET("voluntarios")
    suspend fun voluntarios(): List<VoluntarioResponse>

    @POST("voluntarios/{id}/asignar/{solicitudId}")
    suspend fun asignarGuia(@Path("id") id: Int, @Path("solicitudId") solicitudId: Int): VoluntarioResponse
}
