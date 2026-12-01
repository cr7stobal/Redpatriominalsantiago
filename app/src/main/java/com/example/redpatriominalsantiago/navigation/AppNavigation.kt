package com.example.redpatriominalsantiago.navigation

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.example.redpatriominalsantiago.repository.DatosRepository
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.redpatriominalsantiago.model.Sesion
import com.example.redpatriominalsantiago.view.PantallaAgenda
import com.example.redpatriominalsantiago.view.PantallaAgendarVisita
import com.example.redpatriominalsantiago.view.PantallaBuscar
import com.example.redpatriominalsantiago.view.PantallaDetalle
import com.example.redpatriominalsantiago.view.PantallaGps
import com.example.redpatriominalsantiago.view.PantallaGuias
import com.example.redpatriominalsantiago.view.PantallaIniciarSesion
import com.example.redpatriominalsantiago.view.PantallaMapa
import com.example.redpatriominalsantiago.view.PantallaPanel
import com.example.redpatriominalsantiago.view.PantallaPerfil
import com.example.redpatriominalsantiago.view.PantallaPrincipal
import com.example.redpatriominalsantiago.view.PantallaPublicar
import com.example.redpatriominalsantiago.view.PantallaRegistro
import com.example.redpatriominalsantiago.view.PantallaRuta
import com.example.redpatriominalsantiago.view.PantallaRutas
import com.example.redpatriominalsantiago.view.PantallaSalidas

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // CAMBIO: desde Android 17 hay que pedir permiso para conectarse a la red local,
    // porque el backend corre en el computador (10.0.2.2)
    val contexto = LocalContext.current
    var redLista by remember { mutableStateOf(false) }
    val pedirPermisoRed = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        println("CR7: Permiso de red local concedido: $concedido")
        redLista = true
    }
    LaunchedEffect(Unit) {
        val permiso = "android.permission.ACCESS_LOCAL_NETWORK"
        if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(contexto, permiso) != PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermisoRed.launch(permiso)
        } else {
            redLista = true
        }
    }

    // CAMBIO: con el permiso listo trae los datos del backend (si no responde, quedan los de ejemplo)
    LaunchedEffect(redLista) {
        if (redLista) DatosRepository.cargarTodo()
    }

    val context = LocalContext.current
    // decide con que pantalla abre la app
    val inicio = remember {
        Sesion.cargar(context)
        // CAMBIO: el encargado abre en su Panel, los demas en el Mapa
        if (!Sesion.iniciada) Routes.PRESENTACION
        else if (Sesion.tipo == Sesion.ENCARGADO) Routes.PANEL
        else Routes.MAPA
    }

    NavHost(
        navController = navController,
        startDestination = inicio
    ){
        composable(Routes.PRESENTACION) { PantallaPrincipal(navController) }
        composable(Routes.LOGIN) { PantallaIniciarSesion(navController = navController) }
        composable(Routes.REGISTER) { PantallaRegistro(navController) }
        composable(Routes.GPS) { PantallaGps(navController) }
        composable(Routes.MAPA) { PantallaMapa(navController) }
        composable(Routes.AGENDA) { PantallaAgenda(navController) }
        composable(Routes.BUSCAR) { PantallaBuscar(navController) }
        // RECIBE EL ID DEL LUGAR A MOSTRAR
        composable(
            route = Routes.DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt("id") ?: 1
            PantallaDetalle(navController, id)
        }
        composable(Routes.RUTAS) { PantallaRutas(navController) }
        // Recibe El Id De La Ruta A Editar
        composable(
            route = Routes.RUTA,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt("id") ?: 0
            PantallaRuta(navController, id)
        }
        composable(Routes.PERFIL) { PantallaPerfil(navController) }
        // pantallas del flujo colegio
        composable(Routes.SALIDAS) { PantallaSalidas(navController) }
        composable(Routes.AGENDAR_VISITA) { PantallaAgendarVisita(navController) }
        // CAMBIO: pantallas nuevas del flujo encargado de templo
        composable(Routes.PANEL) { PantallaPanel(navController) }
        composable(Routes.GUIAS) { PantallaGuias(navController) }
        // RECIBE SI SE PUBLICA UN EVENTO (0) O UN AVISO (1)
        composable(
            route = Routes.PUBLICAR,
            arguments = listOf(navArgument("tipo") { type = NavType.IntType })
        ) { entrada ->
            val tipo = entrada.arguments?.getInt("tipo") ?: 0
            PantallaPublicar(navController, tipo)
        }
    }
}