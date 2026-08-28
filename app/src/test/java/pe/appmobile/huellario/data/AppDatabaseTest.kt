package pe.appmobile.huellario.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pe.appmobile.huellario.data.entity.CaracteristicaObservadaEntity
import pe.appmobile.huellario.data.entity.EspecieEntity
import pe.appmobile.huellario.data.entity.InsigniaEntity
import pe.appmobile.huellario.data.entity.RachaEntity
import pe.appmobile.huellario.data.entity.RegistroHuellarioEntity
import pe.appmobile.huellario.data.entity.RepasoPendienteEntity
import pe.appmobile.huellario.data.entity.SenderoEntity

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppDatabaseTest {
    private lateinit var db: AppDatabase

    @Before
    fun crearDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun cerrarDb() {
        db.close()
    }

    @Test
    fun `base de datos recien creada no tiene especies`() = runTest {
        assertTrue(db.especieDao().obtenerPorSendero("puna_alta").isEmpty())
    }

    @Test
    fun `insertar y leer especies de un sendero las devuelve completas`() = runTest {
        db.senderoDao().insertarTodos(listOf(SenderoEntity("puna_alta", "La Puna Alta", "Puna / altiplano", 2)))
        db.especieDao().insertarTodas(listOf(
            EspecieEntity("vicuna", "Vicuña", "Vicugna vicugna", "puna_alta", "MEDIANO", "Canela claro, vientre blanco", "pastizales abiertos", "pastando en manadas", "SECA,LLUVIOSA"),
        ))
        val especies = db.especieDao().obtenerPorSendero("puna_alta")
        assertEquals(1, especies.size)
        assertEquals("Vicuña", especies.first().nombreComun)
    }

    @Test
    fun `las especies solo devuelven las de su propio sendero`() = runTest {
        db.senderoDao().insertarTodos(listOf(
            SenderoEntity("puna_alta", "La Puna Alta", "Puna", 2),
            SenderoEntity("humedal", "El Humedal", "Humedal costero", 5),
        ))
        db.especieDao().insertarTodas(listOf(
            EspecieEntity("vicuna", "Vicuña", "Vicugna vicugna", "puna_alta", "MEDIANO", "x", "x", "x", "SECA,LLUVIOSA"),
            EspecieEntity("garza_blanca", "Garza blanca", "Ardea alba", "humedal", "GRANDE", "x", "x", "x", "SECA,LLUVIOSA"),
        ))
        assertEquals(1, db.especieDao().obtenerPorSendero("puna_alta").size)
    }

    @Test
    fun `borrar un sendero borra en cascada sus especies`() = runTest {
        db.senderoDao().insertarTodos(listOf(SenderoEntity("puna_alta", "La Puna Alta", "Puna", 2)))
        db.especieDao().insertarTodas(listOf(EspecieEntity("vicuna", "Vicuña", "Vicugna vicugna", "puna_alta", "MEDIANO", "x", "x", "x", "SECA,LLUVIOSA")))
        db.senderoDao().eliminar("puna_alta")
        assertTrue(db.especieDao().obtenerPorSendero("puna_alta").isEmpty())
    }

    @Test
    fun `un registro insertado queda en el historial`() = runTest {
        db.senderoDao().insertarTodos(listOf(SenderoEntity("puna_alta", "La Puna Alta", "Puna", 2)))
        db.especieDao().insertarTodas(listOf(EspecieEntity("vicuna", "Vicuña", "Vicugna vicugna", "puna_alta", "MEDIANO", "x", "x", "x", "SECA,LLUVIOSA")))
        db.registroHuellarioDao().insertar(RegistroHuellarioEntity(especieId = "vicuna", senderoId = "puna_alta", fecha = 1000L, confirmado = true))
        assertEquals(1, db.registroHuellarioDao().obtenerTodos().size)
    }

    @Test
    fun `una caracteristica observada queda asociada a su registro`() = runTest {
        db.senderoDao().insertarTodos(listOf(SenderoEntity("puna_alta", "La Puna Alta", "Puna", 2)))
        db.especieDao().insertarTodas(listOf(EspecieEntity("vicuna", "Vicuña", "Vicugna vicugna", "puna_alta", "MEDIANO", "x", "x", "x", "SECA,LLUVIOSA")))
        val registroId = db.registroHuellarioDao().insertar(RegistroHuellarioEntity(especieId = "vicuna", senderoId = "puna_alta", fecha = 1000L, confirmado = true))
        db.caracteristicaObservadaDao().insertar(
            CaracteristicaObservadaEntity(registroId = registroId, tamanoObservado = "MEDIANO", colorObservado = "canela", dondeObservado = "pastizal", conductaObservada = "pastando", candidatosMostrados = 2),
        )
        val caracteristica = db.caracteristicaObservadaDao().obtenerPorRegistro(registroId)
        assertEquals(2, caracteristica?.candidatosMostrados)
    }

    @Test
    fun `marcar una insignia como obtenida la refleja en los ids ganados`() = runTest {
        db.insigniaDao().insertarTodas(listOf(InsigniaEntity("primer_rastro", "Primer Rastro", "Registrar la primera especie", fechaObtenida = null)))
        assertTrue(db.insigniaDao().obtenerIdsGanadas().isEmpty())
        db.insigniaDao().marcarObtenida("primer_rastro", fecha = 5000L)
        assertEquals(listOf("primer_rastro"), db.insigniaDao().obtenerIdsGanadas())
    }

    @Test
    fun `guardar la racha dos veces reemplaza el valor anterior`() = runTest {
        db.rachaDao().guardar(RachaEntity(diasConsecutivos = 1, ultimaFechaActividad = 1000L))
        db.rachaDao().guardar(RachaEntity(diasConsecutivos = 2, ultimaFechaActividad = 2000L))
        assertEquals(2, db.rachaDao().obtener()?.diasConsecutivos)
    }

    @Test
    fun `sin racha guardada todavia obtener devuelve null`() = runTest {
        assertNull(db.rachaDao().obtener())
    }

    @Test
    fun `un item de repaso solo aparece pendiente para hoy cuando su fecha ya llego`() = runTest {
        val unDia = 24L * 60 * 60 * 1000
        db.repasoPendienteDao().guardar(RepasoPendienteEntity("vicuna", fechaUltimoFallo = 0L, intervaloDias = 1, proximaRevision = unDia))
        assertTrue(db.repasoPendienteDao().obtenerPendientesParaHoy(hoy = unDia - 1000).isEmpty())
        assertEquals(1, db.repasoPendienteDao().obtenerPendientesParaHoy(hoy = unDia).size)
    }
}
