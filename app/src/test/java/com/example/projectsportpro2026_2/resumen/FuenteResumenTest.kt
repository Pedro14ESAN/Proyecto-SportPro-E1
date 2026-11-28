package com.example.projectsportpro2026_2.resumen

import com.example.projectsportpro2026_2.datos.modelo.evento.EventoPartido
import com.example.projectsportpro2026_2.datos.modelo.evento.TipoEventoCatalogo
import com.example.projectsportpro2026_2.datos.modelo.partido.EstadoPartido
import com.example.projectsportpro2026_2.datos.modelo.partido.Partido
import com.example.projectsportpro2026_2.datos.partido.planificarCambioEstado
import com.example.projectsportpro2026_2.datos.resumen.FuenteResumen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FuenteResumenTest {

    private fun evento(id: String, codigo: String, minuto: Int) =
        EventoPartido(id = id, idPartido = "p1", codigoTipoEvento = codigo, minuto = minuto)

    private val gol = evento("g1", "GOL", 10)
    private val tarjeta = evento("t1", "TARJETA_AMARILLA", 20)

    @Test fun inicioAutomaticoNoCuentaComoEventoDeJuego() {
        val partido = Partido(id = "p1", idAcademia = "a1", estado = EstadoPartido.PROGRAMADO)
        val tipo = TipoEventoCatalogo(id = "t-inicio", codigo = "INICIO", nombre = "Inicio")
        val inicioAutomatico = checkNotNull(
            planificarCambioEstado(partido, EstadoPartido.EN_CURSO, false, tipo, "autor", 1000, "disp")
                ?.eventoInicio
        )
        val inicioConCodigoAutomatico = evento("ia", "INICIO_AUTOMATICO", 1)

        val eventos = listOf(inicioAutomatico, inicioConCodigoAutomatico, gol)

        assertEquals(listOf(gol), FuenteResumen.eventosDeJuego(eventos))
        assertFalse(FuenteResumen.suficientes(eventos))
    }

    @Test fun conDosEventosDeJuegoMasControlesEsSuficiente() {
        val eventos = listOf(
            evento("ia", "INICIO_AUTOMATICO", 1),
            gol,
            tarjeta,
            evento("f", "FIN", 90)
        )
        assertEquals(listOf(gol, tarjeta), FuenteResumen.eventosDeJuego(eventos))
    }
}
