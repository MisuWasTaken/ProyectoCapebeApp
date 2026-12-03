package com.example.proyectocapebeapp.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectocapebeapp.model.VueloResponse
import com.example.proyectocapebeapp.ui.components.DatosVuelo
import com.example.proyectocapebeapp.ui.components.FiltroListaVuelos
import com.example.proyectocapebeapp.ui.components.GrupoVuelos
import com.example.proyectocapebeapp.ui.components.OrdenVuelos
import com.example.proyectocapebeapp.ui.components.fechaHoraActualChile
import com.example.proyectocapebeapp.ui.components.filtrarVuelos
import com.example.proyectocapebeapp.ui.components.estadoCuposVuelo
import com.example.proyectocapebeapp.ui.components.puedeInscribirse
import com.example.proyectocapebeapp.ui.viewmodel.InscripcionViewModel
import com.example.proyectocapebeapp.ui.viewmodel.JornadaViewModel
private val BluePrimary = Color(0xFF0D47A1)
private val BlueSecondary = Color(0xFF1976D2)
private val BlueBackground = Color(0xFFF4F7FA)
private val CardBg = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val StatusGreen = Color(0xFF16A34A)
private val StatusRed = Color(0xFFDC2626)

@Composable
fun VerJornadasScreen(
    usuarioId: Int,
    onNavigateToInvitado: () -> Unit,
    viewModel: JornadaViewModel = viewModel(),
    inscripcionViewModel: InscripcionViewModel = viewModel()
) {
    val context = LocalContext.current
    var busqueda by remember { mutableStateOf("") }
    var orden by remember { mutableStateOf(OrdenVuelos.PROXIMOS) }
    val jornadas = viewModel.vuelosBackend
    val ahora = fechaHoraActualChile()
    val jornadasDisponibles = jornadas.filter { jornada ->
        jornada.estado == "DISPONIBLE" && "${jornada.fecha} ${jornada.hora.take(5)}" > ahora
    }
    val jornadasFiltradas = filtrarVuelos(jornadasDisponibles, busqueda, orden, ahora)

    var jornadaSeleccionada by remember { mutableStateOf<VueloResponse?>(null) }
    var consentimientoAceptado by remember { mutableStateOf(false) }
    var inscripcionIntentada by remember { mutableStateOf(false) }
    val permisoNotificaciones = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {}
    LaunchedEffect(Unit) {
        viewModel.cargarVuelosBackend()
        inscripcionViewModel.cargarVuelosInscritos(
            context = context,
            usuarioId = usuarioId
        )
    }

    LaunchedEffect(jornadasDisponibles) {
        inscripcionViewModel.cargarCuposBackend(jornadasDisponibles)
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
                    imageVector = Icons.Default.FlightTakeoff,
                    contentDescription = "Vuelos",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "Vuelos Disponibles",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )
                Text(
                    text = "Selecciona un vuelo disponible",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        FiltroListaVuelos(
            busqueda, { busqueda = it }, orden, { orden = it },
            jornadasFiltradas.size, jornadasDisponibles.size,
            GrupoVuelos.TODOS, {}, mostrarGrupos = false
        )
        val error = viewModel.errorVuelos ?: inscripcionViewModel.mensaje ?: inscripcionViewModel.errorCupos
        if (error != null) {
            Text(error, color = StatusRed, fontSize = 13.sp)
            TextButton(onClick = {
                viewModel.cargarVuelosBackend()
                inscripcionViewModel.cargarVuelosInscritos(context, usuarioId)
                inscripcionViewModel.cargarCuposBackend(jornadasDisponibles)
            }) { Text("Actualizar vuelos", color = BluePrimary) }
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (viewModel.cargandoVuelos && jornadas.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BlueSecondary)
            }
        } else if (jornadasFiltradas.isEmpty()) {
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
                        text = if (viewModel.errorVuelos != null) "No se pudieron cargar los vuelos."
                        else if (jornadasDisponibles.isEmpty()) "No hay vuelos disponibles por ahora."
                        else "No se encontraron vuelos.",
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
                items(jornadasFiltradas, key = { it.id }) { jornada ->
                    JornadaCardItem(
                        vuelo = jornada,
                        cupos = inscripcionViewModel.cuposBackend[jornada.id],
                        cargandoCupos = jornada.id in inscripcionViewModel.cuposPendientes,
                        estaInscrito = inscripcionViewModel.inscripcionesConsultadas &&
                                jornada.id in inscripcionViewModel.vuelosInscritos,
                        inscripcionesConsultadas = inscripcionViewModel.inscripcionesConsultadas,
                        onInscribirClick = {
                            jornadaSeleccionada = jornada
                            consentimientoAceptado = false
                            inscripcionIntentada = false
                        }
                    )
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
                text = "Volver al menú",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
    if (jornadaSeleccionada != null) {
        AlertDialog(
            onDismissRequest = {
                if (!inscripcionViewModel.inscribiendo) {
                    jornadaSeleccionada = null
                    consentimientoAceptado = false
                }
            },
            title = {
                Text(
                    text = "Consentimiento de Vuelo",
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            },
            text = {
                Column {
                    Text("${jornadaSeleccionada?.origen} → ${jornadaSeleccionada?.destino}", fontWeight = FontWeight.Bold, color = TextDark)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Para completar tu inscripcion debes aceptar las condiciones del vuelo recreativo.",
                        color = TextDark,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Declaro que acepto participar en el vuelo recreativo CAPEBE, seguir las indicaciones de seguridad y presentarme al menos 20 minutos antes del horario asignado.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = consentimientoAceptado,
                            onCheckedChange = { consentimientoAceptado = it }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Acepto las condiciones",
                            fontSize = 14.sp,
                            color = TextDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (inscripcionIntentada && inscripcionViewModel.mensaje != null) {
                        Text(inscripcionViewModel.mensaje ?: "", color = StatusRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = consentimientoAceptado && !inscripcionViewModel.inscribiendo,
                    onClick = {
                        val vuelo = jornadaSeleccionada
                        if (vuelo != null) {
                            inscripcionIntentada = true
                            inscripcionViewModel.inscribirseEnVuelo(
                                context = context,
                                usuarioId = usuarioId,
                                jornadaId = vuelo.id,
                                fecha = "${vuelo.fecha.substring(8, 10).toInt()}/${vuelo.fecha.substring(5, 7).toInt()}/${vuelo.fecha.substring(0, 4)}",
                                hora = vuelo.hora.take(5),
                                onSuccess = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        permisoNotificaciones.launch(
                                            Manifest.permission.POST_NOTIFICATIONS
                                        )
                                    }
                                    Toast.makeText(
                                        context,
                                        "Te has inscrito correctamente a este vuelo.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    jornadaSeleccionada = null
                                    consentimientoAceptado = false
                                    inscripcionViewModel.cargarCuposBackend(jornadasDisponibles)
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = if (inscripcionViewModel.inscribiendo) "Inscribiendo..." else "Confirmar inscripción", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !inscripcionViewModel.inscribiendo,
                    onClick = {
                        jornadaSeleccionada = null
                        consentimientoAceptado = false
                    }
                ) {
                    Text(text = "Cancelar", color = TextMuted)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}
@Composable
private fun JornadaCardItem(
    vuelo: VueloResponse,
    cupos: Int?,
    cargandoCupos: Boolean,
    estaInscrito: Boolean,
    inscripcionesConsultadas: Boolean,
    onInscribirClick: () -> Unit
) {
    val etiqueta = estadoCuposVuelo(cupos, cargandoCupos, estaInscrito)
    val colorEstado = when (etiqueta) {
        "Inscrito", "Disponible" -> StatusGreen
        "Agotado" -> StatusRed
        else -> TextMuted
    }
    val detalle = if (cupos == null) "Capacidad: ${vuelo.cupos} · Cupos por confirmar"
    else "$cupos de ${vuelo.cupos} cupos libres"

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            DatosVuelo(vuelo, detalle, etiqueta, colorEstado)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onInscribirClick,
                enabled = puedeInscribirse(cupos, estaInscrito, inscripcionesConsultadas),
                colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text(
                    text = when {
                        estaInscrito -> "Ya estás inscrito"
                        cupos == 0 -> "Sin cupos disponibles"
                        cupos == null && cargandoCupos -> "Consultando cupos..."
                        cupos == null -> "Cupos sin confirmar"
                        !inscripcionesConsultadas -> "Verificando inscripción"
                        else -> "Inscribirme al vuelo"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
