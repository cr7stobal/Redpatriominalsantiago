package com.example.redpatriominalsantiago.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.redpatriominalsantiago.model.Salida
import com.example.redpatriominalsantiago.model.SalidasAgendadas
import com.example.redpatriominalsantiago.navigation.Routes
import com.example.redpatriominalsantiago.ui.theme.BordeSuave
import com.example.redpatriominalsantiago.ui.theme.Burdeo
import com.example.redpatriominalsantiago.ui.theme.Crema
import com.example.redpatriominalsantiago.ui.theme.Dorado
import com.example.redpatriominalsantiago.ui.theme.Fondo
import com.example.redpatriominalsantiago.ui.theme.RosaSeleccion

@Composable
fun PantallaSalidas(navController: NavController) {
    // pestana elegida: 0 proximas, 1 historial
    var pestana by remember { mutableStateOf(0) }
    var salidaVista by remember { mutableStateOf<Salida?>(null) }

    val proximas = SalidasAgendadas.salidas.filter { it.estado != "Realizada" }
    val historial = SalidasAgendadas.salidas.filter { it.estado == "Realizada" }
    val lista = if (pestana == 0) proximas else historial

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // TITULO Y CAMPANA
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text(text = "Mis salidas pedagógicas", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Icon(imageVector = Icons.Filled.Notifications, contentDescription = null)
            }

            // Pestanas Proximas E Historial
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .border(1.dp, Dorado, RoundedCornerShape(50))
            ) {
                listOf("Próximas (${proximas.size})", "Historial").forEachIndexed { i, nombre ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .background(if (pestana == i) Crema else Color.White)
                            .clickable { pestana = i }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            text = nombre,
                            fontWeight = if (pestana == i) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // lista que se puede deslizar
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (lista.isEmpty()) {
                    Text(text = "No hay salidas en esta lista", color = Color.Gray)
                }
                lista.forEach { salida ->
                    TarjetaSalida(salida) {
                        println("CR7: Ver detalle presionado: ${salida.ruta}")
                        salidaVista = salida
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                // espacio para que el boton flotante no tape la ultima tarjeta
                Spacer(modifier = Modifier.height(64.dp))
            }

            BarraInferior(Routes.SALIDAS, navController)
        }

        // BOTON FLOTANTE NUEVA SALIDA
        ExtendedFloatingActionButton(
            onClick = {
                println("CR7: Boton Nueva salida presionado")
                navController.navigate(Routes.AGENDAR_VISITA)
            },
            containerColor = RosaSeleccion,
            contentColor = Burdeo,
            icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = null) },
            text = { Text("Nueva salida", fontWeight = FontWeight.Bold) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 96.dp)
        )
    }

    // ventana con el detalle de la salida
    val salida = salidaVista
    if (salida != null) {
        AlertDialog(
            onDismissRequest = { salidaVista = null },
            title = { Text(salida.ruta) },
            text = {
                Column {
                    Text("Estado: ${salida.estado}", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Establecimiento: ${salida.establecimiento}")
                    Text("Fecha: ${salida.fecha} · ${salida.hora}")
                    Text("Grupo: ${salida.estudiantes} estudiantes · ${salida.nivel}")
                    Text("Guía voluntario: ${if (salida.guia) "Solicitado" else "No solicitado"}")
                    if (salida.accesibilidad != "") {
                        Text("Accesibilidad: ${salida.accesibilidad}")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(salida.detalle, color = Color.Gray)
                }
            },
            confirmButton = {
                TextButton(onClick = { salidaVista = null }) { Text("Cerrar", color = Burdeo) }
            }
        )
    }
}

// COLORES DEL ESTADO: PRIMERO EL FONDO DE LA ETIQUETA Y LUEGO EL COLOR DEL TEXTO Y LA BARRA
private fun coloresEstado(estado: String): Pair<Color, Color> {
    return when (estado) {
        "Confirmada" -> Pair(Color(0xFFDDF0DF), Color(0xFF2E7D32))
        "Pendiente" -> Pair(Color(0xFFFFF1C9), Color(0xFF9A7B00))
        "Esperando guía" -> Pair(Color(0xFFFCE3C8), Color(0xFFB86E00))
        else -> Pair(Color(0xFFE6E6E6), Color.DarkGray)
    }
}

@Composable
private fun TarjetaSalida(salida: Salida, alVerDetalle: () -> Unit) {
    val (fondoEtiqueta, colorEstado) = coloresEstado(salida.estado)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, BordeSuave, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        // nombre de la ruta y etiqueta de estado
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = salida.ruta, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(fondoEtiqueta)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = salida.estado, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colorEstado)
            }
        }
        Text(text = "${salida.fecha} · ${salida.hora}", fontSize = 13.sp, color = Color.Gray)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Group,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = " ${salida.estudiantes} estudiantes · ${salida.nivel}",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }

        // BARRA DE AVANCE
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { salida.progreso },
            color = colorEstado,
            trackColor = Color(0xFFEFE6E6),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )

        // detalle del avance y boton ver detalle
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (salida.estado == "Confirmada") Icons.Filled.Check else Icons.Filled.AccessTime,
                contentDescription = null,
                tint = colorEstado,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = " ${salida.detalle}",
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Ver detalle",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Burdeo,
                modifier = Modifier.clickable { alVerDetalle() }
            )
        }
    }
}