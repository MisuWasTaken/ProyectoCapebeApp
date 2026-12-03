package com.example.proyectocapebeapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.proyectocapebeapp.data.api.RetrofitEmbarque
import com.example.proyectocapebeapp.model.QrTemporalResponse
import retrofit2.HttpException

class QrCheckInViewModel : ViewModel() {
    var qr by mutableStateOf<QrTemporalResponse?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    suspend fun cargarQr(inscripcionId: Long) {
        cargando = true
        qr = null // No mostrar un QR vencido si falla la renovación.
        error = null
        try {
            qr = RetrofitEmbarque.api.obtenerQrTemporal(inscripcionId)
        } catch (e: HttpException) {
            error = when (e.code()) {
                401 -> "Tu sesión ha expirado. Vuelve a iniciar sesión."
                403 -> "Esta inscripción no pertenece a tu cuenta."
                404 -> "No se encontró la inscripción."
                409 -> "El QR solo está disponible durante el período de check-in."
                410 -> "El QR expiró. Intenta nuevamente."
                503 -> "El servidor está iniciando. Vuelve a intentarlo."
                else -> "No se pudo generar el QR (${e.code()})."
            }
        } catch (e: Exception) {
            error = "No se pudo conectar con el servidor. Revisa tu conexión."
        } finally {
            cargando = false
        }
    }

    fun limpiar() {
        qr = null
        error = null
    }
}
