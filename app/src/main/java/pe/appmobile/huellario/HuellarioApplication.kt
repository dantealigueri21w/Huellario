package pe.appmobile.huellario

import android.app.Application
import androidx.room.Room
import pe.appmobile.huellario.data.AppDatabase
import pe.appmobile.huellario.data.repository.HuellarioRepository

class HuellarioApplication : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var repository: HuellarioRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(this, AppDatabase::class.java, "huellario.db").build()
        repository = HuellarioRepository(database)
    }
}
