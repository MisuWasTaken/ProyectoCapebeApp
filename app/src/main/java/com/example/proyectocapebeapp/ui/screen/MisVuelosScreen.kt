package com.example.proyectocapebeapp.ui.screen

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectocapebeapp.ui.components.DatosVuelo
import com.example.proyectocapebeapp.ui.components.FiltroListaVuelos
import com.example.proyectocapebeapp.ui.components.GrupoVuelos
import com.example.proyectocapebeapp.ui.components.OrdenVuelos
import com.example.proyectocapebeapp.ui.components.filtrarVuelos
import com.example.proyectocapebeapp.ui.components.estadoVueloPantalla
import com.example.proyectocapebeapp.ui.components.esVueloHistorico
import com.example.proyectocapebeapp.ui.viewmodel.InscripcionViewModel
import com.example.proyectocapebeapp.ui.viewmodel.QrCheckInViewModel
import androidx.compose.material.icons.filled.QrCode
private val BluePrimary = Color(0xFF0D47A1)
private val BlueSecondary = Color(0xFF1976D2)
private val BlueBackground = Color(0xFFF4F7FA)
private val CardBg = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val StatusGreen = Color(0xFF16A34A)

@Composable
fun MisVuelosScreen(
    usuarioId: Int,
    onNavigateToInvitado: () -> Unit,
    viewModel: InscripcionViewModel = viewModel(),
    qrViewModel: QrCheckInViewModel = viewModel()
) {
    var inscripcionQrActiva by remember { mutableStateOf<Long?>(null) }
    var descripcionVueloQr by remember { mutableStateOf("") }
    val context = LocalContext.current
    var busqueda by remember { mutableStateOf("") }
    var orden by remember { mutableStateOf(OrdenVuelos.PROXIMOS) }
    var grupo by remember { mutableStateOf(GrupoVuelos.TODOS) }
    val vuelos = filtrarVuelos(viewModel.misVuelos, busqueda, orden, grupo = grupo)
    LaunchedEffect(Unit) {
        viewModel.cargarMisVuelos(
            context = context,
            usuarioId = usuarioId
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BlueBackground)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BluePrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Flight,
                    contentDescription = "Mis Vuelos",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "Mis vuelos",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )
                Text(
                    text = "Consulta tus reservas e historial",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        FiltroListaVuelos(busqueda, { busqueda = it }, orden, { orden = it },
            vuelos.size, viewModel.misVuelos.size, grupo, { grupo = it })
        Spacer(modifier = Modifier.height(8.dp))
        if (viewModel.mensaje != null) {
            Text(
                text = viewModel.mensaje ?: "",
                color = Color.Red,
                fontSize = 13.sp
            )
            TextButton(onClick = { viewModel.cargarMisVuelos(context, usuarioId) }) {
                Text("Actualizar mis vuelos", color = BluePrimary)
            }
        }
        if (viewModel.cargandoMisVuelos && viewModel.misVuelos.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BlueSecondary)
            }
        } else if (vuelos.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Sin vuelos",
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when {
                            viewModel.mensaje != null -> "No se pudieron cargar tus vuelos."
                            viewModel.misVuelos.isEmpty() -> "Todavía no estás inscrito en ningún vuelo."
                            else -> "No se encontraron vuelos en este filtro."
                        },
                        color = TextMuted,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(vuelos, key = { it.id }) { vuelo ->
                    val historico = esVueloHistorico(vuelo)
                    val estadoColor = when (vuelo.estado) {
                        "CANCELADO" -> Color(0xFFDC2626)
                        "FINALIZADO" -> TextMuted
                        "CERRADO" -> Color(0xFFD97706)
                        else -> StatusGreen
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            DatosVuelo(
                                vuelo,
                                etiquetaEstado = if (vuelo.estado == "DISPONIBLE") "Inscrito" else estadoVueloPantalla(vuelo.estado),
                                colorEstado = estadoColor
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            if (historico) {
                                Text(
                                    if (vuelo.estado == "CANCELADO") "Esta reserva fue cancelada." else "El período de check-in terminó.",
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                            } else {
                                val inscripcionId = viewModel.inscripcionesDeMisVuelos
                                    .firstOrNull { it.vueloId == vuelo.id }?.id
                                OutlinedButton(
                                    onClick = {
                                        if (inscripcionId != null) {
                                            descripcionVueloQr = "Vuelo del ${vuelo.fecha} a las ${vuelo.hora.take(5)}"
                                            inscripcionQrActiva = inscripcionId
                                        }
                                    },
                                    enabled = inscripcionId != null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.QrCode, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Mostrar QR de check-in")
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onNavigateToInvitado,
            colors = ButtonDefaults.buttonColors(
                containerColor = BluePrimary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Volver al menu",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }

    val qrInscripcionId = inscripcionQrActiva
    if (qrInscripcionId != null) {
        LaunchedEffect(qrInscripcionId) {
            while (true) {
                qrViewModel.cargarQr(qrInscripcionId)
                delay(25_000L)
            }
        }
        AlertDialog(
            onDismissRequest = {
                inscripcionQrActiva = null
                qrViewModel.limpiar()
            },
            title = { Text("Check-in de pasajero") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(descripcionVueloQr, fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(12.dp))
                    val qr = qrViewModel.qr
                    when {
                        qrViewModel.cargando -> CircularProgressIndicator()
                        qr != null -> {
                            val imagen = remember(qr.token) { crearCodigoQr(qr.token) }
                            Image(
                                bitmap = imagen.asImageBitmap(),
                                contentDescription = "Código QR temporal del vuelo",
                                modifier = Modifier.size(230.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Se renueva automáticamente cada 25 segundos.",
                                fontSize = 12.sp, color = TextMuted)
                            Text("Muéstralo personalmente al administrador.",
                                fontSize = 12.sp, color = TextMuted)
                        }
                        qrViewModel.error != null -> Text(
                            text = qrViewModel.error ?: "",
                            color = Color.Red,
                            fontSize = 13.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    inscripcionQrActiva = null
                    qrViewModel.limpiar()
                }) { Text("Cerrar") }
            }
        )
    }
}
private fun crearCodigoQr(texto: String): Bitmap {
    val matriz = QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, 360, 360)
    val ancho = matriz.width
    val alto = matriz.height
    val colores = IntArray(ancho * alto)
    for (y in 0 until alto) {
        for (x in 0 until ancho) {
            colores[y * ancho + x] = if (matriz[x, y]) android.graphics.Color.BLACK
                                     else android.graphics.Color.WHITE
        }
    }
    return Bitmap.createBitmap(colores, ancho, alto, Bitmap.Config.ARGB_8888)
}
