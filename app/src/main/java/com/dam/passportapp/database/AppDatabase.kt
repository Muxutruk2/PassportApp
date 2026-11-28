package com.dam.passportapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [VisitedCountryEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun visitedCountryDao(): VisitedCountryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // bookmark_table -> visited_country_table (adds the "note" column)
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS visited_country_table (" +
                            "code TEXT NOT NULL, " +
                            "name TEXT NOT NULL, " +
                            "capital TEXT NOT NULL, " +
                            "region TEXT NOT NULL, " +
                            "flagUrl TEXT NOT NULL, " +
                            "note TEXT NOT NULL, " +
                            "PRIMARY KEY(code))"
                )
                db.execSQL(
                    "INSERT INTO visited_country_table (code, name, capital, region, flagUrl, note) " +
                            "SELECT alpha, name, IFNULL(capital, ''), region, IFNULL(flags, ''), '' " +
                            "FROM bookmark_table"
                )
                db.execSQL("DROP TABLE bookmark_table")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "passportapp_database"
                ).addMigrations(MIGRATION_1_2).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
