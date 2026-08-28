package pe.appmobile.huellario.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorRegistroTest {
    @Test
    fun `crear un registro guarda especie sendero y fecha`() {
        val registro = MotorRegistro.crearRegistro("zorro_andino", "puna_alta", fecha = 1000L)
        assertEquals("zorro_andino", registro.especieId)
        assertEquals("puna_alta", registro.senderoId)
        assertEquals(1000L, registro.fecha)
    }

    @Test
    fun `un registro recien creado queda confirmado`() {
        val registro = MotorRegistro.crearRegistro("zorro_andino", "puna_alta", fecha = 1000L)
        assertTrue(registro.confirmado)
    }

    @Test
    fun `un registro con especie e id de sendero validos es valido`() {
        val registro = MotorRegistro.crearRegistro("zorro_andino", "puna_alta", fecha = 1000L)
        assertTrue(MotorRegistro.esRegistroValido(registro))
    }

    @Test
    fun `un registro con id de especie vacio no es valido`() {
        val registro = MotorRegistro.crearRegistro("", "puna_alta", fecha = 1000L)
        assertFalse(MotorRegistro.esRegistroValido(registro))
    }

    @Test
    fun `un registro con fecha cero o negativa no es valido`() {
        val registro = MotorRegistro.crearRegistro("zorro_andino", "puna_alta", fecha = 0L)
        assertFalse(MotorRegistro.esRegistroValido(registro))
    }
}
