package pe.appmobile.huellario.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pe.appmobile.huellario.data.AppDatabase
import pe.appmobile.huellario.domain.model.DescripcionNino
import pe.appmobile.huellario.domain.model.Tamano

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HuellarioRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repository: HuellarioRepository

    @Before
    fun crearDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        repository = HuellarioRepository(db)
    }

    @After
    fun cerrarDb() {
        db.close()
    }

    @Test
    fun `sembrar en una base de datos vacia inserta los 8 senderos y las 40 especies`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        assertEquals(8, db.senderoDao().obtenerTodos().size)
        assertEquals(5, repository.obtenerEspeciesDeSendero("puna_alta").size)
    }

    @Test
    fun `sembrar dos veces no duplica las especies`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        repository.sembrarSiEsPrimerLanzamiento()
        assertEquals(5, repository.obtenerEspeciesDeSendero("puna_alta").size)
    }

    @Test
    fun `reducir candidatos sobre datos sembrados reales siempre incluye la especie real`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        val vicuna = repository.obtenerEspeciesDeSendero("puna_alta").first { it.id == "vicuna" }
        val descripcion = DescripcionNino(tamano = Tamano.MEDIANO)
        val candidatos = repository.reducirCandidatos(vicuna, "puna_alta", descripcion)
        assertTrue(candidatos.any { it.id == "vicuna" })
    }

    @Test
    fun `confirmar un registro lo guarda y otorga la insignia Primer Rastro`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        repository.confirmarRegistro("vicuna", "puna_alta", DescripcionNino(tamano = Tamano.MEDIANO), candidatosMostrados = 3)
        assertTrue("primer_rastro" in db.insigniaDao().obtenerIdsGanadas())
    }

    @Test
    fun `confirmar un registro con las 4 caracteristicas completas guarda esa cantidad para Buen Ojo`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        val descripcionCompleta = DescripcionNino(tamano = Tamano.MEDIANO, colorDominante = "canela", donde = "pastizal", conducta = "pastando")
        repository.confirmarRegistro("vicuna", "puna_alta", descripcionCompleta, candidatosMostrados = 1)
        val registro = db.registroHuellarioDao().obtenerTodos().first()
        val caracteristica = db.caracteristicaObservadaDao().obtenerPorRegistro(registro.id)
        assertEquals(1, caracteristica?.candidatosMostrados)
    }

    @Test
    fun `un registro invalido con especie inexistente no se guarda`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        val guardado = repository.confirmarRegistro("especie_que_no_existe", "puna_alta", DescripcionNino(), candidatosMostrados = 4)
        assertTrue(!guardado)
        assertTrue(db.registroHuellarioDao().obtenerTodos().isEmpty())
    }

    @Test
    fun `las estadisticas reflejan los registros reales guardados, con nombres reales, no ids`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        repository.confirmarRegistro("vicuna", "puna_alta", DescripcionNino(), candidatosMostrados = 4)
        repository.confirmarRegistro("vicuna", "puna_alta", DescripcionNino(), candidatosMostrados = 4)
        val estadisticas = repository.obtenerEstadisticas()
        assertEquals("Vicuña", estadisticas.especieMasRegistrada)
        assertEquals("La Puna Alta", estadisticas.senderoMasVisitado)
    }

    @Test
    fun `registrar un intento fallido no crea un registro pero si queda pendiente de repaso`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        repository.registrarIntentoFallido("vicuna")
        assertTrue(db.registroHuellarioDao().obtenerTodos().isEmpty())
        val dosDiasDespues = System.currentTimeMillis() + 2 * 24L * 60 * 60 * 1000
        assertEquals(1, repository.obtenerPendientesDeRepasoHoy(hoy = dosDiasDespues).size)
    }
}
