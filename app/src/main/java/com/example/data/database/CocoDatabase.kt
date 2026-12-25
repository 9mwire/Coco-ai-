package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PredictionEntity::class, ChatEntity::class], version = 1, exportSchema = false)
abstract class CocoDatabase : RoomDatabase() {
    abstract fun predictionDao(): PredictionDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: CocoDatabase? = null

        fun getDatabase(context: Context): CocoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CocoDatabase::class.java,
                    "coco_database"
                )
                    // Never erase a user's saved Crash history automatically.
                    // Add explicit Room migrations before increasing the DB version.
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
