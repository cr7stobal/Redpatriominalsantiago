package com.example.redpatriominalsantiago.repository

import com.example.redpatriominalsantiago.dao.UsuarioDao
import com.example.redpatriominalsantiago.model.Usuario
import com.example.redpatriominalsantiago.remote.ApiError
import com.example.redpatriominalsantiago.remote.ApiService
import com.example.redpatriominalsantiago.remote.LoginRequest
import com.example.redpatriominalsantiago.remote.RegistroRequest
import com.example.redpatriominalsantiago.remote.RetrofitClient
import com.example.redpatriominalsantiago.remote.UsuarioResponse
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

// CAMBIO: ahora el repositorio usa dos fuentes de datos, Room (local) y el backend (Retrofit)
class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val api: ApiService = RetrofitClient.api
) {
    val usuarios: Flow<List<Usuario>> = usuarioDao.usuarioListar()

    suspend fun usuarioAlmacenar(usuario: Usuario){
        usuarioDao.usuarioAlmacenar(usuario)
    }

    suspend fun usuarioEliminar(usuario: Usuario) {
        usuarioDao.usuarioEliminar(usuario)
    }

    suspend fun usuarioActualizaar(usuario: Usuario) {
        usuarioDao.usuarioActualizar(usuario)
    }

    suspend fun usuarioLogin(mail: String, pass: String): Usuario? {
        return usuarioDao.usuarioLogin(mail, pass)
    }

    suspend fun usuarioObtenerInfo(id: Int): Usuario? {
        return usuarioDao.usuarioObtenerInfo(id)
    }
    suspend fun usuarioPorMail(mail: String): Usuario? {
        return usuarioDao.usuarioPorMail(mail)
    }

    // LOGIN EN EL BACKEND: 200 si esta bien, 401 si el correo o la clave estan mal
    suspend fun loginRemoto(mail: String, pass: String): Response<UsuarioResponse> {
        return api.login(LoginRequest(mail, pass))
    }

    // REGISTRO EN EL BACKEND: 201 creado, 409 correo repetido, 400 datos invalidos
    suspend fun registroRemoto(nombre: String, mail: String, pass: String, rol: String): Response<UsuarioResponse> {
        return api.registro(RegistroRequest(nombre, mail, pass, rol))
    }

    // GUARDA UNA COPIA DEL USUARIO EN ROOM PARA PODER ENTRAR SIN INTERNET
    suspend fun guardarCopiaLocal(nombre: String, mail: String, pass: String) {
        val existente = usuarioDao.usuarioPorMail(mail)
        if (existente == null) {
            usuarioDao.usuarioAlmacenar(Usuario(0, nombre, mail, pass))
        } else {
            usuarioDao.usuarioActualizar(existente.copy(nombre = nombre, pass = pass))
        }
    }

    // LEE EL MENSAJE DE ERROR QUE MANDA EL BACKEND (ApiError)
    fun mensajeDeError(respuesta: Response<*>): String {
        return try {
            val error = Gson().fromJson(respuesta.errorBody()?.string(), ApiError::class.java)
            error.errors?.firstOrNull()?.substringAfter(": ") ?: error.message ?: "Error ${respuesta.code()}"
        } catch (e: Exception) {
            "Error ${respuesta.code()}"
        }
    }
}
