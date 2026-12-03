package com.example.proyectocapebeapp.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectocapebeapp.data.api.RetrofitVuelo
import com.example.proyectocapebeapp.data.database.AppDatabase
import com.example.proyectocapebeapp.data.local.CatalogoChile
import com.example.proyectocapebeapp.data.local.entity.JornadaEntity
import com.example.proyectocapebeapp.model.JornadaModel
import com.example.proyectocapebeapp.model.VueloRequest
import com.example.proyectocapebeapp.model.VueloResponse
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JornadaViewModel : ViewModel() {

    var uiState by mutableStateOf(JornadaModel())
        private set
    var jornadas by mutableStateOf<List<JornadaEntity>>(emptyList())
        private set

    var cuposDisponibles by mutableStateOf<Map<Int, Int>>(emptyMap())
        private set

    var vuelosBackend by mutableStateOf<List<VueloResponse>>(emptyList())
        private set

    var cargandoVuelos by mutableStateOf(false)
        private set

    var errorVuelos by mutableStateOf<String?>(null)
        private set

    companion object {
        const val CUPO_MAXIMO = 6
    }

    var origenRegion by mutableStateOf("")
        private set
    var origenComuna by mutableStateOf("")
        private set
    var destinoRegion by mutableStateOf("")
        private set
    var destinoComuna by mutableStateOf("")
        private set

    val origen: String
        get() = if (origenRegion.isNotBlank() && origenComuna.isNotBlank())
            origenComuna else ""
    val destino: String
        get() = if (destinoRegion.isNotBlank() && destinoComuna.isNotBlank())
            destinoComuna else ""

    fun cargarVuelosBackend() {
        viewModelScope.launch {
            cargandoVuelos = true
            try {
                vuelosBackend = RetrofitVuelo.api.obtenerTodos()
                errorVuelos = null
            } catch (e: Exception) {
                errorVuelos = "No se pudieron cargar los vuelos."
            } finally {
                cargandoVuelos = false
            }
        }
    }

    fun cargarJornadas(context: Context) {

        viewModelScope.launch {
            val db = AppDatabase.getDatabase(context)
            jornadas = db.jornadaDao().obtenerJornadas()
            val cupos = mutableMapOf<Int, Int>()
            for (jornada in jornadas) {
                val inscritos =
                    db.inscripcionDao().contarInscritos(jornada.id)
                val disponibles =
                    jornada.cupos - inscritos
                if (disponibles < 0) {
                    cupos[jornada.id] = 0
                } else {
                    cupos[jornada.id] = disponibles
                }
            }
            cuposDisponibles = cupos
        }
    }
    fun onFechaChanged(fecha: String) {
        uiState = uiState.copy(
            fecha = fecha,
            errorMessage = null
        )
    }

    fun onHoraChanged(hora: String) {
        uiState = uiState.copy(
            hora = hora,
            errorMessage = null
        )
    }

    fun onCuposChanged(cupos: String) {
        uiState = uiState.copy(
            cupos = cupos,
            errorMessage = null
        )
    }

    fun onOrigenRegionChanged(region: String) {
        if (region !in CatalogoChile.regiones) return
        origenRegion = region
        origenComuna = ""
        uiState = uiState.copy(errorMessage = null)
    }

    fun onOrigenComunaChanged(comuna: String) {
        if (!CatalogoChile.esSeleccionValida(origenRegion, comuna)) return
        origenComuna = comuna
        uiState = uiState.copy(errorMessage = null)
    }

    fun onDestinoRegionChanged(region: String) {
        if (region !in CatalogoChile.regiones) return
        destinoRegion = region
        destinoComuna = ""
        uiState = uiState.copy(errorMessage = null)
    }

    fun onDestinoComunaChanged(comuna: String) {
        if (!CatalogoChile.esSeleccionValida(destinoRegion, comuna)) return
        destinoComuna = comuna
        uiState = uiState.copy(errorMessage = null)
    }

    fun esVueloFuturo(fecha: String, hora: String): Boolean {
        return try {
            val formato = SimpleDateFormat(
                "d/M/yyyy H:mm",
                Locale.getDefault()
            )
            formato.isLenient = false
            val fechaHora = formato.parse("$fecha $hora")
            fechaHora != null && fechaHora.after(Date())
        } catch (e: Exception) {
            false
        }
    }

    fun onCrearJornadaClick(onSuccess: () -> Unit) {

        val cupos = uiState.cupos.toIntOrNull()
        if (cupos == null) {
            uiState = uiState.copy(
                errorMessage = "Ingresa un numero de cupos entre 1 y 6."
            )
            return
        }
        if (cupos < 1) {
            uiState = uiState.copy(
                errorMessage = "El minimo es de 1 pasajero."
            )
            return
        }
        if (cupos > CUPO_MAXIMO) {
            uiState = uiState.copy(
                errorMessage = "El maximo es de 6 pasajeros."
            )
            return
        }

        if (
            uiState.fecha.isBlank() ||
            uiState.hora.isBlank() ||
            !CatalogoChile.esSeleccionValida(origenRegion, origenComuna) ||
            !CatalogoChile.esSeleccionValida(destinoRegion, destinoComuna)
        ) {
            uiState = uiState.copy(
                errorMessage = "Los campos no pueden estar vacios."
            )
            return
        }

        if (!esVueloFuturo(uiState.fecha, uiState.hora)) {
            uiState = uiState.copy(
                errorMessage = "La fecha y hora del vuelo deben ser posteriores a la actual."
            )
            return
        }

        viewModelScope.launch {
            try {
                val fechaPartes = uiState.fecha.split("/")
                val horaPartes = uiState.hora.split(":")
                val fecha = "${fechaPartes[2]}-${fechaPartes[1].padStart(2, '0')}-${fechaPartes[0].padStart(2, '0')}"
                val hora = "${horaPartes[0].padStart(2, '0')}:${horaPartes[1].padStart(2, '0')}:00"

                val request = VueloRequest(fecha, hora, cupos, origen, destino)
                RetrofitVuelo.api.crear(request)

                uiState = JornadaModel()
                origenRegion = ""
                origenComuna = ""
                destinoRegion = ""
                destinoComuna = ""
                onSuccess()
            } catch (e: Exception) {
                uiState = uiState.copy(
                    errorMessage = "Error: ${e.message}"
                )
            }
        }
    }
}