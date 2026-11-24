package com.dam.passportapp.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmark_table WHERE alpha = :id")
    suspend fun getBookmark(id: String): BookmarkEntity?
    @Query("SELECT alpha FROM bookmark_table")
    fun getBookmarkedIds(): Flow<List<String>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: BookmarkEntity)
    @Delete
    suspend fun delete(favorite: BookmarkEntity)
}