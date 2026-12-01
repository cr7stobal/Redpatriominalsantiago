package com.example.redpatriominalsantiago.view

import com.example.redpatriominalsantiago.repository.DatosRepository
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.redpatriominalsantiago.model.Lugar
import com.example.redpatriominalsantiago.model.Sesion
import com.example.redpatriominalsantiago.model.SolicitudesVisita
import com.example.redpatriominalsantiago.model.lugaresEjemplo
import com.example.redpatriominalsantiago.navigation.Routes
import com.example.redpatriominalsantiago.ui.theme.BordeSuave
import com.example.redpatriominalsantiago.ui.theme.Burdeo
import com.example.redpatriominalsantiago.ui.theme.Crema
import com.example.redpatriominalsantiago.ui.theme.Dorado
import com.example.redpatriominalsantiago.ui.theme.Fondo
import com.example.redpatriominalsantiago.ui.theme.RosaSeleccion

@Composable
fun PantallaPanel(navController: NavController) {
    val context = LocalContext.current
    // CAMBIO: el recinto del encargado viene del backend al iniciar sesion (Sesion.lugarId)
    val recinto = lugaresEjemplo.find { it.id == Sesion.lugarId } ?: lugaresEjemplo[0]
    var mostrarHorarios by remember { mutableStateOf(false) }
    val pendientes = SolicitudesVisita.solicitudes.filter { it.estado == "Pendiente" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .statusBarsPadding()
    ) {
        // TITULO Y CAMPANA
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(text = "Mi recinto", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Icon(imageVector = Icons.Filled.Notifications, contentDescription = null)
        }

        // contenido que se puede deslizar
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Tarjeta Del Recinto
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Burdeo)
                    .padding(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Dorado)
                ) {
                    Icon(imageVector = Icons.Filled.Church, contentDescription = null, tint = Color.White)
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(text = recinto.nombre, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(text = "Nodo de red · ${recinto.comuna}", fontSize = 12.sp, color = Crema)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // ESTADO ACTUAL DEL RECINTO
            Text(text = "Estado actual", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(text = "Visible en toda la red", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EstadoRecinto(recinto, "Abierto", Icons.Filled.Check, Modifier.weight(1f))
                EstadoRecinto(recinto, "Cerrado", Icons.Filled.Lock, Modifier.weight(1f))
                EstadoRecinto(recinto, "En celebración", Icons.Filled.MusicNote, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))

            // bloque especial de apertura
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Crema)
                    .padding(12.dp)
            ) {
                Icon(imageVector = Icons.Filled.AccessTime, contentDescription = null, tint = Burdeo)
                Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(text = "Bloque especial de apertura", fontWeight = FontWeight.Bold)
                    Text(
                        text = "Hoy · 16:00 a 18:00 (templo normalmente cerrado)",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Icon(imageVector = Icons.Filled.Edit, contentDescription = null, tint = Burdeo)
            }
            Spacer(modifier = Modifier.height(16.dp))

            // ACCIONES RAPIDAS
            Text(text = "Acciones rápidas", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccionRapida(Icons.Filled.CalendarMonth, "Publicar evento", Modifier.weight(1f)) {
                    println("CR7: Accion Publicar evento presionada")
                    navController.navigate(Routes.publicarDe(0))
                }
                AccionRapida(Icons.Filled.Campaign, "Levantar aviso", Modifier.weight(1f)) {
                    println("CR7: Accion Levantar aviso presionada")
                    navController.navigate(Routes.publicarDe(1))
                }
                AccionRapida(Icons.Filled.AccessTime, "Horarios", Modifier.weight(1f)) {
                    println("CR7: Accion Horarios presionada")
                    mostrarHorarios = true
                }
                AccionRapida(Icons.Filled.Group, "Guías", Modifier.weight(1f)) {
                    println("CR7: Accion Guias presionada")
                    navController.navigate(Routes.GUIAS)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Solicitudes De Visita Pendientes
            Text(
                text = "Solicitudes de visita (${pendientes.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            if (pendientes.isEmpty()) {
                Text(text = "No hay solicitudes pendientes", color = Color.Gray)
            }
            pendientes.forEach { sol ->
                Column(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.dp, BordeSuave, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Crema)
                        ) {
                            Text(
                                text = "C${sol.id}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Burdeo
                            )
                        }
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                text = "${sol.colegio} · ${sol.estudiantes} estudiantes",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${sol.fecha} · ${sol.hora} · ${sol.ruta}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                println("CR7: Solicitud rechazada: ${sol.colegio}")
                                DatosRepository.cambiarEstadoSolicitud(sol.id, "Rechazada")
                                Toast.makeText(context, "Visita rechazada", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Burdeo),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Rechazar")
                        }
                        Button(
                            onClick = {
                                println("CR7: Solicitud aceptada: ${sol.colegio}")
                                DatosRepository.cambiarEstadoSolicitud(sol.id, "Aceptada")
                                Toast.makeText(context, "Visita aceptada", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Burdeo, contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Aceptar")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        BarraInferior(Routes.PANEL, navController)
    }

    // ventana con los horarios del recinto
    if (mostrarHorarios) {
        AlertDialog(
            onDismissRequest = { mostrarHorarios = false },
            title = { Text("Horarios") },
            text = {
                Column {
                    recinto.horarios.forEach {
                        Text(text = it, modifier = Modifier.padding(bottom = 8.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarHorarios = false }) { Text("Cerrar", color = Burdeo) }
            }
        )
    }
}

// OPCION PARA ELEGIR EL ESTADO DEL RECINTO
@Composable
private fun EstadoRecinto(recinto: Lugar, texto: String, icono: ImageVector, modifier: Modifier) {
    val elegido = recinto.estado == texto
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (elegido) Color(0xFFDDF0DF) else Color.White)
            .border(
                if (elegido) 2.dp else 1.dp,
                if (elegido) Color(0xFF2E7D32) else BordeSuave,
                RoundedCornerShape(16.dp)
            )
            .clickable {
                println("CR7: Estado del recinto cambiado a: $texto")
                // CAMBIO: se ve al tiro y se guarda en el backend
                DatosRepository.cambiarEstadoRecinto(recinto.id, texto)
            }
            .padding(vertical = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (elegido) Color(0xFF2E7D32) else RosaSeleccion)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = if (elegido) Color.White else Burdeo,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = texto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

// boton redondo con icono y nombre
@Composable
private fun AccionRapida(icono: ImageVector, texto: String, modifier: Modifier, alTocar: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable { alTocar() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(RosaSeleccion)
        ) {
            Icon(imageVector = icono, contentDescription = null, tint = Burdeo)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = texto, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}