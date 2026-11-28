package com.dam.passportapp.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitedCountryDao {
    // Mi pasaporte
    @Query("SELECT * FROM visited_country_table ORDER BY name COLLATE NOCASE ASC")
    fun getAllVisited(): Flow<List<VisitedCountryEntity>>

    // Lista de países (icono) y Ajustes (contador)
    @Query("SELECT code FROM visited_country_table")
    fun getVisitedCodes(): Flow<List<String>>

    // Detalle (icono del FAB)
    @Query("SELECT * FROM visited_country_table WHERE code = :code")
    suspend fun getVisited(code: String): VisitedCountryEntity?

    // Detalle (FAB)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(country: VisitedCountryEntity)

    // Mi pasaporte
    @Update
    suspend fun update(country: VisitedCountryEntity)

    // Detalle (FAB) y Mi pasaporte
    @Delete
    suspend fun delete(country: VisitedCountryEntity)

    // Ajustes
    @Query("DELETE FROM visited_country_table")
    suspend fun deleteAll()
}
