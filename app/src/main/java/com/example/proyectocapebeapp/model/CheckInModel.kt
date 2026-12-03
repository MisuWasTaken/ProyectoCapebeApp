package com.example.proyectocapebeapp.model

/** Código QR temporal emitido por Operaciones; se recibe en el campo JSON `codigo`. */
data class QrTemporalResponse(
    val codigo: String,
    val expiraEn: String,
    val inscripcionId: Long,
    val vueloId: Long
) {
    // Compatibilidad con el diseño actual de MisVuelosScreen, que usa qr.token.
    val token: String get() = codigo
}

/** El backend identifica el vuelo y la inscripción usando el propio token validado. */
data class ValidarQrRequest(val codigo: String)

/** Respuesta de los endpoints nuevos de check-in, distinta al objeto antiguo EmbarqueResponse. */
data class CheckinEstadoResponse(
    val id: Long,
    val inscripcionId: Long,
    val vueloId: Long,
    val estado: String,
    val metodoVerificacion: String?,
    val verificadoPor: String?,
    val verificadoEn: String?
)
