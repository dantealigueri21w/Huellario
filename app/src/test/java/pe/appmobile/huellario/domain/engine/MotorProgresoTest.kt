package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.RegistroHuellario
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorProgresoTest {
    private fun registro(especie: String, sendero: String, fecha: Long = 0L) =
        RegistroHuellario(especie, sendero, fecha, confirmado = true)

    @Test
    fun `sin registros no hay insignias nuevas`() {
        val nuevas = MotorProgreso.calcularNuevasInsignias(emptyList(), emptySet())
        assertTrue(nuevas.isEmpty())
    }

    @Test
    fun `el primer registro otorga Primer Rastro`() {
        val nuevas = MotorProgreso.calcularNuevasInsignias(listOf(registro("e1", "s1")), emptySet())
        assertTrue("primer_rastro" in nuevas)
    }

    @Test
    fun `Primer Rastro no se repite si ya estaba ganada`() {
        val nuevas = MotorProgreso.calcularNuevasInsignias(listOf(registro("e1", "s1")), setOf("primer_rastro"))
        assertFalse("primer_rastro" in nuevas)
    }

    @Test
    fun `registrar en los 8 senderos distintos otorga Sendero Completo`() {
        val historial = (1..8).map { registro("e$it", "sendero$it") }
        val nuevas = MotorProgreso.calcularNuevasInsignias(historial, setOf("primer_rastro"))
        assertTrue("sendero_completo" in nuevas)
    }

    @Test
    fun `7 senderos distintos no otorgan Sendero Completo todavia`() {
        val historial = (1..7).map { registro("e$it", "sendero$it") }
        val nuevas = MotorProgreso.calcularNuevasInsignias(historial, setOf("primer_rastro"))
        assertFalse("sendero_completo" in nuevas)
    }

    @Test
    fun `calcularRacha cuenta dias consecutivos con al menos un registro`() {
        val unDia = 24L * 60 * 60 * 1000
        val historial = listOf(registro("e1", "s1", 0L), registro("e2", "s1", unDia))
        org.junit.Assert.assertEquals(2, MotorProgreso.calcularRacha(historial, hoy = unDia))
    }
}
