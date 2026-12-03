package com.example.proyectocapebeapp

import com.example.proyectocapebeapp.model.VueloResponse
import com.example.proyectocapebeapp.ui.components.GrupoVuelos
import com.example.proyectocapebeapp.ui.components.OrdenVuelos
import com.example.proyectocapebeapp.ui.components.filtrarVuelos
import com.example.proyectocapebeapp.ui.components.estadoCuposVuelo
import com.example.proyectocapebeapp.ui.components.puedeInscribirse
import org.junit.Assert.assertEquals
import org.junit.Test

class FiltroVuelosTest {
    private val ahora = "2026-12-03 15:00"
    private val vuelos = listOf(
        VueloResponse(13, "2026-12-30", "12:20:00", 6, "DISPONIBLE", "Cerrillos", "Concepción"),
        VueloResponse(19, "2026-12-03", "02:00:00", 6, "FINALIZADO", "Cerrillos", "Concepción"),
        VueloResponse(20, "2026-12-04", "03:05:00", 3, "DISPONIBLE", "Camarones", "Lautaro"),
        VueloResponse(18, "2026-11-28", "10:00:00", 6, "FINALIZADO", "Santiago", "Maipú")
    )

    @Test
    fun proximosPrimero() {
        assertEquals(listOf(20L, 13L, 19L, 18L), filtrarVuelos(vuelos, "", OrdenVuelos.PROXIMOS, ahora).map { it.id })
    }

    @Test
    fun ordenarPorFecha() {
        assertEquals(listOf(13L, 20L, 19L, 18L), filtrarVuelos(vuelos, "", OrdenVuelos.FECHA_RECIENTE, ahora).map { it.id })
    }

    @Test
    fun ordenarPorCreacion() {
        assertEquals(listOf(20L, 19L, 18L, 13L), filtrarVuelos(vuelos, "", OrdenVuelos.ULTIMOS_CREADOS, ahora).map { it.id })
        assertEquals(listOf(13L, 18L, 19L, 20L), filtrarVuelos(vuelos, "", OrdenVuelos.PRIMEROS_CREADOS, ahora).map { it.id })
    }

    @Test
    fun buscarRutaSinTildes() {
        assertEquals(listOf(13L, 19L), filtrarVuelos(vuelos, "cerrillos concepcion", OrdenVuelos.PROXIMOS, ahora).map { it.id })
    }

    @Test
    fun buscarPorId() {
        assertEquals(listOf(13L), filtrarVuelos(vuelos, "#13", OrdenVuelos.PROXIMOS, ahora).map { it.id })
        assertEquals(emptyList<VueloResponse>(), filtrarVuelos(vuelos, "#1", OrdenVuelos.PROXIMOS, ahora))
    }

    @Test
    fun buscarFechaHoraYEstado() {
        assertEquals(listOf(20L), filtrarVuelos(vuelos, "04/12/2026 03:05", OrdenVuelos.PROXIMOS, ahora).map { it.id })
        assertEquals(listOf(19L, 18L), filtrarVuelos(vuelos, "finalizado", OrdenVuelos.PROXIMOS, ahora).map { it.id })
    }

    @Test
    fun buscarSinResultados() {
        assertEquals(emptyList<VueloResponse>(), filtrarVuelos(vuelos, "Valparaiso", OrdenVuelos.PROXIMOS, ahora))
    }
    @Test
    fun separarVigentesEHistorial() {
        val registros = vuelos + VueloResponse(21, "2026-12-04", "04:00:00", 2, "CANCELADO", "Santiago", "Maipú") +
                VueloResponse(22, "2026-12-03", "14:40:00", 2, "CERRADO", "Santiago", "Maipú")
        assertEquals(listOf(20L, 13L, 22L), filtrarVuelos(registros, "", OrdenVuelos.PROXIMOS, ahora, GrupoVuelos.VIGENTES).map { it.id })
        assertEquals(listOf(21L, 19L, 18L), filtrarVuelos(registros, "", OrdenVuelos.PROXIMOS, ahora, GrupoVuelos.HISTORIAL).map { it.id })
        assertEquals(listOf(19L), filtrarVuelos(registros, "#19", OrdenVuelos.PROXIMOS, ahora, GrupoVuelos.HISTORIAL).map { it.id })
        assertEquals(emptyList<VueloResponse>(), filtrarVuelos(registros, "#19", OrdenVuelos.PROXIMOS, ahora, GrupoVuelos.VIGENTES))
    }
    @Test
    fun distinguirCuposPendientesDeAgotados() {
        assertEquals("Consultando", estadoCuposVuelo(null, true, false))
        assertEquals("Por confirmar", estadoCuposVuelo(null, false, false))
        assertEquals("Agotado", estadoCuposVuelo(0, false, false))
        assertEquals("Disponible", estadoCuposVuelo(3, false, false))
        assertEquals("Inscrito", estadoCuposVuelo(0, false, true))
    }

    @Test
    fun permitirInscripcionSoloConCuposConfirmados() {
        assertEquals(false, puedeInscribirse(null, false, true))
        assertEquals(false, puedeInscribirse(0, false, true))
        assertEquals(false, puedeInscribirse(3, true, true))
        assertEquals(false, puedeInscribirse(3, false, false))
        assertEquals(true, puedeInscribirse(3, false, true))
    }
}
