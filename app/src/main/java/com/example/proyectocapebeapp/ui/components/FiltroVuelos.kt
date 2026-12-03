package com.example.proyectocapebeapp.ui.components

import com.example.proyectocapebeapp.model.VueloResponse
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class OrdenVuelos(val texto: String) {
    PROXIMOS("Próximos primero"),
    FECHA_RECIENTE("Fecha más reciente"),
    ULTIMOS_CREADOS("Últimos creados"),
    PRIMEROS_CREADOS("Primeros creados")
}

enum class GrupoVuelos(val texto: String) {
    VIGENTES("Vigentes"),
    HISTORIAL("Historial"),
    TODOS("Todos")
}

fun esVueloHistorico(vuelo: VueloResponse): Boolean {
    return vuelo.estado == "FINALIZADO" || vuelo.estado == "CANCELADO"
}

fun fechaVueloPantalla(fecha: String): String {
    val partes = fecha.split("-")
    return if (partes.size == 3) "${partes[2]}/${partes[1]}/${partes[0]}" else fecha
}

fun estadoVueloPantalla(estado: String): String {
    return when (estado) {
        "DISPONIBLE" -> "Disponible"
        "CERRADO" -> "Cerrado"
        "FINALIZADO" -> "Finalizado"
        "CANCELADO" -> "Cancelado"
        else -> estado
    }
}

fun fechaHoraActualChile(): String {
    val formato = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT)
    formato.timeZone = TimeZone.getTimeZone("America/Santiago")
    return formato.format(Date())
}

private fun normalizarBusqueda(texto: String): String {
    return Normalizer.normalize(texto.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
}

private fun fechaHoraVuelo(vuelo: VueloResponse): String {
    return "${vuelo.fecha} ${vuelo.hora.take(5)}"
}

fun filtrarVuelos(
    vuelos: List<VueloResponse>,
    busqueda: String,
    orden: OrdenVuelos,
    ahora: String = fechaHoraActualChile(),
    grupo: GrupoVuelos = GrupoVuelos.TODOS
): List<VueloResponse> {
    val palabras = normalizarBusqueda(busqueda.trim()).split(Regex("\\s+"))
        .filter { it.isNotBlank() }
    val filtrados = vuelos.filter { vuelo ->
        when (grupo) {
            GrupoVuelos.VIGENTES -> !esVueloHistorico(vuelo)
            GrupoVuelos.HISTORIAL -> esVueloHistorico(vuelo)
            GrupoVuelos.TODOS -> true
        }
    }.filter { vuelo ->
        val datos = normalizarBusqueda(
            "Vuelo #${vuelo.id} ${vuelo.origen} ${vuelo.destino} ${vuelo.fecha} " +
                    "${fechaVueloPantalla(vuelo.fecha)} ${vuelo.hora.take(5)} ${estadoVueloPantalla(vuelo.estado)}"
        )
        palabras.all { palabra ->
            if (palabra.startsWith("#")) palabra == "#${vuelo.id}"
            else datos.contains(palabra)
        }
    }
    val porFecha = compareBy<VueloResponse> { fechaHoraVuelo(it) }.thenBy { it.id }
    return when (orden) {
        OrdenVuelos.PROXIMOS -> {
            val (proximos, anteriores) = filtrados.partition { !esVueloHistorico(it) && fechaHoraVuelo(it) >= ahora }
            proximos.sortedWith(porFecha) + anteriores.sortedWith(porFecha.reversed())
        }
        OrdenVuelos.FECHA_RECIENTE -> filtrados.sortedWith(porFecha.reversed())
        OrdenVuelos.ULTIMOS_CREADOS -> filtrados.sortedByDescending { it.id }
        OrdenVuelos.PRIMEROS_CREADOS -> filtrados.sortedBy { it.id }
    }
}

fun estadoCuposVuelo(cupos: Int?, cargando: Boolean, inscrito: Boolean): String {
    return when {
        inscrito -> "Inscrito"
        cupos == 0 -> "Agotado"
        cupos == null && cargando -> "Consultando"
        cupos == null -> "Por confirmar"
        else -> "Disponible"
    }
}

fun puedeInscribirse(cupos: Int?, inscrito: Boolean, inscripcionesConsultadas: Boolean): Boolean {
    return !inscrito && inscripcionesConsultadas && cupos != null && cupos > 0
}
