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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.redpatriominalsantiago.model.SalidasAgendadas
import com.example.redpatriominalsantiago.model.kmRuta
import com.example.redpatriominalsantiago.model.minutosRuta
import com.example.redpatriominalsantiago.model.rutasColegio
import com.example.redpatriominalsantiago.model.textoKm
import com.example.redpatriominalsantiago.model.textoTiempo
import com.example.redpatriominalsantiago.ui.theme.BordeSuave
import com.example.redpatriominalsantiago.ui.theme.Burdeo
import com.example.redpatriominalsantiago.ui.theme.Fondo
import com.example.redpatriominalsantiago.ui.theme.RosaSeleccion

private val establecimientos = listOf(
    "Colegio Ejemplo N° 1 (ficticio)",
    "Colegio Ejemplo N° 2 (ficticio)",
    "Escuela Ejemplo San José (ficticia)"
)
private val niveles = (1..8).map { "$it° básico" } + (1..4).map { "$it° medio" }

@Composable
fun PantallaAgendarVisita(navController: NavController) {
    val context = LocalContext.current

    // CAMBIO: la ruta parte con la primera de las rutas del colegio, se puede cambiar
    var rutaId by remember { mutableStateOf(rutasColegio.first().id) }
    var establecimiento by remember { mutableStateOf(establecimientos.first()) }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var estudiantes by remember { mutableStateOf("") }
    var nivel by remember { mutableStateOf(niveles.first()) }
    var accesibilidad by remember { mutableStateOf("") }
    var guia by remember { mutableStateOf(false) }
    var mostrarRutas by remember { mutableStateOf(false) }
    var mostrarConfirmar by remember { mutableStateOf(false) }

    // CAMBIO: busca la ruta en las rutas del colegio, antes buscaba en las guardadas
    val ruta = rutasColegio.find { it.id == rutaId }
    // paso 2 es el formulario, paso 3 es la ventana de confirmar
    val paso = if (mostrarConfirmar) 3 else 2

    // VALIDA LOS DATOS Y ABRE LA CONFIRMACION
    val continuar: () -> Unit = {
        if (ruta == null) {
            Toast.makeText(context, "Elige una ruta", Toast.LENGTH_SHORT).show()
            println("CR7: No se pudo continuar, falta la ruta")
        } else if (fecha.isBlank() || hora.isBlank()) {
            Toast.makeText(context, "Escribe la fecha y la hora", Toast.LENGTH_SHORT).show()
            println("CR7: No se pudo continuar, falta fecha u hora")
        } else if ((estudiantes.toIntOrNull() ?: 0) <= 0) {
            Toast.makeText(context, "Escribe el número de estudiantes", Toast.LENGTH_SHORT).show()
            println("CR7: No se pudo continuar, falta el numero de estudiantes")
        } else {
            mostrarConfirmar = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .statusBarsPadding()
    ) {
        // barra de arriba
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = null)
            }
            Text(text = "Agendar visita guiada", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // FORMULARIO QUE SE PUEDE DESLIZAR
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // pasos ruta, grupo y confirmar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Paso(1, "Ruta", paso)
                Box(modifier = Modifier.weight(1f).padding(horizontal = 6.dp).height(1.dp).background(BordeSuave))
                Paso(2, "Grupo", paso)
                Box(modifier = Modifier.weight(1f).padding(horizontal = 6.dp).height(1.dp).background(BordeSuave))
                Paso(3, "Confirmar", paso)
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta De La Ruta Elegida
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RosaSeleccion)
                    .padding(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Burdeo)
                ) {
                    Icon(imageVector = Icons.Filled.Route, contentDescription = null, tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    if (ruta != null) {
                        val n = ruta.paradas.size
                        Text(text = ruta.nombre, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$n paradas · ${textoKm(kmRuta(n))} · ${textoTiempo(minutosRuta(n))}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    } else {
                        Text(text = "Aún no eliges una ruta", fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = { mostrarRutas = true }) {
                    Text("Cambiar", color = Burdeo, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            CampoLista("Establecimiento", establecimiento, establecimientos, Modifier.fillMaxWidth()) {
                establecimiento = it
            }
            Spacer(modifier = Modifier.height(12.dp))

            // fecha y hora
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it },
                    label = { Text("Fecha") },
                    placeholder = { Text("Jue 08 oct") },
                    trailingIcon = { Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = hora,
                    onValueChange = { hora = it },
                    label = { Text("Hora de inicio") },
                    placeholder = { Text("10:00") },
                    trailingIcon = { Icon(imageVector = Icons.Filled.AccessTime, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // numero de estudiantes y nivel
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = estudiantes,
                    // solo deja escribir numeros
                    onValueChange = { if (it.all { c -> c.isDigit() }) estudiantes = it },
                    label = { Text("N° de estudiantes") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                CampoLista("Nivel", nivel, niveles, Modifier.weight(1f)) { nivel = it }
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = accesibilidad,
                onValueChange = { accesibilidad = it },
                label = { Text("Necesidades de accesibilidad") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            // SOLICITAR GUIA PARA TODA LA RUTA
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = guia,
                    onCheckedChange = { guia = it },
                    colors = CheckboxDefaults.colors(checkedColor = Burdeo)
                )
                Text(text = "Solicitar guía voluntario para toda la ruta", fontSize = 14.sp)
            }
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = " Cada encargado de templo confirmará la visita y la disponibilidad de guías.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // botones fijos abajo
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Burdeo),
                modifier = Modifier.weight(1f)
            ) {
                Text("Atrás")
            }
            Button(
                onClick = {
                    println("CR7: Boton Continuar presionado")
                    continuar()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Burdeo, contentColor = Color.White),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Continuar")
            }
        }
    }

    // ventana para cambiar la ruta
    if (mostrarRutas) {
        AlertDialog(
            onDismissRequest = { mostrarRutas = false },
            title = { Text("Elegir ruta") },
            text = {
                Column {
                    // CAMBIO: lista las rutas del colegio, antes eran las guardadas
                    rutasColegio.forEach { r ->
                        Text(
                            text = r.nombre,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    println("CR7: Ruta elegida para la salida: ${r.nombre}")
                                    rutaId = r.id
                                    mostrarRutas = false
                                }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarRutas = false }) { Text("Cerrar") }
            }
        )
    }

    // VENTANA PASO 3: RESUMEN Y CONFIRMAR
    if (mostrarConfirmar) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmar = false },
            title = { Text("Confirmar salida") },
            text = {
                Column {
                    Text(ruta?.nombre ?: "", fontWeight = FontWeight.Bold)
                    Text(establecimiento)
                    Text("$fecha · $hora")
                    Text("$estudiantes estudiantes · $nivel")
                    Text("Guía voluntario: ${if (guia) "Sí" else "No"}")
                    if (accesibilidad != "") {
                        Text("Accesibilidad: $accesibilidad")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        DatosRepository.agendarSalida(
                            ruta?.nombre ?: "", establecimiento, fecha, hora,
                            estudiantes.toIntOrNull() ?: 0, nivel, accesibilidad, guia
                        )
                        Toast.makeText(context, "Salida agendada", Toast.LENGTH_SHORT).show()
                        println("CR7: Salida agendada: ${ruta?.nombre}")
                        mostrarConfirmar = false
                        navController.popBackStack()
                    }
                ) {
                    Text("Confirmar", color = Burdeo, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmar = false }) { Text("Volver") }
            }
        )
    }
}

// circulo numerado con su nombre, muestra check si el paso ya paso
@Composable
private fun Paso(numero: Int, texto: String, actual: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (numero <= actual) Burdeo else Color.White)
                .border(1.dp, if (numero <= actual) Burdeo else BordeSuave, CircleShape)
        ) {
            if (numero < actual) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Text(
                    text = "$numero",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (numero == actual) Color.White else Color.Gray
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = texto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// CAMPO QUE ABRE UNA LISTA PARA ELEGIR UNA OPCION
@Composable
private fun CampoLista(
    etiqueta: String,
    valor: String,
    opciones: List<String>,
    modifier: Modifier,
    alElegir: (String) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )
        // capa invisible que recibe el toque y abre la lista
        Box(modifier = Modifier.matchParentSize().clickable { abierto = true })
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        alElegir(opcion)
                        abierto = false
                    }
                )
            }
        }
    }
}