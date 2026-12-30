package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [PredictionEntity::class, ChatEntity::class, VerifiedCrashRoundEntity::class], version = 2, exportSchema = false)
abstract class CocoDatabase : RoomDatabase() {
    abstract fun predictionDao(): PredictionDao
    abstract fun chatDao(): ChatDao
    abstract fun verifiedCrashRoundDao(): VerifiedCrashRoundDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS verified_crash_rounds (gameHash TEXT NOT NULL, roundIndex INTEGER NOT NULL, calculatedBust REAL NOT NULL, verificationStatus TEXT NOT NULL, PRIMARY KEY(gameHash))")
            }
        }
        @Volatile private var INSTANCE: CocoDatabase? = null
        fun getDatabase(context: Context): CocoDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, CocoDatabase::class.java, "coco_database")
                .addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
        }
    }
}
