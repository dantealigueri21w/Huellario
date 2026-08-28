package pe.appmobile.huellario.data

import androidx.room.Database
import androidx.room.RoomDatabase
import pe.appmobile.huellario.data.dao.CaracteristicaObservadaDao
import pe.appmobile.huellario.data.dao.EspecieDao
import pe.appmobile.huellario.data.dao.InsigniaDao
import pe.appmobile.huellario.data.dao.PerfilDao
import pe.appmobile.huellario.data.dao.RachaDao
import pe.appmobile.huellario.data.dao.RegistroHuellarioDao
import pe.appmobile.huellario.data.dao.RepasoPendienteDao
import pe.appmobile.huellario.data.dao.SenderoDao
import pe.appmobile.huellario.data.entity.CaracteristicaObservadaEntity
import pe.appmobile.huellario.data.entity.EspecieEntity
import pe.appmobile.huellario.data.entity.InsigniaEntity
import pe.appmobile.huellario.data.entity.PerfilEntity
import pe.appmobile.huellario.data.entity.RachaEntity
import pe.appmobile.huellario.data.entity.RegistroHuellarioEntity
import pe.appmobile.huellario.data.entity.RepasoPendienteEntity
import pe.appmobile.huellario.data.entity.SenderoEntity

@Database(
    entities = [
        PerfilEntity::class,
        SenderoEntity::class,
        EspecieEntity::class,
        RegistroHuellarioEntity::class,
        CaracteristicaObservadaEntity::class,
        InsigniaEntity::class,
        RachaEntity::class,
        RepasoPendienteEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun perfilDao(): PerfilDao
    abstract fun senderoDao(): SenderoDao
    abstract fun especieDao(): EspecieDao
    abstract fun registroHuellarioDao(): RegistroHuellarioDao
    abstract fun caracteristicaObservadaDao(): CaracteristicaObservadaDao
    abstract fun insigniaDao(): InsigniaDao
    abstract fun rachaDao(): RachaDao
    abstract fun repasoPendienteDao(): RepasoPendienteDao
}
