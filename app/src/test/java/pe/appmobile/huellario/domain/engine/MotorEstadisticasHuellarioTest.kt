package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.RegistroHuellario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MotorEstadisticasHuellarioTest {
    private fun registro(especie: String, sendero: String, fecha: Long = 0L) =
        RegistroHuellario(especie, sendero, fecha, confirmado = true)

    @Test
    fun `sin registros no hay especie mas vista`() {
        assertNull(MotorEstadisticasHuellario.especieMasRegistrada(emptyList()))
    }

    @Test
    fun `la especie mas registrada es la que mas veces aparece en el historial`() {
        val historial = listOf(
            registro("zorro_andino", "puna_alta"),
            registro("zorro_andino", "puna_alta"),
            registro("vizcacha", "puna_alta"),
        )
        assertEquals("zorro_andino", MotorEstadisticasHuellario.especieMasRegistrada(historial))
    }

    @Test
    fun `sin registros no hay sendero mas visitado`() {
        assertNull(MotorEstadisticasHuellario.senderoMasVisitado(emptyList()))
    }

    @Test
    fun `el sendero mas visitado es el que mas registros acumula`() {
        val historial = listOf(
            registro("zorro_andino", "puna_alta"),
            registro("rana_cusco", "bosque_niebla"),
            registro("vizcacha", "puna_alta"),
        )
        assertEquals("puna_alta", MotorEstadisticasHuellario.senderoMasVisitado(historial))
    }

    @Test
    fun `el total de especies distintas no cuenta repetidos`() {
        val historial = listOf(
            registro("zorro_andino", "puna_alta"),
            registro("zorro_andino", "puna_alta"),
            registro("vizcacha", "puna_alta"),
        )
        assertEquals(2, MotorEstadisticasHuellario.totalEspeciesDistintasRegistradas(historial))
    }

    @Test
    fun `el total de especies distintas es cero sin registros`() {
        assertEquals(0, MotorEstadisticasHuellario.totalEspeciesDistintasRegistradas(emptyList()))
    }
}
