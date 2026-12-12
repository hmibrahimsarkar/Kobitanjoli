package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DownloadedPoem::class],
    version = 1,
    exportSchema = false
)
abstract class KobitanjoliDatabase : RoomDatabase() {
    abstract fun kobitanjoliDao(): KobitanjoliDao

    companion object {
        @Volatile
        private var INSTANCE: KobitanjoliDatabase? = null

        fun getDatabase(context: Context): KobitanjoliDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KobitanjoliDatabase::class.java,
                    "kobitanjoli_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
