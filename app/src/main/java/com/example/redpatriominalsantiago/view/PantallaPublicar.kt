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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import com.example.redpatriominalsantiago.model.Evento
import com.example.redpatriominalsantiago.model.Sesion
import com.example.redpatriominalsantiago.model.eventosEjemplo
import com.example.redpatriominalsantiago.model.lugaresEjemplo
import com.example.redpatriominalsantiago.ui.theme.BeigeIcono
import com.example.redpatriominalsantiago.ui.theme.Burdeo
import com.example.redpatriominalsantiago.ui.theme.Crema
import com.example.redpatriominalsantiago.ui.theme.Dorado
import com.example.redpatriominalsantiago.ui.theme.Fondo

private val actividadesEvento = listOf(
    "Concierto de música sacra", "Misa especial", "Visita guiada", "Exposición", "Taller"
)
private val actividadesAviso = listOf("Apertura especial", "Cambio de horario", "Cierre temporal")

// tipoInicial: 0 es evento y 1 es aviso
@Composable
fun PantallaPublicar(navController: NavController, tipoInicial: Int) {
    val context = LocalContext.current
    // CAMBIO: el recinto del encargado que inicio sesion
    val recinto = lugaresEjemplo.find { it.id == Sesion.lugarId } ?: lugaresEjemplo[0]

    var tipo by remember { mutableStateOf(tipoInicial) }
    var actividad by remember {
        mutableStateOf(if (tipoInicial == 0) actividadesEvento.first() else actividadesAviso.first())
    }
    var titulo by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var notificar by remember { mutableStateOf(true) }

    // VALIDA Y PUBLICA EL EVENTO O EL AVISO
    val publicar: () -> Unit = {
        val partes = fecha.trim().split(" ")
        if (titulo.isBlank()) {
            Toast.makeText(context, "Escribe un título", Toast.LENGTH_SHORT).show()
            println("CR7: No se pudo publicar, falta el titulo")
        } else if (tipo == 0 && (partes.size != 3 || partes[1].toIntOrNull() == null)) {
            Toast.makeText(context, "Escribe la fecha así: Sáb 10 oct", Toast.LENGTH_SHORT).show()
            println("CR7: No se pudo publicar, la fecha no tiene el formato Sab 10 oct")
        } else if (tipo == 0 && hora.isBlank()) {
            Toast.makeText(context, "Escribe la hora", Toast.LENGTH_SHORT).show()
            println("CR7: No se pudo publicar, falta la hora")
        } else {
            if (tipo == 0) {
                // el evento aparece en la agenda
                // CAMBIO: tambien se guarda en el backend
                DatosRepository.publicarEvento(
                    Evento(
                        fecha.trim(), partes[1], partes[2].uppercase(), titulo,
                        "${recinto.nombre} · ${recinto.comuna}", hora, "1,2 km"
                    ),
                    recinto.id
                )
            } else {
                // el aviso aparece arriba de la agenda
                // CAMBIO: tambien se guarda en el backend
                val texto = if (descripcion.isBlank()) "${recinto.nombre}: $titulo"
                else "${recinto.nombre}: $titulo. $descripcion"
                DatosRepository.publicarAviso(texto, recinto.id)
            }
            Toast.makeText(context, "Publicado en el mapa", Toast.LENGTH_SHORT).show()
            println("CR7: Publicado (notificar: $notificar): $titulo")
            navController.popBackStack()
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
                Icon(imageVector = Icons.Filled.Close, contentDescription = null)
            }
            Text(text = "Publicar en el mapa", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // FORMULARIO QUE SE PUEDE DESLIZAR
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Selector Evento O Aviso
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .border(1.dp, Dorado, RoundedCornerShape(50))
            ) {
                listOf("Evento", "Aviso").forEachIndexed { i, nombre ->
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .background(if (tipo == i) Crema else Color.White)
                            .clickable {
                                tipo = i
                                actividad = if (i == 0) actividadesEvento.first() else actividadesAviso.first()
                            }
                            .padding(vertical = 10.dp)
                    ) {
                        if (tipo == i) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Burdeo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = nombre,
                            fontWeight = if (tipo == i) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            ListaOpciones(
                "Tipo de actividad",
                actividad,
                if (tipo == 0) actividadesEvento else actividadesAviso,
                Modifier.fillMaxWidth()
            ) { actividad = it }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // fecha y hora solo para eventos
            if (tipo == 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fecha,
                        onValueChange = { fecha = it },
                        label = { Text("Fecha") },
                        placeholder = { Text("Sáb 10 oct") },
                        trailingIcon = { Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = hora,
                        onValueChange = { hora = it },
                        label = { Text("Hora") },
                        placeholder = { Text("19:30") },
                        trailingIcon = { Icon(imageVector = Icons.Filled.AccessTime, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // UBICACION DEL RECINTO EN UN MAPA QUIETO
            Text(text = "Ubicación", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BeigeIcono)
            ) {
                Forma(200, 10, 120, 60, Color(0xFFD3E6C0))
                Forma(-20, 70, 600, 8, Color.White)
                Forma(120, 0, 8, 160, Color.White)
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = Burdeo,
                    modifier = Modifier.size(40.dp).align(Alignment.Center)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        tint = Burdeo,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(text = " Ubicación del recinto", fontSize = 11.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // notificar a usuarios cercanos
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Notificar a usuarios cercanos", fontWeight = FontWeight.Bold)
                    Text(
                        text = "Aparecerá de inmediato en el mapa y la web",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Switch(
                    checked = notificar,
                    onCheckedChange = { notificar = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = Burdeo)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // boton fijo abajo
        Button(
            onClick = {
                println("CR7: Boton Publicar presionado")
                publicar()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Burdeo, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Icon(imageVector = Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Publicar")
        }
    }
}

// CAMPO QUE ABRE UNA LISTA PARA ELEGIR UNA OPCION
@Composable
private fun ListaOpciones(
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