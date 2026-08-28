package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.DescripcionNino
import pe.appmobile.huellario.domain.model.Especie
import pe.appmobile.huellario.domain.model.Rasgo
import pe.appmobile.huellario.domain.model.Tamano
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MotorObservacionRasgoNoCoincidenteTest {
    private val vicuna = Especie(
        id = "vicuna", nombreComun = "Vicuña", senderoId = "puna_alta",
        tamano = Tamano.MEDIANO, colorDominante = "canela", donde = "pastizal", conducta = "pastando",
    )

    @Test
    fun `sin ningun rasgo descrito no hay rasgo que senalar`() {
        assertNull(MotorObservacion.primerRasgoNoCoincidente(DescripcionNino(), vicuna))
    }

    @Test
    fun `el tamano equivocado se senala primero, antes que otros rasgos tambien equivocados`() {
        val descripcion = DescripcionNino(tamano = Tamano.GRANDE, colorDominante = "negro")
        assertEquals(Rasgo.TAMANO, MotorObservacion.primerRasgoNoCoincidente(descripcion, vicuna))
    }

    @Test
    fun `si el tamano coincide pero el color no, se senala el color`() {
        val descripcion = DescripcionNino(tamano = Tamano.MEDIANO, colorDominante = "negro")
        assertEquals(Rasgo.COLOR, MotorObservacion.primerRasgoNoCoincidente(descripcion, vicuna))
    }

    @Test
    fun `si tamano y color coinciden pero el donde no, se senala el donde`() {
        val descripcion = DescripcionNino(tamano = Tamano.MEDIANO, colorDominante = "canela", donde = "cielo")
        assertEquals(Rasgo.DONDE, MotorObservacion.primerRasgoNoCoincidente(descripcion, vicuna))
    }

    @Test
    fun `si todo coincide salvo la conducta, se senala la conducta`() {
        val descripcion = DescripcionNino(Tamano.MEDIANO, "canela", "pastizal", "volando")
        assertEquals(Rasgo.CONDUCTA, MotorObservacion.primerRasgoNoCoincidente(descripcion, vicuna))
    }

    @Test
    fun `si todos los rasgos descritos coinciden no hay rasgo que senalar`() {
        val descripcion = DescripcionNino(Tamano.MEDIANO, "canela", "pastizal", "pastando")
        assertNull(MotorObservacion.primerRasgoNoCoincidente(descripcion, vicuna))
    }
}
