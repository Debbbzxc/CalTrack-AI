package com.chompmunk.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [CalorieEntry::class, WeightEntry::class], version = 3, exportSchema = false)
abstract class ChompmunkDatabase : RoomDatabase() {
    abstract fun calorieDao(): CalorieDao
    abstract fun weightDao(): WeightDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `weight_entries` (
                        `dateEpochDay` INTEGER NOT NULL,
                        `weightKg` REAL NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`dateEpochDay`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `calorie_entries` ADD COLUMN `syncId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE `calorie_entries` SET `syncId` = 'legacy-' || `id` || '-' || `createdAtMillis` WHERE `syncId` = ''")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_calorie_entries_syncId` ON `calorie_entries` (`syncId`)")
                db.execSQL("ALTER TABLE `calorie_entries` ADD COLUMN `updatedAtMillis` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `calorie_entries` SET `updatedAtMillis` = `createdAtMillis` WHERE `updatedAtMillis` = 0")
                db.execSQL("ALTER TABLE `calorie_entries` ADD COLUMN `deletedAtMillis` INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE `weight_entries` ADD COLUMN `deletedAtMillis` INTEGER DEFAULT NULL")
            }
        }

        @Volatile
        private var instance: ChompmunkDatabase? = null

        fun getInstance(context: Context): ChompmunkDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChompmunkDatabase::class.java,
                    "chompmunk.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
    }
}
