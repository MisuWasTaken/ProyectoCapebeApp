package com.example.proyectocapebeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectocapebeapp.model.VueloResponse

private val BluePrimary = Color(0xFF0D47A1)
private val BlueSecondary = Color(0xFF1976D2)
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val StatusGreen = Color(0xFF16A34A)
private val StatusRed = Color(0xFFDC2626)

@Composable
fun FiltroListaVuelos(
    busqueda: String,
    onBusquedaChanged: (String) -> Unit,
    orden: OrdenVuelos,
    onOrdenChanged: (OrdenVuelos) -> Unit,
    cantidad: Int,
    total: Int,
    grupo: GrupoVuelos,
    onGrupoChanged: (GrupoVuelos) -> Unit,
    mostrarGrupos: Boolean = true
) {
    var expandido by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = busqueda,
        onValueChange = onBusquedaChanged,
        label = { Text("Buscar vuelo") },
        placeholder = { Text("Ruta, fecha o #ID", fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (busqueda.isNotEmpty()) {
                IconButton(onClick = { onBusquedaChanged("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )

    if (mostrarGrupos) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GrupoVuelos.values().forEach { opcion ->
                FilterChip(
                    selected = grupo == opcion,
                    onClick = {
                        focusManager.clearFocus()
                        onGrupoChanged(opcion)
                    },
                    label = { Text(opcion.texto, fontSize = 12.sp) }
                )
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$cantidad de $total vuelos",
            fontSize = 12.sp,
            color = TextMuted,
            modifier = Modifier.weight(1f)
        )
        Box {
            OutlinedButton(onClick = {
                focusManager.clearFocus()
                expandido = true
            }) {
                Text(orden.texto, color = BluePrimary, fontSize = 12.sp)
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Ordenar vuelos", tint = BluePrimary)
            }
            DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                OrdenVuelos.values().forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion.texto) },
                        onClick = {
                            onOrdenChanged(opcion)
                            expandido = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DatosVuelo(
    vuelo: VueloResponse,
    detalleCupos: String? = null,
    etiquetaEstado: String = estadoVueloPantalla(vuelo.estado),
    colorEstado: Color? = null
) {
    val estadoColor = colorEstado ?: when (vuelo.estado) {
        "DISPONIBLE" -> StatusGreen
        "CERRADO" -> Color(0xFFD97706)
        "CANCELADO" -> StatusRed
        else -> TextMuted
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "VUELO #${vuelo.id}",
            fontWeight = FontWeight.Bold,
            color = BlueSecondary,
            fontSize = 12.sp
        )
        Box(
            modifier = Modifier.background(estadoColor.copy(alpha = 0.1f), RoundedCornerShape(50.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(etiquetaEstado, color = estadoColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "${vuelo.origen} → ${vuelo.destino}",
        fontWeight = FontWeight.Bold,
        color = TextDark,
        fontSize = 17.sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = BlueSecondary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(fechaVueloPantalla(vuelo.fecha), color = TextDark, fontSize = 13.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Schedule, contentDescription = null, tint = BlueSecondary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(vuelo.hora.take(5), color = TextDark, fontSize = 13.sp)
        }
    }
    if (detalleCupos != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.EventSeat, contentDescription = null, tint = BlueSecondary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(detalleCupos, fontSize = 13.sp, color = TextMuted)
        }
    }
}

@Composable
fun TarjetaVueloAdmin(
    vuelo: VueloResponse,
    detalleCupos: String? = null,
    contenido: @Composable () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            DatosVuelo(vuelo, detalleCupos)
            contenido()
        }
    }
}
