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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.redpatriominalsantiago.model.GuiasVoluntarios
import com.example.redpatriominalsantiago.model.Solicitud
import com.example.redpatriominalsantiago.model.SolicitudesVisita
import com.example.redpatriominalsantiago.navigation.Routes
import com.example.redpatriominalsantiago.ui.theme.BordeSuave
import com.example.redpatriominalsantiago.ui.theme.Burdeo
import com.example.redpatriominalsantiago.ui.theme.Crema
import com.example.redpatriominalsantiago.ui.theme.Fondo

@Composable
fun PantallaGuias(navController: NavController) {
    val context = LocalContext.current
    var solicitudElegida by remember { mutableStateOf<Solicitud?>(null) }

    val guias = GuiasVoluntarios.guias
    // visitas aceptadas que todavia no tienen guia
    val porAsignar = SolicitudesVisita.solicitudes.filter { it.estado == "Aceptada" }
    val disponibles = guias.count { it.estado == "Disponible" }
    val asignados = guias.count { it.estado == "Asignado" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .statusBarsPadding()
    ) {
        // TITULO Y BUSCADOR
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(text = "Guías voluntarios", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Icon(imageVector = Icons.Filled.Search, contentDescription = null)
        }

        // contenido que se puede deslizar
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Resumen De Guias Y Visitas
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DatoCard("$disponibles", "disponibles", Modifier.weight(1f))
                DatoCard("$asignados", "asignados", Modifier.weight(1f))
                DatoCard("${porAsignar.size}", "visitas sin guía", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))

            // VISITAS POR ASIGNAR
            Text(text = "Visitas por asignar", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            if (porAsignar.isEmpty()) {
                Text(text = "No hay visitas por asignar", color = Color.Gray)
            }
            porAsignar.forEach { sol ->
                Column(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFF1C9))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Group, contentDescription = null, tint = Burdeo)
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                text = "${sol.colegio} · ${sol.estudiantes} estudiantes",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${sol.fecha} · ${sol.ruta}",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            println("CR7: Boton Asignar guia presionado: ${sol.colegio}")
                            solicitudElegida = sol
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Burdeo, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Asignar guía")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // EQUIPO DE GUIAS
            Text(text = "Equipo de guías", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, BordeSuave, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                guias.forEachIndexed { i, guia ->
                    val (fondoEtiqueta, colorEtiqueta) = coloresGuia(guia.estado)
                    if (i > 0) {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(BordeSuave)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(Crema)
                        ) {
                            Text(
                                text = guia.codigo,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Burdeo
                            )
                        }
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(text = guia.nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = guia.detalle, fontSize = 12.sp, color = Color.Gray)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(fondoEtiqueta)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = guia.estado,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorEtiqueta
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Datos de guías anonimizados según Leyes 19.628 y 21.719.",
                fontSize = 11.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        BarraInferior(Routes.GUIAS, navController)
    }

    // ventana para elegir el guia de la visita
    val solicitud = solicitudElegida
    if (solicitud != null) {
        val libres = guias.filter { it.estado == "Disponible" }
        AlertDialog(
            onDismissRequest = { solicitudElegida = null },
            title = { Text("Asignar guía") },
            text = {
                Column {
                    if (libres.isEmpty()) {
                        Text("No hay guías disponibles")
                    }
                    libres.forEach { guia ->
                        Text(
                            text = "${guia.nombre} · ${guia.detalle}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    println("CR7: Guia asignado: ${guia.nombre}")
                                    DatosRepository.asignarGuia(guia.id, solicitud.id)
                                    Toast.makeText(context, "Guía asignado", Toast.LENGTH_SHORT).show()
                                    solicitudElegida = null
                                }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { solicitudElegida = null }) { Text("Cerrar", color = Burdeo) }
            }
        )
    }
}

// COLORES DEL ESTADO: PRIMERO EL FONDO DE LA ETIQUETA Y LUEGO EL COLOR DEL TEXTO
private fun coloresGuia(estado: String): Pair<Color, Color> {
    return when (estado) {
        "Disponible" -> Pair(Color(0xFFDDF0DF), Color(0xFF2E7D32))
        "Asignado" -> Pair(Color(0xFFFCE3C8), Color(0xFFB86E00))
        else -> Pair(Color(0xFFE6E6E6), Color.DarkGray)
    }
}