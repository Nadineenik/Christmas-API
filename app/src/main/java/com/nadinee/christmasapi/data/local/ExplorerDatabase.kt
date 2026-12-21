package com.nadinee.christmasapi.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [RequestHistoryEntity::class], version = 1, exportSchema = false)
abstract class ExplorerDatabase : RoomDatabase() {
    abstract fun historyDao(): RequestHistoryDao

    companion object {
        @Volatile
        private var instance: ExplorerDatabase? = null

        fun getInstance(context: Context): ExplorerDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExplorerDatabase::class.java,
                    "christmas_api_explorer.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
