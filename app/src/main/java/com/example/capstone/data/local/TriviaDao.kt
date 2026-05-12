package com.example.capstone.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TriviaDao {

    @Query("SELECT * FROM trivia")
    suspend fun getAllTrivia(): List<TriviaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(trivia: List<TriviaEntity>)

    @Query("DELETE FROM trivia")
    suspend fun deleteAll()
}