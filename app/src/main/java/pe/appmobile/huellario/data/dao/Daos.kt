package pe.appmobile.huellario.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pe.appmobile.huellario.data.entity.CaracteristicaObservadaEntity
import pe.appmobile.huellario.data.entity.EspecieEntity
import pe.appmobile.huellario.data.entity.InsigniaEntity
import pe.appmobile.huellario.data.entity.PerfilEntity
import pe.appmobile.huellario.data.entity.RachaEntity
import pe.appmobile.huellario.data.entity.RegistroHuellarioEntity
import pe.appmobile.huellario.data.entity.RepasoPendienteEntity
import pe.appmobile.huellario.data.entity.SenderoEntity

@Dao
interface PerfilDao {
    @Query("SELECT * FROM perfil WHERE id = 1")
    suspend fun obtener(): PerfilEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(perfil: PerfilEntity)
}

@Dao
interface SenderoDao {
    @Query("SELECT * FROM sendero ORDER BY orden")
    suspend fun obtenerTodos(): List<SenderoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(senderos: List<SenderoEntity>)

    @Query("DELETE FROM sendero WHERE id = :id")
    suspend fun eliminar(id: String)
}

@Dao
interface EspecieDao {
    @Query("SELECT * FROM especie WHERE senderoId = :senderoId")
    suspend fun obtenerPorSendero(senderoId: String): List<EspecieEntity>

    @Query("SELECT * FROM especie WHERE id = :id")
    suspend fun obtenerPorId(id: String): EspecieEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(especies: List<EspecieEntity>)
}

@Dao
interface RegistroHuellarioDao {
    @Insert
    suspend fun insertar(registro: RegistroHuellarioEntity): Long

    @Query("SELECT * FROM registro_huellario ORDER BY fecha")
    suspend fun obtenerTodos(): List<RegistroHuellarioEntity>
}

@Dao
interface CaracteristicaObservadaDao {
    @Insert
    suspend fun insertar(caracteristica: CaracteristicaObservadaEntity)

    @Query("SELECT * FROM caracteristica_observada WHERE registroId = :registroId")
    suspend fun obtenerPorRegistro(registroId: Long): CaracteristicaObservadaEntity?
}

@Dao
interface InsigniaDao {
    @Query("SELECT * FROM insignia")
    suspend fun obtenerTodas(): List<InsigniaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(insignias: List<InsigniaEntity>)

    @Query("UPDATE insignia SET fechaObtenida = :fecha WHERE id = :insigniaId")
    suspend fun marcarObtenida(insigniaId: String, fecha: Long)

    @Query("SELECT id FROM insignia WHERE fechaObtenida IS NOT NULL")
    suspend fun obtenerIdsGanadas(): List<String>
}

@Dao
interface RachaDao {
    @Query("SELECT * FROM racha WHERE id = 1")
    suspend fun obtener(): RachaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(racha: RachaEntity)
}

@Dao
interface RepasoPendienteDao {
    @Query("SELECT * FROM repaso_pendiente WHERE proximaRevision <= :hoy")
    suspend fun obtenerPendientesParaHoy(hoy: Long): List<RepasoPendienteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: RepasoPendienteEntity)

    @Query("SELECT * FROM repaso_pendiente WHERE itemId = :itemId")
    suspend fun obtenerPorId(itemId: String): RepasoPendienteEntity?
}
