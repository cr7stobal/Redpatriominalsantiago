package com.example.redpatriominalsantiago.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redpatriominalsantiago.database.AppDatabase
import com.example.redpatriominalsantiago.model.Sesion
import com.example.redpatriominalsantiago.model.Usuario
import com.example.redpatriominalsantiago.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IniciarSesionViewModel(application: Application): AndroidViewModel(application) {

    private val repository: UsuarioRepository

    var mail by mutableStateOf("")
    var pass by mutableStateOf("")

    var textoVisible by mutableStateOf(false)
    var mensajeError by mutableStateOf("Credenciales incorrectas")

    // la "_" al principio es para saber que es privada
    private val _loginCorrecto = MutableStateFlow(false)
    val loginCorrecto = _loginCorrecto.asStateFlow()

    init {
        val usuarioDao = AppDatabase.getDataBase(application).usuarioDao()
        repository = UsuarioRepository(usuarioDao)

        // CAMBIO: crea el usuario ficticio del encargado de templo si todavia no existe
        viewModelScope.launch {
            if (repository.usuarioPorMail(Sesion.MAIL_ENCARGADO) == null) {
                repository.usuarioAlmacenar(
                    Usuario(0, "Encargado Santa Clara", Sesion.MAIL_ENCARGADO, Sesion.PASS_ENCARGADO)
                )
                println("CR7: Usuario ficticio del encargado creado")
            }
        }
    }

    fun cambiarMail(nuevoMail: String) {
        mail = nuevoMail
    }
    fun cambiarContrasena(nuevaContrasena: String){
        pass = nuevaContrasena
    }

    //val usuarioCorrecto = Usuario("admin@gmail.com", "123")

    // tipoElegido es la tarjeta que marco el usuario (Turista, Colegio o Encargado)
    fun login(tipoElegido: String, alTerminar: () -> Unit) {

        if (mail == "" || pass == "") {
            println("CR7: No pude ingresar, faltan datos")
            mensajeError = "Ingresa tu correo y contraseña"
            textoVisible = true
            return
        }

        val correo = mail.trim().lowercase()

        viewModelScope.launch {
            textoVisible = false
            try {
                // CAMBIO: primero pregunta al backend
                val respuesta = repository.loginRemoto(correo, pass)
                val usuario = respuesta.body()
                if (respuesta.isSuccessful && usuario != null) {
                    // CAMBIO: el rol lo decide el backend, debe coincidir con la tarjeta elegida
                    val tipoReal = Sesion.tipoDeRol(usuario.rol)
                    if (tipoReal != tipoElegido) {
                        mensajeError = "Esta cuenta es de tipo $tipoReal"
                        textoVisible = true
                        println("CR7: Login rechazado, la cuenta es $tipoReal y eligio $tipoElegido")
                        return@launch
                    }
                    Sesion.tipo = tipoReal
                    Sesion.lugarId = usuario.lugarId ?: 1
                    repository.guardarCopiaLocal(usuario.nombre, correo, pass)
                    entrar(usuario.nombre, alTerminar)
                    println("CR7: Login OK en el backend como $tipoReal")
                } else {
                    mensajeError = "Credenciales incorrectas"
                    textoVisible = true
                    println("CR7: El backend rechazo el login (${respuesta.code()})")
                }
            } catch (e: Exception) {
                // CAMBIO: si no hay conexion con el backend, intenta con la copia de Room
                println("CR7: Sin conexion con el backend, uso Room: ${e.message}")
                loginLocal(correo, tipoElegido, alTerminar)
            }
        }
    }

    // sin backend no se conoce el rol, asi que se usa la tarjeta elegida
    private suspend fun loginLocal(correo: String, tipoElegido: String, alTerminar: () -> Unit) {
        if (tipoElegido == Sesion.ENCARGADO && correo != Sesion.MAIL_ENCARGADO) {
            mensajeError = "Ese correo no es de un encargado de templo"
            textoVisible = true
            return
        }
        try {
            val usuario = repository.usuarioLogin(correo, pass)
            if (usuario != null) {
                Sesion.tipo = tipoElegido
                entrar(usuario.nombre, alTerminar)
                println("CR7: Login OK con Room (sin conexion)")
            } else {
                mensajeError = "Credenciales incorrectas (sin conexión al servidor)"
                textoVisible = true
            }
        } catch (e: Exception) {
            println("CR7: Error al iniciar sesion")
            textoVisible = true
        }
    }

    private fun entrar(nombre: String, alTerminar: () -> Unit) {
        _loginCorrecto.value = true
        Sesion.guardar(getApplication<Application>(), nombre)
        alTerminar()
    }
}