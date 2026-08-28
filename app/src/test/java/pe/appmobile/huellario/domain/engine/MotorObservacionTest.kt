package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.DescripcionNino
import pe.appmobile.huellario.domain.model.Especie
import pe.appmobile.huellario.domain.model.Tamano
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorObservacionTest {
    private val zorroAndino = Especie(
        id = "zorro_andino", nombreComun = "Zorro andino", senderoId = "puna_alta",
        tamano = Tamano.MEDIANO, colorDominante = "canela", donde = "pastizal", conducta = "corriendo",
    )
    private val vizcacha = Especie(
        id = "vizcacha", nombreComun = "Vizcacha", senderoId = "puna_alta",
        tamano = Tamano.MEDIANO, colorDominante = "gris", donde = "roca", conducta = "asoleandose",
    )
    private val condor = Especie(
        id = "condor", nombreComun = "Cóndor andino", senderoId = "puna_alta",
        tamano = Tamano.GRANDE, colorDominante = "negro", donde = "cielo", conducta = "planeando",
    )
    private val picaflor = Especie(
        id = "picaflor", nombreComun = "Picaflor de puna", senderoId = "puna_alta",
        tamano = Tamano.PEQUENO, colorDominante = "verde", donde = "flor", conducta = "volando",
    )
    private val especiesDelSendero = listOf(zorroAndino, vizcacha, condor, picaflor)

    @Test
    fun `describir los 4 rasgos correctos da una lista de un solo candidato`() {
        val descripcion = DescripcionNino(Tamano.MEDIANO, "canela", "pastizal", "corriendo")
        val candidatos = MotorObservacion.reducirCandidatos(especiesDelSendero, zorroAndino, descripcion)
        assertEquals(1, candidatos.size)
        assertEquals(zorroAndino, candidatos.first())
    }

    @Test
    fun `acertar 3 de 4 rasgos da una lista de dos candidatos que incluye a la especie real`() {
        val descripcion = DescripcionNino(Tamano.MEDIANO, "canela", "pastizal", conducta = "volando")
        val candidatos = MotorObservacion.reducirCandidatos(especiesDelSendero, zorroAndino, descripcion)
        assertEquals(2, candidatos.size)
        assertTrue(zorroAndino in candidatos)
    }

    @Test
    fun `acertar 2 de 4 rasgos da una lista de tres candidatos que incluye a la especie real`() {
        val descripcion = DescripcionNino(Tamano.MEDIANO, "canela", donde = "roca", conducta = "volando")
        val candidatos = MotorObservacion.reducirCandidatos(especiesDelSendero, zorroAndino, descripcion)
        assertEquals(3, candidatos.size)
        assertTrue(zorroAndino in candidatos)
    }

    @Test
    fun `describir todo mal igual devuelve una lista que incluye la especie real`() {
        val descripcion = DescripcionNino(Tamano.GRANDE, "verde", "cielo", "asoleandose")
        val candidatos = MotorObservacion.reducirCandidatos(especiesDelSendero, zorroAndino, descripcion)
        assertTrue(zorroAndino in candidatos)
    }

    @Test
    fun `sin describir nada la lista es la mas larga posible pero acotada a 4`() {
        val descripcion = DescripcionNino()
        val candidatos = MotorObservacion.reducirCandidatos(especiesDelSendero, zorroAndino, descripcion)
        assertEquals(4, candidatos.size)
    }

    @Test
    fun `los candidatos nunca incluyen especies de otro sendero`() {
        val especieDeOtroSendero = zorroAndino.copy(id = "zorro_costero", senderoId = "costa_rocosa")
        val descripcion = DescripcionNino(Tamano.MEDIANO, "canela", "pastizal", "corriendo")
        val candidatos = MotorObservacion.reducirCandidatos(
            especiesDelSendero + especieDeOtroSendero, zorroAndino, descripcion,
        )
        assertTrue(especieDeOtroSendero !in candidatos)
    }

    @Test
    fun `la comparacion de color no distingue mayusculas de minusculas`() {
        val descripcion = DescripcionNino(colorDominante = "CANELA")
        val candidatos = MotorObservacion.reducirCandidatos(especiesDelSendero, zorroAndino, descripcion)
        assertTrue(zorroAndino in candidatos)
    }

    @Test
    fun `con un sendero de una sola especie la lista nunca excede el total disponible`() {
        val descripcion = DescripcionNino()
        val candidatos = MotorObservacion.reducirCandidatos(listOf(zorroAndino), zorroAndino, descripcion)
        assertEquals(1, candidatos.size)
    }
}
