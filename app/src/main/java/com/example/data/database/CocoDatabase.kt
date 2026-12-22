package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PredictionEntity::class,
        ChatEntity::class,
        LimboResultEntity::class,
        LimboCollectionStateEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CocoDatabase : RoomDatabase() {
    abstract fun predictionDao(): PredictionDao
    abstract fun chatDao(): ChatDao
    abstract fun limboResultDao(): LimboResultDao
    abstract fun limboCollectionStateDao(): LimboCollectionStateDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `limbo_results` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sourceId` TEXT NOT NULL,
                        `sourceResultId` TEXT,
                        `multiplier` TEXT NOT NULL,
                        `sourceTimestamp` INTEGER,
                        `collectedAt` INTEGER NOT NULL,
                        `verificationStatus` TEXT NOT NULL,
                        `clientSeed` TEXT,
                        `revealedServerSeed` TEXT,
                        `serverSeedHash` TEXT,
                        `nonce` INTEGER
                    )
                """.trimIndent())
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_limbo_results_sourceId_sourceResultId` ON `limbo_results` (`sourceId`, `sourceResultId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_limbo_results_sourceTimestamp` ON `limbo_results` (`sourceTimestamp`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_limbo_results_collectedAt` ON `limbo_results` (`collectedAt`)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `limbo_collection_state` (
                        `sourceId` TEXT NOT NULL,
                        `enabled` INTEGER NOT NULL,
                        `lastSuccessfulPoll` INTEGER,
                        `lastResultCursor` TEXT,
                        `lastError` TEXT,
                        `healthStatus` TEXT NOT NULL,
                        PRIMARY KEY(`sourceId`)
                    )
                """.trimIndent())
            }
        }

        @Volatile
        private var INSTANCE: CocoDatabase? = null

        fun getDatabase(context: Context): CocoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CocoDatabase::class.java,
                    "coco_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}