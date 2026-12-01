package com.example.redpatriominalsantiago.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.redpatriominalsantiago.model.Sesion
import com.example.redpatriominalsantiago.navigation.Routes
import com.example.redpatriominalsantiago.ui.theme.Burdeo
import com.example.redpatriominalsantiago.ui.theme.RosaSeleccion

@Composable
fun BarraInferior(seleccionado: String, navController: NavController) {
    // cambia de pantalla
    val irA = { ruta: String ->
        navController.navigate(ruta) {
            // CAMBIO: el encargado vuelve al Panel, los demas al Mapa
            popUpTo(if (Sesion.tipo == Sesion.ENCARGADO) Routes.PANEL else Routes.MAPA)
            launchSingleTop = true
        }
    }

    val colores = NavigationBarItemDefaults.colors(
        indicatorColor = RosaSeleccion,
        selectedIconColor = Burdeo,
        selectedTextColor = Burdeo
    )

    // Botones De La Barra De Abajo
    NavigationBar(containerColor = Color.White) {
        // CAMBIO: el encargado tiene su propia barra: Panel, Eventos, Guias y Perfil
        if (Sesion.tipo == Sesion.ENCARGADO) {
            NavigationBarItem(
                selected = seleccionado == Routes.PANEL,
                onClick = { irA(Routes.PANEL) },
                icon = { Icon(Icons.Filled.Dashboard, contentDescription = null) },
                label = { Text("Panel") },
                colors = colores
            )
            NavigationBarItem(
                selected = seleccionado == Routes.AGENDA,
                onClick = { irA(Routes.AGENDA) },
                icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                label = { Text("Eventos") },
                colors = colores
            )
            NavigationBarItem(
                selected = seleccionado == Routes.GUIAS,
                onClick = { irA(Routes.GUIAS) },
                icon = { Icon(Icons.Filled.Group, contentDescription = null) },
                label = { Text("Guías") },
                colors = colores
            )
            NavigationBarItem(
                selected = seleccionado == Routes.PERFIL,
                onClick = { irA(Routes.PERFIL) },
                icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                label = { Text("Perfil") },
                colors = colores
            )
        } else {
            NavigationBarItem(
                selected = seleccionado == Routes.MAPA,
                onClick = { irA(Routes.MAPA) },
                icon = { Icon(Icons.Filled.Map, contentDescription = null) },
                label = { Text("Mapa") },
                colors = colores
            )
            // si es colegio, el boton Agenda se cambia por Salidas
            if (Sesion.tipo == Sesion.COLEGIO) {
                NavigationBarItem(
                    selected = seleccionado == Routes.SALIDAS,
                    onClick = { irA(Routes.SALIDAS) },
                    icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                    label = { Text("Salidas") },
                    colors = colores
                )
            } else {
                NavigationBarItem(
                    selected = seleccionado == Routes.AGENDA,
                    onClick = { irA(Routes.AGENDA) },
                    icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                    label = { Text("Agenda") },
                    colors = colores
                )
            }
            // el colegio no ve el boton Rutas porque no crea rutas
            if (Sesion.tipo != Sesion.COLEGIO) {
                NavigationBarItem(
                    selected = seleccionado == Routes.RUTAS,
                    onClick = { irA(Routes.RUTAS) },
                    icon = { Icon(Icons.Filled.Route, contentDescription = null) },
                    label = { Text("Rutas") },
                    colors = colores
                )
            }
            NavigationBarItem(
                selected = seleccionado == Routes.PERFIL,
                onClick = { irA(Routes.PERFIL) },
                icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                label = { Text("Perfil") },
                colors = colores
            )
        }
    }
}