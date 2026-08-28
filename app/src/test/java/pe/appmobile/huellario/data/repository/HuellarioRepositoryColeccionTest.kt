package pe.appmobile.huellario.data.repository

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
class HuellarioRepositoryColeccionTest {
    private lateinit var db: AppDatabase
    private lateinit var repository: HuellarioRepository

    @Before
    fun crearDb() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries().build()
        repository = HuellarioRepository(db)
    }

    @After
    fun cerrarDb() {
        db.close()
    }

    @Test
    fun `sin registros el huellario completo esta vacio`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        assertTrue(repository.obtenerHuellarioCompleto().isEmpty())
    }

    @Test
    fun `un registro confirmado aparece en el huellario completo con el nombre real del sendero`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        repository.confirmarRegistro("vicuna", "puna_alta", DescripcionNino(tamano = Tamano.MEDIANO), candidatosMostrados = 3)
        val huellario = repository.obtenerHuellarioCompleto()
        assertEquals(1, huellario.size)
        assertEquals("Vicuña", huellario.first().especie.nombreComun)
        assertEquals("La Puna Alta", huellario.first().nombreSendero)
    }

    @Test
    fun `el huellario completo se ordena del registro mas reciente al mas antiguo`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        repository.confirmarRegistro("vicuna", "puna_alta", DescripcionNino(), candidatosMostrados = 4)
        repository.confirmarRegistro("condor_andino", "puna_alta", DescripcionNino(), candidatosMostrados = 4)
        val huellario = repository.obtenerHuellarioCompleto()
        assertEquals("condor_andino", huellario.first().especie.id)
    }
}
