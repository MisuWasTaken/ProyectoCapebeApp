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
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectocapebeapp.ui.components.GrupoVuelos
import com.example.proyectocapebeapp.ui.components.FiltroListaVuelos
import com.example.proyectocapebeapp.ui.components.OrdenVuelos
import com.example.proyectocapebeapp.ui.components.TarjetaVueloAdmin
import com.example.proyectocapebeapp.ui.components.filtrarVuelos
import com.example.proyectocapebeapp.ui.viewmodel.JornadaViewModel
private val BluePrimary = Color(0xFF0D47A1)
private val BlueBackground = Color(0xFFF4F7FA)
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val StatusRed = Color(0xFFDC2626)

@Composable
fun VerVuelosProgramadosScreen(
    onNavigateToAdmin: () -> Unit,
    viewModel: JornadaViewModel = viewModel()
) {
    val vuelos = viewModel.vuelosBackend
    var busqueda by remember { mutableStateOf("") }
    var orden by remember { mutableStateOf(OrdenVuelos.PROXIMOS) }
    var grupo by remember { mutableStateOf(GrupoVuelos.VIGENTES) }
    val vuelosFiltrados = filtrarVuelos(vuelos, busqueda, orden, grupo = grupo)

    LaunchedEffect(Unit) {
        viewModel.cargarVuelosBackend()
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
                    contentDescription = "Icono Vuelos",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "Vuelos programados",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )
                Text(
                    text = "Consulta los vuelos y su capacidad",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        FiltroListaVuelos(busqueda, { busqueda = it }, orden, { orden = it }, vuelosFiltrados.size, vuelos.size, grupo, { grupo = it })

        Spacer(modifier = Modifier.height(12.dp))
        if (viewModel.cargandoVuelos) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Cargando vuelos...", color = TextMuted)
            }
        } else if (viewModel.errorVuelos != null) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = viewModel.errorVuelos ?: "", color = StatusRed)
            }
        } else if (vuelosFiltrados.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Sin datos",
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (vuelos.isEmpty()) "No hay vuelos programados por ahora." else "No se encontraron vuelos.",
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
                items(vuelosFiltrados, key = { it.id }) { vuelo ->
                    TarjetaVueloAdmin(vuelo, "Capacidad: ${vuelo.cupos} pasajeros")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onNavigateToAdmin,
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
                text = "Volver al panel principal",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}
