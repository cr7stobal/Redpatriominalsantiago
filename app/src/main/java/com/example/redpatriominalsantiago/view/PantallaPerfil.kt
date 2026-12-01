package com.example.redpatriominalsantiago.view

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import com.example.redpatriominalsantiago.model.Guia
import com.example.redpatriominalsantiago.model.GuiasVoluntarios
import com.example.redpatriominalsantiago.model.MiRuta
import com.example.redpatriominalsantiago.model.RutasGuardadas
import com.example.redpatriominalsantiago.model.SalidasAgendadas
import com.example.redpatriominalsantiago.model.Sesion
import com.example.redpatriominalsantiago.model.SolicitudesVisita
import com.example.redpatriominalsantiago.model.guiasEjemplo
import com.example.redpatriominalsantiago.model.minutosRuta
import com.example.redpatriominalsantiago.model.textoTiempo
import com.example.redpatriominalsantiago.navigation.Routes
import com.example.redpatriominalsantiago.ui.theme.Burdeo
import com.example.redpatriominalsantiago.ui.theme.Crema
import com.example.redpatriominalsantiago.ui.theme.Dorado
import com.example.redpatriominalsantiago.ui.theme.Fondo
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

@Composable
fun PantallaPerfil(navController: NavController) {
    val context = LocalContext.current
    var guiaEscaneado by remember { mutableStateOf<Guia?>(null) }
    var mensajeQr by remember { mutableStateOf("") }

    // ABRE EL ESCANER Y BUSCA AL GUIA DEL CODIGO LEIDO
    val escanearQr = {
        println("CR7: Boton Escanear QR presionado")
        GmsBarcodeScanning.getClient(context)
            .startScan()
            .addOnSuccessListener { barcode ->
                val texto = barcode.rawValue ?: ""
                val guia = guiasEjemplo.find { it.codigo == texto }
                if (guia != null) {
                    guiaEscaneado = guia
                    mensajeQr = ""
                    println("CR7: QR leido, guia: ${guia.nombre}")
                } else {
                    guiaEscaneado = null
                    mensajeQr = "Código no reconocido: $texto"
                    println("CR7: QR leido pero no es un guia: $texto")
                }
            }
            .addOnCanceledListener { println("CR7: Escaneo de QR cancelado") }
            .addOnFailureListener { e ->
                val codigo = (e as? MlKitException)?.errorCode
                println("CR7: Error al escanear QR: ${e.message} (codigo $codigo)")
                // CAMBIO: al salir con el boton Atras ML Kit avisa un error (codigo 13), no una cancelacion
                mensajeQr = if (codigo == MlKitException.CODE_SCANNER_UNAVAILABLE) {
                    "El lector QR se está instalando, intenta en unos segundos"
                } else {
                    "No se leyó ningún código, intenta de nuevo"
                }
            }
    }

    // Borra La Sesion Y Vuelve Al Comienzo
    val cerrarSesion = {
        // CAMBIO: guarda la pantalla de inicio antes de borrar la sesion, el encargado parte en el Panel
        val inicio = if (Sesion.tipo == Sesion.ENCARGADO) Routes.PANEL else Routes.MAPA
        Sesion.cerrar(context)
        MiRuta.lugares.clear()
        println("CR7: Sesion cerrada")
        navController.navigate(Routes.PRESENTACION) {
            popUpTo(inicio) { inclusive = true }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .statusBarsPadding()
    ) {
        // inicial y nombre del usuario
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(56.dp).clip(CircleShape).background(Burdeo)
            ) {
                Text(
                    text = Sesion.nombre.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(text = Sesion.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(text = "Sesión iniciada", fontSize = 13.sp, color = Color.Gray)
            }
        }

        // CONTENIDO DESLIZABLE
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // CAMBIO: cada tipo de usuario ve su propio resumen
            if (Sesion.tipo == Sesion.COLEGIO) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DatoCard(
                        "${SalidasAgendadas.salidas.count { it.estado != "Realizada" }}",
                        "salidas próximas",
                        Modifier.weight(1f)
                    )
                    DatoCard(
                        "${SalidasAgendadas.salidas.count { it.estado == "Realizada" }}",
                        "salidas realizadas",
                        Modifier.weight(1f)
                    )
                }
            } else if (Sesion.tipo == Sesion.ENCARGADO) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DatoCard(
                        "${SolicitudesVisita.solicitudes.count { it.estado == "Pendiente" }}",
                        "solicitudes pendientes",
                        Modifier.weight(1f)
                    )
                    DatoCard(
                        "${GuiasVoluntarios.guias.count { it.estado == "Disponible" }}",
                        "guías disponibles",
                        Modifier.weight(1f)
                    )
                }
            } else {
                // Resumen De Rutas
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DatoCard("${RutasGuardadas.rutas.size}", "rutas guardadas", Modifier.weight(1f))
                    DatoCard("${MiRuta.lugares.size}", "en tu próxima ruta", Modifier.weight(1f))
                }
            }

            // lector de qr de guias
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Guía voluntario", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { escanearQr() },
                colors = ButtonDefaults.buttonColors(containerColor = Burdeo, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Filled.QrCodeScanner, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Escanear QR de guía")
            }
            if (mensajeQr != "") {
                Text(text = mensajeQr, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
            }

            // Credencial Del Guia Escaneado
            val guiaActual = guiaEscaneado
            if (guiaActual != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Crema)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "IDENTIFICADOR DE GUÍA",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Burdeo
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(Dorado)
                        ) {
                            Icon(imageVector = Icons.Filled.Person, contentDescription = null, tint = Color.White)
                        }
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(text = guiaActual.nombre, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = guiaActual.rango,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Burdeo
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = guiaActual.funcion)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Recinto: ${guiaActual.recinto}", fontSize = 13.sp, color = Color.DarkGray)
                    Text(text = "Código: ${guiaActual.codigo}", fontSize = 12.sp, color = Color.Gray)
                }
            }

            // CAMBIO: solo el turista ve el historial de rutas, colegio y encargado no las editan
            if (Sesion.esTurista()) {
                // HISTORIAL DE RUTAS
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Historial de rutas", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (RutasGuardadas.rutas.isEmpty()) {
                    Text(text = "Aún no tienes rutas guardadas", color = Color.Gray)
                }
                RutasGuardadas.rutas.forEach { ruta ->
                    val n = ruta.paradas.size
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .clickable {
                                println("CR7: Ruta del historial presionada: ${ruta.nombre}")
                                navController.navigate(Routes.rutaDe(ruta.id))
                            }
                            .padding(12.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Route, contentDescription = null, tint = Burdeo)
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(text = ruta.nombre, fontWeight = FontWeight.Bold)
                            Text(
                                text = "$n paradas · ${textoTiempo(minutosRuta(n))}",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                        Icon(imageVector = Icons.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            OutlinedButton(
                onClick = { cerrarSesion() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Burdeo),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cerrar sesión")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        BarraInferior(Routes.PERFIL, navController)
    }
}