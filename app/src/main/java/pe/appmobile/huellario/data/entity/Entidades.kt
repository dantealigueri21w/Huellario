package pe.appmobile.huellario.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "perfil")
data class PerfilEntity(
    @PrimaryKey val id: Int = 1,
    val alias: String,
    val avatarId: Int,
)

@Entity(tableName = "sendero")
data class SenderoEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val habitat: String,
    val orden: Int,
)

@Entity(
    tableName = "especie",
    foreignKeys = [
        ForeignKey(
            entity = SenderoEntity::class,
            parentColumns = ["id"],
            childColumns = ["senderoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("senderoId")],
)
data class EspecieEntity(
    @PrimaryKey val id: String,
    val nombreComun: String,
    val nombreCientifico: String,
    val senderoId: String,
    val tamano: String,
    val colorDominante: String,
    val donde: String,
    val conducta: String,
    val epocasDisponiblesCsv: String,
    val grupo: String = "AVE",
)

@Entity(
    tableName = "registro_huellario",
    foreignKeys = [
        ForeignKey(entity = EspecieEntity::class, parentColumns = ["id"], childColumns = ["especieId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = SenderoEntity::class, parentColumns = ["id"], childColumns = ["senderoId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("especieId"), Index("senderoId")],
)
data class RegistroHuellarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val especieId: String,
    val senderoId: String,
    val fecha: Long,
    val confirmado: Boolean,
)

@Entity(
    tableName = "caracteristica_observada",
    foreignKeys = [
        ForeignKey(entity = RegistroHuellarioEntity::class, parentColumns = ["id"], childColumns = ["registroId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("registroId")],
)
data class CaracteristicaObservadaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val registroId: Long,
    val tamanoObservado: String?,
    val colorObservado: String?,
    val dondeObservado: String?,
    val conductaObservada: String?,
    val candidatosMostrados: Int,
)

@Entity(tableName = "insignia")
data class InsigniaEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val descripcion: String,
    val fechaObtenida: Long?,
)

@Entity(tableName = "racha")
data class RachaEntity(
    @PrimaryKey val id: Int = 1,
    val diasConsecutivos: Int,
    val ultimaFechaActividad: Long,
)

@Entity(tableName = "repaso_pendiente")
data class RepasoPendienteEntity(
    @PrimaryKey val itemId: String,
    val fechaUltimoFallo: Long,
    val intervaloDias: Int,
    val proximaRevision: Long,
)
