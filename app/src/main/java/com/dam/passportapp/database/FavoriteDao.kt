package com.dam.passportapp.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_table WHERE alpha = :id")
    suspend fun getFavorite(id: String): FavoriteEntity?
    @Query("SELECT alpha FROM favorite_table")
    fun getFavoriteIds(): Flow<List<String>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)
    @Delete
    suspend fun delete(favorite: FavoriteEntity)
}