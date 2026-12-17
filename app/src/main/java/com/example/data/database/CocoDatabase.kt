package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PredictionEntity::class, ChatEntity::class, CrashRoundEntity::class],
    version = 2,
    exportSchema = false
)
abstract class CocoDatabase : RoomDatabase() {
    abstract fun predictionDao(): PredictionDao
    abstract fun chatDao(): ChatDao
    abstract fun crashRoundDao(): CrashRoundDao

    companion object {
        /** Adds Crash-round storage without deleting existing local prediction/chat history. */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS crash_rounds (
                        roundId TEXT NOT NULL,
                        multiplier REAL NOT NULL,
                        timestamp INTEGER NOT NULL,
                        source TEXT NOT NULL,
                        verified INTEGER NOT NULL,
                        PRIMARY KEY(roundId)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_crash_rounds_timestamp ON crash_rounds(timestamp)"
                )
            }
        }

        @Volatile
        private var INSTANCE: CocoDatabase? = null

        fun getDatabase(context: Context): CocoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CocoDatabase::class.java,
                    "coco_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
