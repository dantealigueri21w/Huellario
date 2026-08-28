package pe.appmobile.huellario.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pe.appmobile.huellario.data.AppDatabase
import pe.appmobile.huellario.data.entity.RegistroHuellarioEntity

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HuellarioRepositoryHomeTest {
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
    fun `sin registros los 8 senderos aparecen con progreso cero`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        val senderos = repository.obtenerSenderosConProgreso()
        assertEquals(8, senderos.size)
        assertEquals(0, senderos.first().especiesRegistradas)
        assertEquals(5, senderos.first().totalEspecies)
    }

    @Test
    fun `registrar dos especies distintas del mismo sendero refleja 2 en su progreso`() = runTest {
        repository.sembrarSiEsPrimerLanzamiento()
        val primerSendero = repository.obtenerSenderosConProgreso().first().sendero.id
        val especies = repository.obtenerEspeciesDeSendero(primerSendero)
        db.registroHuellarioDao().insertar(
            RegistroHuellarioEntity(especieId = especies[0].id, senderoId = primerSendero, fecha = 1000L, confirmado = true),
        )
        db.registroHuellarioDao().insertar(
            RegistroHuellarioEntity(especieId = especies[1].id, senderoId = primerSendero, fecha = 2000L, confirmado = true),
        )
        val progreso = repository.obtenerSenderosConProgreso().first { it.sendero.id == primerSendero }
        assertEquals(2, progreso.especiesRegistradas)
    }
}
