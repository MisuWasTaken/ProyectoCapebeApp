
package com.example.proyectocapebeapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectocapebeapp.data.api.RetrofitEmbarque
import com.example.proyectocapebeapp.data.api.RetrofitInscripcion
import com.example.proyectocapebeapp.data.api.RetrofitVuelo
import com.example.proyectocapebeapp.model.EmbarqueRequest
import com.example.proyectocapebeapp.model.EmbarqueResponse
import com.example.proyectocapebeapp.model.ValidarQrRequest
import com.example.proyectocapebeapp.model.InscripcionResponse
import com.example.proyectocapebeapp.model.VueloResponse
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import retrofit2.HttpException
import okhttp3.MediaType
import okhttp3.RequestBody

class EmbarqueViewModel : ViewModel() {

    var vuelos by mutableStateOf<List<VueloResponse>>(emptyList())
        private set

    var vueloSeleccionado by mutableStateOf<VueloResponse?>(null)
        private set

    var pasajeros by mutableStateOf<List<InscripcionResponse>>(emptyList())
        private set

    var embarques by mutableStateOf<List<EmbarqueResponse>>(emptyList())
        private set

    var mensaje by mutableStateOf<String?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var registrando by mutableStateOf(false)
        private set

    fun cargarVuelos() {
        viewModelScope.launch {
            cargando = true
            mensaje = null

            try {
                vuelos = RetrofitVuelo.api.obtenerTodos()
            } catch (e: Exception) {
                mensaje = "No se pudieron cargar los vuelos."
            } finally {
                cargando = false
            }
        }
    }

    fun seleccionarVuelo(vuelo: VueloResponse) {
        vueloSeleccionado = vuelo
        pasajeros = emptyList()
        embarques = emptyList()

        viewModelScope.launch {
            cargando = true
            mensaje = null

            try {
                pasajeros = RetrofitInscripcion.api.obtenerPorVuelo(vuelo.id)
                embarques = RetrofitEmbarque.api.obtenerPorVuelo(vuelo.id)
            } catch (e: Exception) {
                mensaje = "No se pudieron cargar los pasajeros o vuelos."
            } finally {
                cargando = false
            }
        }
    }

    fun registrarEmbarque(pasajero: InscripcionResponse) {
        val vuelo = vueloSeleccionado ?: return

        if (registrando || embarques.any { it.inscripcionId == pasajero.id }) {
            return
        }

        viewModelScope.launch {
            registrando = true
            mensaje = null

            try {
                val request = EmbarqueRequest(
                    vueloId = vuelo.id,
                    inscripcionId = pasajero.id
                )

                val json = Gson().toJson(request)
                val data = RequestBody.create(
                    MediaType.parse("application/json"),
                    json
                )

                val embarque = RetrofitEmbarque.api.registrar(data)

                embarques = embarques + embarque
                mensaje = "Control iniciado correctamente."

            } catch (e: HttpException) {
                mensaje = when (e.code()) {
                    400 -> "La inscripcion no corresponde al vuelo."
                    409 -> "Este pasajero ya tiene un vuelo registrado."
                    503 -> "El servicio de inscripciones no esta disponible."
                    else -> "Error al registrar vuelo: ${e.code()}"
                }
            } catch (e: Exception) {
                mensaje = "No se pudo conectar con el servicio de operaciones."
            } finally {
                registrando = false
            }
        }
    }

    // La confirmación positiva solo se hace a través del QR validado en el backend.
    fun validarQrLeido(token: String) {
        val vuelo = vueloSeleccionado ?: return
        if (registrando || token.isBlank()) return
        viewModelScope.launch {
            registrando = true
            mensaje = null
            try {
                val verificado = RetrofitEmbarque.api.validarQr(
                    ValidarQrRequest(codigo = token)
                )
                // La respuesta de check-in no es un EmbarqueResponse completo.
                // Consultar el estado actualizado conserva la foto y la auditoría.
                embarques = RetrofitEmbarque.api.obtenerPorVuelo(vuelo.id)
                mensaje = if (verificado.vueloId == vuelo.id)
                    "Check-in verificado correctamente mediante QR."
                else "QR confirmado para otro vuelo (#${verificado.vueloId})."
            } catch (e: HttpException) {
                mensaje = when (e.code()) {
                    400 -> "El contenido del QR no es válido."
                    401 -> "Tu sesión ha expirado."
                    403 -> "No tienes permisos para verificar este QR."
                    404 -> "No existe una inscripción correspondiente al QR."
                    409 -> "El QR pertenece a otro vuelo, ya fue utilizado o el pasajero no puede registrarse."
                    410 -> "El QR ha expirado. Pide al pasajero generar uno nuevo."
                    503 -> "El servidor no está disponible. Inténtalo nuevamente."
                    else -> "No se pudo validar el QR (${e.code()})."
                }
            } catch (e: Exception) {
                mensaje = "No se pudo conectar con el servicio de check-in."
            } finally {
                registrando = false
            }
        }
    }

    // La ausencia solo puede registrarse después de la hora de vuelo más 60 minutos.
    fun sePuedeMarcarAusencia(vuelo: VueloResponse): Boolean {
        return try {
            val formato = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale("es", "CL"))
            formato.isLenient = false
            val fecha = formato.parse("${vuelo.fecha} ${vuelo.hora}") ?: return false
            System.currentTimeMillis() >= fecha.time + 60 * 60 * 1000L
        } catch (e: Exception) {
            false
        }
    }

    fun cambiarEstado(embarque: EmbarqueResponse, estado: String) {
        if (registrando || estado != "NO_EMBARCADO" || embarque.estado == "EMBARCADO") {
            return
        }

        viewModelScope.launch {
            registrando = true
            mensaje = null

            try {
                RetrofitEmbarque.api.marcarNoAsistio(embarque.inscripcionId)
                // No usar el PATCH antiguo: el backend bloquea las confirmaciones manuales.
                embarques = RetrofitEmbarque.api.obtenerPorVuelo(embarque.vueloId)
                mensaje = "Participacion actualizada correctamente."

            } catch (e: HttpException) {
                mensaje = when (e.code()) {
                    400 -> "El estado seleccionado no es valido."
                    404 -> "No se encontro el registro del pasajero."
                    else -> "Error al cambiar el estado: ${e.code()}"
                }
            } catch (e: Exception) {
                mensaje = "No se pudo conectar con el servicio de operaciones."
            } finally {
                registrando = false
            }
        }
    }

    fun volverAVuelos() {
        vueloSeleccionado = null
        pasajeros = emptyList()
        embarques = emptyList()
        mensaje = null
    }
}
