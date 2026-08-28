package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.Epoca
import pe.appmobile.huellario.domain.model.Especie
import pe.appmobile.huellario.domain.model.Tamano
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorEpocaSimuladaTest {
    private fun especie(id: String, epocas: Set<Epoca>) = Especie(
        id = id, nombreComun = id, senderoId = "s1",
        tamano = Tamano.MEDIANO, colorDominante = "x", donde = "x", conducta = "x",
        epocasDisponibles = epocas,
    )

    @Test
    fun `una especie disponible todo el ano aparece en ambas epocas`() {
        val todoElAno = especie("ave_comun", setOf(Epoca.SECA, Epoca.LLUVIOSA))
        assertTrue("ave_comun" in MotorEpocaSimulada.especiesDisponibles(listOf(todoElAno), Epoca.SECA))
        assertTrue("ave_comun" in MotorEpocaSimulada.especiesDisponibles(listOf(todoElAno), Epoca.LLUVIOSA))
    }

    @Test
    fun `una especie solo de epoca lluviosa no aparece en epoca seca`() {
        val migratoria = especie("gaviota_franklin", setOf(Epoca.LLUVIOSA))
        val disponibles = MotorEpocaSimulada.especiesDisponibles(listOf(migratoria), Epoca.SECA)
        assertTrue("gaviota_franklin" !in disponibles)
    }

    @Test
    fun `una especie solo de epoca lluviosa si aparece en epoca lluviosa`() {
        val migratoria = especie("gaviota_franklin", setOf(Epoca.LLUVIOSA))
        val disponibles = MotorEpocaSimulada.especiesDisponibles(listOf(migratoria), Epoca.LLUVIOSA)
        assertEquals(1, disponibles.size)
    }

    @Test
    fun `sin especies registradas no hay disponibles en ninguna epoca`() {
        assertEquals(0, MotorEpocaSimulada.especiesDisponibles(emptyList(), Epoca.SECA).size)
    }
}
