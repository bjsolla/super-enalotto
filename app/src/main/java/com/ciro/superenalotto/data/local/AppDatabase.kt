package com.ciro.superenalotto.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EstrazioneEntity::class, GiocataEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun estrazioneDao(): EstrazioneDao
    abstract fun giocataDao(): GiocataDao

    companion object {
        @Volatile
        private var ISTANZA: AppDatabase? = null

        fun ottieni(context: Context): AppDatabase =
            ISTANZA ?: synchronized(this) {
                ISTANZA ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "superenalotto.db"
                ).build().also { ISTANZA = it }
            }
    }
}
